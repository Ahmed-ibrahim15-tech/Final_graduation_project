package com.example.openfin.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AccountsData(val accounts: List<AccountDto> = emptyList())

@Serializable
data class AccountData(val account: AccountDto)

@Serializable
data class AccountDto(
    @SerialName("_id") val id: String,
    val accountName: String = "",
    val accountType: String = "wallet",
    val balance: Double = 0.0,
    val currency: String = "EGP",
    val icon: String? = null,
    val color: String? = null,
)

@Serializable
data class TotalBalanceDto(
    val totalBalance: Double = 0.0,
    val accountsCount: Int = 0,
)

@Serializable
data class CreateAccountRequest(
    val accountName: String,
    val accountType: String,
    val balance: Double? = null,
    val currency: String? = null,
)
