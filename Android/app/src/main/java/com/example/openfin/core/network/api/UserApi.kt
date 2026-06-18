package com.example.openfin.core.network.api

import com.example.openfin.core.network.ApiEnvelope
import com.example.openfin.core.network.dto.ProfileDataDto
import com.example.openfin.core.network.dto.SettingsUpdateDto
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

interface UserApi {
    @GET("user/profile")
    suspend fun getProfile(): Response<ApiEnvelope<ProfileDataDto>>

    @PUT("user/profile/settings")
    suspend fun updateSettings(@Body body: SettingsUpdateDto): Response<ApiEnvelope<JsonElement>>
}
