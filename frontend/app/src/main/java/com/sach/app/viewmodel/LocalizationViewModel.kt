package com.sach.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sach.app.data.local.PreferencesManager
import com.sach.app.data.repository.TranslationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class LocalizationUiState(
    val languageCode: String = "en",
    val translatedTexts: Map<String, String> = emptyMap(),
)

@HiltViewModel
class LocalizationViewModel @Inject constructor(
    preferencesManager: PreferencesManager,
    private val translationRepository: TranslationRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LocalizationUiState())
    val uiState: StateFlow<LocalizationUiState> = _uiState.asStateFlow()

    private val translationsByLanguage = mutableMapOf<String, MutableMap<String, String>>()

    init {
        viewModelScope.launch {
            preferencesManager.language.collectLatest { languageCode ->
                _uiState.value = _uiState.value.copy(languageCode = languageCode)
            }
        }
    }

    suspend fun translate(text: String): String {
        val languageCode = _uiState.value.languageCode
        val normalizedText = text.trim()
        if (normalizedText.isEmpty() || languageCode.lowercase() == "en") {
            return text
        }

        val languageCache = translationsByLanguage.getOrPut(languageCode) { mutableMapOf() }
        languageCache[normalizedText]?.let { return it }

        val result = translationRepository.translateText(normalizedText, languageCode)
        val translated = result.getOrElse { normalizedText }
        languageCache[normalizedText] = translated
        _uiState.value = _uiState.value.copy(translatedTexts = languageCache.toMap())
        return translated
    }

    fun clearCacheForCurrentLanguage() {
        val languageCode = _uiState.value.languageCode
        translationsByLanguage.remove(languageCode)
        _uiState.value = _uiState.value.copy(translatedTexts = emptyMap())
    }
}