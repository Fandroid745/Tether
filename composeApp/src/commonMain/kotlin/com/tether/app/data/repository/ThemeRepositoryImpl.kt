package com.tether.app.data.repository

import com.tether.app.domain.model.ThemeConfig
import com.tether.app.domain.repository.ThemeRepository
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.coroutines.toFlowSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@OptIn(com.russhwolf.settings.ExperimentalSettingsApi::class)
class ThemeRepositoryImpl(
    settings: ObservableSettings
) : ThemeRepository {
    private val flowSettings = settings.toFlowSettings()

    override val themeConfig: Flow<ThemeConfig> = flowSettings.getStringFlow("theme_config", ThemeConfig.SYSTEM_DEFAULT.name)
        .map { ThemeConfig.valueOf(it) }

    override suspend fun setThemeConfig(config: ThemeConfig) {
        flowSettings.putString("theme_config", config.name)
    }
}
