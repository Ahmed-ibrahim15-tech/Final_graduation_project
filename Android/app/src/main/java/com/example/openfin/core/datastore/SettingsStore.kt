package com.example.openfin.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "openfin_settings")

/** Local UI/app preferences (mirrors a subset of the backend user `settings`). */
class SettingsStore(private val context: Context) {

    private object Keys {
        val DARK = booleanPreferencesKey("dark_theme")
        val LANGUAGE = stringPreferencesKey("language")
        val ONBOARDED = booleanPreferencesKey("onboarded")
    }

    val darkTheme: Flow<Boolean> = context.settingsDataStore.data.map { it[Keys.DARK] ?: false }
    val language: Flow<String> = context.settingsDataStore.data.map { it[Keys.LANGUAGE] ?: "english" }
    val onboarded: Flow<Boolean> = context.settingsDataStore.data.map { it[Keys.ONBOARDED] ?: false }

    suspend fun setDarkTheme(value: Boolean) {
        context.settingsDataStore.edit { it[Keys.DARK] = value }
    }

    suspend fun setLanguage(value: String) {
        context.settingsDataStore.edit { it[Keys.LANGUAGE] = value }
    }

    suspend fun setOnboarded(value: Boolean) {
        context.settingsDataStore.edit { it[Keys.ONBOARDED] = value }
    }
}
