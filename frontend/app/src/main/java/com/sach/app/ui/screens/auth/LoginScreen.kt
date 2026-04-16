package com.sach.app.ui.screens.auth

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sach.app.ui.components.ButtonVariant
import com.sach.app.ui.components.SachButton
import com.sach.app.ui.components.SachTextField
import com.sach.app.ui.i18n.tr
import com.sach.app.ui.theme.ManropeFontFamily
import com.sach.app.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    onNavigateToSignup: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onLoginSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    var emailOrPhone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val colors = MaterialTheme.colorScheme

    // Navigate on success
    LaunchedEffect(uiState.loginSuccess) {
        if (uiState.loginSuccess) {
            viewModel.resetNavigationFlags()
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface)
            .verticalScroll(rememberScrollState())
            .systemBarsPadding()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(64.dp))

        // ── Logo: Rotated "S" with glow ──
        Box(contentAlignment = Alignment.Center) {
            // Glow
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .blur(32.dp)
                    .background(
                        color = colors.primary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(50),
                    )
            )
            // Logo box
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .rotate(3f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "S",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 36.sp,
                    ),
                    color = colors.primary,
                    modifier = Modifier.rotate(-3f),
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // ── Welcome Text ──
        Text(
            text = tr("Welcome to SACH"),
            style = MaterialTheme.typography.headlineLarge,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = tr("Empowering India's gig workers\nwith legal support."),
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
        )

        Spacer(modifier = Modifier.height(48.dp))

        // ── Input Fields ──
        SachTextField(
            value = emailOrPhone,
            onValueChange = { emailOrPhone = it },
            placeholder = tr("Phone or Email"),
            label = tr("Account Details"),
        )

        Spacer(modifier = Modifier.height(12.dp))

        SachTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = tr("Password"),
            isPassword = true,
        )

        // Error message
        if (uiState.error != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = uiState.error!!,
                style = MaterialTheme.typography.bodySmall,
                color = colors.error,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Primary CTA ──
        SachButton(
            text = tr("Continue"),
            onClick = { viewModel.login(emailOrPhone, password) },
            loading = uiState.isLoading,
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ── Secondary links ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextButton(onClick = onNavigateToSignup) {
                Text(
                    text = tr("Create an account"),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primary,
                )
            }
            TextButton(onClick = onNavigateToForgotPassword) {
                Text(
                    text = tr("Forgot password?"),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.outline,
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // ── Social login divider ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = colors.surfaceContainerHigh)
            Text(
                text = tr("  OR CONNECT VIA  "),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                color = colors.outline,
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = colors.surfaceContainerHigh)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Social buttons ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SachButton(
                text = tr("Google"),
                onClick = { /* TODO: Google Sign-In */ },
                variant = ButtonVariant.Secondary,
                modifier = Modifier.weight(1f),
            )
            SachButton(
                text = tr("Apple"),
                onClick = { /* TODO: Apple Sign-In */ },
                variant = ButtonVariant.Secondary,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Terms footer ──
        Text(
            text = tr("By continuing, you agree to SACH's Terms of Service and Privacy Policy."),
            style = MaterialTheme.typography.bodySmall,
            color = colors.outlineVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}
