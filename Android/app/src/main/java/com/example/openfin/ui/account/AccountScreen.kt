package com.example.openfin.ui.account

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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.openfin.data.Account
import com.example.openfin.data.egp
import com.example.openfin.feature.accounts.ui.AccountViewModel
import com.example.openfin.theme.AppIcon
import com.example.openfin.theme.toneColors
import com.example.openfin.ui.components.Avatar
import com.example.openfin.ui.components.BtnVariant
import com.example.openfin.ui.components.OpenFinButton
import com.example.openfin.ui.components.OpenFinDivider
import com.example.openfin.ui.components.OpenFinIconButton
import com.example.openfin.ui.components.SectionLabel
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingRow(
    icon: String,
    title: String,
    modifier: Modifier = Modifier,
    sub: String? = null,
    tone: String = "secondary",
    onClick: (() -> Unit)? = null,
    last: Boolean = false,
    trailing: @Composable () -> Unit = {},
) {
    val cs = MaterialTheme.colorScheme
    val t = toneColors(tone)
    Column {
        Row(
            (if (onClick != null) modifier.clickable(onClick = onClick) else modifier)
                .fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(t.container), contentAlignment = Alignment.Center) {
                AppIcon(icon, size = 22.dp, tint = t.onContainer)
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, color = cs.onSurface)
                if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }
            trailing()
        }
        if (!last) OpenFinDivider(startInset = 72.dp, alpha = 0.5f)
    }
}

