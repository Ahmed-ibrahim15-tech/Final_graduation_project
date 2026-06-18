package com.example.openfin.theme

import androidx.compose.ui.graphics.Color

/* ============================================================
   OpenFin — Material 3 (Expressive) color tokens.
   Neutral warm surfaces + ONE green accent. Flat by design.
   Values mirror the design's CSS custom properties 1:1.
   ============================================================ */

/* ---------------- Light ---------------- */
val LightPrimary = Color(0xFF00875A)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFB4ECD2)
val LightOnPrimaryContainer = Color(0xFF00513A)
val LightSecondary = Color(0xFF4F5650)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFD4EBE0)
val LightOnSecondaryContainer = Color(0xFF0C3A29)
val LightTertiary = Color(0xFF4F5650)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFE7E9E4)
val LightOnTertiaryContainer = Color(0xFF44473F)
val LightError = Color(0xFFAD3128)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFF6DCD8)
val LightOnErrorContainer = Color(0xFF3C0906)
val LightBackground = Color(0xFFFBFBF8)
val LightOnBackground = Color(0xFF1B1C1A)
val LightSurface = Color(0xFFFBFBF8)
val LightOnSurface = Color(0xFF1B1C1A)
val LightSurfaceVariant = Color(0xFFE2E3DD)
val LightOnSurfaceVariant = Color(0xFF494A45)
val LightOutline = Color(0xFF797A74)
val LightOutlineVariant = Color(0xFFC9CAC3)
val LightSurfaceDim = Color(0xFFDBDBD5)
val LightSurfaceBright = Color(0xFFFBFBF8)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFF4F4F0)
val LightSurfaceContainer = Color(0xFFEEEFEA)
val LightSurfaceContainerHigh = Color(0xFFE8E9E3)
val LightSurfaceContainerHighest = Color(0xFFE3E4DE)
val LightInverseSurface = Color(0xFF2F312E)
val LightInverseOnSurface = Color(0xFFF0F1EC)
val LightInversePrimary = Color(0xFF6FD6A8)
val LightScrim = Color(0xFF000000)

// extended
val LightPop = Color(0xFF4F5650)
val LightOnPop = Color(0xFFFFFFFF)
val LightPopContainer = Color(0xFFE7E9E4)
val LightOnPopContainer = Color(0xFF1B1C1A)
val LightPositive = Color(0xFF00875A)
val LightNegative = Color(0xFFAD3128)

/* ---------------- Dark ---------------- */
val DarkPrimary = Color(0xFF54E0A0)
val DarkOnPrimary = Color(0xFF003824)
val DarkPrimaryContainer = Color(0xFF0A5139)
val DarkOnPrimaryContainer = Color(0xFFC9ECDB)
val DarkSecondary = Color(0xFFB7C1B8)
val DarkOnSecondary = Color(0xFF23352C)
val DarkSecondaryContainer = Color(0xFF213A2E)
val DarkOnSecondaryContainer = Color(0xFFD4EBE0)
val DarkTertiary = Color(0xFFB7C1B8)
val DarkOnTertiary = Color(0xFF23352C)
val DarkTertiaryContainer = Color(0xFF2A2D29)
val DarkOnTertiaryContainer = Color(0xFFC3C7BE)
val DarkError = Color(0xFFF0B4AE)
val DarkOnError = Color(0xFF5F1611)
val DarkErrorContainer = Color(0xFF843029)
val DarkOnErrorContainer = Color(0xFFF6DCD8)
val DarkBackground = Color(0xFF111312)
val DarkOnBackground = Color(0xFFE2E3DF)
val DarkSurface = Color(0xFF111312)
val DarkOnSurface = Color(0xFFE2E3DF)
val DarkSurfaceVariant = Color(0xFF44473F)
val DarkOnSurfaceVariant = Color(0xFFC3C7BE)
val DarkOutline = Color(0xFF8C8F88)
val DarkOutlineVariant = Color(0xFF44473F)
val DarkSurfaceDim = Color(0xFF111312)
val DarkSurfaceBright = Color(0xFF363834)
val DarkSurfaceContainerLowest = Color(0xFF0B0D0C)
val DarkSurfaceContainerLow = Color(0xFF191C1A)
val DarkSurfaceContainer = Color(0xFF1D201E)
val DarkSurfaceContainerHigh = Color(0xFF282B28)
val DarkSurfaceContainerHighest = Color(0xFF333633)
val DarkInverseSurface = Color(0xFFE2E3DF)
val DarkInverseOnSurface = Color(0xFF2F312E)
val DarkInversePrimary = Color(0xFF006D4E)
val DarkScrim = Color(0xFF000000)

// extended
val DarkPop = Color(0xFFB7C1B8)
val DarkOnPop = Color(0xFF23352C)
val DarkPopContainer = Color(0xFF2A2D29)
val DarkOnPopContainer = Color(0xFFE2E3DF)
val DarkPositive = Color(0xFF54E0A0)
val DarkNegative = Color(0xFFF0B4AE)

/* ---- monochrome green ramp for charts/categories (green = the only accent) ---- */
val CategoryColors: Map<String, Color> = mapOf(
    "income" to Color(0xFF1F7A52),
    "groceries" to Color(0xFF2E8C63),
    "shopping" to Color(0xFF3F9670),
    "dining" to Color(0xFF5AA183),
    "bills" to Color(0xFF76B29C),
    "transport" to Color(0xFF92BDAC),
    "fun" to Color(0xFF6FA890),
    "health" to Color(0xFFA9AEA4),
    "transfer" to Color(0xFFB6BAB2),
)

fun categoryColor(key: String): Color = CategoryColors[key] ?: Color(0xFF2E8C63)

/* sRGB channel-wise mix to match CSS color-mix(in srgb, ...). t = weight of [b]. */
fun mix(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = a.alpha + (b.alpha - a.alpha) * t,
)
