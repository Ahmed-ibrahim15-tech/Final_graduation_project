package com.example.openfin.feature.transactions.domain

/** A new transaction captured by the add-transaction wizard (amount is a positive magnitude). */
data class TxDraft(
    val accountId: String,
    val categoryId: String,
    val title: String,
    val shopName: String,
    val amount: Double,
    val transactionType: String, // "expense" | "income"
    val note: String?,
)
