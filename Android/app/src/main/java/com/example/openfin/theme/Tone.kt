package com.example.openfin.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

data class ToneColors(
    val base: Color,
    val on: Color,
    val container: Color,
    val onContainer: Color,
)

/** Resolve a category/setting "tone" key to its M3 color-role quartet. */
@Composable
@ReadOnlyComposable
fun toneColors(tone: String): ToneColors {
    val cs = MaterialTheme.colorScheme
    val ext = LocalOpenFinColors.current
    return when (tone) {
        "secondary" -> ToneColors(cs.secondary, cs.onSecondary, cs.secondaryContainer, cs.onSecondaryContainer)
        "tertiary" -> ToneColors(cs.tertiary, cs.onTertiary, cs.tertiaryContainer, cs.onTertiaryContainer)
        "error" -> ToneColors(cs.error, cs.onError, cs.errorContainer, cs.onErrorContainer)
        "pop" -> ToneColors(ext.pop, ext.onPop, ext.popContainer, ext.onPopContainer)
        else -> ToneColors(cs.primary, cs.onPrimary, cs.primaryContainer, cs.onPrimaryContainer)
    }
}
