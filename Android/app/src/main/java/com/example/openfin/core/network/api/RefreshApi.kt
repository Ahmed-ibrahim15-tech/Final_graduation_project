package com.example.openfin.core.network.api

import com.example.openfin.core.network.ApiEnvelope
import com.example.openfin.core.network.dto.TokensDto
import retrofit2.Response
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * Token refresh, on a dedicated OkHttp client WITHOUT the [TokenAuthenticator]
 * so a failed refresh can't recurse. The backend reads the refresh JWT straight
 * from the authorization header (bare token accepted).
 */
interface RefreshApi {
    @POST("auth/refresh-token")
    suspend fun refresh(@Header("authorization") refreshToken: String): Response<ApiEnvelope<TokensDto>>
}
