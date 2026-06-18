package com.example.openfin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.openfin.theme.AppIcon

@Composable
fun Avatar(
    initials: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    bg: Color = MaterialTheme.colorScheme.primaryContainer,
    color: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    onClick: (() -> Unit)? = null,
) {
    var m = modifier.size(size).clip(CircleShape).background(bg)
    if (onClick != null) m = m.clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = ripple(),
        onClick = onClick,
    )
    Box(m, contentAlignment = Alignment.Center) {
        Text(initials, color = color, fontWeight = FontWeight.Medium,
            fontSize = (size.value * 0.38f).sp)
    }
}

@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text.uppercase(),
            style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 0.8.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        if (action != null) {
            Text(
                action,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(enabled = onAction != null) { onAction?.invoke() }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
fun OpenFinDivider(
    modifier: Modifier = Modifier,
    startInset: Dp = 0.dp,
    alpha: Float = 1f,
) {
    Box(
        modifier
            .fillMaxWidth()
            .padding(start = startInset)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = alpha)),
    )
}

@Composable
fun Logo(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    withText: Boolean = true,
) {
    val cs = MaterialTheme.colorScheme
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(size).clip(RoundedCornerShape(size * 0.32f)).background(cs.primary),
            contentAlignment = Alignment.Center,
        ) { AppIcon("account_balance_wallet", size = size * 0.58f, filled = true, tint = cs.onPrimary) }
        if (withText) {
            Spacer(Modifier.width(10.dp))
            Text(
                "OpenFin",
                color = cs.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.62f).sp,
                letterSpacing = (-0.5).sp,
            )
        }
    }
}

/** M3 icon button — 40dp pill, ripple; optional active state uses the secondary container. */
@Composable
fun OpenFinIconButton(
    name: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    active: Boolean = false,
    containerColor: Color = Color.Transparent,
) {
    val cs = MaterialTheme.colorScheme
    val bg = when {
        active -> cs.secondaryContainer
        else -> containerColor
    }
    Box(
        modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 22.dp),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        AppIcon(name, size = size, filled = active, tint = if (active) cs.onSecondaryContainer else tint)
    }
}

enum class CardVariant { Filled, Elevated, Outlined, Tonal }

/** Material 3 card with the OpenFin flat-by-design surfaces and 28dp corners. */
@Composable
fun OpenFinCard(
    modifier: Modifier = Modifier,
    variant: CardVariant = CardVariant.Filled,
    onClick: (() -> Unit)? = null,
    padding: PaddingValues = PaddingValues(16.dp),
    cornerRadius: Dp = 28.dp,
    containerColor: Color? = null,
    content: @Composable () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val bg = containerColor ?: when (variant) {
        CardVariant.Filled -> cs.surfaceContainerHigh
        CardVariant.Elevated -> cs.surfaceContainerLow
        CardVariant.Outlined -> cs.surface
        CardVariant.Tonal -> cs.surfaceContainer
    }
    val shape = RoundedCornerShape(cornerRadius)
    val interaction = remember { MutableInteractionSource() }
    var m = modifier.clip(shape).background(bg)
    if (variant == CardVariant.Outlined) m = m.border(1.dp, cs.outlineVariant, shape)
    if (onClick != null) m = m
        .pressScale(interaction)
        .clickable(interactionSource = interaction, indication = ripple(), onClick = onClick)
    Box(m.padding(padding)) { content() }
}
