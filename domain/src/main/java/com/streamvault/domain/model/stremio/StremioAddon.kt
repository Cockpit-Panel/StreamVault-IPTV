package com.streamvault.domain.model.stremio

import java.security.MessageDigest

data class StremioAddon(
    val id: Long = 0L,
    val installUrl: String,
    val manifestId: String,
    val name: String,
    val version: String,
    val manifestJson: String = "",
    val enabled: Boolean = true,
    val sortOrder: Int = 0,
    val catalogSettings: Map<String, Boolean> = emptyMap(),
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val manifestRefreshedAt: Long = 0L
) {
    init {
        require(installUrl.isNotBlank()) { "installUrl must not be blank" }
        require(manifestId.isNotBlank()) { "manifestId must not be blank" }
        require(name.isNotBlank()) { "name must not be blank" }
    }

    fun isCatalogEnabled(catalogKey: String): Boolean = catalogSettings[catalogKey] ?: true

    val isPanelManaged: Boolean get() = catalogSettings[PANEL_MANAGED_SETTING_KEY] == true

    override fun toString(): String = buildString {
        append("StremioAddon(id=").append(id)
        append(", installUrl=").append(if (isPanelManaged) "[REDACTED]" else installUrl)
        append(", manifestId=").append(manifestId)
        append(", name=").append(name)
        append(", version=").append(version)
        append(", enabled=").append(enabled)
        append(", sortOrder=").append(sortOrder)
        append(')')
    }

    companion object {
        const val PANEL_MANAGED_SETTING_KEY = "__panel_managed"
    }
}

/** Stable, non-secret identity for a configured addon install. */
fun StremioAddon.installFingerprint(): String = MessageDigest.getInstance("SHA-256")
    .digest("stremio-addon-install\u0000$installUrl".toByteArray(Charsets.UTF_8))
    .joinToString("") { byte -> "%02x".format(byte) }
