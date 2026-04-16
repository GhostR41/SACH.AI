package com.sach.app.ui.screens.auth

import android.Manifest
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sach.app.data.model.GigPlatform
import com.sach.app.ui.components.SachButton
import com.sach.app.ui.components.SachTextField
import com.sach.app.ui.components.SachToggle
import com.sach.app.ui.i18n.tr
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
    var avatarBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val colors = MaterialTheme.colorScheme

    val cameraPreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        avatarBitmap = bitmap
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraPreviewLauncher.launch(null)
        }
    }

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
                text = tr("Complete Your Profile"),
                style = MaterialTheme.typography.headlineLarge,
                color = colors.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tr("Help us personalize SACH for you."),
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
                    .clickable {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (avatarBitmap != null) {
                    Image(
                        bitmap = avatarBitmap!!.asImageBitmap(),
                        contentDescription = "Profile photo",
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = "Add photo",
                        tint = colors.outline,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tr("Add Photo"),
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary,
            )

            Spacer(modifier = Modifier.height(32.dp))

            // ── Full Name ──
            SachTextField(
                value = fullName,
                onValueChange = { fullName = it },
                placeholder = tr("Full Name"),
                label = tr("Personal Info"),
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
                    placeholder = tr("Select Platform"),
                    label = tr("Primary Gig Platform"),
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
                placeholder = tr("City"),
                label = tr("Location"),
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── WhatsApp toggle ──
            com.sach.app.ui.components.SachCard(elevated = false) {
                SachToggle(
                    label = tr("WhatsApp Updates"),
                    subtitle = tr("Receive case alerts and updates via WhatsApp"),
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
                    text = tr("Save & Continue"),
                    onClick = {
                        viewModel.saveProfile(fullName, selectedPlatform, city, whatsAppOptIn)
                    },
                    loading = uiState.isLoading,
                )
            }
        }
    }
}
