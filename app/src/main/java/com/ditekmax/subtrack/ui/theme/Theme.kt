package com.ditekmax.subtrack.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.os.LocaleList
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat
import com.ditekmax.subtrack.AccentMode
import com.ditekmax.subtrack.AppLanguage
import com.ditekmax.subtrack.AppSession
import com.ditekmax.subtrack.AppearanceSettings
import com.ditekmax.subtrack.LocalAppearanceSettings
import com.ditekmax.subtrack.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    secondary = DarkSecondary,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    onSurfaceVariant = DarkMutedText,
    surfaceContainerLowest = DarkField,
    outline = DarkOutline,
    error = DarkError,
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    secondary = LightSecondary,
    background = LightBackground,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    onSurfaceVariant = LightMutedText,
    surfaceContainerLowest = LightField,
    outline = LightOutline,
    error = LightError,
)

@Immutable
data class FrostedColors(
    val border: Color,
    val sheen: Color,
    val shadow: Color,
    val highlight: Color,
    val iconBackground: Color,
    val iconInk: Color,
)

private val LightFrostedColors = FrostedColors(
    border = Color.White.copy(alpha = 0.94f),
    sheen = Color.White.copy(alpha = 0.54f),
    shadow = Color(0xFF2B3D57).copy(alpha = 0.07f),
    highlight = Color.White.copy(alpha = 0.94f),
    iconBackground = Color(0xFFF4F8FA),
    iconInk = Color(0xFF1B2C3C),
)

private val DarkFrostedColors = FrostedColors(
    border = Color(0xFFBDD0E0).copy(alpha = 0.25f),
    sheen = Color(0xFFCBE0F3).copy(alpha = 0.055f),
    shadow = Color(0xFF030A13).copy(alpha = 0.20f),
    highlight = Color(0xFFDAE8F7).copy(alpha = 0.10f),
    iconBackground = Color(0xFFE8F0F4),
    iconInk = Color(0xFF1B2C3C),
)

val LocalFrostedColors = staticCompositionLocalOf {
    LightFrostedColors
}

val LocalSubTrackDarkTheme = staticCompositionLocalOf {
    false
}

private data class ThemeContexts(
    val light: Context,
    val dark: Context,
)

@Composable
private fun rememberThemeContexts(
    originalContext: Context,
    originalConfiguration: Configuration,
    language: AppLanguage,
): ThemeContexts {
    return remember(originalContext, originalConfiguration, language) {
        val lightConfiguration = Configuration(originalConfiguration).apply {
            uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                    Configuration.UI_MODE_NIGHT_NO
            setLocales(LocaleList.forLanguageTags(language.tag))
        }

        val darkConfiguration = Configuration(originalConfiguration).apply {
            uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                    Configuration.UI_MODE_NIGHT_YES
            setLocales(LocaleList.forLanguageTags(language.tag))
        }

        ThemeContexts(
            light = originalContext.createConfigurationContext(
                lightConfiguration,
            ),
            dark = originalContext.createConfigurationContext(
                darkConfiguration,
            ),
        )
    }
}

private fun appearanceColorScheme(
    isDark: Boolean,
    accentMode: AccentMode,
): ColorScheme {
    val base = if (isDark) DarkColorScheme else LightColorScheme

    val (primary, onPrimary) = when (accentMode) {
        AccentMode.DEFAULT -> base.primary to base.onPrimary

        AccentMode.GRAPHITE -> {
            if (isDark) {
                Color(0xFFCFDAE4) to Color(0xFF182331)
            } else {
                Color(0xFF26354A) to Color.White
            }
        }

        AccentMode.GRAY -> {
            if (isDark) {
                Color(0xFFB5C1CD) to Color(0xFF15202D)
            } else {
                Color(0xFF526275) to Color.White
            }
        }
    }

    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
    )
}

@Composable
fun SubTrackTheme(
    darkTheme: Boolean? = null,
    appearanceOverride: AppearanceSettings? = null,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()

    val settings = appearanceOverride ?: if (LocalInspectionMode.current) {
        AppearanceSettings()
    } else {
        AppSession.appearance
    }

    val resolvedDark = darkTheme ?: when (settings.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val originalContext = LocalContext.current
    val originalConfiguration = LocalConfiguration.current
    val contexts = rememberThemeContexts(
        originalContext = originalContext,
        originalConfiguration = originalConfiguration,
        language = settings.language,
    )

    val themedContext = if (resolvedDark) contexts.dark else contexts.light
    val themedResources = themedContext.resources
    val currentDensity = LocalDensity.current

    val scaledDensity = Density(
        density = currentDensity.density,
        fontScale = currentDensity.fontScale * settings.textScale.multiplier,
    )

    val colorScheme = appearanceColorScheme(
        isDark = resolvedDark,
        accentMode = settings.accentMode,
    )

    val view = LocalView.current
    val activity = remember(originalContext) {
        originalContext.findActivity()
    }

    if (!LocalInspectionMode.current) {
        SideEffect {
            activity?.window?.let { window ->
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !resolvedDark
                    isAppearanceLightNavigationBars = !resolvedDark
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalAppearanceSettings provides settings,
        LocalSubTrackDarkTheme provides resolvedDark,
        LocalFrostedColors provides if (resolvedDark) {
            DarkFrostedColors
        } else {
            LightFrostedColors
        },
        LocalContext provides themedContext,
        LocalConfiguration provides themedResources.configuration,
        LocalResources provides themedResources,
        LocalDensity provides scaledDensity,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}

private tailrec fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}