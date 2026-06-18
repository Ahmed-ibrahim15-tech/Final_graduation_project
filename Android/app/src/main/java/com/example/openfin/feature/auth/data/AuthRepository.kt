package com.example.openfin.feature.auth.data

import com.example.openfin.core.database.dao.UserDao
import com.example.openfin.core.network.ApiResult
import com.example.openfin.core.network.api.AuthApi
import com.example.openfin.core.network.api.UserApi
import com.example.openfin.core.network.dto.ConfirmEmailRequest
import com.example.openfin.core.network.dto.ForgetPasswordRequest
import com.example.openfin.core.network.dto.LoginRequest
import com.example.openfin.core.network.dto.ResetPasswordRequest
import com.example.openfin.core.network.dto.SignupRequest
import com.example.openfin.core.datastore.TokenStore
import com.example.openfin.core.network.safeApiCall
import com.example.openfin.core.network.safeUnitCall
import com.example.openfin.feature.auth.domain.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class AuthRepository(
    private val authApi: AuthApi,
    private val userApi: UserApi,
    private val tokenStore: TokenStore,
    private val userDao: UserDao,
    private val json: Json,
) {
    val isLoggedIn: Flow<Boolean> = tokenStore.isLoggedIn
    val currentUser: Flow<UserProfile?> = userDao.observeUser().map { it?.toDomain() }

    /** Logs in and caches the profile. Returns Unit on success. */
    suspend fun login(email: String, password: String): ApiResult<Unit> {
        return when (val res = safeApiCall(json) { authApi.login(LoginRequest(email.trim(), password)) }) {
            is ApiResult.Success -> {
                tokenStore.saveTokens(res.data.accessToken, res.data.refreshToken)
                refreshProfile()
                ApiResult.Success(Unit)
            }
            is ApiResult.Error -> res
            ApiResult.NetworkError -> ApiResult.NetworkError
        }
    }

    /** Registers a new account. Backend emails a 5-digit OTP; returns the userId. */
    suspend fun register(
        userName: String,
        email: String,
        password: String,
        phone: String,
    ): ApiResult<String> {
        val res = safeApiCall(json) {
            authApi.signup(SignupRequest(userName.trim(), email.trim(), password, phone.trim()))
        }
        return when (res) {
            is ApiResult.Success -> ApiResult.Success(res.data.userId ?: "")
            is ApiResult.Error -> res
            ApiResult.NetworkError -> ApiResult.NetworkError
        }
    }

    suspend fun confirmEmail(email: String, code: String): ApiResult<String> =
        safeUnitCall(json) { authApi.confirmEmail(ConfirmEmailRequest(email.trim(), code.trim())) }

    suspend fun forgetPassword(email: String): ApiResult<String> =
        safeUnitCall(json) { authApi.forgetPassword(ForgetPasswordRequest(email.trim())) }

    suspend fun resetPassword(email: String, code: String, password: String): ApiResult<String> =
        safeUnitCall(json) {
            authApi.resetPassword(ResetPasswordRequest(email.trim(), password, password, code.trim()))
        }

    /** Revokes server-side refresh tokens (best-effort) then clears the local session. */
    suspend fun logout() {
        runCatching { authApi.logout() }
        tokenStore.clear()
        userDao.clear()
    }

    private suspend fun refreshProfile() {
        when (val res = safeApiCall(json) { userApi.getProfile() }) {
            is ApiResult.Success -> userDao.upsert(res.data.user.toEntity())
            else -> Unit // profile will be retried on next app open; login already succeeded
        }
    }
}
