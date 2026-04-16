package com.sach.app.ui.screens.cases

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.speech.RecognizerIntent
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.sach.app.ui.components.*
import com.sach.app.viewmodel.EvidenceInputViewModel
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.launch
import com.sach.app.ui.i18n.tr

@Composable
fun AppealEvidenceScreen(
    onNavigateBack: () -> Unit,
    onNavigateNext: () -> Unit,
    viewModel: EvidenceInputViewModel = hiltViewModel(),
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()

    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var capturedImageBytes by remember { mutableStateOf<ByteArray?>(null) }
    var capturedImageName by remember { mutableStateOf<String?>(null) }
    var voiceNote by remember { mutableStateOf<String?>(null) }
    var appealNote by remember { mutableStateOf("") }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedFileUri = uri
        capturedImageBytes = null
        capturedImageName = null
        selectedFileName = uri?.lastPathSegment?.substringAfterLast('/') ?: "selected_file"
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            capturedImageBytes = bitmap.toPngBytes()
            capturedImageName = "appeal_camera_${System.currentTimeMillis()}.png"
            selectedFileUri = null
            selectedFileName = null
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            voiceNote = matches?.firstOrNull()
        }
    }

    val requestAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            speechLauncher.launch(newSpeechIntent(tr("Describe what happened")))
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.surface)) {
        Column(modifier = Modifier.fillMaxSize()) {
            SachTopAppBar(
                title = tr("Upload Proof"),
                showBackButton = true,
                onBackClick = onNavigateBack,
            ) {
                StepIndicator(currentStep = 2, totalSteps = 3)
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Text(
                        tr("Upload your proof"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurface,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(modifier = Modifier.height(4.dp).width(48.dp).clip(RoundedCornerShape(2.dp)).background(colors.primary))
                    Spacer(Modifier.height(16.dp))
                }

                // Screenshot Upload
                item {
                    SachCard(
                        onClick = { filePickerLauncher.launch("image/*") }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().padding(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(32.dp))
                                    .background(colors.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.AddAPhoto, contentDescription = null, tint = colors.onPrimaryContainer, modifier = Modifier.size(32.dp))
                            }
                            Spacer(Modifier.height(16.dp))
                            Text("Upload Screenshot", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
                            Spacer(Modifier.height(4.dp))
                            Text("e.g. Deactivation SMS or App Notification", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                            
                            Spacer(Modifier.height(24.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .background(colors.surfaceContainerHigh.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                val hasSelection = selectedFileUri != null || capturedImageBytes != null
                                if (hasSelection) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = colors.primary)
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            selectedFileName ?: capturedImageName ?: tr("Camera image selected"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primary,
                                        )
                                    }
                                } else {
                                    Text(tr("Tap to select a screenshot"), style = MaterialTheme.typography.labelSmall, color = colors.outline)
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { filePickerLauncher.launch("image/*") }) {
                                    Icon(Icons.Filled.UploadFile, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(tr("Choose File"))
                                }
                                OutlinedButton(onClick = { cameraLauncher.launch(null) }) {
                                    Icon(Icons.Filled.AddAPhoto, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(tr("Open Camera"))
                                }
                            }
                        }
                    }
                }

                // Voice Note
                item {
                    SachCard(
                        onClick = {
                            val hasPermission = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO,
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPermission) {
                                speechLauncher.launch(newSpeechIntent(tr("Describe what happened")))
                            } else {
                                requestAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().padding(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(32.dp))
                                    .background(colors.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Mic, contentDescription = null, tint = colors.onSecondaryContainer, modifier = Modifier.size(32.dp))
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(tr("Record Voice Note"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
                            Spacer(Modifier.height(4.dp))
                            Text(tr("Explain what happened in your language"), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                tr("On-device speech recognition is enabled for this demo build."),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.outline,
                            )
                            if (!voiceNote.isNullOrBlank()) {
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    voiceNote ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.primary,
                                )
                            }
                        }
                    }
                }

                // Text Note
                item {
                    SachCard {
                        Text(
                            tr("Record Note"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                        )
                        Spacer(Modifier.height(8.dp))
                        SachTextField(
                            value = appealNote,
                            onValueChange = { appealNote = it },
                            placeholder = tr("Add a short note for this appeal..."),
                            singleLine = false,
                            maxLines = 4,
                        )
                    }
                }

                item {
                    if (uiState.uploadMessage != null) {
                        Text(
                            text = uiState.uploadMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.primary,
                        )
                    }
                    if (uiState.uploadError != null) {
                        Text(
                            text = uiState.uploadError ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.error,
                        )
                    }
                }
            }
        }

        // Bottom Action
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(colors.surface.copy(alpha = 0.9f))
                .padding(16.dp)
        ) {
            SachButton(
                text = tr("Upload & Analyze with AI"),
                onClick = {
                    val bytesFromFile = selectedFileUri?.let { context.readBytes(it) }
                    val noteText = listOfNotNull(
                        voiceNote?.takeIf { it.isNotBlank() },
                        appealNote.takeIf { it.isNotBlank() },
                    ).joinToString("\n\n")
                    val noteBytes = noteText.takeIf { it.isNotBlank() }?.toByteArray()
                    val fileName = when {
                        selectedFileName != null -> selectedFileName
                        capturedImageName != null -> capturedImageName
                        noteBytes != null -> "appeal_note.txt"
                        else -> null
                    }
                    val bytes = capturedImageBytes ?: bytesFromFile ?: noteBytes
                    if (fileName != null && bytes != null) {
                        viewModel.clearMessages()
                        scope.launch {
                            viewModel.uploadEvidence(fileName, bytes) { success ->
                                if (success) {
                                    onNavigateNext()
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Filled.Psychology,
                loading = uiState.isUploading,
                enabled = !uiState.isUploading && (selectedFileUri != null || capturedImageBytes != null || !voiceNote.isNullOrBlank() || appealNote.isNotBlank()),
            )
        }
    }
}

private fun Context.readBytes(uri: Uri): ByteArray? {
    return contentResolver.openInputStream(uri)?.use { it.readBytes() }
}

private fun Bitmap.toPngBytes(): ByteArray {
    val stream = ByteArrayOutputStream()
    compress(Bitmap.CompressFormat.PNG, 100, stream)
    return stream.toByteArray()
}

private fun newSpeechIntent(prompt: String): Intent {
    return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
    }
}
