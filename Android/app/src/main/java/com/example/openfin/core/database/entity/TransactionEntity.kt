package com.example.openfin.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String, // server _id, or a temp "local-…" id while pending
    val accountId: String,
    val accountName: String?,
    val categoryId: String,
    val categoryName: String?,
    val amount: Double,
    val transactionType: String,
    val title: String,
    val shopName: String?,
    val note: String?,
    val date: String?, // ISO-8601
    val pending: Boolean = false,
    val sourceSms: String? = null, // raw bank SMS for SMS-imported rows; local-only (never sent to the backend)
)
