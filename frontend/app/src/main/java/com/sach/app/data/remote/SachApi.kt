package com.sach.app.data.remote

import com.sach.app.data.model.AccountHealth
import com.sach.app.data.model.CollectiveSignal
import com.sach.app.data.model.EarningsInsight
import com.sach.app.data.model.User
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PUT
import retrofit2.http.Query

interface SachApi {

    @GET("auth/profile")
    suspend fun getProfile(): User

    @PUT("auth/profile")
    suspend fun updateProfile(@Body profileUpdate: Map<String, String>): User

    @GET("collective-signals/")
    suspend fun getCollectiveSignals(
        @Query("platform") platform: String? = null,
        @Query("region") region: String? = null
    ): List<CollectiveSignal>

    @GET("earnings")
    suspend fun getEarningsHistory(): List<EarningsRecordItem>

    @POST("earnings/analyze")
    suspend fun getEarningsInsight(@Body request: EarningsAnalyzeRequest): EarningsInsight

    @GET("account-health")
    suspend fun getAccountHealth(): AccountHealth

    @GET("appeals/")
    suspend fun getAppeals(): List<AppealListItem>

    @POST("translate/")
    suspend fun translateText(@Body request: TranslationRequest): TranslationResponse

    @Multipart
    @POST("evidence/upload")
    suspend fun uploadEvidence(
        @Part file: MultipartBody.Part,
    ): EvidenceUploadResponse
}

/**
 * Lightweight model for the appeals list endpoint response.
 * Matches the backend's AppealListItem Pydantic model.
 */
@kotlinx.serialization.Serializable
data class AppealListItem(
    val id: Int,
    @kotlinx.serialization.SerialName("evidence_id")
    val evidenceId: Int? = null,
    val status: String? = null,
    val language: String? = null,
    @kotlinx.serialization.SerialName("created_at")
    val createdAt: String? = null,
)

@kotlinx.serialization.Serializable
data class EarningsRecordItem(
    val id: Int,
    val platform: String? = null,
    val amount: Double? = null,
    @kotlinx.serialization.SerialName("hours_worked")
    val hoursWorked: Double? = null,
    @kotlinx.serialization.SerialName("orders_completed")
    val ordersCompleted: Int? = null,
)

@kotlinx.serialization.Serializable
data class EarningsAnalyzeRequest(
    @kotlinx.serialization.SerialName("daily_earnings")
    val dailyEarnings: List<Float>,
)

@kotlinx.serialization.Serializable
data class EvidenceUploadResponse(
    val id: Int,
    val platform: String? = null,
    @kotlinx.serialization.SerialName("penalty_amount")
    val penaltyAmount: Double? = null,
    val reason: String? = null,
    val status: String,
)

@kotlinx.serialization.Serializable
data class TranslationRequest(
    val text: String,
    @kotlinx.serialization.SerialName("target_language")
    val targetLanguage: String,
    @kotlinx.serialization.SerialName("source_language")
    val sourceLanguage: String? = null,
)

@kotlinx.serialization.Serializable
data class TranslationResponse(
    @kotlinx.serialization.SerialName("original_text")
    val originalText: String,
    @kotlinx.serialization.SerialName("translated_text")
    val translatedText: String,
    @kotlinx.serialization.SerialName("source_language")
    val sourceLanguage: String? = null,
    @kotlinx.serialization.SerialName("target_language")
    val targetLanguage: String,
    val provider: String,
)
