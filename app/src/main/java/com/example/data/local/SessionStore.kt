package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ideal_path_session",
)

data class SessionPrefs(
    val userId: Long? = null,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val darkMode: Boolean? = null,
)

class SessionStore(private val context: Context) {
    private object Keys {
        val USER_ID = longPreferencesKey("logged_in_user_id")
        val LANGUAGE = stringPreferencesKey("language_code")
        val DARK_MODE = booleanPreferencesKey("dark_mode_override")
    }

    val sessionPrefs: Flow<SessionPrefs> = context.sessionDataStore.data.map { prefs ->
        val uid = prefs[Keys.USER_ID]?.takeIf { it > 0L }
        val lang = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: "en")
        val dark = if (prefs.contains(Keys.DARK_MODE)) prefs[Keys.DARK_MODE] else null
        SessionPrefs(userId = uid, language = lang, darkMode = dark)
    }

    suspend fun setLoggedInUser(userId: Long) {
        context.sessionDataStore.edit { it[Keys.USER_ID] = userId }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { it.remove(Keys.USER_ID) }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.sessionDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setDarkMode(enabled: Boolean?) {
        context.sessionDataStore.edit {
            if (enabled == null) it.remove(Keys.DARK_MODE) else it[Keys.DARK_MODE] = enabled
        }
    }
}
