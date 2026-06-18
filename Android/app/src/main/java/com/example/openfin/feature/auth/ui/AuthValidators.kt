package com.example.openfin.feature.auth.ui

/** Client-side validators mirroring the backend joi rules so users get instant feedback. */
object AuthValidators {

    private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    // >= 8 chars with at least one lowercase, one uppercase, and one digit.
    private val PASSWORD = Regex("^(?=.*\\d)(?=.*[a-z])(?=.*[A-Z]).{8,}$")
    // Egyptian mobile, optional 002 / +2 prefix.
    private val PHONE = Regex("^(002|\\+2)?01[0125][0-9]{8}$")

    fun email(value: String): String? =
        if (EMAIL.matches(value.trim())) null else "Enter a valid email address"

    fun password(value: String): String? =
        if (PASSWORD.matches(value)) null
        else "Password needs 8+ chars with upper, lower and a number"

    fun phone(value: String): String? =
        if (PHONE.matches(value.trim())) null else "Enter a valid Egyptian phone number"

    fun userName(value: String): String? {
        val v = value.trim()
        return if (v.length in 4..30) null else "Name must be 4–30 characters"
    }

    fun code(value: String): String? =
        if (Regex("^[0-9]{5}$").matches(value.trim())) null else "Enter the 5-digit code"
}
