package com.ditekmax.subtrack

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.appearanceDataStore by preferencesDataStore(
    name = "appearance_datastore",
)

class AppearanceDataStore(
    context: Context,
) {
    private val dataStore = context.applicationContext.appearanceDataStore

    private val languageKey = stringPreferencesKey("language")
    private val textScaleKey = stringPreferencesKey("text_scale")

    suspend fun readInto(
        current: AppearanceSettings,
    ): AppearanceSettings {
        val preferences = dataStore.data.first()

        val savedLanguage = preferences[languageKey]
        val savedTextScale = preferences[textScaleKey]

        val language = AppLanguage.entries.firstOrNull {
            it.tag == savedLanguage
        } ?: AppLanguage.RUSSIAN

        val textScale = TextScale.entries.firstOrNull {
            it.name == savedTextScale
        } ?: TextScale.NORMAL

        return current.copy(
            language = language,
            textScale = textScale,
        )
    }

    suspend fun saveLanguage(
        language: AppLanguage,
    ) {
        dataStore.edit { preferences ->
            preferences[languageKey] = language.tag
        }
    }

    suspend fun saveTextScale(
        textScale: TextScale,
    ) {
        dataStore.edit { preferences ->
            preferences[textScaleKey] = textScale.name
        }
    }
}