package com.example.openfin.data

import androidx.compose.runtime.mutableStateMapOf

/** Runtime account lookup so `account(id)` resolves REAL accounts (by id) without crashing. */
object AccountCatalog {
    private val byId = mutableStateMapOf<String, Account>()

    fun update(accounts: List<Account>) {
        byId.clear()
        accounts.forEach { byId[it.id] = it }
    }

    fun resolve(id: String): Account =
        byId[id] ?: Account(id = id, bank = "Account", label = "Account", last4 = "", type = "", color = 0xFF455A64, sender = "", balance = 0)
}
