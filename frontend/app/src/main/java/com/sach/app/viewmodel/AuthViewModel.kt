package com.sach.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sach.app.data.local.PreferencesManager
import com.sach.app.data.model.GigPlatform
import com.sach.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isLoggedIn: Boolean = false,
    val isOnboarded: Boolean = false,
    val loginSuccess: Boolean = false,
    val signupSuccess: Boolean = false,
    val resetSent: Boolean = false,
    val profileSaved: Boolean = false,
    val languageSelected: Boolean = false,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val preferencesManager: PreferencesManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val isLoggedIn: StateFlow<Boolean> = preferencesManager.isLoggedIn
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val isOnboarded: StateFlow<Boolean> = preferencesManager.isOnboarded
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun login(emailOrPhone: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authRepository.login(emailOrPhone, password)
            result.onSuccess {
                preferencesManager.setLoggedIn(true)
                _uiState.update { it.copy(isLoading = false, loginSuccess = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun signup(fullName: String, emailOrPhone: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authRepository.signup(fullName, emailOrPhone, password)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, signupSuccess = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun forgotPassword(emailOrPhone: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authRepository.forgotPassword(emailOrPhone)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, resetSent = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun saveProfile(fullName: String, platform: GigPlatform, city: String, whatsApp: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authRepository.updateProfile(fullName, platform, city, whatsApp)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, profileSaved = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun selectLanguage(langCode: String) {
        viewModelScope.launch {
            preferencesManager.setLanguage(langCode)
            preferencesManager.setOnboarded(true)
            preferencesManager.setLoggedIn(true)
            _uiState.update { it.copy(languageSelected = true) }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun resetNavigationFlags() {
        _uiState.update {
            it.copy(
                loginSuccess = false,
                signupSuccess = false,
                resetSent = false,
                profileSaved = false,
                languageSelected = false,
            )
        }
    }
}
