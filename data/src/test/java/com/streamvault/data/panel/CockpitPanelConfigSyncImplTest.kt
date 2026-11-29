package com.streamvault.data.panel

import com.google.common.truth.Truth.assertThat
import com.streamvault.data.sports.thesportsdb.TheSportsDbProviderFactory
import com.streamvault.domain.model.Result
import com.streamvault.domain.model.stremio.StremioAddon
import com.streamvault.domain.model.stremio.StremioCatalogPage
import com.streamvault.domain.model.stremio.StremioCatalogQuery
import com.streamvault.domain.model.stremio.StremioCatalogRef
import com.streamvault.domain.model.stremio.StremioMediaType
import com.streamvault.domain.model.stremio.StremioMetaResolution
import com.streamvault.domain.model.stremio.StremioResourceResolution
import com.streamvault.domain.model.stremio.StremioStream
import com.streamvault.domain.model.stremio.StremioSubtitle
import com.streamvault.domain.repository.StremioAddonRepository
import com.streamvault.domain.sports.provider.PANEL_THESPORTSDB_INSTANCE_ID
import com.streamvault.domain.sports.provider.SportsProviderConfig
import com.streamvault.domain.sports.provider.SportsProviderCredentials
import com.streamvault.domain.sports.provider.SportsProviderStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import org.junit.Test

class CockpitPanelConfigSyncImplTest {

    @Test
    fun `applyPayload syncs panel addons and thesportsdb provider into store`() = runTest {
        val addonsRepo = RecordingStremioAddonRepository()
        val sportsStore = InMemorySportsProviderStore()
        val sync = CockpitPanelConfigSyncImpl(OkHttpClient(), addonsRepo, sportsStore)

        sync.applyPayload(
            """
            {
              "portals": [
                { "type": "xc", "id": 1, "name": "Panel XC", "url": "https://panel.example" }
              ],
              "addons": [
                { "id": 1, "name": "Cinemeta", "url": "https://cinemeta.example/manifest.json" },
                { "id": 2, "name": "Torrentio", "url": "https://torrentio.example/manifest.json" }
              ],
              "sports_providers": [
                {
                  "id": "panel-thesportsdb",
                  "type": "thesportsdb",
                  "configVersion": 1,
                  "enabled": true,
                  "priority": 0,
                  "baseUrl": "https://www.thesportsdb.com/api/v2/json",
                  "eventLeagueIds": ["4328", "4387"],
                  "leaguesCsv": "4328,4387",
                  "credentials": { "secret": "live-v2-key-9988" }
                }
              ],
              "thesportsdb": {
                "enabled": true,
                "apiKey": "live-v2-key-9988",
                "leaguesCsv": "4328,4387",
                "eventLeagueIds": ["4328", "4387"]
              }
            }
            """.trimIndent()
        )

        assertThat(addonsRepo.syncedUrlsHistory).containsExactly(
            listOf("https://cinemeta.example/manifest.json", "https://torrentio.example/manifest.json")
        )
        val storedConfig = sportsStore.configurations().single()
        assertThat(storedConfig.instanceId).isEqualTo(PANEL_THESPORTSDB_INSTANCE_ID)
        assertThat(storedConfig.typeId).isEqualTo(TheSportsDbProviderFactory.TYPE_ID)
        assertThat(storedConfig.isPanelManaged).isTrue()
        assertThat(storedConfig.eventLeagueIds).containsExactly("4328", "4387").inOrder()
        assertThat(sportsStore.credentials(PANEL_THESPORTSDB_INSTANCE_ID)?.secret).isEqualTo("live-v2-key-9988")
    }

    @Test
    fun `applyPayload removes panel sportsdb provider when disabled or cleared in panel`() = runTest {
        val addonsRepo = RecordingStremioAddonRepository()
        val sportsStore = InMemorySportsProviderStore()
        sportsStore.save(
            SportsProviderConfig(
                instanceId = PANEL_THESPORTSDB_INSTANCE_ID,
                typeId = TheSportsDbProviderFactory.TYPE_ID,
                baseUrl = TheSportsDbProviderFactory.BASE_URL,
                eventLeagueIds = listOf("4328"),
            ),
            SportsProviderCredentials(secret = "old-key")
        )
        val sync = CockpitPanelConfigSyncImpl(OkHttpClient(), addonsRepo, sportsStore)

        sync.applyPayload(
            """
            {
              "addons": [],
              "sports_providers": [],
              "thesportsdb": { "enabled": false, "apiKey": "", "leaguesCsv": "", "eventLeagueIds": [] }
            }
            """.trimIndent()
        )

        assertThat(addonsRepo.syncedUrlsHistory.single()).isEmpty()
        assertThat(sportsStore.configurations()).isEmpty()
    }

    private class InMemorySportsProviderStore : SportsProviderStore {
        private val configs = linkedMapOf<String, SportsProviderConfig>()
        private val creds = linkedMapOf<String, SportsProviderCredentials>()
        private val changes = MutableStateFlow(0L)
        override val configurationChanges: Flow<Long> = changes

        override suspend fun configurations(): List<SportsProviderConfig> = configs.values.toList()
        override suspend fun credentials(instanceId: String): SportsProviderCredentials? = creds[instanceId]
        override suspend fun save(config: SportsProviderConfig, credentials: SportsProviderCredentials?) {
            configs[config.instanceId] = config
            if (credentials != null) creds[config.instanceId] = credentials
            changes.value += 1
        }
        override suspend fun remove(instanceId: String) {
            configs.remove(instanceId)
            creds.remove(instanceId)
            changes.value += 1
        }
    }

    private class RecordingStremioAddonRepository : StremioAddonRepository {
        val syncedUrlsHistory = mutableListOf<List<String>>()
        override suspend fun syncPanelAddons(panelAddonUrls: List<String>): Result<Unit> {
            syncedUrlsHistory.add(panelAddonUrls)
            return Result.success(Unit)
        }
        override fun observeAddons(): Flow<List<StremioAddon>> = MutableStateFlow(emptyList())
        override suspend fun getAddon(id: Long): StremioAddon? = null
        override suspend fun getManifest(addonId: Long) = null
        override suspend fun fetchCatalog(addonId: Long, catalog: StremioCatalogRef, query: StremioCatalogQuery) =
            Result.success(StremioCatalogPage(emptyList()))
        override suspend fun resolveMeta(catalogOriginAddonId: Long, type: StremioMediaType, exactId: String) =
            StremioMetaResolution()
        override suspend fun resolveStreams(type: StremioMediaType, exactId: String, addonIds: Set<Long>?) =
            StremioResourceResolution<StremioStream>()
        override suspend fun resolveSubtitles(
            type: StremioMediaType, exactVideoId: String, videoHash: String?,
            videoSize: Long?, filename: String?, addonIds: Set<Long>?
        ) = StremioResourceResolution<StremioSubtitle>()
        override suspend fun installAddon(installUrl: String) = Result.error("unused")
        override suspend fun removeAddon(id: Long) = Result.success(Unit)
        override suspend fun setAddonEnabled(id: Long, enabled: Boolean) = Result.success(Unit)
        override suspend fun moveAddon(id: Long, offset: Int) = Result.success(Unit)
        override suspend fun setCatalogEnabled(addonId: Long, catalogKey: String, enabled: Boolean) =
            Result.success(Unit)
    }
}
