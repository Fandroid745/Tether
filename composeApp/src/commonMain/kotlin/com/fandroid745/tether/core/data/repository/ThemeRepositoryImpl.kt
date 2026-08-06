/*
 *
 *  *  Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 *  *
 *  *  This program is free software; you can redistribute it and/or modify it under
 *  *  the terms of the GNU General Public License as published by the Free Software
 *  *  Foundation; either version 3 of the License, or (at your option) any later
 *  *  version.
 *  *
 *  *  This program is distributed in the hope that it will be useful, but WITHOUT ANY
 *  *  WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A
 *  *  PARTICULAR PURPOSE. See the GNU General Public License for more details.
 *  *
 *  *  You should have received a copy of the GNU General Public License along with
 *  *  this program.  If not, see <http://www.gnu.org/licenses/>.
 *
 */

package com.fandroid745.tether.core.data.repository

import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.coroutines.toFlowSettings
import com.fandroid745.tether.core.domain.model.ThemeConfig
import com.fandroid745.tether.core.domain.model.ThemeMode
import com.fandroid745.tether.core.domain.repository.ThemeRepository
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
