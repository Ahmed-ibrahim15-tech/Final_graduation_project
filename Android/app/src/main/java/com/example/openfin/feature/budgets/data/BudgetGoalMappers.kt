package com.example.openfin.feature.budgets.data

import com.example.openfin.core.database.entity.BudgetEntity
import com.example.openfin.core.database.entity.GoalEntity
import com.example.openfin.core.network.dto.BudgetDto
import com.example.openfin.core.network.dto.GoalDto
import com.example.openfin.data.Budget
import com.example.openfin.data.Goal
import kotlin.math.roundToInt

fun BudgetDto.toEntity() = BudgetEntity(
    id = id,
    categoryId = categoryId?.id ?: "",
    categoryName = categoryId?.categoryName,
    amount = amount,
    spent = spent,
    interval = interval,
    alertThreshold = alertThreshold,
    pending = false,
)

fun BudgetEntity.toUi() = Budget(
    cat = categoryId,
    limit = amount.roundToInt(),
    spent = spent.roundToInt(),
    id = id,
    interval = interval,
    alertThreshold = alertThreshold,
)

fun GoalDto.toEntity() = GoalEntity(
    id = id,
    goalName = goalName,
    targetAmount = targetAmount,
    currentAmount = currentAmount,
    priority = priority,
    isCompleted = isCompleted,
)

fun GoalEntity.toUi() = Goal(
    id = id,
    name = goalName,
    icon = "savings",
    target = targetAmount.roundToInt(),
    saved = currentAmount.roundToInt(),
    color = "primary",
)
