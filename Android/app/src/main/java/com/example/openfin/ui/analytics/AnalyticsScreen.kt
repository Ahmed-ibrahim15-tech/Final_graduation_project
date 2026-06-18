package com.example.openfin.ui.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.openfin.data.SpendCat
import com.example.openfin.data.Tx
import com.example.openfin.data.cat
import com.example.openfin.data.egp
import com.example.openfin.theme.AppIcon
import com.example.openfin.theme.categoryColor
import com.example.openfin.theme.tabular
import com.example.openfin.ui.charts.CatBars
import com.example.openfin.ui.charts.Donut
import com.example.openfin.ui.components.OpenFinDivider
import com.example.openfin.ui.components.OpenFinIconButton
import com.example.openfin.ui.components.OpenFinSegmented
import com.example.openfin.ui.components.SectionLabel
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.todayIn
import kotlin.math.abs
import kotlin.math.roundToInt

private data class Merchant(val name: String, val cat: String, val amount: Int)

/** Everything Analytics shows, derived from the real transaction list for the chosen period. */
private data class Analytics(
    val spendByCat: List<SpendCat>,
    val merchants: List<Merchant>,
    val total: Int,
    val prevTotal: Int,
    val periodLabel: String,
    val prevLabel: String,
)

private val MONTHS = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)

private fun parseDate(d: String): LocalDate? = runCatching { LocalDate.parse(d.take(10)) }.getOrNull()

/** Computes the period window + the previous comparison window for the segmented control. */
private fun analyticsFor(tx: List<Tx>, period: String, today: LocalDate): Analytics {
    val inCur: (LocalDate) -> Boolean
    val inPrev: (LocalDate) -> Boolean
    val periodLabel: String
    val prevLabel: String
    when (period) {
        "week" -> {
            val start = today.minus(6, DateTimeUnit.DAY)
            val prevStart = today.minus(13, DateTimeUnit.DAY); val prevEnd = today.minus(7, DateTimeUnit.DAY)
            inCur = { it >= start && it <= today }
            inPrev = { it >= prevStart && it <= prevEnd }
            periodLabel = "This week"; prevLabel = "last week"
        }
        "year" -> {
            val y = today.year
            inCur = { it.year == y }
            inPrev = { it.year == y - 1 }
            periodLabel = "$y"; prevLabel = "${y - 1}"
        }
        else -> { // month
            val y = today.year; val m = today.monthNumber
            val prevY = if (m == 1) y - 1 else y; val prevM = if (m == 1) 12 else m - 1
            inCur = { it.year == y && it.monthNumber == m }
            inPrev = { it.year == prevY && it.monthNumber == prevM }
            periodLabel = MONTHS[m - 1]; prevLabel = MONTHS[prevM - 1]
        }
    }

    // Expenses are sign-encoded negative in the UI model; spend is the positive magnitude.
    val expenses = tx.filter { it.amount < 0 }.mapNotNull { t -> parseDate(t.date)?.let { it to t } }

    val current = expenses.filter { inCur(it.first) }.map { it.second }
    val previous = expenses.filter { inPrev(it.first) }.map { it.second }

    val byCat = current.groupBy { it.cat }
        .map { (c, items) -> SpendCat(c, items.sumOf { -it.amount }) }
        .sortedByDescending { it.value }

    val merchants = current.groupBy { it.merchant }
        .map { (name, items) -> Merchant(name, items.first().cat, items.sumOf { -it.amount }) }
        .sortedByDescending { it.amount }
        .take(5)

    return Analytics(
        spendByCat = byCat,
        merchants = merchants,
        total = current.sumOf { -it.amount },
        prevTotal = previous.sumOf { -it.amount },
        periodLabel = periodLabel,
        prevLabel = prevLabel,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(contentPadding: PaddingValues, onShare: () -> Unit, tx: List<Tx>) {
    val cs = MaterialTheme.colorScheme
    var period by remember { mutableStateOf("month") }
    val today = remember { Clock.System.todayIn(TimeZone.currentSystemDefault()) }

    val a = remember(tx, period) { analyticsFor(tx, period, today) }
    val donutData = a.spendByCat.map { it.value.toFloat() to categoryColor(it.cat) }
    val pctChange = if (a.prevTotal > 0) (((a.total - a.prevTotal).toFloat() / a.prevTotal) * 100).roundToInt() else null
    val down = (pctChange ?: 0) <= 0

    Column(Modifier.fillMaxSize().background(cs.surface).padding(top = contentPadding.calculateTopPadding())) {
        TopAppBar(
            title = { Text("Analytics", style = MaterialTheme.typography.titleLarge) },
            windowInsets = WindowInsets(0, 0, 0, 0),
            colors = TopAppBarDefaults.topAppBarColors(containerColor = cs.surface, titleContentColor = cs.onSurface),
            actions = { OpenFinIconButton("ios_share", onClick = onShare, tint = cs.onSurface) },
        )
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = contentPadding.calculateBottomPadding() + 16.dp),
        ) {
            OpenFinSegmented(
                options = listOf("week" to "Week", "month" to "Month", "year" to "Year"),
                value = period, onChange = { period = it },
            )
            Spacer(Modifier.height(20.dp))

            if (a.total == 0) {
                Column(Modifier.fillMaxWidth().padding(vertical = 56.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    AppIcon("query_stats", size = 48.dp, tint = cs.outline)
                    Spacer(Modifier.height(12.dp))
                    Text("No spending in ${a.periodLabel.lowercase()}", style = MaterialTheme.typography.bodyLarge, color = cs.onSurfaceVariant)
                    Text("Add a transaction to see your breakdown.", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                }
                return@Column
            }

            // donut card
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(cs.surfaceContainer).padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Where your money went", style = MaterialTheme.typography.titleMedium, color = cs.onSurface, modifier = Modifier.weight(1f))
                    Row(
                        Modifier.clip(RoundedCornerShape(8.dp)).background(cs.surfaceContainerHigh).padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        AppIcon("calendar_month", size = 18.dp, tint = cs.onSurfaceVariant)
                        Text(a.periodLabel, style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Donut(data = donutData, size = 200.dp, thickness = 30.dp) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Total spent", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                            Text(egp(a.total), style = MaterialTheme.typography.headlineSmall.tabular(), color = cs.onSurface)
                            if (pctChange != null) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    AppIcon(if (down) "trending_down" else "trending_up", size = 16.dp, tint = if (down) cs.primary else cs.error)
                                    Text("${abs(pctChange)}% vs ${a.prevLabel}", style = MaterialTheme.typography.labelMedium, color = if (down) cs.primary else cs.error)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))

            SectionLabel("By category")
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(cs.surfaceContainerLow).padding(20.dp)) {
                CatBars(a.spendByCat)
            }
            Spacer(Modifier.height(20.dp))

            if (a.merchants.isNotEmpty()) {
                SectionLabel("Top merchants")
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(cs.surfaceContainerLow).padding(6.dp)) {
                    a.merchants.forEachIndexed { i, m ->
                        val c = cat(m.cat)
                        val col = categoryColor(m.cat)
                        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(col.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) {
                                AppIcon(c.icon, size = 22.dp, tint = col)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(m.name, style = MaterialTheme.typography.bodyLarge, color = cs.onSurface)
                                Text(c.label, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                            }
                            Text(egp(m.amount), style = MaterialTheme.typography.titleMedium.tabular(), color = cs.onSurface)
                        }
                        if (i < a.merchants.size - 1) OpenFinDivider(startInset = 72.dp, alpha = 0.5f)
                    }
                }
            }
        }
    }
}
