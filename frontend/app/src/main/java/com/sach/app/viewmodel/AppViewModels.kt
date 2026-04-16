package com.sach.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sach.app.data.model.*
import com.sach.app.data.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// ============================================================================
// Dashboard
// ============================================================================

data class DashboardUiState(
    val userName: String = "",
    val totalEarnings: String = "₹0.00",
    val earningsChange: String = "+0%",
    val weeklyEarnings: List<WeeklyEarning> = emptyList(),
    val recentTransactions: List<Transaction> = emptyList(),
    val healthStatus: String = "Unknown",
    val filesCount: Int = 0,
    val totalSize: String = "0.0 MB",
    val nextStepTitle: String = "Verify Your Recent Appeal",
    val nextStepDescription: String = "Case #882-TA is awaiting a digital signature to proceed to final review.",
    val collectiveSignals: List<CollectiveSignal> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val earningsRepository: EarningsRepository,
    private val caseRepository: CaseRepository,
    private val collectiveSignalRepository: CollectiveSignalRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            caseRepository.refreshCases()
            earningsRepository.refreshEarnings()

            val userResult = authRepository.getProfile()
            val documents = caseRepository.getDocuments()
            val signalsResult = collectiveSignalRepository.getActiveSignals()

            if (signalsResult.isSuccess) {
                _uiState.value = _uiState.value.copy(
                    userName = userResult.getOrNull()?.fullName.orEmpty(),
                    totalEarnings = earningsRepository.getTotalWeeklyEarnings(),
                    earningsChange = earningsRepository.getEarningsChangePercent(),
                    weeklyEarnings = earningsRepository.getWeeklyEarnings(),
                    recentTransactions = earningsRepository.getRecentTransactions(),
                    filesCount = documents.size,
                    totalSize = "${"%.1f".format(documents.sumOf { it.sizeKb } / 1024.0)} MB",
                    collectiveSignals = signalsResult.getOrDefault(emptyList()),
                    isLoading = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    collectiveSignals = emptyList(),
                    isLoading = false,
                    error = signalsResult.exceptionOrNull()?.message
                )
            }
        }
    }
}

// ============================================================================
// Earnings Hub
// ============================================================================

data class EarningsUiState(
    val totalEarnings: String = "₹0.00",
    val earningsChange: String = "+0%",
    val weeklyEarnings: List<WeeklyEarning> = emptyList(),
    val selectedPlatform: GigPlatform? = null,
    val earnings: List<Earning> = emptyList(),
    val period: String = "This Week",
    val insight: EarningsInsight? = null,
    val isLoadingInsight: Boolean = true,
    val error: String? = null,
)

@HiltViewModel
class EarningsViewModel @Inject constructor(
    private val earningsRepository: EarningsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EarningsUiState())
    val uiState: StateFlow<EarningsUiState> = _uiState.asStateFlow()

    init {
        refreshEarnings()
        loadInsight()
    }

    private fun refreshEarnings() {
        viewModelScope.launch {
            earningsRepository.refreshEarnings()
            _uiState.value = _uiState.value.copy(
                totalEarnings = earningsRepository.getTotalWeeklyEarnings(),
                earningsChange = earningsRepository.getEarningsChangePercent(),
                weeklyEarnings = earningsRepository.getWeeklyEarnings(),
                earnings = earningsRepository.getEarningsBreakdown(),
            )
        }
    }

    private fun loadInsight() {
        viewModelScope.launch {
            val insightResult = earningsRepository.getEarningsInsight()
            _uiState.value = _uiState.value.copy(
                insight = insightResult.getOrNull(),
                isLoadingInsight = false,
                error = insightResult.exceptionOrNull()?.message,
            )
        }
    }

    fun selectPlatform(platform: GigPlatform?) {
        val filtered = earningsRepository.getEarningsForPlatform(platform)
        _uiState.value = _uiState.value.copy(
            selectedPlatform = platform,
            earnings = filtered,
        )
    }

    fun selectPeriod(period: String) {
        _uiState.value = _uiState.value.copy(period = period)
    }
}

