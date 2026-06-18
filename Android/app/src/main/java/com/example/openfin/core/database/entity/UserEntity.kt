package com.example.openfin.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** The signed-in user (single-row cache). */
@Entity(tableName = "user")
data class UserEntity(
    @PrimaryKey val id: String,
    val userName: String,
    val email: String,
    val phone: String?,
    val currency: String,
    val role: String,
    val isActive: Boolean,
    val avatarUrl: String?,
    val language: String,
    val theme: String,
    val createdAt: String?,
)
