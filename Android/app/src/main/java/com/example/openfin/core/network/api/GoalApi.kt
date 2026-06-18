package com.example.openfin.core.network.api

import com.example.openfin.core.network.ApiEnvelope
import com.example.openfin.core.network.dto.GoalsData
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface GoalApi {
    @GET("goal/all-goals")
    suspend fun getGoals(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 50,
    ): Response<ApiEnvelope<GoalsData>>
}
