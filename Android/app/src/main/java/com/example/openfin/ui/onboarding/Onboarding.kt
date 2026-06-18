package com.example.openfin.ui.onboarding

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.openfin.theme.AppIcon
import com.example.openfin.theme.mix
import com.example.openfin.theme.openFin
import com.example.openfin.theme.toneColors
import com.example.openfin.ui.components.Logo
import com.example.openfin.ui.components.OpenFinButton

private data class Slide(val icon: String, val tone: String, val title: String, val body: String)

private val SLIDES = listOf(
    Slide("auto_awesome", "primary", "Money that finally\nmakes sense",
        "OpenFin turns the mess of cards, banks and wallets into one calm, clear picture — powered by AI."),
    Slide("forum", "tertiary", "It reads your\nbank SMS for you",
        "No logins, no scraping. OpenFin watches the alerts your bank already sends and turns each one into a clean, categorized transaction."),
    Slide("insights", "pop", "An assistant that\nhas your back",
        "Catch sneaky subscriptions, spot overspending early, and hit savings goals — with a nudge at exactly the right moment."),
)

@Composable
private fun bob(periodMs: Int, amount: Float): Float {
    val tr = rememberInfiniteTransition(label = "bob")
    val v by tr.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(periodMs, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "v",
    )
    return (v - 0.5f) * 2f * amount
}

@Composable
fun Onboarding(onDone: () -> Unit, onSkip: () -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    var perm by remember { mutableStateOf(false) }

    if (perm) {
        SmsPermission(onAllow = onDone, onBack = { perm = false })
        return
    }

    val cs = MaterialTheme.colorScheme
    val s = SLIDES[step]

    Column(
        Modifier
            .fillMaxSize()
            .background(cs.surface)
            .systemBarsPadding(),
    ) {
        // top bar
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Logo(size = 30.dp)
            Spacer(Modifier.weight(1f))
            Text(
                "Skip",
                style = MaterialTheme.typography.labelLarge,
                color = cs.onSurfaceVariant,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onSkip)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }

        // hero + copy
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            HeroScene(step = step, icon = s.icon)
            Spacer(Modifier.height(24.dp))
            Text(s.title, style = MaterialTheme.typography.headlineLarge, color = cs.onSurface)
            Spacer(Modifier.height(12.dp))
            Text(s.body, style = MaterialTheme.typography.bodyLarge, color = cs.onSurfaceVariant)
        }

        // dots + action
        Column(Modifier.padding(start = 28.dp, end = 28.dp, top = 20.dp, bottom = 28.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SLIDES.indices.forEach { i ->
                    Box(
                        Modifier
                            .height(8.dp)
                            .width(if (i == step) 28.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (i == step) cs.primary else cs.surfaceContainerHighest),
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            OpenFinButton(
                text = if (step < 2) "Next" else "Connect my SMS",
                onClick = { if (step < 2) step++ else perm = true },
                fullWidth = true,
                size = "l",
                trailingIcon = if (step < 2) "arrow_forward" else "lock_open",
            )
        }
    }
}

@Composable
private fun HeroScene(step: Int, icon: String) {
    val cs = MaterialTheme.colorScheme
    val ext = MaterialTheme.openFin

    Box(Modifier.fillMaxWidth().height(280.dp)) {
        // gradient backdrop
        Box(
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(40.dp))
                .background(
                    Brush.linearGradient(
                        listOf(cs.primaryContainer, mix(cs.primaryContainer, cs.surface, 0.36f)),
                    )
                ),
        ) {
            Box(
                Modifier
                    .size(230.dp)
                    .offset(x = 150.dp, y = (-70 + bob(7000, 8f)).dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f)),
            )
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .size(150.dp)
                    .offset(x = (-28).dp, y = (40 + bob(5500, 9f)).dp)
                    .clip(CircleShape)
                    .background(cs.primary.copy(alpha = 0.16f)),
            )
        }

        // central glowing tile
        val pulse = bob(2800, 1f) // -1..1
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(140.dp)
                    .graphicsLayer { val k = 1f + (pulse + 1f) / 2f * 0.18f; scaleX = k; scaleY = k; alpha = 0.18f }
                    .clip(CircleShape)
                    .background(ext.glow),
            )
            Box(
                Modifier
                    .offset(y = bob(5500, 6f).dp)
                    .size(116.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Brush.linearGradient(ext.heroStops)),
                contentAlignment = Alignment.Center,
            ) { AppIcon(icon, size = 60.dp, filled = true, tint = Color.White) }
        }

        // floating chips per slide
        when (step) {
            0 -> {
                FloatCard("payments", "Salary  +E£18,500", cs.primary, Modifier.align(Alignment.TopStart).offset(x = 14.dp, y = (24 + bob(5500, 5f)).dp))
                FloatCard("restaurant", "Talabat  −E£214", cs.onSurfaceVariant, Modifier.align(Alignment.BottomEnd).offset(x = (-12).dp, y = (-22 + bob(7000, 5f)).dp))
            }
            1 -> {
                FloatCard("sms", "CIB: EGP 86.00 at UBER…", cs.onSurfaceVariant, Modifier.align(Alignment.TopEnd).offset(x = (-14).dp, y = (28 + bob(7000, 5f)).dp), wide = true)
                FloatCard("auto_awesome", "Categorized: Transport", cs.primary, Modifier.align(Alignment.BottomStart).offset(x = 12.dp, y = (-24 + bob(5500, 5f)).dp))
            }
            else -> {
                FloatCard("trending_up", "Dining up 23%", cs.onSurfaceVariant, Modifier.align(Alignment.TopStart).offset(x = 12.dp, y = (26 + bob(5500, 5f)).dp))
                FloatCard("savings", "Save E£1,200/mo", cs.primary, Modifier.align(Alignment.BottomEnd).offset(x = (-12).dp, y = (-26 + bob(7000, 5f)).dp))
            }
        }
    }
}

@Composable
private fun FloatCard(icon: String, label: String, col: Color, modifier: Modifier = Modifier, wide: Boolean = false) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier
            .then(if (wide) Modifier.width(200.dp) else Modifier)
            .clip(CircleShape)
            .background(cs.surfaceContainerLowest)
            .padding(start = 8.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier.size(28.dp).clip(CircleShape).background(col.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) { AppIcon(icon, size = 16.dp, tint = col) }
        Text(label, style = MaterialTheme.typography.labelLarge, color = cs.onSurface, maxLines = 1)
    }
}
