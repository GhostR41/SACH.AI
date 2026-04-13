package com.sach.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String = "",
    @SerialName("full_name")
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    @SerialName("avatar_url")
    val avatarUrl: String = "",
    @SerialName("primary_platform")
    val primaryPlatform: GigPlatform = GigPlatform.SWIGGY,
    val city: String = "",
    @SerialName("whatsapp_opt_in")
    val whatsAppOptIn: Boolean = false,
    val language: String = "en",
    @SerialName("is_onboarded")
    val isOnboarded: Boolean = false,
    @SerialName("platform_ids")
    val platformIds: Map<String, String>? = null
)

@Serializable
enum class GigPlatform(val displayName: String, val iconName: String) {
    SWIGGY("Swiggy", "restaurant"),
    ZOMATO("Zomato", "fastfood"),
    UBER("Uber", "local_taxi"),
    OLA("Ola", "directions_car"),
    BLINKIT("Blinkit", "shopping_bag"),
    ZEPTO("Zepto", "bolt"),
    OTHER("Other", "work"),
}

@Serializable
data class Case(
    val id: String,
    val platform: GigPlatform,
    @SerialName("issue_type")
    val issueType: IssueType,
    val status: CaseStatus,
    val title: String,
    val description: String,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("last_updated")
    val lastUpdated: String,
    val timeline: List<TimelineEvent> = emptyList(),
)

@Serializable
enum class IssueType(val displayName: String, val iconName: String) {
    HIDDEN_RESTRICTION("Hidden Restriction", "visibility_off"),
    ACCOUNT_WARNING("Account Warning", "warning"),
    PENALTY("Penalty", "gavel"),
    PAYOUT_ISSUE("Payout Issue", "account_balance"),
    ORDER_DROP("Order/Trip Drop", "trending_down"),
}

@Serializable
enum class CaseStatus(val displayName: String) {
    DRAFT("Draft"),
    SUBMITTED("Submitted"),
    UNDER_REVIEW("Under Review"),
    PLATFORM_REPLIED("Platform Replied"),
    RESOLVED("Resolved"),
    ESCALATED("Escalated"),
    CLOSED("Closed"),
}

@Serializable
data class TimelineEvent(
    val id: String,
    val title: String,
    val description: String,
    val date: String,
    val type: TimelineEventType,
)

@Serializable
enum class TimelineEventType {
    APPEAL_GENERATED,
    APPEAL_SUBMITTED,
    PLATFORM_RESPONSE,
    EVIDENCE_ADDED,
    FOLLOW_UP,
    RESOLVED,
}

@Serializable
data class Document(
    val id: String,
    val title: String,
    val type: DocumentType,
    val platform: GigPlatform,
    @SerialName("case_id")
    val caseId: String? = null,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("size_kb")
    val sizeKb: Int,
)

@Serializable
enum class DocumentType(val displayName: String, val iconName: String) {
    APPEAL("Appeal Letter", "description"),
    EVIDENCE("Evidence", "photo_camera"),
    PLATFORM_RESPONSE("Platform Response", "mail"),
    LEGAL_NOTICE("Legal Notice", "policy"),
    PAYOUT_SUMMARY("Payout Summary", "receipt_long"),
}

@Serializable
data class Earning(
    val id: String,
    val platform: GigPlatform,
    val date: String,
    val type: EarningType,
    val amount: Double,
    val description: String,
)

@Serializable
enum class EarningType(val displayName: String) {
    BASE_PAY("Base Pay"),
    INCENTIVE("Incentive"),
    BONUS("Bonus"),
    TIP("Tip"),
    PLATFORM_FEE("Platform Fee"),
    FEE_REVERSAL("Fee Reversal"),
    PENALTY_DEDUCTION("Penalty Deduction"),
    PAYOUT("Payout"),
}

@Serializable
data class Transaction(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: String,
    @SerialName("is_positive")
    val isPositive: Boolean,
    @SerialName("icon_name")
    val iconName: String,
)

@Serializable
data class WeeklyEarning(
    val day: String,
    val amount: Float,
)

@Serializable
enum class SignalSeverity { LOW, MEDIUM, HIGH }

/**
 * CollectiveSignal — used by both the local UI mock layer and the backend API.
 *
 * The constructor accepts two shapes:
 *   1. **Backend response**: Uses `id: Int`, `platform: String?`, `region`, `patternType`, `severity: String?`, etc.
 *   2. **Local mock / UI**: Uses the convenience constructor with `GigPlatform`, `SignalSeverity` enum, `title`, etc.
 *
 * The UI always reads the high-level properties (`title`, `description`, `regionLabel`,
 * `severityLevel`, `platformEnum`, etc.) which transparently map from whichever shape was used.
 */
@Serializable
data class CollectiveSignal(
    val id: Int = 0,
    // --- Backend-native fields ---
    val platform: String? = null,
    val region: String? = null,
    @SerialName("pattern_type")
    val patternType: String? = null,
    val severity: String? = null,
    @SerialName("affected_count")
    val affectedCount: Int = 0,
    @SerialName("is_verified")
    val isVerified: Boolean = false,
    @SerialName("last_detected_at")
    val lastDetectedAt: String? = null,
    val description: String? = null,
    @SerialName("signal_type")
    val signalType: String? = null,

    // --- UI convenience fields (populated by MockData, ignored by backend JSON) ---
    val title: String = "",
    val regionLabel: String = "",
    val detectedDate: String = "",
) {
    /** Resolved severity as the enum the UI `when`-branches on. */
    val severityLevel: SignalSeverity
        get() = when (severity?.uppercase()) {
            "HIGH" -> SignalSeverity.HIGH
            "MEDIUM" -> SignalSeverity.MEDIUM
            "LOW" -> SignalSeverity.LOW
            else -> SignalSeverity.LOW
        }

    /** Display-ready platform name. */
    val platformDisplay: String
        get() = platform?.replaceFirstChar { it.uppercase() } ?: "Unknown"
}

// Legacy UI model mappings (keeping old vals temporarily if UI breaks, but mostly matching backend response)

@Serializable
data class EarningsInsight(
    val summary: String,
    val anomalies: List<AnomalyItem> = emptyList(),
    val recommendation: String? = null,
    val stats: Map<String, Float> = emptyMap(),
)

@Serializable
data class AnomalyItem(
    val platform: String? = null,
    @SerialName("z_score")
    val zScore: Float = 0f,
    val impact: String = "",
) {
    /** Human-readable description for UI display */
    val description: String
        get() = "${platform?.replaceFirstChar { it.uppercase() } ?: "Unknown"}: $impact (z=${zScore})"
}

@Serializable
data class AccountHealth(
    @SerialName("riskIndex")
    val riskIndex: Int,
    @SerialName("orderDropPercent")
    val orderDropPercent: String,
    @SerialName("reachScore")
    val reachScore: Int,
    @SerialName("activityBaseline")
    val activityBaseline: List<Int>,
    @SerialName("sachAnalysis")
    val sachAnalysis: String,
    @SerialName("nextSteps")
    val nextSteps: List<String>,
)
