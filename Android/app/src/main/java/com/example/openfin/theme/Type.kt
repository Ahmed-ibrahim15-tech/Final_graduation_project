package com.example.openfin.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp

/* ============================================================
   OpenFin — Expressive type scale (bigger, bolder).
   Roboto (FontFamily.Default on Android). Tight tracking on
   display/headline; tabular figures for money.
   ============================================================ */

private val Roboto = FontFamily.Default

private val tightLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun style(
    size: Int,
    line: Int,
    weight: FontWeight,
    tracking: Double = 0.0,
) = TextStyle(
    fontFamily = Roboto,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.sp,
    lineHeightStyle = tightLineHeight,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
)

val OpenFinTypography = Typography(
    displayLarge = style(60, 64, FontWeight.Bold, -1.5),
    displayMedium = style(46, 52, FontWeight.Bold, -1.0),
    displaySmall = style(38, 44, FontWeight.Bold, -0.5),
    headlineLarge = style(32, 40, FontWeight.Bold, -0.5),
    headlineMedium = style(28, 36, FontWeight.Bold, -0.3),
    headlineSmall = style(24, 32, FontWeight.SemiBold, -0.2),
    titleLarge = style(22, 28, FontWeight.SemiBold),
    titleMedium = style(16, 24, FontWeight.SemiBold, 0.1),
    titleSmall = style(14, 20, FontWeight.SemiBold, 0.1),
    bodyLarge = style(16, 24, FontWeight.Normal, 0.15),
    bodyMedium = style(14, 20, FontWeight.Normal, 0.2),
    bodySmall = style(12, 16, FontWeight.Normal, 0.3),
    labelLarge = style(14, 20, FontWeight.SemiBold, 0.1),
    labelMedium = style(12, 16, FontWeight.SemiBold, 0.4),
    labelSmall = style(11, 16, FontWeight.SemiBold, 0.5),
)

/** Tabular (monospaced) figures so columns of currency line up. */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")
