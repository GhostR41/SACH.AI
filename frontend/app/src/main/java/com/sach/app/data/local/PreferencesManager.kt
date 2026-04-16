package com.sach.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sach_preferences")

/**
 * Manages persistent user preferences via DataStore.
 * Handles language, onboarding state, and login state.
 * TODO: Add auth token storage via EncryptedSharedPreferences for production.
 */
@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    companion object {
        private val LANGUAGE_KEY = stringPreferencesKey("language")
        private val IS_ONBOARDED_KEY = booleanPreferencesKey("is_onboarded")
        private val IS_LOGGED_IN_KEY = booleanPreferencesKey("is_logged_in")
        private val AUTH_TOKEN_KEY = stringPreferencesKey("auth_token")
    }

    // Language
    val language: Flow<String> = dataStore.data.map { prefs ->
        prefs[LANGUAGE_KEY] ?: "en"
    }

    suspend fun setLanguage(lang: String) {
        dataStore.edit { prefs -> prefs[LANGUAGE_KEY] = lang }
    }

    // Onboarding
    val isOnboarded: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[IS_ONBOARDED_KEY] ?: false
    }

    suspend fun setOnboarded(value: Boolean) {
        dataStore.edit { prefs -> prefs[IS_ONBOARDED_KEY] = value }
    }

    // Login state
    val isLoggedIn: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[IS_LOGGED_IN_KEY] ?: false
    }

    suspend fun setLoggedIn(value: Boolean) {
        dataStore.edit { prefs -> prefs[IS_LOGGED_IN_KEY] = value }
    }

    val authToken: Flow<String?> = dataStore.data.map { prefs ->
        prefs[AUTH_TOKEN_KEY]
    }

    suspend fun setAuthToken(token: String?) {
        dataStore.edit { prefs ->
            if (token.isNullOrBlank()) {
                prefs.remove(AUTH_TOKEN_KEY)
            } else {
                prefs[AUTH_TOKEN_KEY] = token
            }
        }
    }
}
