package com.ditekmax.subtrack

import androidx.compose.runtime.staticCompositionLocalOf

enum class ThemeMode(
    val labelRes: Int,
) {
    SYSTEM(R.string.theme_system),
    LIGHT(R.string.theme_light),
    DARK(R.string.theme_dark),
}

enum class AccentMode(
    val labelRes: Int,
) {
    DEFAULT(R.string.accent_default),
    GRAPHITE(R.string.accent_graphite),
    GRAY(R.string.accent_gray),
}

enum class TextScale(
    val labelRes: Int,
    val multiplier: Float,
) {
    NORMAL(R.string.text_100, 1f),
    LARGE(R.string.text_115, 1.15f),
    EXTRA_LARGE(R.string.text_130, 1.3f),
}

enum class AppLanguage(
    val labelRes: Int,
    val tag: String,
) {
    RUSSIAN(R.string.language_ru, "ru"),
    ENGLISH(R.string.language_en, "en"),
}

data class AppearanceSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentMode: AccentMode = AccentMode.DEFAULT,
    val textScale: TextScale = TextScale.NORMAL,
    val language: AppLanguage = AppLanguage.RUSSIAN,
)

val LocalAppearanceSettings = staticCompositionLocalOf {
    AppearanceSettings()
}