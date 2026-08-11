package com.example.snorty.ui.theme

import android.content.Context

enum class AccentColor {
    DEFAULT_GREY, NEON_GREEN, NEON_CYAN, NEON_PINK, SUNSET_ORANGE
}

class ThemeRepository(context: Context) {
    private val prefs = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)

    var accentColor: AccentColor
        get() {
            val name = prefs.getString("accent_color", AccentColor.NEON_GREEN.name)
                ?: AccentColor.NEON_GREEN.name // Defaulting to Neon Green as requested
            return try { AccentColor.valueOf(name) } catch (e: Exception) { AccentColor.NEON_GREEN }
        }
        set(value) {
            prefs.edit().putString("accent_color", value.name).apply()
        }
        
    var themeMode: SnortyThemeMode
        get() {
            val name = prefs.getString("theme_mode", SnortyThemeMode.DARK.name)
                ?: SnortyThemeMode.DARK.name
            return try { SnortyThemeMode.valueOf(name) } catch (e: Exception) { SnortyThemeMode.DARK }
        }
        set(value) {
            prefs.edit().putString("theme_mode", value.name).apply()
        }
}
