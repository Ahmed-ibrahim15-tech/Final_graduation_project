package com.example.openfin.feature.auth.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.openfin.theme.AppIcon
import com.example.openfin.ui.components.OpenFinButton

/** 5-digit email-confirmation step shown after signup. */
@Composable
fun OtpScreen(
    email: String,
    loading: Boolean,
    onConfirm: (String) -> Unit,
    onBack: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    var code by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .background(cs.surface)
            .systemBarsPadding()
            .imePadding()
            .padding(28.dp),
    ) {
        AppIcon("mark_email_read", size = 40.dp)
        Spacer(Modifier.height(28.dp))
        Text("Confirm your\nemail", style = MaterialTheme.typography.headlineLarge, color = cs.onSurface)
        Spacer(Modifier.height(8.dp))
        Text(
            "Enter the 5-digit code we sent to $email.",
            style = MaterialTheme.typography.bodyLarge, color = cs.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))

        OutlinedTextField(
            value = code,
            onValueChange = { if (it.length <= 5 && it.all(Char::isDigit)) code = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Verification code") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            leadingIcon = { AppIcon("password", size = 22.dp) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = cs.primary,
                focusedLabelColor = cs.primary,
                focusedLeadingIconColor = cs.primary,
                cursorColor = cs.primary,
            ),
        )

        Spacer(Modifier.height(24.dp))
        OpenFinButton(
            text = if (loading) "Verifying…" else "Confirm & continue",
            onClick = { onConfirm(code) },
            fullWidth = true, size = "l",
            leadingIcon = if (loading) null else "check_circle",
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Wrong email? Go back",
            style = MaterialTheme.typography.labelLarge, color = cs.primary,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clip(CircleShape)
                .clickable(onClick = onBack)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        )
    }
    BackHandler(onBack = onBack)
}
