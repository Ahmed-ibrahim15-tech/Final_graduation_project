package com.example.openfin.core.network.api

import com.example.openfin.core.network.ApiEnvelope
import com.example.openfin.core.network.dto.CreateTransactionRequest
import com.example.openfin.core.network.dto.TransactionsData
import kotlinx.serialization.json.JsonElement
import com.example.openfin.core.network.dto.UpdateTransactionRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TransactionApi {
    @GET("transaction/get-transactions")
    suspend fun getTransactions(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 50,
        @Query("transactionType") transactionType: String? = null,
        @Query("accountId") accountId: String? = null,
        @Query("categoryId") categoryId: String? = null,
    ): Response<ApiEnvelope<TransactionsData>>

    // Created/returned doc has un-populated ids; we ignore the body and refresh the list.
    @POST("transaction/create-transaction")
    suspend fun createTransaction(@Body body: CreateTransactionRequest): Response<ApiEnvelope<JsonElement>>

    @PATCH("transaction/update-transaction/{id}")
    suspend fun updateTransaction(
        @Path("id") id: String,
        @Body body: UpdateTransactionRequest,
    ): Response<ApiEnvelope<JsonElement>>

    @DELETE("transaction/delete-transaction/{id}")
    suspend fun deleteTransaction(@Path("id") id: String): Response<ApiEnvelope<JsonElement>>
}
