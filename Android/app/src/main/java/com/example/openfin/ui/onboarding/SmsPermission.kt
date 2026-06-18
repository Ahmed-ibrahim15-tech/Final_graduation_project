package com.example.openfin.ui.onboarding

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.openfin.data.TX
import com.example.openfin.data.Tx
import com.example.openfin.data.egp
import com.example.openfin.feature.sms.work.SmsBackfillWorker
import com.example.openfin.theme.AppIcon
import com.example.openfin.theme.openFin
import com.example.openfin.ui.components.OpenFinButton
import com.example.openfin.ui.components.OpenFinIconButton
import com.example.openfin.ui.components.Ring
import kotlinx.coroutines.delay

private data class PermRow(val icon: String, val title: String, val body: String)

private val PERM_ROWS = listOf(
    PermRow("bolt", "Instant transactions", "Every bank alert becomes a clean, categorized entry the moment it arrives."),
    PermRow("phonelink_lock", "Processed on your device", "Messages are parsed locally. We only keep the amount, merchant and category."),
    PermRow("filter_alt", "Only bank & wallet senders", "OpenFin ignores personal texts — it reads CIB, NBE, Vodafone Cash and the like."),
)

@Composable
fun SmsPermission(onAllow: () -> Unit, onBack: () -> Unit) {
    var scanning by remember { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current

    // Real Android runtime permission request for RECEIVE_SMS (+ READ_SMS for the inbox backfill).
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val granted = result[Manifest.permission.RECEIVE_SMS] == true
        if (granted) {
            // One-time backfill of existing bank SMS; new ones arrive live via SmsReceiver.
            WorkManager.getInstance(context).enqueueUniqueWork(
                "sms_backfill",
                ExistingWorkPolicy.KEEP,
                OneTimeWorkRequestBuilder<SmsBackfillWorker>()
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                    .build(),
            )
        }
        scanning = true // proceed regardless; the app still works with manual entry if denied
    }

    if (scanning) {
        SmsScanning(onDone = onAllow)
        return
    }

    Box(Modifier.fillMaxSize().background(cs.surface).systemBarsPadding()) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.padding(start = 8.dp, top = 8.dp)) {
                OpenFinIconButton("arrow_back", onClick = onBack, tint = cs.onSurface)
            }

            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 28.dp, end = 28.dp, top = 8.dp, bottom = 24.dp),
            ) {
                Box(
                    Modifier.size(80.dp).clip(RoundedCornerShape(24.dp)).background(cs.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) { AppIcon("forum", size = 42.dp, filled = true, tint = cs.onPrimaryContainer) }
                Spacer(Modifier.height(24.dp))
                Text("Let OpenFin read your bank SMS", style = MaterialTheme.typography.headlineMedium, color = cs.onSurface)
                Spacer(Modifier.height(12.dp))
                Text(
                    "This is how OpenFin builds your transactions automatically — no bank login required.",
                    style = MaterialTheme.typography.bodyLarge, color = cs.onSurfaceVariant,
                )
                Spacer(Modifier.height(20.dp))
                PERM_ROWS.forEach { r ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(
                            Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(cs.secondaryContainer),
                            contentAlignment = Alignment.Center,
                        ) { AppIcon(r.icon, size = 22.dp, tint = cs.onSecondaryContainer) }
                        Column(Modifier.weight(1f)) {
                            Text(r.title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                            Spacer(Modifier.height(2.dp))
                            Text(r.body, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                        }
                    }
                }
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .background(cs.surface)
                    .padding(start = 28.dp, end = 28.dp, top = 12.dp, bottom = 28.dp),
            ) {
                OpenFinButton(
                    "Allow SMS access",
                    onClick = { launcher.launch(arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS)) },
                    fullWidth = true, size = "l", leadingIcon = "check_circle",
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Not now",
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .clickable(onClick = onAllow)
                        .padding(12.dp),
                )
            }
        }
    }
}

@Composable
private fun SmsScanning(onDone: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val ext = MaterialTheme.openFin
    val found = remember { mutableStateListOf<Tx>() }

    LaunchedEffect(Unit) {
        val items = TX.take(5)
        items.forEachIndexed { i, tx ->
            delay(if (i == 0) 300 else 320)
            found.add(tx)
        }
        delay(700)
        onDone()
    }

    Column(
        Modifier.fillMaxSize().background(cs.surface).systemBarsPadding().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Ring(value = found.size * 20f, size = 96.dp, stroke = 8.dp) {
            AppIcon("forum", size = 40.dp, filled = true, tint = cs.primary)
        }
        Spacer(Modifier.height(24.dp))
        Text("Reading your messages…", style = MaterialTheme.typography.headlineSmall, color = cs.onSurface, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text("Found ${found.size} transactions so far", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))
        Column(Modifier.widthIn(max = 340.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            found.forEach { tx ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(cs.surfaceContainer).padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AppIcon("check_circle", size = 20.dp, filled = true, tint = cs.primary)
                    Text(tx.merchant, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface, modifier = Modifier.weight(1f))
                    Text(
                        egp(tx.amount, sign = true),
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        color = if (tx.amount > 0) cs.primary else cs.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
