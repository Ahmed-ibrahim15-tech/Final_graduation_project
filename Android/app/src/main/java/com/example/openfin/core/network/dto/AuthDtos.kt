package com.example.openfin.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class SignupRequest(
    val userName: String,
    val email: String,
    val password: String,
    val phone: String,
    val language: String? = null,
    val currency: String? = null,
)

@Serializable
data class ConfirmEmailRequest(val email: String, val code: String)

@Serializable
data class ForgetPasswordRequest(val email: String)

@Serializable
data class ResetPasswordRequest(
    val email: String,
    val password: String,
    val confirmPassword: String,
    val code: String,
)

@Serializable
data class ReactivateRequest(val email: String, val reActiveCode: String)

@Serializable
data class GoogleLoginRequest(val idToken: String)

/** Both /auth/login and /auth/refresh-token return this. */
@Serializable
data class TokensDto(val accessToken: String, val refreshToken: String)

@Serializable
data class SignupDataDto(val userId: String? = null)
