package com.example.openfin.ui.assistant

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.openfin.data.CHAT_SUGGESTIONS
import com.example.openfin.data.ChatMsg
import com.example.openfin.feature.assistant.ui.AssistantViewModel
import com.example.openfin.theme.AppIcon
import com.example.openfin.theme.openFin
import com.example.openfin.ui.components.OpenFinIconButton
import org.koin.androidx.compose.koinViewModel

@Composable
fun AssistantScreen(contentPadding: PaddingValues) {
    val cs = MaterialTheme.colorScheme
    val ext = MaterialTheme.openFin
    val vm: AssistantViewModel = koinViewModel()
    val msgs by vm.messages.collectAsStateWithLifecycle()
    val typing by vm.typing.collectAsStateWithLifecycle()
    var input by remember { mutableStateOf("") }
    val scroll = rememberScrollState()

    LaunchedEffect(msgs.size, typing) { scroll.animateScrollTo(scroll.maxValue) }

    fun send(text: String) {
        if (text.isBlank()) return
        vm.send(text)
        input = ""
    }

    Column(Modifier.fillMaxSize().background(cs.surface).padding(top = contentPadding.calculateTopPadding())) {
        // header
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(cs.primary), contentAlignment = Alignment.Center) {
                AppIcon("auto_awesome", size = 22.dp, filled = true, tint = cs.onPrimary)
                Box(Modifier.align(Alignment.BottomEnd).size(11.dp).clip(CircleShape).background(cs.surface), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(ext.positive))
                }
            }
            Column(Modifier.weight(1f)) {
                Text("Fin", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    AppIcon("sms", size = 13.dp, tint = cs.onSurfaceVariant)
                    Text("Reading your SMS · live", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
            }
            OpenFinIconButton("more_vert", onClick = {})
        }
        com.example.openfin.ui.components.OpenFinDivider(alpha = 1f)

        // messages
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            msgs.forEach { m ->
                if (m.role == "ai") AiBubble(m) else UserBubble(m.text)
            }
            if (typing) Typing()
            if (msgs.size <= 1) {
                Spacer(Modifier.height(8.dp))
                Text("TRY ASKING", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant, modifier = Modifier.padding(vertical = 6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CHAT_SUGGESTIONS.forEach { s ->
                        Row(
                            Modifier.clip(RoundedCornerShape(18.dp)).background(cs.surfaceContainer).border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp)).clickable { send(s) }.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AppIcon("auto_awesome", size = 16.dp, tint = cs.primary)
                            Text(s, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface)
                        }
                    }
                }
            }
        }

        // input bar — clears the nav bar when idle, the keyboard when open (max of the two, not the sum)
        val navBottom = contentPadding.calculateBottomPadding()
        Column(
            Modifier.fillMaxWidth().background(cs.surface)
                .padding(bottom = navBottom)
                .consumeWindowInsets(PaddingValues(bottom = navBottom))
                .imePadding(),
        ) {
            com.example.openfin.ui.components.OpenFinDivider(alpha = 1f)
            Row(
                Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    Modifier.weight(1f).clip(RoundedCornerShape(28.dp)).background(cs.surfaceContainerHigh).padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AppIcon("add", size = 22.dp, tint = cs.onSurfaceVariant)
                    Box(Modifier.weight(1f)) {
                        if (input.isEmpty()) Text("Ask Fin about your money…", style = MaterialTheme.typography.bodyLarge, color = cs.onSurfaceVariant)
                        BasicTextField(
                            value = input, onValueChange = { input = it },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = cs.onSurface),
                            cursorBrush = SolidColor(cs.primary),
                        )
                    }
                    if (input.isNotBlank()) {
                        Box(Modifier.size(44.dp).clip(CircleShape).background(cs.primary).clickable { send(input) }, contentAlignment = Alignment.Center) {
                            AppIcon("send", size = 22.dp, tint = cs.onPrimary)
                        }
                    } else {
                        OpenFinIconButton("mic", onClick = {})
                    }
                }
            }
        }
    }
}

@Composable
private fun AiBubble(m: ChatMsg) {
    val cs = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(30.dp).clip(CircleShape).background(cs.primary), contentAlignment = Alignment.Center) {
            AppIcon("auto_awesome", size = 16.dp, filled = true, tint = cs.onPrimary)
        }
        Column(Modifier.widthIn(max = 280.dp)) {
            Column(Modifier.clip(RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp)).background(cs.surfaceContainerHigh).padding(horizontal = 14.dp, vertical = 12.dp)) {
                Text(m.text, style = MaterialTheme.typography.bodyLarge, color = cs.onSurface)
                if (m.bullets.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        m.bullets.forEach { b ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AppIcon("chevron_right", size = 18.dp, tint = cs.primary)
                                Text(b, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface)
                            }
                        }
                    }
                }
                if (m.note != null) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppIcon("lightbulb", size = 16.dp, filled = true, tint = cs.primary)
                        Text(m.note, style = MaterialTheme.typography.labelLarge, color = cs.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun UserBubble(text: String) {
    val cs = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), horizontalArrangement = Arrangement.End) {
        Box(Modifier.widthIn(max = 280.dp).clip(RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp)).background(cs.primary).padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(text, style = MaterialTheme.typography.bodyLarge, color = cs.onPrimary)
        }
    }
}

@Composable
private fun Typing() {
    val cs = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(30.dp).clip(CircleShape).background(cs.primary), contentAlignment = Alignment.Center) {
            AppIcon("auto_awesome", size = 16.dp, filled = true, tint = cs.onPrimary)
        }
        Row(Modifier.clip(RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp)).background(cs.surfaceContainerHigh).padding(horizontal = 16.dp, vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            val tr = rememberInfiniteTransition(label = "typing")
            (0..2).forEach { i ->
                val a by tr.animateFloat(0.3f, 1f, infiniteRepeatable(tween(500, delayMillis = i * 150), RepeatMode.Reverse), label = "dot$i")
                Box(Modifier.size(8.dp).clip(CircleShape).background(cs.onSurfaceVariant.copy(alpha = a)))
            }
        }
    }
}
