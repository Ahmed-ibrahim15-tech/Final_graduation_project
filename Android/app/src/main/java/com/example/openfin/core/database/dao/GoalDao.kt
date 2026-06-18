package com.example.openfin.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.openfin.core.database.entity.GoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals")
    fun observeAll(): Flow<List<GoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(goals: List<GoalEntity>)

    @Query("DELETE FROM goals")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(goals: List<GoalEntity>) {
        clear()
        upsert(goals)
    }
}
