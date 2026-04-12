package com.sach.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sach.app.data.model.GigPlatform
import com.sach.app.ui.components.SachButton
import com.sach.app.ui.components.SachTextField
import com.sach.app.ui.components.SachToggle
import com.sach.app.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupScreen(
    onProfileSaved: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    var fullName by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf(GigPlatform.SWIGGY) }
    var city by remember { mutableStateOf("") }
    var whatsAppOptIn by remember { mutableStateOf(true) }
    var platformDropdownExpanded by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    LaunchedEffect(uiState.profileSaved) {
        if (uiState.profileSaved) {
            viewModel.resetNavigationFlags()
            onProfileSaved()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.surface)
                .verticalScroll(rememberScrollState())
                .systemBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 100.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "Complete Your Profile",
                style = MaterialTheme.typography.headlineLarge,
                color = colors.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Help us personalize SACH for you.",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = colors.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(32.dp))

            // ── Avatar placeholder ──
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceContainerHigh)
                    .clickable { /* TODO: Image picker */ },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.CameraAlt,
                    contentDescription = "Add photo",
                    tint = colors.outline,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Add Photo",
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary,
            )

            Spacer(modifier = Modifier.height(32.dp))

            // ── Full Name ──
            SachTextField(
                value = fullName,
                onValueChange = { fullName = it },
                placeholder = "Full Name",
                label = "Personal Info",
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ── Platform Picker ──
            ExposedDropdownMenuBox(
                expanded = platformDropdownExpanded,
                onExpandedChange = { platformDropdownExpanded = it },
            ) {
                SachTextField(
                    value = selectedPlatform.displayName,
                    onValueChange = {},
                    placeholder = "Select Platform",
                    label = "Primary Gig Platform",
                    modifier = Modifier.menuAnchor(),
                )
                ExposedDropdownMenu(
                    expanded = platformDropdownExpanded,
                    onDismissRequest = { platformDropdownExpanded = false },
                ) {
                    GigPlatform.entries.forEach { platform ->
                        DropdownMenuItem(
                            text = { Text(platform.displayName) },
                            onClick = {
                                selectedPlatform = platform
                                platformDropdownExpanded = false
                            },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── City ──
            SachTextField(
                value = city,
                onValueChange = { city = it },
                placeholder = "City",
                label = "Location",
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── WhatsApp toggle ──
            com.sach.app.ui.components.SachCard(elevated = false) {
                SachToggle(
                    label = "WhatsApp Updates",
                    subtitle = "Receive case alerts and updates via WhatsApp",
                    checked = whatsAppOptIn,
                    onCheckedChange = { whatsAppOptIn = it },
                    modifier = Modifier.padding(0.dp),
                )
            }
        }

        // ── Sticky bottom CTA ──
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = colors.surface,
            shadowElevation = 8.dp,
        ) {
            Box(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            ) {
                SachButton(
                    text = "Save & Continue",
                    onClick = {
                        viewModel.saveProfile(fullName, selectedPlatform, city, whatsAppOptIn)
                    },
                    loading = uiState.isLoading,
                )
            }
        }
    }
}
