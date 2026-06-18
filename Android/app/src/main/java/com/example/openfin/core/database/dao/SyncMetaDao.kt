package com.example.openfin.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.openfin.core.database.entity.SyncMetaEntity

@Dao
interface SyncMetaDao {
    @Query("SELECT lastFetchedAt FROM sync_meta WHERE collection = :collection")
    suspend fun lastFetchedAt(collection: String): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(meta: SyncMetaEntity)
}
