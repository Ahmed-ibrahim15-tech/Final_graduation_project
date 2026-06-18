package com.example.openfin.feature.accounts.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.openfin.core.network.ApiResult
import com.example.openfin.data.Account
import com.example.openfin.feature.accounts.data.AccountRepository
import com.example.openfin.feature.auth.data.AuthRepository
import com.example.openfin.feature.auth.domain.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AccountUiState(
    val user: UserProfile? = null,
    val accounts: List<Account> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

class AccountViewModel(
    authRepository: AuthRepository,
    private val accountRepository: AccountRepository,
) : ViewModel() {

    private val status = MutableStateFlow(LoadStatus(loading = true))

    val state: StateFlow<AccountUiState> =
        combine(authRepository.currentUser, accountRepository.observeUi(), status) { user, accounts, st ->
            AccountUiState(user = user, accounts = accounts, loading = st.loading, error = st.error)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountUiState(loading = false))

    init { refresh() }

    fun refresh() = viewModelScope.launch {
        status.value = LoadStatus(loading = true)
        status.value = LoadStatus(loading = false, error = accountRepository.refresh().errorMessage())
    }

    /** Optimistic — the account appears instantly from Room; no busy flag. */
    fun addAccount(name: String, type: String) = viewModelScope.launch {
        val err = accountRepository.createAccount(name, type, null, "EGP").errorMessage()
        if (err != null) status.value = status.value.copy(error = err)
    }

    private data class LoadStatus(val loading: Boolean = false, val error: String? = null)

    private fun ApiResult<*>.errorMessage(): String? = when (this) {
        is ApiResult.Success -> null
        is ApiResult.Error -> message
        ApiResult.NetworkError -> null // offline is fine — cached data still shows
    }
}
