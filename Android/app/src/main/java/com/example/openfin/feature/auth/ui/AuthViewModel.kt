package com.example.openfin.feature.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.openfin.core.network.ApiResult
import com.example.openfin.core.network.firstValidationMessage
import com.example.openfin.feature.auth.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthStep { Form, Otp }

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val info: String? = null,
    val step: AuthStep = AuthStep.Form,
    val pendingEmail: String? = null,
)

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    // Kept transiently so we can auto-login right after OTP confirmation.
    private var pendingPassword: String? = null

    fun login(email: String, password: String) {
        val err = AuthValidators.email(email) ?: AuthValidators.password(password)
        if (err != null) { _state.update { it.copy(error = err) }; return }
        launch {
            when (val res = repo.login(email, password)) {
                is ApiResult.Success -> Unit // tokenStore flip routes to the app
                else -> _state.update { it.copy(error = res.asMessage()) }
            }
        }
    }

    fun register(name: String, email: String, password: String, phone: String) {
        val err = AuthValidators.userName(name)
            ?: AuthValidators.email(email)
            ?: AuthValidators.phone(phone)
            ?: AuthValidators.password(password)
        if (err != null) { _state.update { it.copy(error = err) }; return }
        launch {
            when (val res = repo.register(name, email, password, phone)) {
                is ApiResult.Success -> {
                    pendingPassword = password
                    _state.update {
                        it.copy(step = AuthStep.Otp, pendingEmail = email, info = "We emailed you a 5-digit code")
                    }
                }
                else -> _state.update { it.copy(error = res.asMessage()) }
            }
        }
    }

    fun confirmOtp(code: String) {
        val email = _state.value.pendingEmail ?: return
        val err = AuthValidators.code(code)
        if (err != null) { _state.update { it.copy(error = err) }; return }
        launch {
            when (val res = repo.confirmEmail(email, code)) {
                is ApiResult.Success -> {
                    val pw = pendingPassword
                    if (pw != null) {
                        // Auto sign-in; success flips the route.
                        when (val login = repo.login(email, pw)) {
                            is ApiResult.Success -> Unit
                            else -> _state.update { it.copy(error = login.asMessage(), step = AuthStep.Form) }
                        }
                    } else {
                        _state.update { it.copy(step = AuthStep.Form, info = "Email confirmed — please log in") }
                    }
                }
                else -> _state.update { it.copy(error = res.asMessage()) }
            }
        }
    }

    fun forgotPassword(email: String) {
        val err = AuthValidators.email(email)
        if (err != null) { _state.update { it.copy(error = err) }; return }
        launch {
            when (val res = repo.forgetPassword(email)) {
                is ApiResult.Success -> _state.update { it.copy(info = "If that email exists, a reset code was sent") }
                else -> _state.update { it.copy(error = res.asMessage()) }
            }
        }
    }

    fun backToForm() = _state.update { it.copy(step = AuthStep.Form, error = null) }
    fun clearMessages() = _state.update { it.copy(error = null, info = null) }

    private inline fun launch(crossinline block: suspend () -> Unit) {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            block()
            _state.update { it.copy(loading = false) }
        }
    }

    private fun ApiResult<*>.asMessage(): String = when (this) {
        is ApiResult.Error -> firstValidationMessage ?: message
        ApiResult.NetworkError -> "No connection — check your network and try again"
        is ApiResult.Success -> ""
    }
}
