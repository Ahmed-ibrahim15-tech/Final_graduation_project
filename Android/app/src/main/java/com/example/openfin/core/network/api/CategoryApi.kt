package com.example.openfin.core.network.api

import com.example.openfin.core.network.ApiEnvelope
import com.example.openfin.core.network.dto.CategoriesData
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface CategoryApi {
    // categoryType is required by the backend; the client fetches income + expense and merges.
    @GET("category/all-categories")
    suspend fun getCategories(@Query("categoryType") categoryType: String): Response<ApiEnvelope<CategoriesData>>
}
