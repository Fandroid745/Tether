package com.tether.app.feature.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tether.app.core.domain.model.ThemeConfig
import com.tether.app.core.domain.model.ThemeMode
import newsreader.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceScreen(
    themeConfig: ThemeConfig,
    onUpdateTheme: (ThemeConfig) -> Unit,
    onBackClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.appearance),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                },
                navigationIcon = {
                    FilledTonalIconButton(
                        onClick = onBackClick,
                        modifier = Modifier.padding(start = 8.dp, top = 8.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface,
                )
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Theme Mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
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
                                val options = listOf(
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

                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                    // Dynamic Color
                    SettingItemRow(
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

                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                    val currentSeedLong = themeConfig.seedColorHex?.removePrefix("#")?.toLongOrNull(16)?.let { it or 0xFF000000 } ?: 0L

                    ColorSchemePickerRow(
                        currentColor = currentSeedLong,
                        isDynamicColor = themeConfig.useDynamicColor,
                        onColorChange = { colorLong ->
                            val hex = if (colorLong == 0L) null else colorLong.toString(16)
                            onUpdateTheme(themeConfig.copy(seedColorHex = hex, useDynamicColor = false))
                        },
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                    // Black Theme
                    SettingItemRow(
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
}
