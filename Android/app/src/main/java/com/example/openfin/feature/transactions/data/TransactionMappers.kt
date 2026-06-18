package com.example.openfin.feature.transactions.data

import com.example.openfin.core.database.entity.TransactionEntity
import com.example.openfin.core.network.dto.TransactionDto
import com.example.openfin.data.Tx
import kotlin.math.roundToInt

fun TransactionDto.toEntity() = TransactionEntity(
    id = id,
    accountId = accountId?.id ?: "",
    accountName = accountId?.accountName,
    categoryId = categoryId?.id ?: "",
    categoryName = categoryId?.categoryName,
    amount = amount,
    transactionType = transactionType,
    title = title,
    shopName = shopName,
    note = note,
    date = date,
)

/** Maps to the UI Tx model: income is positive, everything else negative (sign-encoded as the UI expects). */
fun TransactionEntity.toUi(): Tx {
    val signed = if (transactionType == "income") amount.roundToInt() else -amount.roundToInt()
    val iso = date.orEmpty()
    return Tx(
        id = id,
        cat = categoryId,
        merchant = shopName?.ifBlank { title } ?: title,
        note = note?.ifBlank { title } ?: title,
        amount = signed,
        acct = accountId,
        date = if (iso.length >= 10) iso.substring(0, 10) else iso,
        time = if (iso.length >= 16) iso.substring(11, 16) else "",
        sms = sourceSms.orEmpty(), // populated for SMS-imported rows (until the server round-trips them away)
    )
}
