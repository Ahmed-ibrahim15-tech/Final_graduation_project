package com.example.openfin.feature.categories.data

import com.example.openfin.core.database.dao.CategoryDao
import com.example.openfin.core.network.ApiResult
import com.example.openfin.core.network.api.CategoryApi
import com.example.openfin.core.network.safeApiCall
import com.example.openfin.data.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class CategoryRepository(
    private val api: CategoryApi,
    private val dao: CategoryDao,
    private val json: Json,
) {
    fun observeUi(): Flow<List<Category>> = dao.observeAll().map { list -> list.map { it.toUi() } }

    fun observeByType(type: String): Flow<List<Category>> =
        dao.observeByType(type).map { list -> list.map { it.toUi() } }

    /** categoryType is required by the backend, so fetch income + expense and merge. */
    suspend fun refresh(): ApiResult<Unit> {
        val income = safeApiCall(json) { api.getCategories("income") }
        val expense = safeApiCall(json) { api.getCategories("expense") }
        val merged = buildList {
            (income as? ApiResult.Success)?.let { addAll(it.data.categories) }
            (expense as? ApiResult.Success)?.let { addAll(it.data.categories) }
        }
        return when {
            income is ApiResult.Success || expense is ApiResult.Success -> {
                dao.replaceAll(merged.map { it.toEntity() })
                ApiResult.Success(Unit)
            }
            income is ApiResult.Error -> income
            expense is ApiResult.Error -> expense
            else -> ApiResult.NetworkError
        }
    }
}
