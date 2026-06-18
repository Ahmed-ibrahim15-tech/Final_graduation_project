package com.example.openfin.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import kotlin.math.pow

/** easeOutExpo — matches the design's count-up curve. */
val EaseOutExpo = Easing { t -> if (t >= 1f) 1f else 1f - 2f.pow(-10f * t) }

/**
 * Counts up from 0 to [target] **once**, on first composition. When [target] later changes (e.g. the
 * user adds or edits a transaction so the live total shifts), it glides smoothly from the *current*
 * value instead of snapping back to 0 and re-counting — which is what made the hero figure flicker.
 * Returns the live interpolated value.
 */
@Composable
fun rememberCountUp(target: Float, durationMs: Int = 1100, delayMs: Int = 0): Float {
    val anim = remember { Animatable(0f) }
    var intro by remember { mutableStateOf(true) }
    LaunchedEffect(target) {
        if (intro) {
            intro = false
            anim.snapTo(0f)
            if (delayMs > 0) delay(delayMs.toLong())
            anim.animateTo(target, animationSpec = tween(durationMs, easing = EaseOutExpo))
        } else {
            // animateTo retargets from the in-flight value, so rapid successive edits stay smooth.
            anim.animateTo(target, animationSpec = tween(450, easing = FastOutSlowInEasing))
        }
    }
    return anim.value
}

/** Text that counts up to [target], formatting each frame via [format]. */
@Composable
fun CountUpText(
    target: Int,
    format: (Int) -> String,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    durationMs: Int = 1100,
    delayMs: Int = 0,
    modifier: Modifier = Modifier,
) {
    val v = rememberCountUp(target.toFloat(), durationMs, delayMs)
    Text(
        text = format(v.toInt()),
        style = style,
        color = color,
        fontWeight = fontWeight,
        maxLines = 1,
        modifier = modifier,
    )
}
