package com.example.openfin

import com.example.openfin.core.network.ErrorBody
import com.example.openfin.feature.auth.ui.AuthValidators
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AuthLogicTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Test
    fun password_rules_match_backend_joi() {
        assertNull(AuthValidators.password("Abcdef12"))        // upper+lower+digit, 8 chars
        assertNotNull(AuthValidators.password("abcdef12"))      // no uppercase
        assertNotNull(AuthValidators.password("Abcdefgh"))      // no digit
        assertNotNull(AuthValidators.password("Abc12"))         // too short
    }

    @Test
    fun egyptian_phone_validation() {
        assertNull(AuthValidators.phone("01012345678"))
        assertNull(AuthValidators.phone("+201012345678"))
        assertNotNull(AuthValidators.phone("0123456"))
        assertNotNull(AuthValidators.phone("99912345678"))
    }

    @Test
    fun email_and_username_rules() {
        assertNull(AuthValidators.email("yara@gmail.com"))
        assertNotNull(AuthValidators.email("not-an-email"))
        assertNull(AuthValidators.userName("Yara Hassan"))
        assertNotNull(AuthValidators.userName("Yo"))
    }

    @Test
    fun parses_backend_validation_error_envelope() {
        val body = """
            {"success":false,"message":"validation Error",
             "errors":[{"message":"\"body.email\" must be a valid email","path":["body","email"],"type":"string.email"}]}
        """.trimIndent()
        val parsed = json.decodeFromString<ErrorBody>(body)
        assertEquals(false, parsed.success)
        assertEquals("validation Error", parsed.message)
        assertEquals(1, parsed.errors.size)
        assertEquals(listOf("body", "email"), parsed.errors.first().path)
    }
}
