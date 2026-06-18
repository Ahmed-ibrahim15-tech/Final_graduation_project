package com.example.openfin.feature.accounts.data

import com.example.openfin.core.database.dao.AccountDao
import com.example.openfin.core.database.dao.OutboxDao
import com.example.openfin.core.database.entity.AccountEntity
import com.example.openfin.core.database.entity.OutboxEntity
import com.example.openfin.core.network.ApiResult
import com.example.openfin.core.network.api.AccountApi
import com.example.openfin.core.network.dto.CreateAccountRequest
import com.example.openfin.core.network.safeApiCall
import com.example.openfin.data.Account
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

class AccountRepository(
    private val api: AccountApi,
    private val dao: AccountDao,
    private val outboxDao: OutboxDao,
    private val json: Json,
) {
    private val outboxMutex = Mutex()

    fun observeUi(): Flow<List<Account>> = dao.observeAll().map { list -> list.map { it.toUi() } }

    /** Drains any queued offline creates, then atomically reconciles the optimistic cache. */
    suspend fun refresh(): ApiResult<Unit> {
        val confirmedLocalIds = outboxMutex.withLock { drainOutbox() }
        return when (val r = safeApiCall(json) { api.getAccounts() }) {
            is ApiResult.Success -> {
                dao.reconcile(r.data.accounts.map { it.toEntity() }, confirmedLocalIds)
                ApiResult.Success(Unit)
            }
            is ApiResult.Error -> { dao.deleteByIds(confirmedLocalIds); r }
            ApiResult.NetworkError -> { dao.deleteByIds(confirmedLocalIds); ApiResult.NetworkError }
        }
    }

    /**
     * Optimistic create: shows immediately and is queued for sync, returning WITHOUT a network
     * round-trip. The push + reconcile happens on the next [refresh] (so the new account doesn't
     * blink out and back while a spinner runs).
     */
    suspend fun createAccount(name: String, type: String, balance: Double?, currency: String?): ApiResult<Unit> {
        val req = CreateAccountRequest(name, type, balance, currency)
        val tempId = "local-${UUID.randomUUID()}"
        dao.upsert(
            AccountEntity(tempId, name, type, balance ?: 0.0, currency ?: "EGP", null, null, pending = true),
        )
        outboxDao.insert(
            OutboxEntity(
                type = TYPE, op = "create", payload = json.encodeToString(req),
                localId = tempId, createdAt = System.currentTimeMillis(),
            ),
        )
        return ApiResult.Success(Unit)
    }

    /** Returns the temp ids of confirmed creates; their rows are reconciled by [reconcile], not here. */
    private suspend fun drainOutbox(): List<String> {
        val confirmedLocalIds = mutableListOf<String>()
        for (row in outboxDao.byType(TYPE)) {
            when (row.op) {
                "create" -> {
                    val req = json.decodeFromString<CreateAccountRequest>(row.payload)
                    val res = safeApiCall(json) { api.createAccount(req) }
                    val done = res is ApiResult.Success ||
                        (res is ApiResult.Error && (res.code ?: 0) in 400..499)
                    if (done) {
                        outboxDao.delete(row.id)
                        row.localId?.let { confirmedLocalIds.add(it) }
                    }
                }
            }
        }
        return confirmedLocalIds
    }

    private companion object { const val TYPE = "account" }
}
