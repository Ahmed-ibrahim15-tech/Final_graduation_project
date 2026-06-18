package com.example.openfin.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A pending mutation made (possibly) offline. Drained on the next successful refresh of its
 * [type]. [localId] points at the optimistic row so it can be reconciled once the server confirms.
 */
@Entity(tableName = "outbox")
data class OutboxEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "account" | "transaction" | "budget" | "goal"
    val op: String,    // "create" | "update" | "delete"
    val payload: String, // JSON request body
    val remoteId: String? = null, // target id for update/delete
    val localId: String? = null,  // optimistic row id for create reconciliation
    val createdAt: Long,
)
