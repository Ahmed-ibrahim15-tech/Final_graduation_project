package com.example.openfin.ui.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.openfin.data.Tx
import com.example.openfin.data.egp
import com.example.openfin.theme.AppIcon
import com.example.openfin.theme.tabular
import com.example.openfin.ui.components.OpenFinDivider
import com.example.openfin.ui.components.OpenFinIconButton
import com.example.openfin.ui.home.TxRow
import java.text.SimpleDateFormat
import java.util.Locale

private const val TODAY = "2026-06-03"
private val dfIn = SimpleDateFormat("yyyy-MM-dd", Locale.US)
private val dfOut = SimpleDateFormat("EEE, d MMM", Locale.UK)

fun dateLabel(d: String): String = when (d) {
    TODAY -> "Today"
    "2026-06-02" -> "Yesterday"
    else -> runCatching { dfOut.format(dfIn.parse(d)!!) }.getOrDefault(d)
}

private data class Filter(val id: String, val label: String, val icon: String?)

private val FILTERS = listOf(
    Filter("all", "All", null),
    Filter("income", "Income", "payments"),
    Filter("expense", "Expenses", "trending_down"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityScreen(
    contentPadding: PaddingValues,
    openTx: (Tx) -> Unit,
    tx: List<Tx>,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
) {
    val cs = MaterialTheme.colorScheme
    var filter by remember { mutableStateOf("all") }
    var query by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }

    var list = tx
    if (filter == "income") list = list.filter { it.amount > 0 }
    if (filter == "expense") list = list.filter { it.amount < 0 }
    if (query.isNotBlank()) list = list.filter { (it.merchant + it.note).contains(query, ignoreCase = true) }

    // group consecutive same-date transactions (recomputed each pass; the list is small)
    val groups = run {
        val out = mutableListOf<Pair<String, MutableList<Tx>>>()
        list.forEach { t ->
            val last = out.lastOrNull()
            if (last != null && last.first == t.date) last.second.add(t)
            else out.add(t.date to mutableListOf(t))
        }
        out
    }
    val monthSpent = tx.filter { it.amount < 0 }.sumOf { it.amount }

    Column(
        Modifier.fillMaxSize().background(cs.surface).padding(top = contentPadding.calculateTopPadding()),
    ) {
        TopAppBar(
            title = { Text("Transactions", style = MaterialTheme.typography.titleLarge) },
            windowInsets = WindowInsets(0, 0, 0, 0),
            colors = TopAppBarDefaults.topAppBarColors(containerColor = cs.surface, titleContentColor = cs.onSurface),
            actions = {
                OpenFinIconButton(if (searching) "close" else "search", onClick = { searching = !searching; query = "" }, tint = cs.onSurface)
            },
        )

        PullToRefreshBox(isRefreshing = isRefreshing, onRefresh = onRefresh, modifier = Modifier.weight(1f).fillMaxWidth()) {
        // A LazyColumn (not a verticalScroll Column) so rows have stable keys and the list diffs
        // smoothly on add/edit instead of re-laying-out the whole thing.
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 16.dp),
        ) {
            item(key = "header") {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    if (searching) {
                        TextField(
                            value = query, onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            label = { Text("Search merchant or note") },
                            leadingIcon = { AppIcon("search", size = 22.dp) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp, 16.dp, 0.dp, 0.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = cs.surfaceContainerHighest,
                                unfocusedContainerColor = cs.surfaceContainerHighest,
                                focusedIndicatorColor = cs.primary,
                                cursorColor = cs.primary,
                            ),
                        )
                    }

                    // month summary
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(cs.surfaceContainer).padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Spent in June", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                Text(egp(monthSpent), style = MaterialTheme.typography.headlineSmall.tabular(), color = cs.onSurface)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${tx.size} transactions", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    AppIcon("sms", size = 15.dp, tint = cs.primary)
                                    Text("Auto-tracked from SMS", style = MaterialTheme.typography.labelLarge, color = cs.primary)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }

            // filters
            item(key = "filters") {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FILTERS.forEach { f ->
                        FilterChip(
                            selected = filter == f.id,
                            onClick = { filter = f.id },
                            label = { Text(f.label) },
                            leadingIcon = f.icon?.let { { AppIcon(it, size = 18.dp) } },
                            shape = RoundedCornerShape(8.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = cs.secondaryContainer,
                                selectedLabelColor = cs.onSecondaryContainer,
                                selectedLeadingIconColor = cs.onSecondaryContainer,
                                labelColor = cs.onSurfaceVariant,
                                iconColor = cs.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
            item(key = "filters-gap") { Spacer(Modifier.height(8.dp)) }

            if (groups.isEmpty()) {
                item(key = "empty") {
                    Column(Modifier.fillMaxWidth().padding(vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        AppIcon("search_off", size = 48.dp, tint = cs.outline)
                        Spacer(Modifier.height(12.dp))
                        Text("No transactions found", style = MaterialTheme.typography.bodyLarge, color = cs.onSurfaceVariant)
                    }
                }
            }

            // one keyed item per date-group so a whole day animates in/out, and rows keep identity
            groups.forEach { (date, items) ->
                item(key = "group-$date") {
                    val dayTotal = items.sumOf { it.amount }
                    Column(Modifier.animateItem().padding(horizontal = 16.dp)) {
                        Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 12.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(dateLabel(date), style = MaterialTheme.typography.titleSmall, color = cs.onSurfaceVariant, modifier = Modifier.weight(1f))
                            Text(egp(dayTotal, sign = dayTotal > 0), style = MaterialTheme.typography.labelMedium.tabular(), color = cs.onSurfaceVariant)
                        }
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(cs.surfaceContainerLow).padding(6.dp)) {
                            items.forEachIndexed { i, t ->
                                key(t.id) {
                                    TxRow(t, showDate = true, onClick = { openTx(t) })
                                    if (i < items.size - 1) OpenFinDivider(startInset = 60.dp, alpha = 0.5f)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
        }
    }
}
