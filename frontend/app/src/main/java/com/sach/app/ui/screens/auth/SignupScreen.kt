package com.sach.app.ui.screens.auth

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sach.app.ui.components.SachButton
import com.sach.app.ui.components.SachTextField
import com.sach.app.ui.i18n.tr
import com.sach.app.ui.theme.ManropeFontFamily
import com.sach.app.viewmodel.AuthViewModel

@Composable
fun SignupScreen(
    onNavigateToLogin: () -> Unit,
    onSignupSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    var fullName by remember { mutableStateOf("") }
    var emailOrPhone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val colors = MaterialTheme.colorScheme

    LaunchedEffect(uiState.signupSuccess) {
        if (uiState.signupSuccess) {
            viewModel.resetNavigationFlags()
            onSignupSuccess()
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

        // ── Logo ──
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .blur(28.dp)
                    .background(colors.primary.copy(alpha = 0.08f), RoundedCornerShape(50))
            )
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .rotate(3f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "S",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = colors.primary,
                    modifier = Modifier.rotate(-3f),
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = tr("Create Your Account"),
            style = MaterialTheme.typography.headlineLarge,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = tr("Join thousands of gig workers\nprotecting their rights."),
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(40.dp))

        // ── Input fields ──
        SachTextField(
            value = fullName,
            onValueChange = { fullName = it },
            placeholder = tr("Full Name"),
            label = tr("Your Details"),
        )
        Spacer(modifier = Modifier.height(12.dp))
        SachTextField(
            value = emailOrPhone,
            onValueChange = { emailOrPhone = it },
            placeholder = tr("Phone or Email"),
        )
        Spacer(modifier = Modifier.height(12.dp))
        SachTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = tr("Password"),
            isPassword = true,
        )

        if (uiState.error != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = uiState.error!!, style = MaterialTheme.typography.bodySmall, color = colors.error)
        }

        Spacer(modifier = Modifier.height(28.dp))

        SachButton(
            text = tr("Sign Up"),
            onClick = { viewModel.signup(fullName, emailOrPhone, password) },
            loading = uiState.isLoading,
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onNavigateToLogin) {
            Text(
                text = tr("Already have an account? Sign in"),
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary,
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
