package com.example.openfin.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BudgetsData(val budgets: List<BudgetDto> = emptyList(), val pagination: PaginationDto? = null)

@Serializable
data class BudgetDto(
    @SerialName("_id") val id: String,
    val categoryId: RefDto? = null,
    val amount: Double = 0.0,
    val spent: Double = 0.0,
    val interval: String = "monthly",
    val alertThreshold: Int = 80,
    val isActive: Boolean = true,
)

@Serializable
data class CreateBudgetRequest(
    val categoryId: String,
    val amount: Double,
    val interval: String,
    val alertThreshold: Int? = null,
)

/** Partial PATCH — only non-null fields are sent (the backend rejects an empty body). */
@Serializable
data class UpdateBudgetRequest(
    val amount: Double? = null,
    val interval: String? = null,
    val alertThreshold: Int? = null,
)

@Serializable
data class GoalsData(val goals: List<GoalDto> = emptyList(), val pagination: PaginationDto? = null)

@Serializable
data class GoalDto(
    @SerialName("_id") val id: String,
    val goalName: String = "",
    val targetAmount: Double = 0.0,
    val currentAmount: Double = 0.0,
    val targetDate: String? = null,
    val isCompleted: Boolean = false,
    val priority: String = "optional",
)
