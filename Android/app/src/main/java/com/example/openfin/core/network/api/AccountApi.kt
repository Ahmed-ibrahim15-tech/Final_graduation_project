package com.example.openfin.core.network.api

import com.example.openfin.core.network.ApiEnvelope
import com.example.openfin.core.network.dto.AccountData
import com.example.openfin.core.network.dto.AccountsData
import com.example.openfin.core.network.dto.CreateAccountRequest
import com.example.openfin.core.network.dto.TotalBalanceDto
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface AccountApi {
    @GET("account/accounts")
    suspend fun getAccounts(): Response<ApiEnvelope<AccountsData>>

    @GET("account/total-balance")
    suspend fun totalBalance(): Response<ApiEnvelope<TotalBalanceDto>>

    @POST("account/create-account")
    suspend fun createAccount(@Body body: CreateAccountRequest): Response<ApiEnvelope<AccountData>>

    @DELETE("account/{id}")
    suspend fun deleteAccount(@Path("id") id: String): Response<ApiEnvelope<JsonElement>>
}