// ============================================================================
// Cases
// ============================================================================

data class CasesUiState(
    val activeCases: List<Case> = emptyList(),
    val closedCases: List<Case> = emptyList(),
    val selectedCase: Case? = null,
)

@HiltViewModel
class CasesViewModel @Inject constructor(
    private val caseRepository: CaseRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CasesUiState())
    val uiState: StateFlow<CasesUiState> = _uiState.asStateFlow()

    init {
        loadCases()
    }

    private fun loadCases() {
        viewModelScope.launch {
            caseRepository.refreshCases()
            _uiState.value = _uiState.value.copy(
                activeCases = caseRepository.getActiveCases(),
                closedCases = caseRepository.getClosedCases(),
            )
        }
    }

    fun selectCase(caseId: String) {
        val case = caseRepository.getCaseById(caseId)
        _uiState.value = _uiState.value.copy(selectedCase = case)
    }
}

// ============================================================================
// Documents
// ============================================================================

data class DocumentsUiState(
    val documents: List<Document> = emptyList(),
    val searchQuery: String = "",
    val filteredDocuments: List<Document> = emptyList(),
)

@HiltViewModel
class DocumentsViewModel @Inject constructor(
    private val caseRepository: CaseRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DocumentsUiState())
    val uiState: StateFlow<DocumentsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            caseRepository.refreshCases()
            val docs = caseRepository.getDocuments()
            _uiState.value = _uiState.value.copy(
                documents = docs,
                filteredDocuments = docs,
            )
        }
    }

    fun search(query: String) {
        val filtered = if (query.isBlank()) {
            _uiState.value.documents
        } else {
            _uiState.value.documents.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.type.displayName.contains(query, ignoreCase = true)
            }
        }
        _uiState.value = _uiState.value.copy(searchQuery = query, filteredDocuments = filtered)
    }
}

// ============================================================================
// Account Health
// ============================================================================

data class AccountHealthUiState(
    val health: AccountHealth? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

data class EvidenceInputUiState(
    val isUploading: Boolean = false,
    val uploadMessage: String? = null,
    val uploadError: String? = null,
)

@HiltViewModel
class AccountHealthViewModel @Inject constructor(
    private val accountHealthRepository: AccountHealthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountHealthUiState())
    val uiState: StateFlow<AccountHealthUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val healthResult = accountHealthRepository.getAccountHealth()
            if (healthResult.isSuccess) {
                _uiState.value = _uiState.value.copy(
                    health = healthResult.getOrNull(),
                    isLoading = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    health = null,
                    isLoading = false,
                    error = healthResult.exceptionOrNull()?.message
                )
            }
        }
    }
}

data class ProfileSettingsUiState(
    val user: User? = null,
    val isLoading: Boolean = true,
)

@HiltViewModel
class ProfileSettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileSettingsUiState())
    val uiState: StateFlow<ProfileSettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val result = authRepository.getProfile()
            _uiState.value = ProfileSettingsUiState(
                user = result.getOrNull(),
                isLoading = false,
            )
        }
    }
}

@HiltViewModel
class EvidenceInputViewModel @Inject constructor(
    private val evidenceRepository: EvidenceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EvidenceInputUiState())
    val uiState: StateFlow<EvidenceInputUiState> = _uiState.asStateFlow()

    fun uploadEvidence(
        fileName: String,
        fileBytes: ByteArray,
        onComplete: (Boolean) -> Unit = {},
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUploading = true, uploadMessage = null, uploadError = null)
            val result = evidenceRepository.uploadEvidence(fileName, fileBytes)
            _uiState.value = if (result.isSuccess) {
                EvidenceInputUiState(isUploading = false, uploadMessage = result.getOrNull())
            } else {
                EvidenceInputUiState(isUploading = false, uploadError = result.exceptionOrNull()?.message ?: "Upload failed")
            }
            onComplete(result.isSuccess)
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(uploadMessage = null, uploadError = null)
    }
}
