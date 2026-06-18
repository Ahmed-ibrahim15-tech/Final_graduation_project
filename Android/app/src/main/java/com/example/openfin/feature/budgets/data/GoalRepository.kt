package com.example.openfin.feature.budgets.data

import com.example.openfin.core.database.dao.GoalDao
import com.example.openfin.core.network.ApiResult
import com.example.openfin.core.network.api.GoalApi
import com.example.openfin.core.network.safeApiCall
import com.example.openfin.data.Goal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class GoalRepository(
    private val api: GoalApi,
    private val dao: GoalDao,
    private val json: Json,
) {
    fun observeUi(): Flow<List<Goal>> = dao.observeAll().map { list -> list.map { it.toUi() } }

    suspend fun refresh(): ApiResult<Unit> =
        when (val r = safeApiCall(json) { api.getGoals() }) {
            is ApiResult.Success -> {
                dao.replaceAll(r.data.goals.map { it.toEntity() })
                ApiResult.Success(Unit)
            }
            is ApiResult.Error -> r
            ApiResult.NetworkError -> ApiResult.NetworkError
        }
}
