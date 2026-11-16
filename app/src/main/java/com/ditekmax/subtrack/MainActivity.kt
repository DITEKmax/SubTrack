package com.ditekmax.subtrack

import android.os.Bundle
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.lifecycleScope
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.ditekmax.subtrack.ui.theme.SubTrackTheme
import java.io.IOException
import kotlinx.coroutines.launch

class MainActivity : LoggedActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appearancePreferences = AppearancePreferences(
            context = applicationContext,
        )
        val appearanceDataStore = AppearanceDataStore(
            context = applicationContext,
        )

        val initialAppearance = AppSession.appearance.copy(
            themeMode = appearancePreferences.readTheme(),
            accentMode = appearancePreferences.readAccent(),
        )

        lifecycleScope.launch {
            AppSession.appearance = try {
                appearanceDataStore.readInto(initialAppearance)
            } catch (error: IOException) {
                Log.e("SubTrackSettings", "Failed to read DataStore", error)
                initialAppearance
            }

            setContent {
                SubTrackTheme {
                    key("lab-4-navigation") {
                        MainAppRoot(
                            appearancePreferences = appearancePreferences,
                            onExit = ::finish,
                            onTextScaleSelected = { selectedTextScale ->
                                saveDataStoreSetting {
                                    appearanceDataStore.saveTextScale(
                                        selectedTextScale,
                                    )
                                    AppSession.appearance = AppSession.appearance.copy(
                                        textScale = selectedTextScale,
                                    )
                                }
                            },
                            onLanguageSelected = { selectedLanguage ->
                                saveDataStoreSetting {
                                    appearanceDataStore.saveLanguage(
                                        selectedLanguage,
                                    )
                                    AppSession.appearance = AppSession.appearance.copy(
                                        language = selectedLanguage,
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    private fun saveDataStoreSetting(
        save: suspend () -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                save()
            } catch (error: IOException) {
                Log.e("SubTrackSettings", "Failed to write to DataStore", error)
            }
        }
    }
}

@Composable
private fun MainAppRoot(
    appearancePreferences: AppearancePreferences,
    onExit: () -> Unit,
    onTextScaleSelected: (TextScale) -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
) {
    val backStack = rememberNavBackStack(
        AppRoutes.Content(
            profile = UserProfile(
                name = "",
                email = "",
            ),
        ),
    )

    fun closeSettings() {
        if (backStack.lastOrNull() is AppRoutes.Settings) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    BackHandler(
        enabled = backStack.size == 1,
        onBack = onExit,
    )

    ScreenFrame { frameModifier ->
        NavDisplay(
            backStack = backStack,
            modifier = frameModifier.fillMaxSize(),
            onBack = ::closeSettings,
            entryProvider = entryProvider {
                entry<AppRoutes.Content> { route ->
                    ScreenLifecycleLogger(
                        screenName = "ContentFragment",
                    )

                    ContentFragment(
                        onSettingsClick = {
                            if (backStack.lastOrNull() == route) {
                                backStack.add(
                                    AppRoutes.Settings(
                                        profile = route.profile,
                                    ),
                                )
                            }
                        },
                    )
                }

                entry<AppRoutes.Settings> { route ->
                    ScreenLifecycleLogger(
                        screenName = "SettingsFragment",
                    )

                    SettingsFragment(
                        userName = route.profile.name.ifBlank {
                            stringResource(R.string.user_default)
                        },
                        userEmail = route.profile.email,
                        settings = LocalAppearanceSettings.current,
                        onBackClick = ::closeSettings,
                        onThemeSelected = { selectedTheme ->
                            appearancePreferences.saveTheme(selectedTheme)

                            AppSession.appearance = AppSession.appearance.copy(
                                themeMode = selectedTheme,
                            )
                        },
                        onAccentSelected = { selectedAccent ->
                            appearancePreferences.saveAccent(selectedAccent)

                            AppSession.appearance = AppSession.appearance.copy(
                                accentMode = selectedAccent,
                            )
                        },
                        onTextScaleSelected = onTextScaleSelected,
                        onLanguageSelected = onLanguageSelected,
                    )
                }
            },
        )
    }
}