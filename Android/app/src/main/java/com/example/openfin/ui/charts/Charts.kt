package com.example.openfin.ui.charts

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.openfin.data.SpendCat
import com.example.openfin.data.cat
import com.example.openfin.data.egp
import com.example.openfin.theme.AppIcon
import com.example.openfin.theme.categoryColor
import com.example.openfin.theme.tabular
import com.example.openfin.ui.components.ProgressBar

/** Donut chart — gapped, round-capped arc segments that draw in. */
@Composable
fun Donut(
    data: List<Pair<Float, Color>>,
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    thickness: Dp = 26.dp,
    gapDeg: Float = 6f,
    center: @Composable () -> Unit = {},
) {
    val total = data.sumOf { it.first.toDouble() }.toFloat().coerceAtLeast(1f)
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) { anim.animateTo(1f, tween(1000)) }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val stroke = thickness.toPx()
            val d = this.size.minDimension - stroke
            val tl = Offset(stroke / 2f, stroke / 2f)
            val arc = Size(d, d)
            var start = -90f
            data.forEach { (v, c) ->
                val frac = v / total
                val sweep = ((frac * 360f) - gapDeg).coerceAtLeast(0f) * anim.value
                if (sweep > 0f) drawArc(c, start, sweep, false, tl, arc, style = Stroke(stroke, cap = StrokeCap.Round))
                start += frac * 360f
            }
        }
        center()
    }
}

/** Horizontal category spend bars. */
@Composable
fun CatBars(data: List<SpendCat>, modifier: Modifier = Modifier, max: Int? = null) {
    val m = (max ?: data.maxOfOrNull { it.value } ?: 1).coerceAtLeast(1)
    val cs = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        data.forEach { d ->
            val c = cat(d.cat)
            val col = categoryColor(d.cat)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(col.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) {
                    AppIcon(c.icon, size = 20.dp, tint = col)
                }
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(c.label, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface, modifier = Modifier.weight(1f))
                        Text(egp(d.value), style = MaterialTheme.typography.labelLarge.tabular(), color = cs.onSurface)
                    }
                    Spacer(Modifier.height(5.dp))
                    ProgressBar(fraction = d.value.toFloat() / m, color = col, height = 6.dp)
                }
            }
        }
    }
}
