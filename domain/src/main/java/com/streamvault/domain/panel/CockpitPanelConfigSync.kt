package com.streamvault.domain.panel

/** Synchronizes Cockpit panel-managed Stremio addons and sports data configuration. */
interface CockpitPanelConfigSync {
    suspend fun syncNow()

    companion object {
        val NoOp: CockpitPanelConfigSync = object : CockpitPanelConfigSync {
            override suspend fun syncNow() = Unit
        }
    }
}
