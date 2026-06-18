package com.example.openfin.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.openfin.core.database.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun byId(id: String): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM transactions WHERE pending = 0")
    suspend fun clearSynced()

    @Transaction
    suspend fun deleteByIds(ids: List<String>) {
        ids.forEach { deleteById(it) }
    }

    @Transaction
    suspend fun replaceAll(transactions: List<TransactionEntity>) {
        clearSynced()
        transactions.forEach { upsert(it) }
    }

    /**
     * Atomically reconcile the optimistic cache with the server list in a SINGLE Room transaction
     * (one Flow emission, so the list never blinks through an intermediate state): drop the temp
     * rows whose offline creates the server just confirmed, drop the old synced rows, then insert
     * the canonical server rows. Still-pending (un-pushed) rows are preserved.
     */
    @Transaction
    suspend fun reconcile(serverRows: List<TransactionEntity>, confirmedLocalIds: List<String>) {
        confirmedLocalIds.forEach { deleteById(it) }
        clearSynced()
        serverRows.forEach { upsert(it) }
    }
}
