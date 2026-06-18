package com.example.openfin.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val id: String, // server _id, or a temp "local-…" id while a create is pending
    val accountName: String,
    val accountType: String,
    val balance: Double,
    val currency: String,
    val icon: String?,
    val color: String?,
    val pending: Boolean = false, // optimistic row not yet confirmed by the server
)
