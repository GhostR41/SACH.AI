package com.sach.app.data.remote

import com.sach.app.data.model.AccountHealth
import com.sach.app.data.model.CollectiveSignal
import com.sach.app.data.model.EarningsInsight
import com.sach.app.data.model.User
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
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

    @POST("earnings/analyze")
    suspend fun getEarningsInsight(): EarningsInsight

    @GET("account-health")
    suspend fun getAccountHealth(): AccountHealth

    @GET("appeals/")
    suspend fun getAppeals(): List<AppealListItem>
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
