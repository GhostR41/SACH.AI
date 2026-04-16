package com.sach.app.ui.screens.documents

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.platform.LocalContext
import com.sach.app.data.model.GigPlatform
import com.sach.app.ui.components.*
import com.sach.app.viewmodel.EvidenceInputViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EvidenceInputScreen(
    onNavigateBack: () -> Unit,
    prefilledCaseId: String? = null,
    viewModel: EvidenceInputViewModel = hiltViewModel(),
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsState()
    var selectedType by remember { mutableStateOf("Screenshot") }
    var selectedPlatform by remember { mutableStateOf<GigPlatform?>(null) }
    var platformMenuExpanded by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf("") }
    var linkedCase by remember { mutableStateOf("") }
    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var selectedFileName by remember { mutableStateOf<String?>(null) }

    // File picker launcher (Bug 3 fix)
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedFileUri = uri
        selectedFileName = uri?.lastPathSegment?.substringAfterLast('/') ?: "Selected file"
    }

    LaunchedEffect(prefilledCaseId) {
        if (!prefilledCaseId.isNullOrBlank()) {
            linkedCase = prefilledCaseId
        }
    }

    LaunchedEffect(uiState.uploadMessage, uiState.uploadError) {
        if (uiState.uploadMessage != null || uiState.uploadError != null) {
            // Message cleared by user action on next upload.
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface),
    ) {
        SachTopAppBar(
            title = "Add Evidence",
            showBackButton = true,
            onBackClick = onNavigateBack,
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ── Evidence Type Selector ──
            item {
                Text(
                    "Evidence Type",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("Screenshot", "Document", "Email", "Other").forEach { type ->
                        PlatformFilterChip(
                            label = type,
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                        )
                    }
                }
            }

            // ── Upload Area (Bug 3 fix: wired to file picker) ──
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 2.dp,
                            color = if (selectedFileUri != null) colors.primary.copy(alpha = 0.5f)
                                    else colors.outlineVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(16.dp),
                        )
                        .background(
                            if (selectedFileUri != null) colors.primaryContainer.copy(alpha = 0.3f)
                            else colors.surfaceContainerLow
                        )
                        .clickable {
                            // Launch system file picker
                            val mimeType = when (selectedType) {
                                "Screenshot" -> "image/*"
                                "Document" -> "application/pdf"
                                "Email" -> "*/*"
                                else -> "*/*"
                            }
                            filePickerLauncher.launch(mimeType)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (selectedFileUri != null) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                null,
                                tint = colors.primary,
                                modifier = Modifier.size(48.dp),
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                selectedFileName ?: "File selected",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Tap to change file",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        } else {
                            Icon(
                                Icons.Filled.CloudUpload,
                                null,
                                tint = colors.primary,
                                modifier = Modifier.size(48.dp),
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "Tap to upload or drag files here",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "PNG, JPG, PDF up to 10MB",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.outline,
                            )
                        }
                    }
                }
            }

            // ── Platform Selector (Bug 2 fix: dropdown instead of TextField) ──
            item {
                Text(
                    "Related Platform",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                ExposedDropdownMenuBox(
                    expanded = platformMenuExpanded,
                    onExpandedChange = { platformMenuExpanded = !platformMenuExpanded },
                ) {
                    OutlinedTextField(
                        value = selectedPlatform?.displayName ?: "",
                        onValueChange = {},
                        readOnly = true,
                        placeholder = {
                            Text("Select platform")
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Business, null, tint = colors.onSurfaceVariant)
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = platformMenuExpanded)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.outlineVariant,
                            focusedContainerColor = colors.surfaceContainerLow,
                            unfocusedContainerColor = colors.surfaceContainerLow,
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                    )
                    ExposedDropdownMenu(
                        expanded = platformMenuExpanded,
                        onDismissRequest = { platformMenuExpanded = false },
                    ) {
                        GigPlatform.entries.forEach { platform ->
                            DropdownMenuItem(
                                text = { Text(platform.displayName) },
                                onClick = {
                                    selectedPlatform = platform
                                    platformMenuExpanded = false
                                },
                            )
                        }
                    }
                }
            }

            // ── Description ──
            item {
                Text(
                    "Description",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                SachTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = "Describe what this evidence shows...",
                    singleLine = false,
                    maxLines = 4,
                )
            }

            // ── Link to Case (Optional) ──
            item {
                Text(
                    "Link to Case (Optional)",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                SachTextField(
                    value = linkedCase,
                    onValueChange = { linkedCase = it },
                    placeholder = "Select an existing case",
                    leadingIcon = Icons.Filled.Link,
                )
            }

            // ── Tips Card ──
            item {
                SachCard(accentColor = colors.primary, elevated = false) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lightbulb, null, tint = colors.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Evidence Tips",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primary,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    listOf(
                        "Include timestamps in screenshots",
                        "Capture the full screen including platform branding",
                        "Save email communications as PDF for best results",
                        "Include order/trip IDs when visible",
                    ).forEach { tip ->
                        Row(modifier = Modifier.padding(vertical = 2.dp)) {
                            Text("•", color = colors.primary, modifier = Modifier.padding(end = 8.dp))
                            Text(tip, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                    }
                }
            }

            // ── Submit CTA ──
            item {
                SachButton(
                    text = if (selectedFileUri != null) "Upload Evidence" else "Select a File First",
                    onClick = {
                        val uri = selectedFileUri ?: return@SachButton
                        val fileName = selectedFileName ?: "evidence.bin"
                        coroutineScope.launch {
                            val bytes = context.readBytes(uri) ?: return@launch
                            viewModel.uploadEvidence(fileName, bytes)
                        }
                    },
                    enabled = selectedFileUri != null && selectedPlatform != null && !uiState.isUploading,
                    loading = uiState.isUploading,
                )

                if (uiState.uploadMessage != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = uiState.uploadMessage ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.primary,
                    )
                }

                if (uiState.uploadError != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = uiState.uploadError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error,
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

private fun Context.readBytes(uri: Uri): ByteArray? {
    return contentResolver.openInputStream(uri)?.use { it.readBytes() }
}
