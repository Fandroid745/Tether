package com.tether.app.core.data.repository

import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.coroutines.toFlowSettings
import com.tether.app.core.domain.model.ThemeConfig
import com.tether.app.core.domain.model.ThemeMode
import com.tether.app.core.domain.repository.ThemeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

@OptIn(com.russhwolf.settings.ExperimentalSettingsApi::class)
class ThemeRepositoryImpl(
    settings: ObservableSettings,
) : ThemeRepository {
    private val flowSettings = settings.toFlowSettings()

    override val themeConfig: Flow<ThemeConfig> =
        combine(
            flowSettings.getStringFlow("theme_mode", ThemeMode.SYSTEM_DEFAULT.name),
            flowSettings.getBooleanFlow("use_dynamic_color", true),
            flowSettings.getBooleanFlow("use_black_theme", false),
            flowSettings.getStringOrNullFlow("seed_color_hex"),
        ) { mode, dynamic, black, seed ->
            ThemeConfig(
                themeMode = ThemeMode.valueOf(mode),
                useDynamicColor = dynamic,
                useBlackTheme = black,
                seedColorHex = seed,
            )
        }

    override suspend fun setThemeConfig(config: ThemeConfig) {
        flowSettings.putString("theme_mode", config.themeMode.name)
        flowSettings.putBoolean("use_dynamic_color", config.useDynamicColor)
        flowSettings.putBoolean("use_black_theme", config.useBlackTheme)
        if (config.seedColorHex != null) {
            flowSettings.putString("seed_color_hex", config.seedColorHex)
        } else {
            flowSettings.remove("seed_color_hex")
        }
    }
}
