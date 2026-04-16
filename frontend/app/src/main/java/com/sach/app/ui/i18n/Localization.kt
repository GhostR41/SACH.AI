package com.sach.app.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import com.sach.app.viewmodel.LocalizationViewModel

val LocalLocalizationViewModel = compositionLocalOf<LocalizationViewModel?> { null }

@Composable
fun SachLocalizationProvider(
    viewModel: LocalizationViewModel = hiltViewModel(),
    content: @Composable () -> Unit,
) {
    androidx.compose.runtime.CompositionLocalProvider(
        LocalLocalizationViewModel provides viewModel,
        content = content,
    )
}

@Composable
fun tr(text: String): String {
    val localizationViewModel = LocalLocalizationViewModel.current ?: return text
    val uiState by localizationViewModel.uiState.collectAsState()
    var translatedText by remember(text, uiState.languageCode) { mutableStateOf(text) }

    LaunchedEffect(text, uiState.languageCode) {
        translatedText = localizationViewModel.translate(text)
    }

    return translatedText
}
