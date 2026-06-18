package com.example.openfin.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.openfin.core.database.entity.AccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts ORDER BY accountName")
    fun observeAll(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts")
    suspend fun getAll(): List<AccountEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(account: AccountEntity)

    @Query("DELETE FROM accounts WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM accounts WHERE pending = 0")
    suspend fun clearSynced()

    @Transaction
    suspend fun deleteByIds(ids: List<String>) {
        ids.forEach { deleteById(it) }
    }

    /** Replaces the server-synced rows, preserving any still-pending optimistic rows. */
    @Transaction
    suspend fun replaceAll(accounts: List<AccountEntity>) {
        clearSynced()
        accounts.forEach { upsert(it) }
    }

    /** Atomic reconcile in one transaction (no intermediate blink): drop confirmed temp rows, drop
     *  old synced rows, insert the canonical server rows; still-pending rows are preserved. */
    @Transaction
    suspend fun reconcile(serverRows: List<AccountEntity>, confirmedLocalIds: List<String>) {
        confirmedLocalIds.forEach { deleteById(it) }
        clearSynced()
        serverRows.forEach { upsert(it) }
    }
}
