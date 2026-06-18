package com.example.openfin.feature.auth.data

import com.example.openfin.core.database.entity.UserEntity
import com.example.openfin.core.network.dto.UserDto
import com.example.openfin.feature.auth.domain.UserProfile

fun UserDto.toEntity(): UserEntity = UserEntity(
    id = id,
    userName = userName,
    email = email,
    phone = phone,
    currency = currency,
    role = role,
    isActive = isActive,
    avatarUrl = userImage?.secureUrl,
    language = settings?.language ?: "english",
    theme = settings?.theme ?: "light",
    createdAt = createdAt,
)

fun UserEntity.toDomain(): UserProfile = UserProfile(
    id = id,
    userName = userName,
    firstName = userName.trim().substringBefore(' ').ifBlank { userName },
    initials = initialsOf(userName),
    email = email,
    phone = phone,
    currency = currency,
    avatarUrl = avatarUrl,
    language = language,
    darkTheme = theme.equals("dark", ignoreCase = true),
    memberSince = createdAt?.take(10),
)

private fun initialsOf(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
    }
}
