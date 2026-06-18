package com.example.openfin.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.openfin.feature.auth.ui.AuthStep
import com.example.openfin.feature.auth.ui.AuthViewModel
import com.example.openfin.feature.auth.ui.OtpScreen
import com.example.openfin.theme.AppIcon
import com.example.openfin.ui.components.Logo
import com.example.openfin.ui.components.OpenFinButton
import org.koin.androidx.compose.koinViewModel

@Composable
fun AuthScreen(vm: AuthViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()

    if (state.step == AuthStep.Otp) {
        OtpScreen(
            email = state.pendingEmail.orEmpty(),
            loading = state.loading,
            onConfirm = vm::confirmOtp,
            onBack = vm::backToForm,
        )
        return
    }

    var signup by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var showPw by remember { mutableStateOf(false) }
    var googleNote by remember { mutableStateOf<String?>(null) }
    val cs = MaterialTheme.colorScheme
    val loading = state.loading

    Column(
        Modifier
            .fillMaxSize()
            .background(cs.surface)
            .systemBarsPadding()
            .imePadding(),
    ) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 28.dp, end = 28.dp, top = 28.dp, bottom = 16.dp),
        ) {
            Logo(size = 36.dp)
            Spacer(Modifier.height(36.dp))
            Text(
                if (signup) "Create your\naccount" else "Welcome\nback",
                style = MaterialTheme.typography.headlineLarge, color = cs.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (signup) "A clearer view of your money in 2 minutes." else "Log in to pick up where you left off.",
                style = MaterialTheme.typography.bodyLarge, color = cs.onSurfaceVariant,
            )

            val banner = state.error ?: googleNote ?: state.info
            if (banner != null) {
                Spacer(Modifier.height(16.dp))
                Text(
                    banner,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (state.error != null) cs.error else cs.primary,
                )
            }

            Spacer(Modifier.height(28.dp))

            // Continue with Google (real Credential Manager flow is wired in a later pass)
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(CircleShape)
                    .border(1.dp, cs.outlineVariant, CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                        onClick = { googleNote = "Google sign-in isn't set up yet — use email for now." },
                    ),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GoogleG()
                Spacer(Modifier.size(12.dp))
                Text("Continue with Google", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium), color = cs.onSurface)
            }

            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f).height(1.dp).background(cs.outlineVariant))
                Text("  or use email  ", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                Box(Modifier.weight(1f).height(1.dp).background(cs.outlineVariant))
            }
            Spacer(Modifier.height(20.dp))

            if (signup) {
                AuthField(name, { name = it; vm.clearMessages() }, "Full name", "person")
                Spacer(Modifier.height(16.dp))
            }
            AuthField(email, { email = it; vm.clearMessages() }, "Email", "mail", keyboardType = KeyboardType.Email)
            Spacer(Modifier.height(16.dp))
            if (signup) {
                AuthField(phone, { phone = it; vm.clearMessages() }, "Phone (01XXXXXXXXX)", "call", keyboardType = KeyboardType.Phone)
                Spacer(Modifier.height(16.dp))
            }
            AuthField(
                pw, { pw = it; vm.clearMessages() }, "Password", "lock",
                keyboardType = KeyboardType.Password,
                visual = if (showPw) VisualTransformation.None else PasswordVisualTransformation(),
                trailing = if (showPw) "visibility_off" else "visibility",
                onTrailing = { showPw = !showPw },
            )

            if (!signup) {
                Text(
                    "Forgot password?",
                    style = MaterialTheme.typography.labelLarge, color = cs.primary,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = 4.dp)
                        .clip(CircleShape)
                        .clickable { if (!loading) vm.forgotPassword(email) }
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                )
            }

            Spacer(Modifier.height(if (signup) 24.dp else 12.dp))
            OpenFinButton(
                text = if (loading) "Just a sec…" else if (signup) "Create account" else "Log in",
                onClick = {
                    if (loading) return@OpenFinButton
                    googleNote = null
                    if (signup) vm.register(name, email, pw, phone) else vm.login(email, pw)
                },
                fullWidth = true, size = "l",
                leadingIcon = if (loading) null else if (signup) "person_add" else "login",
            )
            if (signup) {
                Spacer(Modifier.height(16.dp))
                Text(
                    "By continuing you agree to our Terms & Privacy Policy.",
                    style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(start = 28.dp, end = 28.dp, top = 12.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (signup) "Already have an account?" else "New to OpenFin?",
                style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant,
            )
            Spacer(Modifier.size(4.dp))
            Text(
                if (signup) "Log in" else "Create account",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = cs.primary,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { signup = !signup; googleNote = null; vm.clearMessages() }
                    .padding(horizontal = 4.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun AuthField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    leading: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    visual: VisualTransformation = VisualTransformation.None,
    trailing: String? = null,
    onTrailing: (() -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        leadingIcon = { AppIcon(leading, size = 22.dp) },
        trailingIcon = if (trailing != null) {
            { AppIcon(trailing, size = 22.dp, modifier = Modifier.clip(CircleShape).clickable { onTrailing?.invoke() }) }
        } else null,
        visualTransformation = visual,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = cs.primary,
            focusedLabelColor = cs.primary,
            focusedLeadingIconColor = cs.primary,
            unfocusedLeadingIconColor = cs.onSurfaceVariant,
            cursorColor = cs.primary,
        ),
    )
}

@Composable
private fun GoogleG() {
    val cs = MaterialTheme.colorScheme
    Box(
        Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(
                Brush.sweepGradient(
                    listOf(
                        Color(0xFFEA4335), Color(0xFFEA4335),
                        Color(0xFFFBBC05), Color(0xFFFBBC05),
                        Color(0xFF34A853), Color(0xFF34A853),
                        Color(0xFF4285F4), Color(0xFF4285F4),
                        Color(0xFFEA4335),
                    )
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(cs.surface))
    }
}
