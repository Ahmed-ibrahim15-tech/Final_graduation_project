package com.example.openfin.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: String,
    val goalName: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val priority: String,
    val isCompleted: Boolean,
)
