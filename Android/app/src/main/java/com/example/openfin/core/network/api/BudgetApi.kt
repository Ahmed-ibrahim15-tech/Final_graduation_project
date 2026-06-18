package com.example.openfin.core.network.api

import com.example.openfin.core.network.ApiEnvelope
import com.example.openfin.core.network.dto.BudgetsData
import com.example.openfin.core.network.dto.CreateBudgetRequest
import com.example.openfin.core.network.dto.UpdateBudgetRequest
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface BudgetApi {
    @GET("budget/all-budgets")
    suspend fun getBudgets(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 50,
    ): Response<ApiEnvelope<BudgetsData>>

    // Created/updated docs are reconciled via a list refresh, so we ignore the returned body.
    @POST("budget/create-budget")
    suspend fun createBudget(@Body body: CreateBudgetRequest): Response<ApiEnvelope<JsonElement>>

    @PATCH("budget/update-budget/{id}")
    suspend fun updateBudget(@Path("id") id: String, @Body body: UpdateBudgetRequest): Response<ApiEnvelope<JsonElement>>

    @DELETE("budget/delete-budget/{id}")
    suspend fun deleteBudget(@Path("id") id: String): Response<ApiEnvelope<JsonElement>>
}
