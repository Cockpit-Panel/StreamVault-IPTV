package com.streamvault.data.panel

import android.util.Log
import com.PanelURL
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.streamvault.data.sports.thesportsdb.TheSportsDbProviderFactory
import com.streamvault.domain.panel.CockpitPanelConfigSync
import com.streamvault.domain.repository.StremioAddonRepository
import com.streamvault.domain.sports.provider.PANEL_THESPORTSDB_INSTANCE_ID
import com.streamvault.domain.sports.provider.SportsProviderConfig
import com.streamvault.domain.sports.provider.SportsProviderCredentials
import com.streamvault.domain.sports.provider.SportsProviderStore
import com.streamvault.domain.util.PortalNameResolver
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

@Singleton
class CockpitPanelConfigSyncImpl @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val stremioAddonRepository: StremioAddonRepository,
    private val sportsProviderStore: SportsProviderStore,
) : CockpitPanelConfigSync {
    private val mutex = Mutex()

    override suspend fun syncNow() = mutex.withLock {
        val body = withContext(Dispatchers.IO) {
            runCatching {
                okHttpClient.newCall(
                    Request.Builder().url(PanelURL.URL + "api.php").build()
                ).execute().use { response ->
                    if (!response.isSuccessful) null else response.body?.string()
                }
            }.getOrElse { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Failed to fetch Cockpit configuration")
                null
            }
        } ?: return@withLock

        applyPayload(body)
    }

    internal suspend fun applyPayload(rawJson: String) {
        val root = runCatching { JsonParser.parseString(rawJson).asJsonObject }.getOrNull() ?: return

        root.arrayOrNull("portals")?.forEach { element ->
            val item = element.asObjectOrNull() ?: return@forEach
            val url = item.stringOrEmpty("url")
            val name = item.stringOrEmpty("name")
            if (url.isNotEmpty() && name.isNotEmpty()) {
                PortalNameResolver.register(url, name)
            }
        }

        if (root.has("addons")) {
            val urls = buildList {
                root.arrayOrNull("addons")?.forEach { element ->
                    val item = element.asObjectOrNull() ?: return@forEach
                    val url = item.stringOrEmpty("url")
                    if (url.isNotEmpty()) add(url)
                }
            }
            runCatching { stremioAddonRepository.syncPanelAddons(urls) }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    Log.w(TAG, "Failed to sync panel Stremio add-ons")
                }
        }

        syncSportsConfig(root)
    }

    private suspend fun syncSportsConfig(root: JsonObject) {
        val sportsProviders = root.arrayOrNull("sports_providers")
        val tsdbObject = root.objectOrNull("thesportsdb")
        if (sportsProviders == null && tsdbObject == null) return

        val firstTheSportsDb = findTheSportsDbRecord(sportsProviders)
        val enabled = firstTheSportsDb?.booleanOrNull("enabled")
            ?: tsdbObject?.booleanOrNull("enabled")
            ?: (firstTheSportsDb != null)
        val apiKey = firstTheSportsDb
            ?.objectOrNull("credentials")
            ?.stringOrEmpty("secret")
            ?.takeIf(String::isNotEmpty)
            ?: tsdbObject?.stringOrEmpty("apiKey").orEmpty()
        val leagueIds = parseLeagueIds(
            firstTheSportsDb?.arrayOrNull("eventLeagueIds") ?: tsdbObject?.arrayOrNull("eventLeagueIds"),
            firstTheSportsDb?.stringOrEmpty("leaguesCsv")?.takeIf(String::isNotBlank)
                ?: tsdbObject?.stringOrEmpty("leaguesCsv").orEmpty()
        )

        runCatching {
            val existingConfig = sportsProviderStore.configurations()
                .firstOrNull { it.instanceId == PANEL_THESPORTSDB_INSTANCE_ID }
            val existingCredentials = existingConfig?.let { sportsProviderStore.credentials(it.instanceId) }

            if (!enabled || apiKey.isEmpty() || apiKey == "123" || leagueIds.isEmpty()) {
                if (existingConfig != null) {
                    sportsProviderStore.remove(PANEL_THESPORTSDB_INSTANCE_ID)
                }
                return@runCatching
            }

            val configChanged = existingConfig == null ||
                existingConfig.typeId != TheSportsDbProviderFactory.TYPE_ID ||
                existingConfig.baseUrl != TheSportsDbProviderFactory.BASE_URL ||
                existingConfig.eventLeagueIds != leagueIds
            val credentialsChanged = existingCredentials?.secret != apiKey

            if (!configChanged && !credentialsChanged) {
                return@runCatching
            }

            val nextConfig = SportsProviderConfig(
                instanceId = PANEL_THESPORTSDB_INSTANCE_ID,
                typeId = TheSportsDbProviderFactory.TYPE_ID,
                configurationVersion = 1,
                enabled = existingConfig?.enabled ?: true,
                priority = existingConfig?.priority ?: 0,
                baseUrl = TheSportsDbProviderFactory.BASE_URL,
                eventLeagueIds = leagueIds,
                cacheRevision = if (existingConfig == null) 0L else existingConfig.cacheRevision + 1L,
            )
            sportsProviderStore.save(nextConfig, SportsProviderCredentials(secret = apiKey))
        }.onFailure { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Failed to sync panel TheSportsDB configuration")
        }
    }

    private fun findTheSportsDbRecord(array: JsonArray?): JsonObject? {
        if (array == null) return null
        for (element in array) {
            val item = element.asObjectOrNull() ?: continue
            if (item.stringOrEmpty("type").equals(TheSportsDbProviderFactory.TYPE_ID, ignoreCase = true)) {
                return item
            }
        }
        return null
    }

    private fun parseLeagueIds(array: JsonArray?, csv: String): List<String> {
        val raw = buildList {
            array?.forEach { element ->
                runCatching { element.takeIf(JsonElement::isJsonPrimitive)?.asString?.trim() }
                    .getOrNull()
                    ?.takeIf(String::isNotEmpty)
                    ?.let(::add)
            }
            if (isEmpty() && csv.isNotBlank()) {
                csv.split(',', ' ', '\n', '\r', '\t')
                    .map(String::trim)
                    .filter(String::isNotEmpty)
                    .forEach(::add)
            }
        }
        return raw.asSequence()
            .filter { LEAGUE_ID_REGEX.matches(it) }
            .distinct()
            .take(50)
            .toList()
    }

    private fun JsonElement.asObjectOrNull(): JsonObject? =
        takeIf(JsonElement::isJsonObject)?.asJsonObject

    private fun JsonObject.objectOrNull(key: String): JsonObject? =
        get(key)?.takeIf(JsonElement::isJsonObject)?.asJsonObject

    private fun JsonObject.arrayOrNull(key: String): JsonArray? =
        get(key)?.takeIf(JsonElement::isJsonArray)?.asJsonArray

    private fun JsonObject.stringOrEmpty(key: String): String =
        get(key)?.takeIf { !it.isJsonNull && it.isJsonPrimitive }
            ?.let { runCatching { it.asString.trim() }.getOrNull() }
            .orEmpty()

    private fun JsonObject.booleanOrNull(key: String): Boolean? =
        get(key)?.takeIf { !it.isJsonNull && it.isJsonPrimitive }
            ?.let { runCatching { it.asBoolean }.getOrNull() }

    private companion object {
        const val TAG = "CockpitPanelConfigSync"
        val LEAGUE_ID_REGEX = Regex("\\d{1,12}")
    }
}
