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
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.openfin.data.Account
import com.example.openfin.data.Category
import com.example.openfin.data.egp
import com.example.openfin.feature.transactions.domain.TxDraft
import com.example.openfin.theme.AppIcon
import com.example.openfin.theme.mix
import com.example.openfin.theme.toneColors
import com.example.openfin.ui.components.BtnVariant
import com.example.openfin.ui.components.OpenFinButton
import com.example.openfin.ui.components.OpenFinIconButton
import com.example.openfin.ui.components.OpenFinSegmented
import kotlin.math.roundToInt

private data class WizardStep(val key: String, val title: String, val canAdvance: Boolean)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddTransactionSheet(
    open: Boolean,
    onClose: () -> Unit,
    onCreate: (TxDraft) -> Unit,
    expenseCategories: List<Category>,
    incomeCategories: List<Category>,
    accounts: List<Account>,
) {
    if (!open) return
    val cs = MaterialTheme.colorScheme

    var type by remember { mutableStateOf("expense") }
    var amount by remember { mutableStateOf("") }
    var merchant by remember { mutableStateOf("") }
    var catId by remember { mutableStateOf<String?>(null) }
    var acctId by remember { mutableStateOf<String?>(null) }
    var note by remember { mutableStateOf("") }
    var step by remember { mutableIntStateOf(0) }

    val isIncome = type == "income"
    val cats = if (isIncome) incomeCategories else expenseCategories
    val selectedCat = cats.firstOrNull { it.key == catId } ?: cats.firstOrNull()
    val selectedAcct = accounts.firstOrNull { it.id == acctId } ?: accounts.firstOrNull()
    val amtNum = amount.toDoubleOrNull() ?: 0.0
    val accent = if (isIncome) cs.primary else toneColors(selectedCat?.tone ?: "secondary").onContainer
    val merchantValid = merchant.trim().length in 4..25
    val valid = amtNum > 0 && merchantValid && selectedCat != null && selectedAcct != null

    val steps = listOf(
        WizardStep("amount", if (isIncome) "How much came in?" else "How much did you spend?", amtNum > 0),
        WizardStep("cat", "What was it for?", selectedCat != null),
        WizardStep("details", "Where & when?", merchantValid),
    )
    val si = step.coerceIn(0, steps.size - 1)
    val cur = steps[si]
    val last = si == steps.size - 1

    fun save() {
        val c = selectedCat ?: return
        val a = selectedAcct ?: return
        if (!valid) return
        val name = merchant.trim().take(25)
        onCreate(
            TxDraft(
                accountId = a.id,
                categoryId = c.key,
                title = name,
                shopName = name,
                amount = amtNum,
                transactionType = type,
                note = note.trim().ifEmpty { null },
            ),
        )
        onClose()
    }

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = cs.surfaceContainerLow,
    ) {
        Column(Modifier.imePadding().padding(horizontal = 20.dp).padding(bottom = 24.dp).verticalScroll(rememberScrollState())) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(cur.title, style = MaterialTheme.typography.titleLarge, color = cs.onSurface)
                    Text("Step ${si + 1} of ${steps.size}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
                }
                OpenFinIconButton("close", onClick = onClose)
            }
            Spacer(Modifier.height(14.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                steps.forEachIndexed { i, _ ->
                    Box(
                        Modifier.weight(1f).height(5.dp).clip(CircleShape)
                            .background(if (i <= si) cs.primary else cs.surfaceContainerHighest)
                            .clickable(enabled = i < si) { step = i },
                    )
                }
            }
            Spacer(Modifier.height(18.dp))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                when (cur.key) {
                    "amount" -> {
                        OpenFinSegmented(
                            options = listOf("expense" to "Expense", "income" to "Income"),
                            value = type, onChange = { type = it; step = 0; catId = null },
                        )
                        AmountHero(isIncome, accent, amount) { amount = it.filter { ch -> ch.isDigit() || ch == '.' } }
                    }
                    "cat" -> {
                        if (cats.isEmpty()) {
                            Text("Loading categories…", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                        } else {
                            CategoryGrid(cats, selectedCat?.key) { catId = it }
                        }
                    }
                    "details" -> {
                        MerchantField(isIncome, merchant) { merchant = it }
                        if (merchant.isNotEmpty() && !merchantValid) {
                            Text("Use 4–25 characters", style = MaterialTheme.typography.bodySmall, color = cs.error)
                        }
                        AccountChips(accounts, selectedAcct?.id) { acctId = it }
                        FilledField("Note (optional)", "edit_note", note) { note = it }
                        if (selectedCat != null && selectedAcct != null) {
                            Preview(isIncome, accent, selectedCat.icon, selectedCat.label, merchant, selectedAcct.label, amtNum)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (si > 0) OpenFinButton("Back", onClick = { step = si - 1 }, variant = BtnVariant.Tonal, leadingIcon = "arrow_back")
                if (last) {
                    OpenFinButton("Add transaction", onClick = { save() }, leadingIcon = "check", enabled = valid, modifier = Modifier.weight(1f))
                } else {
                    OpenFinButton("Continue", onClick = { if (cur.canAdvance) step = si + 1 }, trailingIcon = "arrow_forward", enabled = cur.canAdvance, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun AmountHero(isIncome: Boolean, accent: Color, amount: String, onChange: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(mix(cs.surface, accent, 0.18f), mix(cs.surface, accent, 0.06f))))
            .border(1.dp, accent.copy(alpha = 0.32f), RoundedCornerShape(22.dp))
            .padding(20.dp),
    ) {
        Text(if (isIncome) "Amount received" else "Amount spent", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (isIncome) "+ E£" else "− E£", style = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = accent))
            BasicTextField(
                value = amount, onValueChange = onChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = TextStyle(fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.5).sp, color = cs.onSurface),
                cursorBrush = SolidColor(accent),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                decorationBox = { inner ->
                    if (amount.isEmpty()) Text("0", style = TextStyle(fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.5).sp, color = cs.onSurfaceVariant))
                    inner()
                },
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(100, 250, 500, 1000).forEach { v ->
                Box(
                    Modifier.clip(CircleShape).border(1.dp, cs.outlineVariant, CircleShape).clickable { onChange(v.toString()) }.padding(horizontal = 14.dp, vertical = 7.dp),
                ) { Text("E£${"%,d".format(v)}", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryGrid(cats: List<Category>, selected: String?, onSelect: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    FlowRow(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        cats.forEach { c ->
            val on = selected == c.key
            val col = toneColors(c.tone).onContainer
            Row(
                Modifier.height(44.dp).clip(CircleShape)
                    .background(if (on) col.copy(alpha = 0.13f) else cs.surface)
                    .border(1.5.dp, if (on) col else cs.outlineVariant, CircleShape)
                    .clickable { onSelect(c.key) }
                    .padding(start = 12.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppIcon(c.icon, size = 20.dp, filled = on, tint = col)
                Text(c.label, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = if (on) FontWeight.Bold else FontWeight.Medium), color = if (on) cs.onSurface else cs.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun MerchantField(isIncome: Boolean, value: String, onChange: (String) -> Unit) =
    FilledField(if (isIncome) "Source" else "Merchant", if (isIncome) "payments" else "storefront", value, onChange)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccountChips(accounts: List<Account>, selected: String?, onSelect: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column {
        Text("Account", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        if (accounts.isEmpty()) {
            Text("No accounts yet — add one from the Account screen.", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
            return@Column
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            accounts.forEach { a ->
                val on = selected == a.id
                Row(
                    Modifier.height(46.dp).clip(RoundedCornerShape(14.dp))
                        .background(if (on) cs.secondaryContainer else cs.surface)
                        .border(1.5.dp, if (on) cs.primary else cs.outlineVariant, RoundedCornerShape(14.dp))
                        .clickable { onSelect(a.id) }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Box(Modifier.size(28.dp).clip(RoundedCornerShape(9.dp)).background(Color(a.color)), contentAlignment = Alignment.Center) {
                        AppIcon(
                            when (a.type.lowercase()) {
                                "wallet" -> "account_balance_wallet"
                                "saving", "savings" -> "savings"
                                else -> "credit_card"
                            },
                            size = 16.dp, filled = true, tint = Color.White,
                        )
                    }
                    Column {
                        Text(a.label, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                        Text(a.type, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun Preview(isIncome: Boolean, accent: Color, icon: String, label: String, merchant: String, account: String, amt: Double) {
    val cs = MaterialTheme.colorScheme
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AppIcon("visibility", size = 15.dp, tint = cs.primary)
            Text("How it'll appear", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
        }
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(cs.surfaceContainer)
                .border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp)).padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) {
                AppIcon(icon, size = 21.dp, filled = true, tint = accent)
            }
            Column(Modifier.weight(1f)) {
                Text(merchant.trim().ifEmpty { if (isIncome) "Source name" else "Merchant name" }, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = if (merchant.isNotBlank()) cs.onSurface else cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("$label · $account", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }
            Text("${if (isIncome) "+" else "−"}${egp(amt.roundToInt())}", style = MaterialTheme.typography.titleMedium, color = accent)
        }
    }
}

@Composable
private fun FilledField(label: String, leading: String, value: String, onChange: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    TextField(
        value = value, onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        leadingIcon = { AppIcon(leading, size = 22.dp) },
        singleLine = true,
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
