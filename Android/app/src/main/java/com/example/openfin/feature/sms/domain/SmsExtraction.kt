package com.example.openfin.feature.sms.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The structured result the LLM extracts from a single bank/wallet SMS (Arabic or English).
 * All fields are nullable/defaulted because the model occasionally omits ones it can't find.
 */
@Serializable
data class SmsExtraction(
    @SerialName("is_financial") val isFinancial: Boolean = false,
    @SerialName("transaction_type") val transactionType: String? = null, // "expense" | "income"
    val amount: Double? = null,
    val currency: String? = null,
    val merchant: String? = null,
    @SerialName("account_hint") val accountHint: String? = null,
    @SerialName("category_id") val categoryId: String? = null,
    @SerialName("occurred_at") val occurredAt: String? = null,
    val confidence: Double? = null,
)
