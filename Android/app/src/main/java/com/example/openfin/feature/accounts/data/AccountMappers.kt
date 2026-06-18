package com.example.openfin.feature.accounts.data

import com.example.openfin.core.database.entity.AccountEntity
import com.example.openfin.core.network.dto.AccountDto
import com.example.openfin.data.Account
import kotlin.math.roundToInt

private fun colorFor(type: String): Long = when (type.lowercase()) {
    "wallet" -> 0xFFC62828
    "checking" -> 0xFF1565C0
    "saving" -> 0xFF2E7D32
    "credit" -> 0xFF7B1FA2
    "investment" -> 0xFF00838F
    "loan" -> 0xFFEF6C00
    else -> 0xFF455A64
}

fun AccountDto.toEntity() = AccountEntity(
    id = id,
    accountName = accountName,
    accountType = accountType,
    balance = balance,
    currency = currency,
    icon = icon,
    color = color,
    pending = false,
)

/** Maps to the existing UI Account model; SMS-domain fields (bank/last4/sender) have no backend equivalent. */
fun AccountEntity.toUi(): Account = Account(
    id = id,
    bank = accountName,
    label = accountName,
    last4 = "",
    type = accountType.replaceFirstChar { it.uppercase() },
    color = color?.removePrefix("#")?.toLongOrNull(16)?.let { 0xFF000000 or it } ?: colorFor(accountType),
    sender = "",
    balance = balance.roundToInt(),
)
