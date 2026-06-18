package com.example.openfin.feature.auth.domain

/** UI-facing user model derived from the backend user document. */
data class UserProfile(
    val id: String,
    val userName: String,
    val firstName: String,
    val initials: String,
    val email: String,
    val phone: String?,
    val currency: String,
    val avatarUrl: String?,
    val language: String,
    val darkTheme: Boolean,
    val memberSince: String?,
)
