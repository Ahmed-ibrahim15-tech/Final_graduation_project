package com.example.openfin.core.network.api

import com.example.openfin.core.network.ApiEnvelope
import com.example.openfin.core.network.dto.ConfirmEmailRequest
import com.example.openfin.core.network.dto.ForgetPasswordRequest
import com.example.openfin.core.network.dto.GoogleLoginRequest
import com.example.openfin.core.network.dto.LoginRequest
import com.example.openfin.core.network.dto.ReactivateRequest
import com.example.openfin.core.network.dto.ResetPasswordRequest
import com.example.openfin.core.network.dto.SignupDataDto
import com.example.openfin.core.network.dto.SignupRequest
import com.example.openfin.core.network.dto.TokensDto
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/** Auth endpoints (the app-facing ones). Refresh lives on [RefreshApi] to avoid authenticator recursion. */
interface AuthApi {
    @POST("auth/signup")
    suspend fun signup(@Body body: SignupRequest): Response<ApiEnvelope<SignupDataDto>>

    @POST("auth/confirm-email")
    suspend fun confirmEmail(@Body body: ConfirmEmailRequest): Response<ApiEnvelope<JsonElement>>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiEnvelope<TokensDto>>

    @POST("auth/forget-password")
    suspend fun forgetPassword(@Body body: ForgetPasswordRequest): Response<ApiEnvelope<JsonElement>>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body body: ResetPasswordRequest): Response<ApiEnvelope<JsonElement>>

    @POST("auth/reActive-profile")
    suspend fun reactivate(@Body body: ReactivateRequest): Response<ApiEnvelope<JsonElement>>

    @POST("auth/google-login")
    suspend fun googleLogin(@Body body: GoogleLoginRequest): Response<ApiEnvelope<TokensDto>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiEnvelope<JsonElement>>
}
