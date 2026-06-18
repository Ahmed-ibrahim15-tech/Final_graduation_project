package com.example.openfin

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.openfin.core.datastore.SettingsStore
import com.example.openfin.theme.OpenFinTheme
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val settingsStore: SettingsStore by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Persisted across launches (DataStore). Defaults to light to match the previous behavior.
            val dark by settingsStore.darkTheme.collectAsStateWithLifecycle(initialValue = false)

            // keep status/nav bar icon contrast in sync with the theme
            val view = LocalView.current
            SideEffect {
                val window = (view.context as Activity).window
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }

            OpenFinTheme(darkTheme = dark) {
                OpenFinApp(
                    dark = dark,
                    setDark = { value -> lifecycleScope.launch { settingsStore.setDarkTheme(value) } },
                )
            }
        }
    }
}
