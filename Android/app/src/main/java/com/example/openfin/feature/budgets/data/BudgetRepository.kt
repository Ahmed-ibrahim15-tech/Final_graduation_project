package com.example.openfin.feature.budgets.data

import com.example.openfin.core.database.dao.BudgetDao
import com.example.openfin.core.database.dao.OutboxDao
import com.example.openfin.core.database.entity.BudgetEntity
import com.example.openfin.core.database.entity.OutboxEntity
import com.example.openfin.core.network.ApiResult
import com.example.openfin.core.network.api.BudgetApi
import com.example.openfin.core.network.dto.CreateBudgetRequest
import com.example.openfin.core.network.dto.UpdateBudgetRequest
import com.example.openfin.core.network.safeApiCall
import com.example.openfin.data.Budget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

class BudgetRepository(
    private val api: BudgetApi,
    private val dao: BudgetDao,
    private val outboxDao: OutboxDao,
    private val json: Json,
) {
    private val outboxMutex = Mutex()

    fun observeUi(): Flow<List<Budget>> = dao.observeAll().map { list -> list.map { it.toUi() } }

    /** Drains queued budget mutations, then atomically reconciles the optimistic cache. */
    suspend fun refresh(): ApiResult<Unit> {
        val confirmedLocalIds = outboxMutex.withLock { drainOutbox() }
        return when (val r = safeApiCall(json) { api.getBudgets() }) {
            is ApiResult.Success -> {
                dao.reconcile(r.data.budgets.map { it.toEntity() }, confirmedLocalIds)
                ApiResult.Success(Unit)
            }
            is ApiResult.Error -> { dao.deleteByIds(confirmedLocalIds); r }
            ApiResult.NetworkError -> { dao.deleteByIds(confirmedLocalIds); ApiResult.NetworkError }
        }
    }

    /** Optimistic create — shows instantly (spent starts at 0), queued for sync. */
    suspend fun create(categoryId: String, categoryName: String?, amount: Double, interval: String, alertThreshold: Int): ApiResult<Unit> {
        val req = CreateBudgetRequest(categoryId, amount, interval, alertThreshold)
        val tempId = "local-${UUID.randomUUID()}"
        dao.upsert(
            BudgetEntity(
                id = tempId, categoryId = categoryId, categoryName = categoryName,
                amount = amount, spent = 0.0, interval = interval, alertThreshold = alertThreshold, pending = true,
            ),
        )
        outboxDao.insert(
            OutboxEntity(type = TYPE, op = "create", payload = json.encodeToString(req), localId = tempId, createdAt = System.currentTimeMillis()),
        )
        return ApiResult.Success(Unit)
    }

    /** Optimistic edit of an existing (server-id) budget. */
    suspend fun update(id: String, amount: Double?, interval: String?, alertThreshold: Int?): ApiResult<Unit> {
        val existing = dao.byId(id) ?: return ApiResult.Error(404, "Budget not found")
        dao.upsert(
            existing.copy(
                amount = amount ?: existing.amount,
                interval = interval ?: existing.interval,
                alertThreshold = alertThreshold ?: existing.alertThreshold,
                pending = true,
            ),
        )
        val req = UpdateBudgetRequest(amount, interval, alertThreshold)
        outboxDao.insert(OutboxEntity(type = TYPE, op = "update", payload = json.encodeToString(req), remoteId = id, createdAt = System.currentTimeMillis()))
        return ApiResult.Success(Unit)
    }

    /** Optimistic delete. */
    suspend fun delete(id: String): ApiResult<Unit> {
        dao.deleteById(id)
        if (id.startsWith("local-")) {
            outboxDao.byType(TYPE).filter { it.localId == id }.forEach { outboxDao.delete(it.id) }
            return ApiResult.Success(Unit)
        }
        outboxDao.insert(OutboxEntity(type = TYPE, op = "delete", payload = "", remoteId = id, createdAt = System.currentTimeMillis()))
        return ApiResult.Success(Unit)
    }

    private suspend fun drainOutbox(): List<String> {
        val confirmedLocalIds = mutableListOf<String>()
        for (row in outboxDao.byType(TYPE)) {
            val res = when (row.op) {
                "create" -> safeApiCall(json) { api.createBudget(json.decodeFromString<CreateBudgetRequest>(row.payload)) }
                "update" -> row.remoteId?.let { rid -> safeApiCall(json) { api.updateBudget(rid, json.decodeFromString<UpdateBudgetRequest>(row.payload)) } } ?: ApiResult.Success(Unit)
                "delete" -> row.remoteId?.let { rid -> safeApiCall(json) { api.deleteBudget(rid) } } ?: ApiResult.Success(Unit)
                else -> ApiResult.Success(Unit)
            }
            val done = res is ApiResult.Success || (res is ApiResult.Error && (res.code ?: 0) in 400..499)
            if (done) {
                outboxDao.delete(row.id)
                if (row.op == "create") row.localId?.let { confirmedLocalIds.add(it) }
            }
        }
        return confirmedLocalIds
    }

    private companion object { const val TYPE = "budget" }
}
