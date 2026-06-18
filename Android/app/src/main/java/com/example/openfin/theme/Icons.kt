package com.example.openfin.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.openfin.R

/* Material Symbols Rounded, instanced to two static fonts (FILL 0 / FILL 1). */
private val SymbolsOutlined = FontFamily(Font(R.font.material_symbols_outlined))
private val SymbolsFilled = FontFamily(Font(R.font.material_symbols_filled))

/**
 * Renders a Material Symbols Rounded glyph by its ligature name
 * (e.g. "account_balance_wallet"). Sized in dp, independent of font scale.
 */
@Composable
fun AppIcon(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    filled: Boolean = false,
    tint: Color = LocalContentColor.current,
) {
    val sp = with(LocalDensity.current) { size.toSp() }
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Text(
            text = name,
            color = tint,
            fontSize = sp,
            fontFamily = if (filled) SymbolsFilled else SymbolsOutlined,
            style = TextStyle(
                lineHeight = sp,
                textAlign = TextAlign.Center,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both,
                ),
            ),
        )
    }
}
