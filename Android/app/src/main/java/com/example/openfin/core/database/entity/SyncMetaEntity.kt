package com.example.openfin.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Per-collection sync bookkeeping: when each remote collection was last pulled. */
@Entity(tableName = "sync_meta")
data class SyncMetaEntity(
    @PrimaryKey val collection: String,
    val lastFetchedAt: Long,
)
