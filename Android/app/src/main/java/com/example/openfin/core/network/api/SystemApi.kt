package com.example.openfin.core.network.api

import com.example.openfin.core.network.ApiEnvelope
import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.GET

/** system-utility endpoints — health + the enum/default-category reference data the client needs. */
interface SystemApi {
    @GET("system-utility/health")
    suspend fun health(): Response<ApiEnvelope<HealthDto>>

    @GET("system-utility/enums")
    suspend fun enums(): Response<ApiEnvelope<EnumsDto>>
}

@Serializable
data class HealthDto(
    val status: String? = null,
    val db: String? = null,
)

@Serializable
data class EnumsDto(
    val currencies: List<String> = emptyList(),
    val languages: List<String> = emptyList(),
    val themes: List<String> = emptyList(),
    val categoryTypes: List<String> = emptyList(),
    val transactionTypes: List<String> = emptyList(),
    val accountTypes: List<String> = emptyList(),
)
