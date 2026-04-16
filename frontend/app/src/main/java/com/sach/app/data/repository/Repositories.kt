package com.sach.app.data.repository

import com.sach.app.data.model.*
import com.sach.app.data.remote.EarningsAnalyzeRequest
import com.sach.app.data.remote.SachApi
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException

/**
 * Repository for authentication operations.
 * Auth login/signup deferred to Supabase-KT (separate task).
 * Dev bypass on backend returns test_user_001 for all auth-protected routes.
 */
@Singleton
class AuthRepository @Inject constructor(
    private val api: SachApi
) {

    suspend fun login(emailOrPhone: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            Result.success(api.getProfile())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signup(fullName: String, emailOrPhone: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            val updatePayload = mapOf("full_name" to fullName)
            api.updateProfile(updatePayload)
            Result.success(api.getProfile())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun forgotPassword(emailOrPhone: String): Result<Boolean> {
        return Result.failure(UnsupportedOperationException("Forgot password endpoint is not available on the backend"))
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
            Result.failure(e)
        }
    }

    fun getCurrentUser(): User = User()
}

/**
 * Repository for cases and appeals.
 * Cases come from the backend appeals endpoint.
 * Documents are derived from live case data.
 */
@Singleton
class CaseRepository @Inject constructor(
    private val api: SachApi
) {

    private var cachedCases: List<Case> = emptyList()

    suspend fun refreshCases(): Result<List<Case>> = withContext(Dispatchers.IO) {
        try {
            val mappedCases = api.getAppeals().map { it.toCase() }
            cachedCases = mappedCases
            Result.success(mappedCases)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun currentCases(): List<Case> = cachedCases

    fun getActiveCases(): List<Case> = currentCases().filterNot {
        it.status == CaseStatus.CLOSED || it.status == CaseStatus.RESOLVED
    }

    fun getClosedCases(): List<Case> = currentCases().filter {
        it.status == CaseStatus.CLOSED || it.status == CaseStatus.RESOLVED
    }

    fun getCaseById(id: String): Case? = currentCases().find { it.id == id }

    fun getDocuments(): List<Document> = currentCases().map {
        Document(
            id = "doc-${it.id}",
            title = "Appeal ${it.id}",
            type = DocumentType.APPEAL,
            platform = it.platform,
            caseId = it.id,
            createdAt = it.createdAt,
            sizeKb = 64,
        )
    }
    fun getDocumentsForCase(caseId: String): List<Document> =
        getDocuments().filter { it.caseId == caseId }

    private fun com.sach.app.data.remote.AppealListItem.toCase(): Case {
        val mappedStatus = when (status?.lowercase()) {
            "draft" -> CaseStatus.DRAFT
            "submitted" -> CaseStatus.SUBMITTED
            "under_review" -> CaseStatus.UNDER_REVIEW
            "platform_replied" -> CaseStatus.PLATFORM_REPLIED
            "resolved" -> CaseStatus.RESOLVED
            "escalated" -> CaseStatus.ESCALATED
            "closed" -> CaseStatus.CLOSED
            else -> CaseStatus.UNDER_REVIEW
        }

        val created = createdAt ?: ""
        val issue = if (mappedStatus == CaseStatus.RESOLVED || mappedStatus == CaseStatus.CLOSED) {
            IssueType.ACCOUNT_WARNING
        } else {
            IssueType.HIDDEN_RESTRICTION
        }

        return Case(
            id = id.toString(),
            platform = GigPlatform.OTHER,
            issueType = issue,
            status = mappedStatus,
            title = "Appeal #$id",
            description = "Appeal status: ${status ?: "unknown"}",
            createdAt = created,
            lastUpdated = created,
            timeline = emptyList(),
        )
    }
}

/**
 * Repository for earnings data.
 * Weekly and transaction summaries are derived from live earnings history.
 * Earnings insight calls the live API.
 */
@Singleton
class EarningsRepository @Inject constructor(
    private val api: SachApi
) {
    private var cachedEarnings: List<Earning> = emptyList()

    suspend fun refreshEarnings(): Result<List<Earning>> = withContext(Dispatchers.IO) {
        try {
            val mapped = api.getEarningsHistory().mapIndexed { index, item ->
                Earning(
                    id = item.id.toString(),
                    platform = item.platform.toPlatform(),
                    date = "Entry ${index + 1}",
                    type = EarningType.PAYOUT,
                    amount = item.amount ?: 0.0,
                    description = "Orders: ${item.ordersCompleted ?: 0}, Hours: ${item.hoursWorked ?: 0.0}",
                )
            }
            cachedEarnings = mapped
            Result.success(mapped)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getWeeklyEarnings(): List<WeeklyEarning> {
        val values = cachedEarnings.takeLast(7).map { it.amount.toFloat() }
        if (values.isEmpty()) {
            return listOf(
                WeeklyEarning("Mon", 0f),
                WeeklyEarning("Tue", 0f),
                WeeklyEarning("Wed", 0f),
                WeeklyEarning("Thu", 0f),
                WeeklyEarning("Fri", 0f),
                WeeklyEarning("Sat", 0f),
                WeeklyEarning("Sun", 0f),
            )
        }
        val padded = values.takeLast(7).toMutableList()
        while (padded.size < 7) padded.add(0, 0f)
        val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        return labels.zip(padded).map { (day, amount) -> WeeklyEarning(day, amount) }
    }

    fun getTotalWeeklyEarnings(): String = "₹${"%.2f".format(getWeeklyEarnings().sumOf { it.amount.toDouble() })}"

    fun getEarningsChangePercent(): String {
        val weekly = getWeeklyEarnings().map { it.amount }
        val previous = weekly.take(3).average().toFloat()
        val recent = weekly.takeLast(3).average().toFloat()
        if (previous == 0f) return "+0%"
        val change = ((recent - previous) / previous) * 100f
        return "${if (change >= 0f) "+" else ""}${"%.1f".format(change)}%"
    }

    fun getRecentTransactions(): List<Transaction> = cachedEarnings.takeLast(5).map {
        Transaction(
            id = it.id,
            title = it.platform.displayName,
            subtitle = it.description,
            amount = "₹${"%.2f".format(it.amount)}",
            isPositive = it.amount >= 0.0,
            iconName = it.platform.iconName,
        )
    }.reversed()

    fun getEarningsBreakdown(): List<Earning> = cachedEarnings

    fun getEarningsForPlatform(platform: GigPlatform?): List<Earning> {
        if (platform == null) return cachedEarnings
        return cachedEarnings.filter { it.platform == platform }
    }

    /** Live API call — earnings anomaly analysis */
    suspend fun getEarningsInsight(): Result<EarningsInsight> = withContext(Dispatchers.IO) {
        try {
            val history = runCatching { api.getEarningsHistory() }.getOrDefault(emptyList())
            val dailyValues = if (history.isNotEmpty()) {
                history.mapNotNull { it.amount?.toFloat() }.takeLast(30)
            } else {
                emptyList()
            }

            if (dailyValues.isEmpty()) {
                return@withContext Result.failure(IllegalStateException("No earnings history available for analysis"))
            }

            val insight = api.getEarningsInsight(EarningsAnalyzeRequest(dailyEarnings = dailyValues))
            Result.success(insight)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun String?.toPlatform(): GigPlatform {
        return when (this?.lowercase()) {
            "swiggy" -> GigPlatform.SWIGGY
            "zomato" -> GigPlatform.ZOMATO
            "uber" -> GigPlatform.UBER
            "ola" -> GigPlatform.OLA
            "blinkit" -> GigPlatform.BLINKIT
            "zepto" -> GigPlatform.ZEPTO
            else -> GigPlatform.OTHER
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

/**
 * Repository for evidence upload.
 * Uses backend multipart upload endpoint.
 */
@Singleton
class EvidenceRepository @Inject constructor(
    private val api: SachApi
) {

    suspend fun uploadEvidence(fileName: String, fileBytes: ByteArray): Result<String> = withContext(Dispatchers.IO) {
        try {
            val requestBody = fileBytes.toRequestBody("application/octet-stream".toMediaTypeOrNull())
            val filePart = MultipartBody.Part.createFormData("file", fileName, requestBody)
            val response = api.uploadEvidence(filePart)
            Result.success("Evidence uploaded successfully (ID: ${response.id})")
        } catch (e: HttpException) {
            val serverMessage = e.response()?.errorBody()?.string()?.takeIf { it.isNotBlank() }
            val message = buildString {
                append("Upload failed (${e.code()})")
                if (!serverMessage.isNullOrBlank()) {
                    append(": ")
                    append(serverMessage)
                }
            }
            Result.failure(IllegalStateException(message, e))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
