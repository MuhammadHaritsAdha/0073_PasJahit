package com.example.pasjahit.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pasjahit_session")

class SessionManager(private val context: Context) {
    private object PreferencesKeys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_ROLE = stringPreferencesKey("user_role")
    }

    companion object {
        @Volatile
        var cachedAccessToken: String? = null
            private set
    }

    init {
        if (cachedAccessToken == null) {
            runBlocking {
                try {
                    val preferences = context.dataStore.data.first()
                    cachedAccessToken = preferences[PreferencesKeys.ACCESS_TOKEN]
                } catch (_: Exception) {
                }
            }
        }
    }

    val accessTokenFlow: Flow<String?> = context.dataStore.data
        .map { preferences ->
            val token = preferences[PreferencesKeys.ACCESS_TOKEN]
            cachedAccessToken = token
            token
        }

    val refreshTokenFlow: Flow<String?> = context.dataStore.data
        .map { preferences -> preferences[PreferencesKeys.REFRESH_TOKEN] }

    val userRoleFlow: Flow<String?> = context.dataStore.data
        .map { preferences -> preferences[PreferencesKeys.USER_ROLE] }

    val userNameFlow: Flow<String?> = context.dataStore.data
        .map { preferences -> preferences[PreferencesKeys.USER_NAME] }

    val userEmailFlow: Flow<String?> = context.dataStore.data
        .map { preferences -> preferences[PreferencesKeys.USER_EMAIL] }

    suspend fun saveSession(
        accessToken: String?,
        refreshToken: String?,
        name: String?,
        email: String?,
        role: String?
    ) {
        cachedAccessToken = accessToken
        context.dataStore.edit { preferences ->
            if (accessToken != null) preferences[PreferencesKeys.ACCESS_TOKEN] = accessToken else preferences.remove(PreferencesKeys.ACCESS_TOKEN)
            if (refreshToken != null) preferences[PreferencesKeys.REFRESH_TOKEN] = refreshToken else preferences.remove(PreferencesKeys.REFRESH_TOKEN)
            if (name != null) preferences[PreferencesKeys.USER_NAME] = name else preferences.remove(PreferencesKeys.USER_NAME)
            if (email != null) preferences[PreferencesKeys.USER_EMAIL] = email else preferences.remove(PreferencesKeys.USER_EMAIL)
            if (role != null) preferences[PreferencesKeys.USER_ROLE] = role else preferences.remove(PreferencesKeys.USER_ROLE)
        }
    }

    suspend fun updateTokens(accessToken: String?, refreshToken: String?) {
        cachedAccessToken = accessToken
        context.dataStore.edit { preferences ->
            if (accessToken != null) preferences[PreferencesKeys.ACCESS_TOKEN] = accessToken else preferences.remove(PreferencesKeys.ACCESS_TOKEN)
            if (refreshToken != null) preferences[PreferencesKeys.REFRESH_TOKEN] = refreshToken else preferences.remove(PreferencesKeys.REFRESH_TOKEN)
        }
    }

    suspend fun clearSession() {
        cachedAccessToken = null
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
