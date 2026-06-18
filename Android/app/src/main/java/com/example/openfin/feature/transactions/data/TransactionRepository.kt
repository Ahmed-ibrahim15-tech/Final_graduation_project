package com.example.openfin.feature.transactions.data

import com.example.openfin.core.database.dao.OutboxDao
import com.example.openfin.core.database.dao.TransactionDao
import com.example.openfin.core.database.entity.OutboxEntity
import com.example.openfin.core.database.entity.TransactionEntity
import com.example.openfin.core.network.ApiResult
import com.example.openfin.core.network.api.TransactionApi
import com.example.openfin.core.network.dto.CreateTransactionRequest
import com.example.openfin.core.network.dto.UpdateTransactionRequest
import com.example.openfin.core.network.safeApiCall
import com.example.openfin.data.Tx
import com.example.openfin.feature.transactions.domain.TxDraft
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

class TransactionRepository(
    private val api: TransactionApi,
    private val dao: TransactionDao,
    private val outboxDao: OutboxDao,
    private val json: Json,
) {
    // Serializes Outbox draining so a foreground refresh and the periodic SyncWorker can't both
    // push the same queued create at once (which would create duplicate rows on the server).
    private val outboxMutex = Mutex()

    fun observeUi(): Flow<List<Tx>> = dao.observeAll().map { list -> list.map { it.toUi() } }

    /** Drains the offline Outbox, then atomically reconciles the optimistic cache with the server. */
    suspend fun refresh(): ApiResult<Unit> {
        val confirmedLocalIds = outboxMutex.withLock { drainOutbox() }
        return when (val r = safeApiCall(json) { api.getTransactions() }) {
            is ApiResult.Success -> {
                dao.reconcile(r.data.transactions.map { it.toEntity() }, confirmedLocalIds)
                ApiResult.Success(Unit)
            }
            // Push succeeded but the re-fetch didn't: drop the now server-resident temp rows so the
            // next successful refresh can't show them twice (they reappear under their server id).
            is ApiResult.Error -> { dao.deleteByIds(confirmedLocalIds); r }
            ApiResult.NetworkError -> { dao.deleteByIds(confirmedLocalIds); ApiResult.NetworkError }
        }
    }

    /**
     * Optimistic create. Writes Room first (the row shows instantly) and queues the create in the
     * Outbox, then returns WITHOUT a network round-trip. The push + reconcile happens on the next
     * [refresh] (pull-to-refresh or the periodic [SyncWorker]) — exactly like [createFromSms]. This
     * is what keeps add smooth: no spinner, no whole-list rebuild while the sheet is closing.
     */
    suspend fun create(draft: TxDraft, dateIso: String): ApiResult<Unit> {
        val req = CreateTransactionRequest(
            accountId = draft.accountId, categoryId = draft.categoryId,
            title = draft.title, shopName = draft.shopName, amount = draft.amount,
            transactionType = draft.transactionType, note = draft.note, date = dateIso,
        )
        val tempId = "local-${UUID.randomUUID()}"
        dao.upsert(
            TransactionEntity(
                id = tempId, accountId = draft.accountId, accountName = null,
                categoryId = draft.categoryId, categoryName = null, amount = draft.amount,
                transactionType = draft.transactionType, title = draft.title,
                shopName = draft.shopName, note = draft.note, date = dateIso, pending = true,
            ),
        )
        outboxDao.insert(
            OutboxEntity(type = TYPE, op = "create", payload = json.encodeToString(req), localId = tempId, createdAt = System.currentTimeMillis()),
        )
        return ApiResult.Success(Unit)
    }

    /**
     * Optimistic insert of an SMS-parsed transaction. Unlike [create] this does NOT immediately
     * sync, so the row (with its [rawSms]) stays visible until the next refresh — which lets the
     * "Parsed from this message" card appear right after an SMS arrives. The queued create is
     * drained by the next [refresh] (foreground, pull-to-refresh, or the periodic sync worker).
     */
    suspend fun createFromSms(draft: TxDraft, rawSms: String, dateIso: String): ApiResult<Unit> {
        val req = CreateTransactionRequest(
            accountId = draft.accountId, categoryId = draft.categoryId,
            title = draft.title, shopName = draft.shopName, amount = draft.amount,
            transactionType = draft.transactionType, note = draft.note, date = dateIso,
        )
        val tempId = "local-${UUID.randomUUID()}"
        dao.upsert(
            TransactionEntity(
                id = tempId, accountId = draft.accountId, accountName = null,
                categoryId = draft.categoryId, categoryName = null, amount = draft.amount,
                transactionType = draft.transactionType, title = draft.title,
                shopName = draft.shopName, note = draft.note, date = dateIso, pending = true,
                sourceSms = rawSms,
            ),
        )
        outboxDao.insert(
            OutboxEntity(type = TYPE, op = "create", payload = json.encodeToString(req), localId = tempId, createdAt = System.currentTimeMillis()),
        )
        return ApiResult.Success(Unit)
    }

    /** Optimistic edit (server-id rows). transactionType is immutable on the backend. */
    suspend fun update(
        id: String,
        categoryId: String?,
        title: String?,
        shopName: String?,
        amount: Double?,
        note: String?,
        dateIso: String?,
    ): ApiResult<Unit> {
        val existing = dao.byId(id) ?: return ApiResult.Error(404, "Transaction not found")
        dao.upsert(
            existing.copy(
                categoryId = categoryId ?: existing.categoryId,
                categoryName = if (categoryId != null) null else existing.categoryName,
                title = title ?: existing.title,
                shopName = shopName ?: existing.shopName,
                amount = amount ?: existing.amount,
                note = note ?: existing.note,
                date = dateIso ?: existing.date,
                pending = true,
            ),
        )
        val req = UpdateTransactionRequest(categoryId, title, shopName, amount, note, dateIso)
        outboxDao.insert(OutboxEntity(type = TYPE, op = "update", payload = json.encodeToString(req), remoteId = id, createdAt = System.currentTimeMillis()))
        return ApiResult.Success(Unit)
    }

    suspend fun delete(id: String): ApiResult<Unit> {
        dao.deleteById(id) // optimistic
        if (id.startsWith("local-")) {
            // Not yet synced — just drop its queued create.
            outboxDao.byType(TYPE).filter { it.localId == id }.forEach { outboxDao.delete(it.id) }
            return ApiResult.Success(Unit)
        }
        outboxDao.insert(OutboxEntity(type = TYPE, op = "delete", payload = "", remoteId = id, createdAt = System.currentTimeMillis()))
        return ApiResult.Success(Unit)
    }

    /**
     * Pushes every queued mutation. Returns the temp ids of CREATEs the server confirmed — their
     * optimistic rows are NOT deleted here; [reconcile] swaps them for the server rows atomically.
     */
    private suspend fun drainOutbox(): List<String> {
        val confirmedLocalIds = mutableListOf<String>()
        for (row in outboxDao.byType(TYPE)) {
            val res = when (row.op) {
                "create" -> safeApiCall(json) { api.createTransaction(json.decodeFromString<CreateTransactionRequest>(row.payload)) }
                "update" -> row.remoteId?.let { rid -> safeApiCall(json) { api.updateTransaction(rid, json.decodeFromString<UpdateTransactionRequest>(row.payload)) } } ?: ApiResult.Success(Unit)
                "delete" -> row.remoteId?.let { rid -> safeApiCall(json) { api.deleteTransaction(rid) } } ?: ApiResult.Success(Unit)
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

    private companion object { const val TYPE = "transaction" }
}
