package com.sach.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sach.app.data.local.MockData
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
    val userName: String = MockData.currentUser.fullName,
    val totalEarnings: String = MockData.totalWeeklyEarnings,
    val earningsChange: String = MockData.earningsChangePercent,
    val weeklyEarnings: List<WeeklyEarning> = MockData.weeklyEarnings,
    val recentTransactions: List<Transaction> = MockData.recentTransactions,
    val healthStatus: String = MockData.healthStatus,
    val filesCount: Int = MockData.filesCount,
    val totalSize: String = MockData.totalSizeMb,
    val nextStepTitle: String = "Verify Your Recent Appeal",
    val nextStepDescription: String = "Case #882-TA is awaiting a digital signature to proceed to final review.",
    val collectiveSignals: List<CollectiveSignal> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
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
            val signalsResult = collectiveSignalRepository.getActiveSignals()
            if (signalsResult.isSuccess) {
                _uiState.value = _uiState.value.copy(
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
    val totalEarnings: String = MockData.totalWeeklyEarnings,
    val earningsChange: String = MockData.earningsChangePercent,
    val weeklyEarnings: List<WeeklyEarning> = MockData.weeklyEarnings,
    val selectedPlatform: GigPlatform? = null,
    val earnings: List<Earning> = MockData.earningsBreakdown,
    val period: String = "This Week",
    val insight: EarningsInsight? = null,
    val isLoadingInsight: Boolean = true
)

@HiltViewModel
class EarningsViewModel @Inject constructor(
    private val earningsRepository: EarningsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EarningsUiState())
    val uiState: StateFlow<EarningsUiState> = _uiState.asStateFlow()

    init {
        loadInsight()
    }

    private fun loadInsight() {
        viewModelScope.launch {
            val insightResult = earningsRepository.getEarningsInsight()
            _uiState.value = _uiState.value.copy(
                insight = insightResult.getOrNull(), // Remove MockData fallback
                isLoadingInsight = false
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
    val activeCases: List<Case> = MockData.activeCases,
    val closedCases: List<Case> = MockData.closedCases,
    val selectedCase: Case? = null,
)

@HiltViewModel
class CasesViewModel @Inject constructor(
    private val caseRepository: CaseRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CasesUiState())
    val uiState: StateFlow<CasesUiState> = _uiState.asStateFlow()

    fun selectCase(caseId: String) {
        val case = caseRepository.getCaseById(caseId)
        _uiState.value = _uiState.value.copy(selectedCase = case)
    }
}

// ============================================================================
// Documents
// ============================================================================

data class DocumentsUiState(
    val documents: List<Document> = MockData.documents,
    val searchQuery: String = "",
    val filteredDocuments: List<Document> = MockData.documents,
)

@HiltViewModel
class DocumentsViewModel @Inject constructor(
    private val caseRepository: CaseRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DocumentsUiState())
    val uiState: StateFlow<DocumentsUiState> = _uiState.asStateFlow()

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

@HiltViewModel
class AccountHealthViewModel @Inject constructor(
    private val accountHealthRepository: AccountHealthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountHealthUiState())
    val uiState: StateFlow<AccountHealthUiState> = _uiState.asStateFlow()

    init {
        loadHealthData()
    }

    private fun loadHealthData() {
        viewModelScope.launch {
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
