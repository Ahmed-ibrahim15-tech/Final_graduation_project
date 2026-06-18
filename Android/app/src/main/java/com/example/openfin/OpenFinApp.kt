package com.example.openfin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.openfin.ui.auth.AuthScreen
import com.example.openfin.ui.onboarding.Onboarding
import com.example.openfin.ui.shell.OpenFinShell
import org.koin.androidx.compose.koinViewModel

/** Top-level destination, driven reactively by persisted onboarding + login state. */
@Composable
fun OpenFinApp(
    dark: Boolean,
    setDark: (Boolean) -> Unit,
    appVm: AppViewModel = koinViewModel(),
) {
    val route by appVm.route.collectAsStateWithLifecycle()

    when (route) {
        AppRoute.Loading ->
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface))

        AppRoute.Onboarding ->
            Onboarding(onDone = { appVm.completeOnboarding() }, onSkip = { appVm.completeOnboarding() })

        AppRoute.Auth ->
            AuthScreen()

        AppRoute.App ->
            OpenFinShell(dark = dark, setDark = setDark, onLogout = { appVm.logout() })
    }
}
