package com.example.openfin.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.openfin.theme.AppIcon
import com.example.openfin.theme.toneColors

enum class BtnVariant { Filled, Tonal, Elevated, Outlined, Text }

/** A subtle spring press-scale used on tappable surfaces (Expressive micro-interaction). */
@Composable
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.96f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 700f),
        label = "pressScale",
    )
    return this.scale(scale)
}

@Composable
fun OpenFinButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: BtnVariant = BtnVariant.Filled,
    leadingIcon: String? = null,
    trailingIcon: String? = null,
    fullWidth: Boolean = false,
    enabled: Boolean = true,
    size: String = "m",
    tone: String = "primary",
) {
    val t = toneColors(tone)
    val cs = MaterialTheme.colorScheme
    val h = when (size) { "l" -> 56.dp; "s" -> 40.dp; else -> 48.dp }

    val container: Color
    val content: Color
    var border: BorderStroke? = null
    when (variant) {
        BtnVariant.Filled -> { container = t.base; content = t.on }
        BtnVariant.Tonal -> { container = t.container; content = t.onContainer }
        BtnVariant.Elevated -> { container = cs.surfaceContainerLow; content = t.base }
        BtnVariant.Outlined -> { container = Color.Transparent; content = t.base; border = BorderStroke(1.dp, cs.outlineVariant) }
        BtnVariant.Text -> { container = Color.Transparent; content = t.base }
    }
    val hPad = if (variant == BtnVariant.Text) 16.dp else 24.dp

    val interaction = remember { MutableInteractionSource() }
    var m = modifier.then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
    m = m
        .height(h)
        .pressScale(interaction)
        .clip(CircleShape)
        .background(if (enabled) container else container.copy(alpha = 0.12f))
    if (border != null) m = m.border(border, CircleShape)
    m = m.clickable(
        interactionSource = interaction,
        indication = ripple(),
        enabled = enabled,
        onClick = onClick,
    ).padding(horizontal = hPad)

    val effective = if (enabled) content else cs.onSurface.copy(alpha = 0.38f)
    Row(m, horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
        if (leadingIcon != null) AppIcon(leadingIcon, size = 18.dp, tint = effective)
        Text(
            text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
            color = effective,
            maxLines = 1,
        )
        if (trailingIcon != null) AppIcon(trailingIcon, size = 18.dp, tint = effective)
    }
}
