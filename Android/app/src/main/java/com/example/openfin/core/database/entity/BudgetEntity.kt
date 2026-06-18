package com.example.openfin.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val id: String, // server _id, or a temp "local-…" id while pending
    val categoryId: String,
    val categoryName: String?,
    val amount: Double,
    val spent: Double,
    val interval: String,
    val alertThreshold: Int,
    val pending: Boolean = false,
)
