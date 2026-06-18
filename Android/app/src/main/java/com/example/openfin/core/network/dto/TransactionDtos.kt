package com.example.openfin.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TransactionsData(
    val transactions: List<TransactionDto> = emptyList(),
    val pagination: PaginationDto? = null,
)

@Serializable
data class PaginationDto(
    val page: Int = 1,
    val size: Int = 10,
    val totalTransactions: Int? = null,
    val totalCount: Int? = null,
    val totalPages: Int? = null,
)

/** From list/recent endpoints, accountId/categoryId arrive populated as nested objects. */
@Serializable
data class TransactionDto(
    @SerialName("_id") val id: String,
    val accountId: RefDto? = null,
    val categoryId: RefDto? = null,
    val amount: Double = 0.0,
    val transactionType: String = "expense",
    val title: String = "",
    val shopName: String? = null,
    val note: String? = null,
    val date: String? = null,
    val status: String? = null,
)

@Serializable
data class RefDto(
    @SerialName("_id") val id: String? = null,
    val accountName: String? = null,
    val categoryName: String? = null,
)

@Serializable
data class CreateTransactionRequest(
    val accountId: String,
    val categoryId: String,
    val title: String,
    val shopName: String,
    val amount: Double,
    val transactionType: String,
    val note: String? = null,
    val date: String,
)

/** Partial PATCH — only non-null fields are sent (the backend rejects an empty body). */
@Serializable
data class UpdateTransactionRequest(
    val categoryId: String? = null,
    val title: String? = null,
    val shopName: String? = null,
    val amount: Double? = null,
    val note: String? = null,
    val date: String? = null,
)
