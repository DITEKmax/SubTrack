package com.ditekmax.subtrack

import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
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
                    AppNavigation(
                        onExit = ::finish,
                        onThemeSelected = { selectedTheme ->
                            appearancePreferences.saveTheme(selectedTheme)

                            AppSession.appearance =
                                AppSession.appearance.copy(
                                    themeMode = selectedTheme,
                                )
                        },
                        onAccentSelected = { selectedAccent ->
                            appearancePreferences.saveAccent(selectedAccent)

                            AppSession.appearance =
                                AppSession.appearance.copy(
                                    accentMode = selectedAccent,
                                )
                        },
                        onTextScaleSelected = { selectedTextScale ->
                            saveDataStoreSetting {
                                appearanceDataStore.saveTextScale(
                                    selectedTextScale,
                                )
                                AppSession.appearance =
                                    AppSession.appearance.copy(
                                        textScale = selectedTextScale,
                                    )
                            }
                        },
                        onLanguageSelected = { selectedLanguage ->
                            saveDataStoreSetting {
                                appearanceDataStore.saveLanguage(
                                    selectedLanguage,
                                )
                                AppSession.appearance =
                                    AppSession.appearance.copy(
                                        language = selectedLanguage,
                                    )
                            }
                        },
                    )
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