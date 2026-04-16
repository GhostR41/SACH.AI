package com.sach.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sach.app.ui.components.SachButton
import com.sach.app.ui.i18n.tr
import com.sach.app.viewmodel.AuthViewModel
import com.sach.app.viewmodel.LocalizationViewModel

@Composable
fun LanguageSelectionScreen(
    onLanguageSelected: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val localizationViewModel: LocalizationViewModel = hiltViewModel()
    val localizationState by localizationViewModel.uiState.collectAsState()
    var selectedLang by remember(localizationState.languageCode) { mutableStateOf(localizationState.languageCode) }
    val colors = MaterialTheme.colorScheme
    val languages = listOf(
        "English" to "en",
        "Hindi" to "hi",
        "Tamil" to "ta",
        "Telugu" to "te",
        "Kannada" to "kn",
        "Marathi" to "mr",
        "Bengali" to "bn",
        "Gujarati" to "gu",
    )

    LaunchedEffect(uiState.languageSelected) {
        if (uiState.languageSelected) {
            viewModel.resetNavigationFlags()
            onLanguageSelected()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.surface)
                .systemBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 100.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = tr("Select Your Language"),
                style = MaterialTheme.typography.headlineLarge,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tr("Choose a language for the app interface and generated documents."),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(32.dp))

            // ── Language grid ──
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(languages) { (name, code) ->
                    val isSelected = code == selectedLang
                    val bgColor = if (isSelected) colors.primaryContainer else colors.surfaceContainerLowest
                    val borderColor = if (isSelected) colors.primary else colors.outlineVariant.copy(alpha = 0.3f)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(bgColor)
                            .border(2.dp, borderColor, RoundedCornerShape(16.dp))
                            .clickable { selectedLang = code }
                            .padding(16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isSelected) colors.onPrimaryContainer else colors.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = tr("Selected"),
                                    tint = colors.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = tr("You can change this later in Settings."),
                style = MaterialTheme.typography.bodySmall,
                color = colors.outline,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp),
            )
        }

        // ── Sticky bottom CTA ──
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            color = colors.surface,
            shadowElevation = 8.dp,
        ) {
            Box(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            ) {
                SachButton(
                    text = tr("Continue"),
                    onClick = { viewModel.selectLanguage(selectedLang) },
                )
            }
        }
    }
}
