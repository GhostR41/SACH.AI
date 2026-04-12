package com.sach.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sach.app.ui.components.SachButton
import com.sach.app.ui.components.SachTextField
import com.sach.app.viewmodel.AuthViewModel

@Composable
fun ForgotPasswordScreen(
    onNavigateBack: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    var emailOrPhone by remember { mutableStateOf("") }
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface)
            .verticalScroll(rememberScrollState())
            .systemBarsPadding()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // ── Back button ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = colors.onSurface)
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "Forgot Password?",
            style = MaterialTheme.typography.headlineLarge,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Enter your registered phone number or email. We'll send you a link to reset your password.",
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        )

        Spacer(modifier = Modifier.height(40.dp))

        SachTextField(
            value = emailOrPhone,
            onValueChange = { emailOrPhone = it },
            placeholder = "Phone or Email",
            label = "Recovery Details",
        )

        if (uiState.resetSent) {
            Spacer(modifier = Modifier.height(16.dp))
            SachCard(
                modifier = Modifier.fillMaxWidth(),
                elevated = false,
            ) {
                Text(
                    text = "✓ Reset link sent! Check your email or SMS.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primary,
                )
            }
        }

        if (uiState.error != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = uiState.error!!, style = MaterialTheme.typography.bodySmall, color = colors.error)
        }

        Spacer(modifier = Modifier.height(28.dp))

        SachButton(
            text = "Send Reset Link",
            onClick = { viewModel.forgotPassword(emailOrPhone) },
            loading = uiState.isLoading,
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onNavigateBack) {
            Text(
                text = "Back to Login",
                style = MaterialTheme.typography.labelLarge,
                color = colors.outline,
            )
        }
    }
}

// Inline use of SachCard for the success message
@Composable
private fun SachCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    com.sach.app.ui.components.SachCard(
        modifier = modifier,
        elevated = elevated,
        content = content,
    )
}
