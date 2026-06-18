package com.example.openfin.ui.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.openfin.data.Budget
import com.example.openfin.data.Category
import com.example.openfin.data.cat
import com.example.openfin.theme.AppIcon
import com.example.openfin.theme.categoryColor
import com.example.openfin.theme.toneColors
import com.example.openfin.ui.components.BtnVariant
import com.example.openfin.ui.components.OpenFinButton
import com.example.openfin.ui.components.OpenFinIconButton
import com.example.openfin.ui.components.OpenFinSegmented

/**
 * Create or edit a category budget. [editing] null = create. The category is chosen on create and
 * fixed on edit (the backend keys a budget by category+interval). All writes are optimistic.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BudgetSheet(
    editing: Budget?,
    expenseCategories: List<Category>,
    existingBudgetCatIds: Set<String>,
    onDismiss: () -> Unit,
    onCreate: (categoryId: String, categoryName: String?, amount: Double, interval: String, alertThreshold: Int) -> Unit,
    onUpdate: (id: String, amount: Double, interval: String, alertThreshold: Int) -> Unit,
    onDelete: (id: String) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val isEdit = editing != null

    // On create, only categories without an existing budget are selectable (avoids a 409).
    val selectable = remember(expenseCategories, existingBudgetCatIds) {
        expenseCategories.filter { it.key !in existingBudgetCatIds }
    }

    var catId by remember { mutableStateOf(editing?.cat) }
    var amount by remember { mutableStateOf(editing?.limit?.takeIf { it > 0 }?.toString() ?: "") }
    var interval by remember { mutableStateOf(editing?.interval ?: "monthly") }
    var threshold by remember { mutableIntStateOf(editing?.alertThreshold ?: 80) }

    val selectedCat = catId
    val amtNum = amount.toDoubleOrNull() ?: 0.0
    // On edit the amount cannot drop below what's already been spent (backend rejects it).
    val minAmount = editing?.spent ?: 0
    val belowSpent = isEdit && amtNum < minAmount
    val valid = amtNum > 0 && !belowSpent && (isEdit || selectedCat != null)

    fun submit() {
        if (!valid) return
        if (editing != null) {
            onUpdate(editing.id, amtNum, interval, threshold)
        } else {
            val cid = selectedCat ?: return
            onCreate(cid, cat(cid).label, amtNum, interval, threshold)
        }
        onDismiss()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = cs.surfaceContainerLow,
    ) {
        Column(Modifier.imePadding().padding(horizontal = 20.dp).padding(bottom = 24.dp).verticalScroll(rememberScrollState())) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(if (isEdit) "Edit budget" else "New budget", style = MaterialTheme.typography.titleLarge, color = cs.onSurface)
                    Text(
                        if (isEdit) "Adjust your monthly limit" else "Cap your spending in a category",
                        style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp),
                    )
                }
                OpenFinIconButton("close", onClick = onDismiss)
            }
            Spacer(Modifier.height(18.dp))

            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                // Category
                Column {
                    Text("Category", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    if (editing != null) {
                        val c = cat(editing.cat)
                        val col = categoryColor(editing.cat)
                        Row(
                            Modifier.clip(CircleShape).background(col.copy(alpha = 0.13f)).padding(start = 12.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AppIcon(c.icon, size = 20.dp, filled = true, tint = col)
                            Text(c.label, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = cs.onSurface)
                        }
                    } else if (selectable.isEmpty()) {
                        Text("Every expense category already has a budget.", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            selectable.forEach { c ->
                                val on = selectedCat == c.key
                                val col = toneColors(c.tone).onContainer
                                Row(
                                    Modifier.height(44.dp).clip(CircleShape)
                                        .background(if (on) col.copy(alpha = 0.13f) else cs.surface)
                                        .border(1.5.dp, if (on) col else cs.outlineVariant, CircleShape)
                                        .clickable { catId = c.key }
                                        .padding(start = 12.dp, end = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    AppIcon(c.icon, size = 20.dp, filled = on, tint = col)
                                    Text(c.label, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = if (on) FontWeight.Bold else FontWeight.Medium), color = if (on) cs.onSurface else cs.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                // Amount
                Column {
                    Text("Monthly limit", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(cs.surfaceContainerHighest).padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("E£", style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = cs.primary))
                        BasicTextField(
                            value = amount,
                            onValueChange = { v -> amount = v.filter { it.isDigit() } },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = cs.onSurface),
                            cursorBrush = SolidColor(cs.primary),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            decorationBox = { inner ->
                                if (amount.isEmpty()) Text("0", style = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = cs.onSurfaceVariant))
                                inner()
                            },
                        )
                    }
                    if (belowSpent) {
                        Text("Already spent E£$minAmount — limit can't be lower.", style = MaterialTheme.typography.bodySmall, color = cs.error, modifier = Modifier.padding(top = 6.dp))
                    }
                }

                // Interval
                Column {
                    Text("Resets", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    OpenFinSegmented(
                        options = listOf("weekly" to "Weekly", "monthly" to "Monthly", "yearly" to "Yearly"),
                        value = interval, onChange = { interval = it },
                    )
                }

                // Alert threshold
                Column {
                    Text("Alert me at $threshold%", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(70, 80, 90, 100).forEach { v ->
                            val on = threshold == v
                            Box(
                                Modifier.clip(CircleShape)
                                    .background(if (on) cs.secondaryContainer else cs.surface)
                                    .border(1.5.dp, if (on) cs.primary else cs.outlineVariant, CircleShape)
                                    .clickable { threshold = v }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                            ) { Text("$v%", style = MaterialTheme.typography.labelLarge, color = if (on) cs.onSecondaryContainer else cs.onSurfaceVariant) }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (editing != null) {
                    OpenFinButton("Delete", onClick = { onDelete(editing.id); onDismiss() }, variant = BtnVariant.Tonal, leadingIcon = "delete")
                }
                OpenFinButton(
                    if (isEdit) "Save changes" else "Create budget",
                    onClick = { submit() }, leadingIcon = "check", enabled = valid, modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
