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

package com.fandroid745.tether.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fandroid745.tether.core.domain.model.ThemeConfig
import com.fandroid745.tether.core.domain.model.ThemeMode
import newsreader.composeapp.generated.resources.Res
import newsreader.composeapp.generated.resources.appearance
import newsreader.composeapp.generated.resources.theme
import newsreader.composeapp.generated.resources.theme_dark
import newsreader.composeapp.generated.resources.theme_light
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceScreen(
    themeConfig: ThemeConfig,
    onUpdateTheme: (ThemeConfig) -> Unit,
    onBackClick: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.appearance),
                        style =
                            MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                    )
                },
                navigationIcon = {
                    FilledIconButton(
                        onClick = onBackClick,
                        modifier = Modifier.padding(start = 8.dp, top = 8.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors =
                    TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = MaterialTheme.colorScheme.surface,
                    ),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 16.dp,
                bottom = padding.calculateBottomPadding() + 16.dp,
                start = 16.dp,
                end = 16.dp,
            ),
        ) {
            item {
                Surface(
                    
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(Res.string.theme),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                val options =
                                    listOf(
                                        ThemeMode.SYSTEM_DEFAULT to "System",
                                        ThemeMode.LIGHT to stringResource(Res.string.theme_light),
                                        ThemeMode.DARK to stringResource(Res.string.theme_dark),
                                    )
                                options.forEachIndexed { index, (mode, label) ->
                                    SegmentedButton(
                                        selected = themeConfig.themeMode == mode,
                                        onClick = { onUpdateTheme(themeConfig.copy(themeMode = mode)) },
                                        shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                                    ) {
                                        Text(label, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                // Dynamic Color
                SettingItem(
                    title = "Dynamic Color",
                    subtitle = "Adapt theme colors from your wallpaper",
                    icon = Icons.Default.Wallpaper,
                    onClick = { onUpdateTheme(themeConfig.copy(useDynamicColor = !themeConfig.useDynamicColor)) },
                    trailing = {
                        SettingsSwitch(
                            isChecked = themeConfig.useDynamicColor,
                            onCheckedChange = { onUpdateTheme(themeConfig.copy(useDynamicColor = it)) },
                        )
                    },
                    
                )
            }

            item {
                val currentSeedLong = themeConfig.seedColorHex?.removePrefix("#")?.toLongOrNull(16)?.let { it or 0xFF000000 } ?: 0L

                ColorSchemePickerRow(
                    currentColor = currentSeedLong,
                    isDynamicColor = themeConfig.useDynamicColor,
                    onColorChange = { colorLong ->
                        val hex = if (colorLong == 0L) null else colorLong.toString(16)
                        onUpdateTheme(themeConfig.copy(seedColorHex = hex, useDynamicColor = false))
                    },
                    
                )
            }

            item {
                // Black Theme
                SettingItem(
                    title = "Black Theme",
                    subtitle = "Use a pure black dark theme",
                    icon = Icons.Default.DarkMode,
                    onClick = { onUpdateTheme(themeConfig.copy(useBlackTheme = !themeConfig.useBlackTheme)) },
                    trailing = {
                        SettingsSwitch(
                            isChecked = themeConfig.useBlackTheme,
                            onCheckedChange = { onUpdateTheme(themeConfig.copy(useBlackTheme = it)) },
                        )
                    },
                    
                )
            }
        }
    }
}
