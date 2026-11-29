package com.streamvault.data.di

import com.streamvault.data.panel.CockpitPanelConfigSyncImpl
import com.streamvault.domain.panel.CockpitPanelConfigSync
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class CockpitPanelModule {
    @Binds
    abstract fun bindCockpitPanelConfigSync(impl: CockpitPanelConfigSyncImpl): CockpitPanelConfigSync
}
