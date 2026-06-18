package com.example.openfin.core.network

import com.example.openfin.core.datastore.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Attaches `authorization: bearer <accessToken>` to outgoing requests.
 * Skips requests that already carry an authorization header (e.g. refresh) and
 * requests made before login (no token yet).
 */
class AuthInterceptor(private val tokenStore: TokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.header("authorization") != null) return chain.proceed(request)

        val token = runBlocking { tokenStore.currentAccessToken() }
        val authed = if (token != null) {
            request.newBuilder().header("authorization", "bearer $token").build()
        } else {
            request
        }
        return chain.proceed(authed)
    }
}
