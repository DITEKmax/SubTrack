package com.ditekmax.subtrack

import android.content.Context

class AppearancePreferences(
    context: Context,
) {
    private val preferences = context.getSharedPreferences(
        "appearance",
        Context.MODE_PRIVATE,
    )

    fun readTheme(): ThemeMode {
        val savedName = preferences.getString("theme_mode", null)

        return ThemeMode.entries.firstOrNull { it.name == savedName }
            ?: ThemeMode.SYSTEM
    }

    fun readAccent(): AccentMode {
        val savedName = preferences.getString("accent_mode", null)

        return AccentMode.entries.firstOrNull { it.name == savedName }
            ?: AccentMode.DEFAULT
    }

    fun saveTheme(theme: ThemeMode) {
        preferences.edit()
            .putString("theme_mode", theme.name)
            .apply()
    }

    fun saveAccent(accent: AccentMode) {
        preferences.edit()
            .putString("accent_mode", accent.name)
            .apply()
    }
}