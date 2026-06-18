package com.example.openfin.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.openfin.core.database.entity.OutboxEntity

@Dao
interface OutboxDao {
    @Insert
    suspend fun insert(row: OutboxEntity): Long

    @Query("SELECT * FROM outbox WHERE type = :type ORDER BY createdAt ASC")
    suspend fun byType(type: String): List<OutboxEntity>

    @Query("SELECT COUNT(*) FROM outbox")
    suspend fun pendingCount(): Int

    @Query("DELETE FROM outbox WHERE id = :id")
    suspend fun delete(id: Long)
}
