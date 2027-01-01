package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.toolverseDataStore: DataStore<Preferences> by preferencesDataStore(name = "toolverse_prefs")

data class UserPreferences(
    val language: AppLanguage = AppLanguage.EN,
    val darkTheme: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val displayName: String = "Explorer",
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
    }

    val preferencesFlow: Flow<UserPreferences> = context.toolverseDataStore.data.map { prefs ->
        UserPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            displayName = prefs[Keys.DISPLAY_NAME]?.takeIf { it.isNotBlank() } ?: "Explorer",
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.toolverseDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.toolverseDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.toolverseDataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setDisplayName(name: String) {
        val clean = name.trim().take(32).ifBlank { "Explorer" }
        context.toolverseDataStore.edit { it[Keys.DISPLAY_NAME] = clean }
    }
}
