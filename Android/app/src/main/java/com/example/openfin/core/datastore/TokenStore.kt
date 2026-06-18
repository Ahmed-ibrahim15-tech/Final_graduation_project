package com.example.openfin.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.tokenDataStore by preferencesDataStore(name = "openfin_tokens")

/** Persists the JWT access + refresh tokens. The source of truth for "is the user logged in". */
class TokenStore(private val context: Context) {

    private object Keys {
        val ACCESS = stringPreferencesKey("access_token")
        val REFRESH = stringPreferencesKey("refresh_token")
    }

    val accessToken: Flow<String?> = context.tokenDataStore.data.map { it[Keys.ACCESS] }
    val refreshToken: Flow<String?> = context.tokenDataStore.data.map { it[Keys.REFRESH] }
    val isLoggedIn: Flow<Boolean> = context.tokenDataStore.data.map { it[Keys.ACCESS] != null }

    suspend fun currentAccessToken(): String? = accessToken.first()
    suspend fun currentRefreshToken(): String? = refreshToken.first()

    suspend fun saveTokens(access: String, refresh: String) {
        context.tokenDataStore.edit {
            it[Keys.ACCESS] = access
            it[Keys.REFRESH] = refresh
        }
    }

    suspend fun saveAccessToken(access: String) {
        context.tokenDataStore.edit { it[Keys.ACCESS] = access }
    }

    suspend fun clear() {
        context.tokenDataStore.edit { it.clear() }
    }
}
