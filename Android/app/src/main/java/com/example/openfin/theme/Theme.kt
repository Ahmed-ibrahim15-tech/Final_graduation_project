package com.example.openfin.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/* Extended OpenFin tokens that don't fit the standard M3 ColorScheme. */
@Immutable
data class OpenFinColors(
    val pop: Color,
    val onPop: Color,
    val popContainer: Color,
    val onPopContainer: Color,
    val positive: Color,
    val negative: Color,
    val heroStops: List<Color>,
    val heroOn: Color,
    val glow: Color,
    val isDark: Boolean,
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    surfaceDim = LightSurfaceDim,
    surfaceBright = LightSurfaceBright,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    inversePrimary = LightInversePrimary,
    surfaceTint = LightSurface, // flat by design — no tonal tint
    scrim = LightScrim,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceDim = DarkSurfaceDim,
    surfaceBright = DarkSurfaceBright,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    inverseSurface = DarkInverseSurface,
    inverseOnSurface = DarkInverseOnSurface,
    inversePrimary = DarkInversePrimary,
    surfaceTint = DarkSurface,
    scrim = DarkScrim,
)

private fun extendedColors(scheme: ColorScheme, dark: Boolean): OpenFinColors {
    val p = scheme.primary
    val heroStops = if (dark) listOf(
        mix(p, Color(0xFF00130D), 0.60f),
        mix(p, Color(0xFF00130D), 0.30f),
        mix(p, Color(0xFF001F15), 0.12f),
    ) else listOf(
        mix(p, Color(0xFF000000), 0.16f),
        p,
        mix(p, Color(0xFF00E592), 0.40f),
    )
    return OpenFinColors(
        pop = if (dark) DarkPop else LightPop,
        onPop = if (dark) DarkOnPop else LightOnPop,
        popContainer = if (dark) DarkPopContainer else LightPopContainer,
        onPopContainer = if (dark) DarkOnPopContainer else LightOnPopContainer,
        positive = if (dark) DarkPositive else LightPositive,
        negative = if (dark) DarkNegative else LightNegative,
        heroStops = heroStops,
        heroOn = Color.White,
        glow = p.copy(alpha = 0.42f),
        isDark = dark,
    )
}

val LocalOpenFinColors = staticCompositionLocalOf {
    extendedColors(LightColorScheme, false)
}

/** Access OpenFin's extended tokens: `MaterialTheme.openFin.positive`, etc. */
val MaterialTheme.openFin: OpenFinColors
    @Composable @ReadOnlyComposable get() = LocalOpenFinColors.current

@Composable
fun OpenFinTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    androidx.compose.runtime.CompositionLocalProvider(
        LocalOpenFinColors provides extendedColors(colorScheme, darkTheme),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = OpenFinTypography,
            shapes = OpenFinShapes,
            content = content,
        )
    }
}