@Composable
private fun chevron() = AppIcon("chevron_right", size = 24.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
private fun checkSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    Switch(
        checked = checked, onCheckedChange = onChange,
        thumbContent = if (checked) {
            { AppIcon("check", size = SwitchDefaults.IconSize, tint = MaterialTheme.colorScheme.onPrimaryContainer) }
        } else null,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    dark: Boolean,
    setDark: (Boolean) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onSnack: (String) -> Unit,
    vm: AccountViewModel = koinViewModel(),
) {
    val cs = MaterialTheme.colorScheme
    val state by vm.state.collectAsStateWithLifecycle()
    var sms by remember { mutableStateOf(true) }
    var proactive by remember { mutableStateOf(true) }
    var notif by remember { mutableStateOf(true) }
    var biometric by remember { mutableStateOf(true) }
    var showAddAccount by remember { mutableStateOf(false) }

    val user = state.user
    val name = user?.userName ?: "—"
    val email = user?.email ?: ""
    val initials = user?.initials ?: "··"

    Column(Modifier.fillMaxSize().background(cs.surface).systemBarsPadding()) {
        TopAppBar(
            title = { Text("Account", style = MaterialTheme.typography.titleLarge) },
            navigationIcon = { OpenFinIconButton("arrow_back", onClick = onBack, tint = cs.onSurface) },
            windowInsets = WindowInsets(0, 0, 0, 0),
            colors = TopAppBarDefaults.topAppBarColors(containerColor = cs.surface, titleContentColor = cs.onSurface),
        )
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            // profile
            Column(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Avatar(initials, size = 88.dp)
                Spacer(Modifier.height(14.dp))
                Text(name, style = MaterialTheme.typography.headlineSmall, color = cs.onSurface)
                Text(email, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                Spacer(Modifier.height(14.dp))
                OpenFinButton("Edit profile", onClick = { onSnack("Edit profile — coming soon") }, variant = BtnVariant.Tonal, size = "s", leadingIcon = "edit")
            }

            // connected accounts (real)
            SectionLabel("Connected accounts", action = "Add bank", onAction = { showAddAccount = true })
            Card {
                val accounts = state.accounts
                if (accounts.isEmpty()) {
                    Text(
                        if (state.loading) "Loading accounts…" else "No accounts yet — tap “Add bank”.",
                        style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                } else {
                    accounts.forEachIndexed { i, a ->
                        Column {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).heightIn(min = 60.dp),
                                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(cs.surfaceContainerHighest), contentAlignment = Alignment.Center) {
                                    AppIcon("account_balance", size = 22.dp, tint = cs.onSurfaceVariant)
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(a.label, style = MaterialTheme.typography.bodyLarge, color = cs.onSurface)
                                    Text(a.type, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                                }
                                Text(egp(a.balance), style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                            }
                            if (i < accounts.size - 1) OpenFinDivider(startInset = 72.dp, alpha = 0.5f)
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))

            // SMS tracking (on-device feature — not backend-backed yet)
            SectionLabel("SMS tracking")
            Card {
                SettingRow("forum", "SMS monitoring", tone = "primary",
                    sub = if (sms) "Active · reads bank SMS on this device" else "Paused — no new transactions",
                    trailing = { checkSwitch(sms) { sms = it; onSnack(if (it) "SMS monitoring resumed" else "SMS monitoring paused") } })
                SettingRow("rule", "Sender rules", tone = "tertiary", sub = "Which senders OpenFin reads", last = true,
                    onClick = { onSnack("Configure trusted SMS senders") }, trailing = { chevron() })
            }
            Spacer(Modifier.height(20.dp))

            // Fin AI
            SectionLabel("Fin AI")
            Card {
                SettingRow("auto_awesome", "Proactive insights", tone = "primary", sub = "Let Fin nudge you about spending",
                    trailing = { checkSwitch(proactive) { proactive = it } })
                SettingRow("notifications", "Insight notifications", tone = "pop", sub = "Bills, overspending, new charges",
                    trailing = { checkSwitch(notif) { notif = it } })
                SettingRow("psychology", "Personalization", tone = "tertiary", sub = "What Fin knows about your goals", last = true,
                    onClick = { onSnack("Fin learns from your spending patterns") }, trailing = { chevron() })
            }
            Spacer(Modifier.height(20.dp))

            // Preferences
            SectionLabel("Preferences")
            Card {
                SettingRow(if (dark) "dark_mode" else "light_mode", "Dark theme", tone = "secondary", sub = if (dark) "On" else "Off",
                    trailing = { checkSwitch(dark) { setDark(it) } })
                SettingRow("fingerprint", "Biometric unlock", tone = "secondary", sub = "Use fingerprint to open OpenFin",
                    trailing = { checkSwitch(biometric) { biometric = it } })
                SettingRow("payments", "Currency", tone = "secondary", sub = user?.currency ?: "EGP", last = true,
                    onClick = { onSnack("${user?.currency ?: "EGP"} selected") }, trailing = { chevron() })
            }
            Spacer(Modifier.height(20.dp))

            OpenFinButton("Log out", onClick = onLogout, variant = BtnVariant.Outlined, tone = "error", leadingIcon = "logout", fullWidth = true)
            Spacer(Modifier.height(16.dp))
            Text(
                "OpenFin v1.0" + (user?.memberSince?.let { " · Member since $it" } ?: ""),
                style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            )
        }
    }

    if (showAddAccount) {
        AddAccountDialog(
            onDismiss = { showAddAccount = false },
            onAdd = { accountName, type ->
                vm.addAccount(accountName, type)
                showAddAccount = false
                onSnack("Adding $accountName…")
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddAccountDialog(onDismiss: () -> Unit, onAdd: (String, String) -> Unit) {
    val types = listOf("wallet", "checking", "saving", "credit", "investment", "loan")
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("checking") }
    val cs = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add account") },
        text = {
            Column {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Account name (min 4)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    types.forEach { t ->
                        val selected = t == type
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) cs.primaryContainer else cs.surfaceContainerHighest)
                                .border(1.dp, if (selected) cs.primary else cs.outlineVariant, RoundedCornerShape(50))
                                .clickable { type = t }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Text(t.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelLarge,
                                color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (name.trim().length >= 4) onAdd(name.trim(), type) }) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(MaterialTheme.colorScheme.surfaceContainerLow)) { content() }
}
