package com.example.openfin.ui.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.openfin.data.Budget
import com.example.openfin.data.cat
import com.example.openfin.data.egp
import com.example.openfin.feature.budgets.ui.BudgetsViewModel
import com.example.openfin.theme.AppIcon
import com.example.openfin.theme.categoryColor
import com.example.openfin.theme.tabular
import com.example.openfin.ui.components.OpenFinDivider
import com.example.openfin.ui.components.OpenFinIconButton
import com.example.openfin.ui.components.ProgressBar
import com.example.openfin.ui.components.Ring
import com.example.openfin.ui.components.SectionLabel
import org.koin.androidx.compose.koinViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetsScreen(contentPadding: PaddingValues, onSnack: (String) -> Unit, vm: BudgetsViewModel = koinViewModel()) {
    val cs = MaterialTheme.colorScheme
    val state by vm.state.collectAsStateWithLifecycle()
    val budgets = state.budgets
    val goals = state.goals
    val totalLimit = budgets.sumOf { it.limit }
    val totalSpent = budgets.sumOf { it.spent }
    val pct = if (totalLimit > 0) (totalSpent.toFloat() / totalLimit * 100).roundToInt() else 0

    // null = sheet closed; Budget() sentinel = create; a real budget = edit.
    var sheetCreate by remember { mutableStateOf(false) }
    var sheetEdit by remember { mutableStateOf<Budget?>(null) }
    val existingCatIds = remember(budgets) { budgets.map { it.cat }.toSet() }

    Column(Modifier.fillMaxSize().background(cs.surface).padding(top = contentPadding.calculateTopPadding())) {
        TopAppBar(
            title = { Text("Budgets", style = MaterialTheme.typography.titleLarge) },
            windowInsets = WindowInsets(0, 0, 0, 0),
            colors = TopAppBarDefaults.topAppBarColors(containerColor = cs.surface, titleContentColor = cs.onSurface),
            actions = { OpenFinIconButton("add", onClick = { sheetCreate = true }, tint = cs.onSurface) },
        )
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = contentPadding.calculateBottomPadding() + 16.dp),
        ) {
            // overall ring
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(cs.primaryContainer).padding(20.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Ring(pct.toFloat(), size = 96.dp, stroke = 10.dp, color = cs.primary, track = Color.Black.copy(alpha = 0.10f)) {
                    Text("$pct%", style = MaterialTheme.typography.headlineSmall.tabular(), color = cs.onPrimaryContainer)
                }
                Column(Modifier.weight(1f)) {
                    Text("June budget", style = MaterialTheme.typography.labelLarge, color = cs.onPrimaryContainer.copy(alpha = 0.85f))
                    Text(egp(totalSpent), style = MaterialTheme.typography.headlineSmall.tabular(), color = cs.onPrimaryContainer, modifier = Modifier.padding(vertical = 2.dp))
                    Text("of ${egp(totalLimit)} · ${egp(totalLimit - totalSpent)} left", style = MaterialTheme.typography.bodyMedium, color = cs.onPrimaryContainer.copy(alpha = 0.9f))
                }
            }
            Spacer(Modifier.height(16.dp))

            // category budgets
            SectionLabel("Category budgets", action = "Add", onAction = { sheetCreate = true })
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(cs.surfaceContainerLow).padding(8.dp)) {
                if (budgets.isEmpty()) {
                    Text(
                        if (state.loading) "Loading budgets…" else "No budgets yet. Tap “Add” to set one.",
                        style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, modifier = Modifier.padding(12.dp),
                    )
                }
                budgets.forEachIndexed { idx, b ->
                    val c = cat(b.cat)
                    val col = categoryColor(b.cat)
                    val over = b.spent > b.limit
                    Column(
                        Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { sheetEdit = b }
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(col.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) {
                                AppIcon(c.icon, size = 22.dp, tint = col)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(c.label, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                Text(
                                    if (over) "${egp(b.spent - b.limit)} over" else "${egp(b.limit - b.spent)} left",
                                    style = MaterialTheme.typography.bodySmall, color = if (over) cs.error else cs.onSurfaceVariant,
                                )
                            }
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(egp(b.spent), style = MaterialTheme.typography.titleSmall.tabular(), color = if (over) cs.error else cs.onSurface)
                                Text(" / ${egp(b.limit)}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        ProgressBar(fraction = if (b.limit > 0) b.spent.toFloat() / b.limit else 0f, color = if (over) cs.error else cs.primary, height = 6.dp)
                    }
                    if (idx < budgets.size - 1) OpenFinDivider(startInset = 52.dp, alpha = 0.4f)
                }
            }
            Spacer(Modifier.height(24.dp))

            // savings goals
            SectionLabel("Savings goals", action = "New goal", onAction = { onSnack("Goal creation — coming soon") })
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(cs.surfaceContainerLow).padding(8.dp)) {
                if (goals.isEmpty()) {
                    Text(
                        if (state.loading) "Loading goals…" else "No savings goals yet.",
                        style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, modifier = Modifier.padding(12.dp),
                    )
                }
                goals.forEachIndexed { idx, g ->
                    val p = if (g.target > 0) (g.saved.toFloat() / g.target * 100).roundToInt() else 0
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Ring(p.toFloat(), size = 56.dp, stroke = 6.dp, color = cs.primary) {
                            AppIcon(g.icon, size = 24.dp, filled = true, tint = cs.primary)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(g.name, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                            Text("${egp(g.saved)} of ${egp(g.target)}", style = MaterialTheme.typography.bodySmall.tabular(), color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp, bottom = 8.dp))
                            ProgressBar(fraction = if (g.target > 0) g.saved.toFloat() / g.target else 0f, color = cs.primary, height = 6.dp)
                        }
                        Text("$p%", style = MaterialTheme.typography.titleMedium.tabular(), color = cs.primary)
                    }
                    if (idx < goals.size - 1) OpenFinDivider(startInset = 72.dp, alpha = 0.4f)
                }
            }
        }
    }

    if (sheetCreate || sheetEdit != null) {
        BudgetSheet(
            editing = sheetEdit,
            expenseCategories = state.expenseCategories,
            existingBudgetCatIds = existingCatIds,
            onDismiss = { sheetCreate = false; sheetEdit = null },
            onCreate = { categoryId, categoryName, amount, interval, threshold ->
                vm.createBudget(categoryId, categoryName, amount, interval, threshold)
                onSnack("Budget created")
            },
            onUpdate = { id, amount, interval, threshold ->
                vm.updateBudget(id, amount, interval, threshold)
                onSnack("Budget updated")
            },
            onDelete = { id ->
                vm.deleteBudget(id)
                onSnack("Budget deleted")
            },
        )
    }
}
