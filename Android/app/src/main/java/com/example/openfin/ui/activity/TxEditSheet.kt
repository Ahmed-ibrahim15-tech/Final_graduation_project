package com.example.openfin.ui.activity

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.openfin.data.Category
import com.example.openfin.data.Tx
import com.example.openfin.theme.AppIcon
import com.example.openfin.theme.toneColors
import com.example.openfin.ui.components.BtnVariant
import com.example.openfin.ui.components.OpenFinButton
import kotlin.math.abs

/** Edit a transaction's amount / category / merchant / note. Type can't change (backend rule). */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TxEditSheet(
    tx: Tx?,
    expenseCategories: List<Category>,
    incomeCategories: List<Category>,
    onClose: () -> Unit,
    onSave: (id: String, categoryId: String, merchant: String, amount: Double, note: String?) -> Unit,
) {
    if (tx == null) return
    val cs = MaterialTheme.colorScheme
    val isIncome = tx.amount > 0
    val cats = if (isIncome) incomeCategories else expenseCategories

    var amount by remember(tx.id) { mutableStateOf(abs(tx.amount).toString()) }
    var merchant by remember(tx.id) { mutableStateOf(tx.merchant) }
    var note by remember(tx.id) { mutableStateOf(tx.note) }
    var catId by remember(tx.id) { mutableStateOf(tx.cat) }

    val amtNum = amount.toDoubleOrNull() ?: 0.0
    val merchantValid = merchant.trim().length in 4..25
    val selectedCat = cats.firstOrNull { it.key == catId } ?: cats.firstOrNull()
    val valid = amtNum > 0 && merchantValid && selectedCat != null

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = cs.surfaceContainerLow,
    ) {
        Column(
            Modifier.imePadding().padding(horizontal = 20.dp).padding(bottom = 24.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Edit ${if (isIncome) "income" else "expense"}", style = MaterialTheme.typography.titleLarge, color = cs.onSurface)

            EditField("Amount (E£)", "payments", amount, KeyboardType.Decimal) { amount = it.filter { ch -> ch.isDigit() || ch == '.' } }
            EditField(if (isIncome) "Source" else "Merchant", "storefront", merchant, KeyboardType.Text) { merchant = it }
            if (merchant.isNotEmpty() && !merchantValid) {
                Text("Use 4–25 characters", style = MaterialTheme.typography.bodySmall, color = cs.error)
            }

            if (cats.isNotEmpty()) {
                Text("Category", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    cats.forEach { c ->
                        val on = selectedCat?.key == c.key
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

            EditField("Note (optional)", "edit_note", note, KeyboardType.Text) { note = it }

            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OpenFinButton("Cancel", onClick = onClose, variant = BtnVariant.Tonal, modifier = Modifier.weight(1f))
                OpenFinButton(
                    "Save changes", leadingIcon = "check", enabled = valid, modifier = Modifier.weight(1f),
                    onClick = {
                        val c = selectedCat ?: return@OpenFinButton
                        onSave(tx.id, c.key, merchant.trim().take(25), amtNum, note.ifBlank { null })
                        onClose()
                    },
                )
            }
        }
    }
}

@Composable
private fun EditField(label: String, leading: String, value: String, keyboard: KeyboardType, onChange: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    TextField(
        value = value, onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        leadingIcon = { AppIcon(leading, size = 22.dp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        shape = RoundedCornerShape(16.dp, 16.dp, 0.dp, 0.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = cs.surfaceContainerHighest,
            unfocusedContainerColor = cs.surfaceContainerHighest,
            focusedIndicatorColor = cs.primary,
            focusedLabelColor = cs.primary,
            focusedLeadingIconColor = cs.primary,
            unfocusedLeadingIconColor = cs.onSurfaceVariant,
            cursorColor = cs.primary,
        ),
    )
}
