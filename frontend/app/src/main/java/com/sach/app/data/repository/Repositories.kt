package com.sach.app.data.repository

import com.sach.app.data.local.MockData
import com.sach.app.data.model.*
import com.sach.app.data.remote.SachApi
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository for authentication operations.
 * Auth login/signup deferred to Supabase-KT (separate task).
 * Dev bypass on backend returns test_user_001 for all auth-protected routes.
 */
@Singleton
class AuthRepository @Inject constructor(
    private val api: SachApi
) {

    suspend fun login(emailOrPhone: String, password: String): Result<User> {
        // TODO: Wire to Supabase-KT auth (separate task)
        return Result.success(MockData.currentUser)
    }

    suspend fun signup(fullName: String, emailOrPhone: String, password: String): Result<User> {
        // TODO: Wire to Supabase-KT auth (separate task)
        return Result.success(MockData.currentUser.copy(fullName = fullName, email = emailOrPhone))
    }

    suspend fun forgotPassword(emailOrPhone: String): Result<Boolean> {
        return Result.success(true)
    }

    suspend fun updateProfile(
        fullName: String,
        platform: GigPlatform,
        city: String,
        whatsAppOptIn: Boolean,
    ): Result<User> = withContext(Dispatchers.IO) {
        try {
            val updatePayload = mapOf(
                "full_name" to fullName,
            )
            val updatedUser = api.updateProfile(updatePayload)
            Result.success(updatedUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProfile(): Result<User> = withContext(Dispatchers.IO) {
        try {
            val user = api.getProfile()
            Result.success(user)
        } catch (e: Exception) {
            // Fallback to local mock data if API fails
            Result.success(MockData.currentUser)
        }
    }

    // Temporary non-suspend function for immediate UI requirements
    fun getCurrentUser(): User = MockData.currentUser
}

/**
 * Repository for cases and appeals.
 * Cases come from the backend appeals endpoint.
 * Documents remain MockData (no backend endpoint yet).
 */
@Singleton
class CaseRepository @Inject constructor(
    private val api: SachApi
) {

    // Cases from MockData until backend has full case CRUD
    fun getActiveCases(): List<Case> = MockData.activeCases
    fun getClosedCases(): List<Case> = MockData.closedCases

    fun getCaseById(id: String): Case? =
        (MockData.activeCases + MockData.closedCases).find { it.id == id }

    fun getDocuments(): List<Document> = MockData.documents
    fun getDocumentsForCase(caseId: String): List<Document> =
        MockData.documents.filter { it.caseId == caseId }
}

/**
 * Repository for earnings data.
 * Weekly breakdown remains MockData (no per-day backend endpoint).
 * Earnings insight calls the live API.
 */
@Singleton
class EarningsRepository @Inject constructor(
    private val api: SachApi
) {

    // Per-day breakdown: MockData (backend doesn't have this granularity yet)
    fun getWeeklyEarnings(): List<WeeklyEarning> = MockData.weeklyEarnings
    fun getTotalWeeklyEarnings(): String = MockData.totalWeeklyEarnings
    fun getEarningsChangePercent(): String = MockData.earningsChangePercent
    fun getRecentTransactions(): List<Transaction> = MockData.recentTransactions
    fun getEarningsBreakdown(): List<Earning> = MockData.earningsBreakdown

    fun getEarningsForPlatform(platform: GigPlatform?): List<Earning> {
        if (platform == null) return MockData.earningsBreakdown
        return MockData.earningsBreakdown.filter { it.platform == platform }
    }

    /** Live API call — earnings anomaly analysis */
    suspend fun getEarningsInsight(): Result<EarningsInsight> = withContext(Dispatchers.IO) {
        try {
            val insight = api.getEarningsInsight()
            Result.success(insight)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/**
 * Repository for Collective Signal (community alerts).
 * Fully wired to live API ✅
 */
@Singleton
class CollectiveSignalRepository @Inject constructor(
    private val api: SachApi
) {

    suspend fun getActiveSignals(): Result<List<CollectiveSignal>> = withContext(Dispatchers.IO) {
        try {
            val signals = api.getCollectiveSignals()
            Result.success(signals)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSignalById(id: Int): Result<CollectiveSignal?> = withContext(Dispatchers.IO) {
        val signals = getActiveSignals().getOrDefault(emptyList())
        Result.success(signals.find { it.id == id })
    }

    suspend fun getSignalsForPlatform(platform: GigPlatform): Result<List<CollectiveSignal>> = withContext(Dispatchers.IO) {
        try {
            val signals = api.getCollectiveSignals(platform = platform.name)
            Result.success(signals)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/**
 * Repository for Account Health data.
 * Fully wired to live API ✅
 */
@Singleton
class AccountHealthRepository @Inject constructor(
    private val api: SachApi
) {

    suspend fun getAccountHealth(): Result<AccountHealth> = withContext(Dispatchers.IO) {
        try {
            val health = api.getAccountHealth()
            Result.success(health)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
