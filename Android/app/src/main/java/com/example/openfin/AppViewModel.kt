package com.example.openfin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.openfin.core.datastore.SettingsStore
import com.example.openfin.feature.auth.data.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppRoute { Loading, Onboarding, Auth, App }

/** Drives the top-level destination reactively from persisted onboarding + login state. */
class AppViewModel(
    private val authRepository: AuthRepository,
    private val settingsStore: SettingsStore,
) : ViewModel() {

    val route: StateFlow<AppRoute> =
        combine(settingsStore.onboarded, authRepository.isLoggedIn) { onboarded, loggedIn ->
            when {
                !onboarded -> AppRoute.Onboarding
                !loggedIn -> AppRoute.Auth
                else -> AppRoute.App
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppRoute.Loading)

    fun completeOnboarding() {
        viewModelScope.launch { settingsStore.setOnboarded(true) }
    }

    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }
}
