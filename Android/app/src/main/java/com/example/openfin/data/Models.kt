package com.example.openfin.data

data class User(
    val name: String,
    val first: String,
    val email: String,
    val initials: String,
    val joined: String,
)

/** tone is a color-role key: primary | secondary | tertiary | pop | error */
data class Category(
    val key: String,
    val label: String,
    val icon: String,
    val tone: String,
)

data class Account(
    val id: String,
    val bank: String,
    val label: String,
    val last4: String,
    val type: String,
    val color: Long,
    val sender: String,
    val balance: Int,
)

data class Tx(
    val id: String,
    val cat: String,
    val merchant: String,
    val note: String,
    val amount: Int,
    val acct: String,
    val date: String,
    val time: String,
    val sms: String,
)

/**
 * [cat] is the backend categoryId. [id] is the budget's own _id (empty for a still-optimistic row).
 * New fields are appended with defaults so existing positional callers keep compiling.
 */
data class Budget(
    val cat: String,
    val limit: Int,
    val spent: Int,
    val id: String = "",
    val interval: String = "monthly",
    val alertThreshold: Int = 80,
)

data class Goal(
    val id: String,
    val name: String,
    val icon: String,
    val target: Int,
    val saved: Int,
    val color: String,
)

data class SpendCat(val cat: String, val value: Int)

data class TrendPoint(val m: String, val spent: Int, val income: Int)

data class Insight(
    val id: String,
    val kind: String,
    val icon: String,
    val title: String,
    val body: String,
    val action: String,
    val tone: String,
)

data class ChatReply(
    val text: String,
    val bullets: List<String> = emptyList(),
    val chart: String? = null,
    val note: String? = null,
)

data class ChatMsg(
    val id: String,
    val role: String, // "ai" | "user"
    val text: String,
    val bullets: List<String> = emptyList(),
    val chart: String? = null,
    val note: String? = null,
    val actions: List<String> = emptyList(),
)
