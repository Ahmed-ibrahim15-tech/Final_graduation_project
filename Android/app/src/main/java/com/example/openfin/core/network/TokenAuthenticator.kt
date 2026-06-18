package com.example.openfin.core.network

import com.example.openfin.core.datastore.TokenStore
import com.example.openfin.core.network.api.RefreshApi
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/**
 * On a 401, refreshes the access token (rotating refresh) via [RefreshApi] — which runs on a
 * separate client without this authenticator, so a failed refresh can't loop. Retries the
 * original request with the new token, or clears the session if refresh fails.
 */
class TokenAuthenticator(
    private val tokenStore: TokenStore,
    private val refreshApi: RefreshApi,
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Give up after a couple of attempts to avoid an infinite retry loop.
        if (responseCount(response) >= 2) return null

        synchronized(this) {
            val failedToken = response.request.header("authorization")?.removePrefix("bearer ")?.trim()
            val current = runBlocking { tokenStore.currentAccessToken() }

            // Another thread already refreshed while we were waiting — retry with the fresh token.
            if (current != null && current != failedToken) {
                return response.request.newBuilder()
                    .header("authorization", "bearer $current")
                    .build()
            }

            val refresh = runBlocking { tokenStore.currentRefreshToken() } ?: return null
            val refreshed = runBlocking {
                runCatching { refreshApi.refresh(refresh) }.getOrNull()
            }
            val body = refreshed?.body()
            if (refreshed?.isSuccessful == true && body?.success == true && body.data != null) {
                runBlocking { tokenStore.saveTokens(body.data.accessToken, body.data.refreshToken) }
                return response.request.newBuilder()
                    .header("authorization", "bearer ${body.data.accessToken}")
                    .build()
            }

            // Refresh failed → session is dead. Clearing tokens flips TokenStore.isLoggedIn,
            // which routes the app back to auth.
            runBlocking { tokenStore.clear() }
            return null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
