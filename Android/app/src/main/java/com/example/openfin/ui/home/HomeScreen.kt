package com.example.openfin.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.openfin.data.Budget
import com.example.openfin.data.Tx
import com.example.openfin.data.account
import com.example.openfin.data.cat
import com.example.openfin.data.egp
import com.example.openfin.theme.AppIcon
import com.example.openfin.theme.categoryColor
import com.example.openfin.theme.openFin
import com.example.openfin.theme.tabular
import com.example.openfin.ui.components.Avatar
import com.example.openfin.ui.components.CountUpText
import com.example.openfin.ui.components.OpenFinDivider
import com.example.openfin.ui.components.OpenFinIconButton
import com.example.openfin.ui.components.SectionLabel
import java.util.Calendar
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

/** A single transaction row, shared by Home and Activity. */
@Composable
fun TxRow(tx: Tx, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, showDate: Boolean = false) {
    val cs = MaterialTheme.colorScheme
    val c = cat(tx.cat)
    val col = categoryColor(tx.cat)
    val acct = account(tx.acct)
    val pos = tx.amount > 0
    var m = modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
    if (onClick != null) m = m.clickable(
        interactionSource = remember { MutableInteractionSource() }, indication = ripple(), onClick = onClick,
    )
    Row(
        m.padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier.size(44.dp).clip(RoundedCornerShape(16.dp)).background(col.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center,
        ) { AppIcon(c.icon, size = 22.dp, tint = col) }
        Column(Modifier.weight(1f)) {
            Text(tx.merchant, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                "${if (showDate) tx.time else c.label} · ${acct.bank}",
                style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            egp(tx.amount, sign = true),
            style = MaterialTheme.typography.titleMedium.tabular(),
            color = if (pos) cs.primary else cs.onSurface,
        )
    }
}

@Composable
fun FinNudge(title: String, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(cs.surfaceContainerHigh)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = ripple(), onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(cs.primary), contentAlignment = Alignment.Center) {
            AppIcon("auto_awesome", size = 22.dp, filled = true, tint = cs.onPrimary)
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("Ask Fin about this", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        AppIcon("chevron_right", size = 22.dp, tint = cs.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    contentPadding: PaddingValues,
    go: (String) -> Unit,
    openAccount: () -> Unit,
    openTx: (Tx) -> Unit,
    dark: Boolean,
    setDark: (Boolean) -> Unit,
    tx: List<Tx>,
    budgets: List<Budget>,
    user: com.example.openfin.feature.auth.domain.UserProfile? = null,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
) {
    val cs = MaterialTheme.colorScheme
    val ext = MaterialTheme.openFin

    // Hero derived from real transactions: spending against income this period.
    val totalSpent = tx.filter { it.amount < 0 }.sumOf { -it.amount }
    val totalLimit = tx.filter { it.amount > 0 }.sumOf { it.amount }
    val remaining = totalLimit - totalSpent
    val pct = if (totalLimit > 0) (totalSpent.toFloat() / totalLimit * 100).roundToInt() else 0
    val over = totalSpent > totalLimit && totalLimit > 0

    val cal = remember { Calendar.getInstance() }
    val hh = cal.get(Calendar.HOUR_OF_DAY)
    val greet = if (hh < 12) "Good morning" else if (hh < 18) "Good afternoon" else "Good evening"
    val month = cal.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.US) ?: "this month"
    val daysLeft = max(0, cal.getActualMaximum(Calendar.DAY_OF_MONTH) - cal.get(Calendar.DAY_OF_MONTH))

    PullToRefreshBox(isRefreshing = isRefreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .background(cs.surface)
            .padding(top = contentPadding.calculateTopPadding())
            .verticalScroll(rememberScrollState()),
    ) {
        // greeting
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Avatar(user?.initials ?: "··", size = 44.dp, onClick = openAccount)
            Column(Modifier.weight(1f)) {
                Text("$greet,", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                Text(user?.firstName ?: "there", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
            }
            OpenFinIconButton(if (dark) "light_mode" else "dark_mode", onClick = { setDark(!dark) })
        }

        Column(
            Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = contentPadding.calculateBottomPadding() + 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // HERO — spent vs budget
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(Brush.linearGradient(ext.heroStops)),
            ) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 40.dp, y = (-60).dp)
                        .size(210.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.13f)),
                )
                Column(Modifier.padding(start = 22.dp, end = 22.dp, top = 24.dp, bottom = 22.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Spent in $month", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.85f), modifier = Modifier.weight(1f))
                        Box(
                            Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.2f)).padding(horizontal = 12.dp, vertical = 5.dp),
                        ) { Text("$daysLeft days left", style = MaterialTheme.typography.labelMedium, color = Color.White) }
                    }
                    Spacer(Modifier.height(10.dp))
                    CountUpText(
                        target = totalSpent,
                        format = { egp(it) },
                        style = MaterialTheme.typography.displaySmall.tabular().copy(
                            fontSize = 56.sp, lineHeight = 60.sp,
                            fontWeight = FontWeight.ExtraBold, letterSpacing = (-2).sp,
                        ),
                        color = Color.White,
                    )
                    Spacer(Modifier.height(20.dp))
                    // budget bar
                    val frac by animateFloatAsState(targetValue = (pct.coerceIn(0, 100)) / 100f, animationSpec = tween(1000), label = "budget")
                    Box(Modifier.fillMaxWidth().height(14.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f))) {
                        Box(Modifier.fillMaxWidth(frac).height(14.dp).clip(CircleShape).background(if (over) Color(0xFFFFD2CD) else Color.White))
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("of ${egp(totalLimit)} income", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f), modifier = Modifier.weight(1f))
                        Text(
                            if (over) "${egp(totalSpent - totalLimit)} over" else "${egp(remaining)} left",
                            style = MaterialTheme.typography.titleSmall, color = Color.White,
                        )
                    }
                }
            }

            FinNudge(title = "You could save ~E£1,200/mo", onClick = { go("assistant") })

            Column {
                SectionLabel("Recent", action = "See all", onAction = { go("activity") })
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(cs.surfaceContainerLow).padding(6.dp),
                ) {
                    val recent = tx.take(5)
                    recent.forEachIndexed { i, t ->
                        key(t.id) {
                            TxRow(t, onClick = { openTx(t) })
                            if (i < recent.size - 1) OpenFinDivider(startInset = 66.dp, alpha = 0.4f)
                        }
                    }
                }
            }
        }
    }
    }
}
