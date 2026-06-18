package com.example.openfin.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** /user/profile returns { user: {...} }. */
@Serializable
data class ProfileDataDto(val user: UserDto)

@Serializable
data class UserDto(
    @SerialName("_id") val id: String,
    val userName: String = "",
    val email: String = "",
    val phone: String? = null,
    val currency: String = "EGP",
    val role: String = "user",
    val isActive: Boolean = true,
    val isConfirmed: Boolean = false,
    val authProvider: String = "local",
    val userImage: UserImageDto? = null,
    val settings: UserSettingsDto? = null,
    val createdAt: String? = null,
)

@Serializable
data class UserImageDto(
    @SerialName("secure_url") val secureUrl: String? = null,
    @SerialName("public_id") val publicId: String? = null,
)

@Serializable
data class UserSettingsDto(
    val language: String = "english",
    val theme: String = "light",
    val notifications: NotificationPrefsDto? = null,
)

@Serializable
data class NotificationPrefsDto(
    val email: Boolean = true,
    val push: Boolean = true,
)

/** PUT /user/profile/settings body. */
@Serializable
data class SettingsUpdateDto(
    val language: String? = null,
    val theme: String? = null,
)
