package com.tether.app.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.tether.app.core.domain.model.ThemeConfig
import com.tether.app.core.domain.model.ThemeMode

private val LightColorScheme =
    lightColorScheme(
        primary = md_theme_light_primary,
        onPrimary = md_theme_light_onPrimary,
        primaryContainer = md_theme_light_primaryContainer,
        onPrimaryContainer = md_theme_light_onPrimaryContainer,
        secondary = md_theme_light_secondary,
        onSecondary = md_theme_light_onSecondary,
        secondaryContainer = md_theme_light_secondaryContainer,
        onSecondaryContainer = md_theme_light_onSecondaryContainer,
        error = md_theme_light_error,
        errorContainer = md_theme_light_errorContainer,
        onError = md_theme_light_onError,
        onErrorContainer = md_theme_light_onErrorContainer,
        background = md_theme_light_background,
        onBackground = md_theme_light_onBackground,
        surface = md_theme_light_surface,
        onSurface = md_theme_light_onSurface,
        surfaceVariant = md_theme_light_surfaceVariant,
        onSurfaceVariant = md_theme_light_onSurfaceVariant,
        surfaceContainer = md_theme_light_surfaceContainer,
        surfaceContainerHigh = md_theme_light_surfaceContainerHigh,
        surfaceContainerHighest = md_theme_light_surfaceContainerHighest,
        outline = md_theme_light_outline,
        inverseOnSurface = md_theme_light_inverseOnSurface,
        inverseSurface = md_theme_light_inverseSurface,
        inversePrimary = md_theme_light_inversePrimary,
        surfaceTint = Color.Transparent,
    )

private val DarkColorScheme =
    darkColorScheme(
        primary = md_theme_dark_primary,
        onPrimary = md_theme_dark_onPrimary,
        primaryContainer = md_theme_dark_primaryContainer,
        onPrimaryContainer = md_theme_dark_onPrimaryContainer,
        secondary = md_theme_dark_secondary,
        onSecondary = md_theme_dark_onSecondary,
        secondaryContainer = md_theme_dark_secondaryContainer,
        onSecondaryContainer = md_theme_dark_onSecondaryContainer,
        error = md_theme_dark_error,
        errorContainer = md_theme_dark_errorContainer,
        onError = md_theme_dark_onError,
        onErrorContainer = md_theme_dark_onErrorContainer,
        background = md_theme_dark_background,
        onBackground = md_theme_dark_onBackground,
        surface = md_theme_dark_surface,
        onSurface = md_theme_dark_onSurface,
        surfaceVariant = md_theme_dark_surfaceVariant,
        onSurfaceVariant = md_theme_dark_onSurfaceVariant,
        surfaceContainer = md_theme_dark_surfaceContainer,
        surfaceContainerHigh = md_theme_dark_surfaceContainerHigh,
        surfaceContainerHighest = md_theme_dark_surfaceContainerHighest,
        outline = md_theme_dark_outline,
        inverseOnSurface = md_theme_dark_inverseOnSurface,
        inverseSurface = md_theme_dark_inverseSurface,
        inversePrimary = md_theme_dark_inversePrimary,
        surfaceTint = Color.Transparent,
    )

private val AmoledColorScheme =
    DarkColorScheme.copy(
        background = md_theme_oled_background,
        surface = md_theme_oled_surface,
        surfaceVariant = md_theme_oled_surfaceVariant,
        surfaceContainer = md_theme_oled_surfaceContainer,
        surfaceContainerHigh = md_theme_oled_surfaceContainerHigh,
        surfaceContainerHighest = md_theme_oled_surfaceContainerHighest,
        surfaceContainerLow = md_theme_oled_surfaceContainerLow,
        surfaceContainerLowest = md_theme_oled_surfaceContainerLowest,
    )

@Composable
fun NewsReaderTheme(
    themeConfig: ThemeConfig,
    content: @Composable () -> Unit,
) {
    val isSystemDark = isSystemInDarkTheme()
    val isDarkTheme =
        when (themeConfig.themeMode) {
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
            ThemeMode.SYSTEM_DEFAULT -> isSystemDark
        }

    val initialColorScheme =
        when {
            themeConfig.useDynamicColor -> {
                // If dynamic color is supported and enabled, use it.
                getDynamicColorScheme(isDarkTheme) ?: if (isDarkTheme) DarkColorScheme else LightColorScheme
            }
            themeConfig.seedColorHex != null -> {
                // Generate a custom scheme based on the seed hex if no dynamic color is used
                try {
                    val seedColor = Color(themeConfig.seedColorHex.removePrefix("#").toLong(16) or 0xFF000000)
                    val baseScheme = if (isDarkTheme) DarkColorScheme else LightColorScheme
                    
                    // Mathematically blend the seed color over the background to create a solid opaque container color
                    // This prevents translucent "tints" bleeding through UI elements.
                    val bg = if (isDarkTheme) Color(0xFF121212) else Color.White
                    fun blend(alpha: Float) = Color(
                        red = seedColor.red * alpha + bg.red * (1 - alpha),
                        green = seedColor.green * alpha + bg.green * (1 - alpha),
                        blue = seedColor.blue * alpha + bg.blue * (1 - alpha),
                        alpha = 1f
                    )

                    baseScheme.copy(
                        primary = seedColor,
                        primaryContainer = blend(0.3f),
                        secondaryContainer = blend(0.15f),
                    )
                } catch (e: Exception) {
                    if (isDarkTheme) DarkColorScheme else LightColorScheme
                }
            }
            else -> {
                if (isDarkTheme) DarkColorScheme else LightColorScheme
            }
        }

    // Apply the AMOLED overrides exactly like OpenNotesTheme does
    val finalColorScheme =
        if (isDarkTheme && themeConfig.useBlackTheme) {
            initialColorScheme.copy(
                background = md_theme_oled_background,
                surface = md_theme_oled_surface,
                surfaceVariant = md_theme_oled_surfaceVariant,
                surfaceContainer = md_theme_oled_surfaceContainer,
                surfaceContainerHigh = md_theme_oled_surfaceContainerHigh,
                surfaceContainerHighest = md_theme_oled_surfaceContainerHighest,
                surfaceContainerLow = md_theme_oled_surfaceContainerLow,
                surfaceContainerLowest = md_theme_oled_surfaceContainerLowest,
            )
        } else {
            initialColorScheme
        }

    MaterialTheme(
        colorScheme = finalColorScheme,
        content = content,
    )
}
