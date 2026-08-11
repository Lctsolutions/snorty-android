package com.example.snorty.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val NeonGreenPrimary = Color(0xFF00FF88)
val NeonCyanPrimary = Color(0xFF00E5FF)
val NeonPinkPrimary = Color(0xFFFF00A0)
val SunsetOrangePrimary = Color(0xFFFF5722)

private val DarkColorScheme = darkColorScheme(
    primary = md_theme_dark_primary,
    onPrimary = md_theme_dark_onPrimary,
    secondary = md_theme_dark_secondary,
    onSecondary = md_theme_dark_onSecondary,
    background = md_theme_dark_background,
    onBackground = md_theme_dark_onBackground,
    surface = md_theme_dark_surface,
    onSurface = md_theme_dark_onSurface,
)

private val LightColorScheme = lightColorScheme(
    primary = md_theme_light_primary,
    onPrimary = md_theme_light_onPrimary,
    secondary = md_theme_light_secondary,
    onSecondary = md_theme_light_onSecondary,
    background = md_theme_light_background,
    onBackground = md_theme_light_onBackground,
    surface = md_theme_light_surface,
    onSurface = md_theme_light_onSurface,
)

enum class SnortyThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

@Composable
fun SnortyTheme(
    themeMode: SnortyThemeMode = SnortyThemeMode.SYSTEM,
    accentColor: AccentColor = AccentColor.DEFAULT_GREY,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        SnortyThemeMode.SYSTEM -> isSystemInDarkTheme()
        SnortyThemeMode.LIGHT -> false
        SnortyThemeMode.DARK -> true
    }

    val baseColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val customPrimary = when (accentColor) {
        AccentColor.DEFAULT_GREY -> baseColorScheme.primary
        AccentColor.NEON_GREEN -> NeonGreenPrimary
        AccentColor.NEON_CYAN -> NeonCyanPrimary
        AccentColor.NEON_PINK -> NeonPinkPrimary
        AccentColor.SUNSET_ORANGE -> SunsetOrangePrimary
    }

    val finalColorScheme = baseColorScheme.copy(
        primary = customPrimary
    )

    MaterialTheme(
        colorScheme = finalColorScheme,
        typography = Typography,
        content = content
    )
}