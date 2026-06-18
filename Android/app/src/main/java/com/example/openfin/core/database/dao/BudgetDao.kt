package com.example.openfin.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.openfin.core.database.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets")
    fun observeAll(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE id = :id")
    suspend fun byId(id: String): BudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(budgets: List<BudgetEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(budget: BudgetEntity)

    @Query("DELETE FROM budgets WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM budgets WHERE pending = 0")
    suspend fun clearSynced()

    @Transaction
    suspend fun deleteByIds(ids: List<String>) {
        ids.forEach { deleteById(it) }
    }

    /** Replaces the server-synced rows, preserving any still-pending optimistic rows. */
    @Transaction
    suspend fun replaceAll(budgets: List<BudgetEntity>) {
        clearSynced()
        upsert(budgets)
    }

    /** Atomic reconcile (single emission): drop confirmed temp rows + old synced rows, insert server rows. */
    @Transaction
    suspend fun reconcile(serverRows: List<BudgetEntity>, confirmedLocalIds: List<String>) {
        confirmedLocalIds.forEach { deleteById(it) }
        clearSynced()
        upsert(serverRows)
    }
}
