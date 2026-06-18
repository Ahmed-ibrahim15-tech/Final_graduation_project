package com.example.openfin.ui.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.openfin.data.Tx
import com.example.openfin.data.account
import com.example.openfin.data.cat
import com.example.openfin.data.egp
import com.example.openfin.theme.AppIcon
import com.example.openfin.theme.categoryColor
import com.example.openfin.theme.tabular
import com.example.openfin.ui.components.BtnVariant
import com.example.openfin.ui.components.OpenFinButton
import com.example.openfin.ui.components.OpenFinDivider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TxDetailSheet(tx: Tx?, onClose: () -> Unit, onDelete: (Tx) -> Unit = {}, onEdit: (Tx) -> Unit = {}) {
    if (tx == null) return
    val cs = MaterialTheme.colorScheme
    val c = cat(tx.cat)
    val col = categoryColor(tx.cat)
    val acct = account(tx.acct)
    val pos = tx.amount > 0

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = cs.surfaceContainerLow,
    ) {
        Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 24.dp)) {
            // amount header
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(64.dp).clip(RoundedCornerShape(20.dp)).background(col.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) {
                    AppIcon(c.icon, size = 32.dp, tint = col)
                }
                Spacer(Modifier.height(12.dp))
                Text(egp(tx.amount, sign = true, dec = true), style = MaterialTheme.typography.headlineMedium.tabular(), color = if (pos) cs.primary else cs.onSurface)
                Text(tx.merchant, style = MaterialTheme.typography.titleMedium, color = cs.onSurface, modifier = Modifier.padding(top = 4.dp))
                Text("${dateLabel(tx.date)} · ${tx.time}", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
            }
            Spacer(Modifier.height(20.dp))

            // meta rows
            val meta = listOf(
                Triple("category", "Category", c.label),
                Triple("account_balance", "Account", acct.label),
                Triple("sell", "Note", tx.note),
            )
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(cs.surfaceContainerHigh).padding(4.dp)) {
                meta.forEachIndexed { i, (icon, label, value) ->
                    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        AppIcon(icon, size = 20.dp, tint = cs.onSurfaceVariant)
                        Text(label, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, modifier = Modifier.weight(1f))
                        Text(value, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), color = cs.onSurface)
                    }
                    if (i < meta.size - 1) OpenFinDivider(startInset = 48.dp, alpha = 0.5f)
                }
            }
            Spacer(Modifier.height(12.dp))

            // parsed SMS (only for SMS-sourced transactions)
            if (tx.sms.isNotBlank()) {
                Row(Modifier.padding(start = 4.dp, top = 4.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppIcon("sms", size = 16.dp, tint = cs.onSurfaceVariant)
                    Text("Parsed from this message", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
                }
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp, 18.dp, 18.dp, 18.dp)).background(cs.surfaceContainerHighest).padding(14.dp)) {
                    Text(tx.sms, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface)
                }
                Spacer(Modifier.height(16.dp))
            }

            // AI note
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(cs.tertiaryContainer).padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AppIcon("auto_awesome", size = 20.dp, filled = true, tint = cs.onTertiaryContainer)
                Text(
                    if (pos) "Income detected and added to June. Want me to auto-allocate it to your budgets?"
                    else "Fin auto-categorized this as ${c.label}. Tap to change if it's wrong.",
                    style = MaterialTheme.typography.bodyMedium, color = cs.onTertiaryContainer,
                )
            }
            Spacer(Modifier.height(16.dp))

            OpenFinButton("Edit transaction", onClick = { onEdit(tx); onClose() }, leadingIcon = "edit", fullWidth = true)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OpenFinButton("Close", onClick = onClose, variant = BtnVariant.Tonal, leadingIcon = "check", modifier = Modifier.weight(1f))
                OpenFinButton("Delete", onClick = { onDelete(tx); onClose() }, variant = BtnVariant.Tonal, tone = "error", leadingIcon = "delete", modifier = Modifier.weight(1f))
            }
        }
    }
}
