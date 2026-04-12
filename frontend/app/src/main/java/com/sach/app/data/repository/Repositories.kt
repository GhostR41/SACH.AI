package com.sach.app.data.repository

import com.sach.app.data.local.MockData
import com.sach.app.data.model.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for authentication operations.
 * TODO: Replace MockData calls with Retrofit API calls for production.
 */
@Singleton
class AuthRepository @Inject constructor() {

    suspend fun login(emailOrPhone: String, password: String): Result<User> {
        // TODO: Replace with actual API call
        // val response = apiService.login(LoginRequest(emailOrPhone, password))
        return Result.success(MockData.currentUser)
    }

    suspend fun signup(fullName: String, emailOrPhone: String, password: String): Result<User> {
        // TODO: Replace with actual API call
        return Result.success(MockData.currentUser.copy(fullName = fullName, email = emailOrPhone))
    }

    suspend fun forgotPassword(emailOrPhone: String): Result<Boolean> {
        // TODO: Replace with actual API call
        return Result.success(true)
    }

    suspend fun updateProfile(
        fullName: String,
        platform: GigPlatform,
        city: String,
        whatsAppOptIn: Boolean,
    ): Result<User> {
        // TODO: Replace with actual API call
        return Result.success(
            MockData.currentUser.copy(
                fullName = fullName,
                primaryPlatform = platform,
                city = city,
                whatsAppOptIn = whatsAppOptIn,
            )
        )
    }

    fun getCurrentUser(): User = MockData.currentUser
}

/**
 * Repository for cases and appeals.
 * TODO: Replace MockData calls with Retrofit API calls for production.
 */
@Singleton
class CaseRepository @Inject constructor() {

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
 * TODO: Replace MockData calls with Retrofit API calls for production.
 */
@Singleton
class EarningsRepository @Inject constructor() {

    fun getWeeklyEarnings(): List<WeeklyEarning> = MockData.weeklyEarnings
    fun getTotalWeeklyEarnings(): String = MockData.totalWeeklyEarnings
    fun getEarningsChangePercent(): String = MockData.earningsChangePercent
    fun getRecentTransactions(): List<Transaction> = MockData.recentTransactions
    fun getEarningsBreakdown(): List<Earning> = MockData.earningsBreakdown

    fun getEarningsForPlatform(platform: GigPlatform?): List<Earning> {
        if (platform == null) return MockData.earningsBreakdown
        return MockData.earningsBreakdown.filter { it.platform == platform }
    }

    /**
     * AI-generated earnings insight.
     * TODO: Replace with POST /api/v1/earnings/analyze
     */
    fun getEarningsInsight(): EarningsInsight = MockData.earningsInsight
}

/**
 * Repository for Collective Signal (community alerts).
 * TODO: Replace with GET /api/v1/collective-signals from backend.
 */
@Singleton
class CollectiveSignalRepository @Inject constructor() {

    fun getActiveSignals(): List<CollectiveSignal> = MockData.collectiveSignals

    fun getSignalById(id: String): CollectiveSignal? =
        MockData.collectiveSignals.find { it.id == id }

    fun getSignalsForPlatform(platform: GigPlatform): List<CollectiveSignal> =
        MockData.collectiveSignals.filter { it.platform == platform }
}

/**
 * Repository for Account Health data.
 * TODO: Replace with GET /api/v1/account-health from backend.
 */
@Singleton
class AccountHealthRepository @Inject constructor() {

    fun getAccountHealth(): AccountHealth = MockData.accountHealthData
}
