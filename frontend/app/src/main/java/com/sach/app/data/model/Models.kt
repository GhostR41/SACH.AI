package com.sach.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val avatarUrl: String = "",
    val primaryPlatform: GigPlatform = GigPlatform.SWIGGY,
    val city: String = "",
    val whatsAppOptIn: Boolean = false,
    val language: String = "en",
    val isOnboarded: Boolean = false,
)

@Serializable
enum class GigPlatform(val displayName: String, val iconName: String) {
    SWIGGY("Swiggy", "restaurant"),
    ZOMATO("Zomato", "fastfood"),
    UBER("Uber", "local_taxi"),
    OLA("Ola", "directions_car"),
    BLINKIT("Blinkit", "shopping_bag"),
    DUNZO("Dunzo", "delivery_dining"),
    ZEPTO("Zepto", "bolt"),
    OTHER("Other", "work"),
}

@Serializable
data class Case(
    val id: String,
    val platform: GigPlatform,
    val issueType: IssueType,
    val status: CaseStatus,
    val title: String,
    val description: String,
    val createdAt: String,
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
    val caseId: String? = null,
    val createdAt: String,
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

data class Transaction(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: String,
    val isPositive: Boolean,
    val iconName: String,
)

data class WeeklyEarning(
    val day: String,
    val amount: Float,
)

// ============================================================================
// Collective Signal — Community-sourced alerts
// TODO: Mirror backend CollectiveSignal API response model
// ============================================================================

enum class SignalSeverity { LOW, MEDIUM, HIGH }

/**
 * Represents a community-sourced alert about platform-wide issues.
 *
 * When the backend is ready, this model should map directly to the
 * API response from GET /api/v1/collective-signals.
 *
 * Fields:
 * - id: Unique signal identifier (from backend)
 * - platform: Which gig platform the signal relates to
 * - issueType: Category of the issue
 * - title: Short human-readable title
 * - description: Detailed explanation
 * - affectedCount: Number of affected gig workers
 * - regionLabel: Geographic label
 * - detectedDate: When the pattern was first detected
 * - severity: LOW / MEDIUM / HIGH
 * - isVerified: Whether SACH has verified the signal
 */
data class CollectiveSignal(
    val id: String,
    val platform: GigPlatform,
    val issueType: IssueType,
    val title: String,
    val description: String,
    val affectedCount: Int,
    val regionLabel: String,
    val detectedDate: String,
    val severity: SignalSeverity,
    val isVerified: Boolean,
)

// ============================================================================
// AI Insights — Earnings analysis
// TODO: Map to backend POST /api/v1/earnings/analyze response
// ============================================================================

data class EarningsInsight(
    val summary: String,
    val anomalies: List<String>,
    val recommendation: String,
)

// ============================================================================
// Account Health — Risk assessment
// TODO: Map to backend GET /api/v1/account-health response
// ============================================================================

data class AccountHealth(
    val riskIndex: Float,         // 0-100 score
    val orderDropPercent: Float,
    val reachScore: Float,        // 0-100 score
    val activityBaseline: List<Float>, // Last 7 days
    val sachAnalysis: String,     // AI-generated summary
    val nextSteps: List<String>,
)
