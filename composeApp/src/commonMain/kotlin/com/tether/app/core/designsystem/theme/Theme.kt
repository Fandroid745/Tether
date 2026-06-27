package com.tether.app.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.tether.app.core.domain.model.ThemeConfig
import com.tether.app.core.domain.model.ThemeMode

private val LightColors =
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
        outline = md_theme_light_outline,
        inverseOnSurface = md_theme_light_inverseOnSurface,
        inverseSurface = md_theme_light_inverseSurface,
        inversePrimary = md_theme_light_inversePrimary,
    )

private val DarkColors =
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
        outline = md_theme_dark_outline,
        inverseOnSurface = md_theme_dark_inverseOnSurface,
        inverseSurface = md_theme_dark_inverseSurface,
        inversePrimary = md_theme_dark_inversePrimary,
    )

private val OledColors =
    DarkColors.copy(
        background = md_theme_oled_background,
        surface = md_theme_oled_surface,
    )

@Composable
fun NewsReaderTheme(
    themeConfig: ThemeConfig,
    content: @Composable () -> Unit,
) {
    val isSystemDark = isSystemInDarkTheme()
    val isDark =
        when (themeConfig.themeMode) {
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
            ThemeMode.SYSTEM_DEFAULT -> isSystemDark
        }

    val dynamicScheme = if (themeConfig.useDynamicColor) getDynamicColorScheme(isDark) else null

    var colorScheme = dynamicScheme ?: if (isDark) DarkColors else LightColors

    // Apply seed color if dynamic color is off and seed is provided
    if (!themeConfig.useDynamicColor && themeConfig.seedColorHex != null) {
        try {
            val seedColor = Color(themeConfig.seedColorHex.removePrefix("#").toLong(16) or 0xFF000000)
            // Simplified custom color injection for now by overriding primary and containers
            colorScheme =
                colorScheme.copy(
                    primary = seedColor,
                    primaryContainer = seedColor.copy(alpha = 0.3f),
                    secondaryContainer = seedColor.copy(alpha = 0.2f),
                )
        } catch (e: Exception) {
            // fallback
        }
    }

    if (isDark && themeConfig.useBlackTheme) {
        colorScheme =
            colorScheme.copy(
                background = md_theme_oled_background,
                surface = md_theme_oled_surface,
                surfaceContainer = md_theme_oled_surface,
                surfaceContainerHigh = md_theme_oled_surface,
                surfaceContainerLow = md_theme_oled_surface,
                surfaceContainerHighest = md_theme_oled_surface,
                surfaceContainerLowest = md_theme_oled_surface,
                surfaceVariant = md_theme_oled_surface
            )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
