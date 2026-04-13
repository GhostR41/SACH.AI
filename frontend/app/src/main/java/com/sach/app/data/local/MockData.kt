package com.sach.app.data.local

import com.sach.app.data.model.*

/**
 * Mock data matching the Stitch design screens.
 *
 * TODO: Replace with real API calls in production.
 * All mock data is consolidated here for easy identification and swap-out.
 * Search for "MockData" references to find all usage points.
 */
object MockData {

    val currentUser = User(
        id = "user_001",
        fullName = "Rahul",
        email = "rahul@example.com",
        phone = "+91 9876543210",
        avatarUrl = "",
        primaryPlatform = GigPlatform.SWIGGY,
        city = "Mumbai",
        whatsAppOptIn = true,
        language = "en",
        isOnboarded = true,
    )

    val weeklyEarnings = listOf(
        WeeklyEarning("Mon", 320f),
        WeeklyEarning("Tue", 480f),
        WeeklyEarning("Wed", 360f),
        WeeklyEarning("Thu", 560f),
        WeeklyEarning("Fri", 720f),
        WeeklyEarning("Sat", 600f),
        WeeklyEarning("Sun", 680f),
    )

    val totalWeeklyEarnings = "₹ 2,412.50"
    val earningsChangePercent = "+14.2%"

    val recentTransactions = listOf(
        Transaction(
            id = "txn_001",
            title = "Standard Transfer",
            subtitle = "24 Oct, 09:12",
            amount = "+₹450.00",
            isPositive = true,
            iconName = "account_balance",
        ),
        Transaction(
            id = "txn_002",
            title = "Platform Fee Reversal",
            subtitle = "22 Oct, 14:05",
            amount = "+₹12.40",
            isPositive = true,
            iconName = "receipt_long",
        ),
        Transaction(
            id = "txn_003",
            title = "Incentive Bonus",
            subtitle = "21 Oct, 18:30",
            amount = "+₹200.00",
            isPositive = true,
            iconName = "emoji_events",
        ),
        Transaction(
            id = "txn_004",
            title = "Platform Fee",
            subtitle = "20 Oct, 11:45",
            amount = "-₹35.00",
            isPositive = false,
            iconName = "remove_circle",
        ),
    )

    val activeCases = listOf(
        Case(
            id = "882-TA",
            platform = GigPlatform.SWIGGY,
            issueType = IssueType.HIDDEN_RESTRICTION,
            status = CaseStatus.UNDER_REVIEW,
            title = "Transparency Request — Shadow Restriction",
            description = "Requesting full algorithmic transparency data for account visibility patterns detected since October 15.",
            createdAt = "2024-10-18",
            lastUpdated = "2024-10-24",
            timeline = listOf(
                TimelineEvent("t1", "Appeal Generated", "AI-assisted appeal letter created with evidence package.", "Oct 18, 2024", TimelineEventType.APPEAL_GENERATED),
                TimelineEvent("t2", "Submitted to Swiggy", "Formal transparency request sent via registered channel.", "Oct 19, 2024", TimelineEventType.APPEAL_SUBMITTED),
                TimelineEvent("t3", "Evidence Added", "Added screenshots of order drops and payout anomalies.", "Oct 20, 2024", TimelineEventType.EVIDENCE_ADDED),
                TimelineEvent("t4", "Awaiting Response", "Platform has 14 days to respond per policy.", "Oct 24, 2024", TimelineEventType.FOLLOW_UP),
            ),
        ),
        Case(
            id = "901-PR",
            platform = GigPlatform.ZOMATO,
            issueType = IssueType.PAYOUT_ISSUE,
            status = CaseStatus.SUBMITTED,
            title = "Missing Payout — Week 42",
            description = "Payout for week 42 deliveries not received. ₹1,240 outstanding.",
            createdAt = "2024-10-22",
            lastUpdated = "2024-10-23",
            timeline = listOf(
                TimelineEvent("t1", "Case Created", "Payout discrepancy identified and documented.", "Oct 22, 2024", TimelineEventType.APPEAL_GENERATED),
                TimelineEvent("t2", "Appeal Submitted", "Formal payout inquiry sent to Zomato support.", "Oct 23, 2024", TimelineEventType.APPEAL_SUBMITTED),
            ),
        ),
    )

    val closedCases = listOf(
        Case(
            id = "756-WP",
            platform = GigPlatform.UBER,
            issueType = IssueType.PENALTY,
            status = CaseStatus.RESOLVED,
            title = "Cancellation Penalty Reversal",
            description = "Successfully reversed unfair cancellation penalty of ₹150.",
            createdAt = "2024-09-28",
            lastUpdated = "2024-10-05",
            timeline = emptyList(),
        ),
    )

    val documents = listOf(
        Document("doc_001", "Transparency Request — Swiggy", DocumentType.APPEAL, GigPlatform.SWIGGY, "882-TA", "Oct 18, 2024", 24),
        Document("doc_002", "Order Drop Screenshots", DocumentType.EVIDENCE, GigPlatform.SWIGGY, "882-TA", "Oct 20, 2024", 1240),
        Document("doc_003", "Payout Inquiry — Zomato", DocumentType.APPEAL, GigPlatform.ZOMATO, "901-PR", "Oct 23, 2024", 18),
        Document("doc_004", "Weekly Payout Summary", DocumentType.PAYOUT_SUMMARY, GigPlatform.SWIGGY, null, "Oct 21, 2024", 32),
        Document("doc_005", "Penalty Reversal Confirmation", DocumentType.PLATFORM_RESPONSE, GigPlatform.UBER, "756-WP", "Oct 05, 2024", 12),
    )

    val earningsBreakdown = listOf(
        Earning("e1", GigPlatform.SWIGGY, "Oct 24", EarningType.BASE_PAY, 1200.0, "Base pay — 24 deliveries"),
        Earning("e2", GigPlatform.SWIGGY, "Oct 24", EarningType.INCENTIVE, 350.0, "Peak hour incentive"),
        Earning("e3", GigPlatform.SWIGGY, "Oct 24", EarningType.TIP, 180.0, "Customer tips"),
        Earning("e4", GigPlatform.SWIGGY, "Oct 24", EarningType.PLATFORM_FEE, -85.0, "Platform commission"),
        Earning("e5", GigPlatform.ZOMATO, "Oct 23", EarningType.BASE_PAY, 980.0, "Base pay — 18 deliveries"),
        Earning("e6", GigPlatform.ZOMATO, "Oct 23", EarningType.BONUS, 200.0, "Completion bonus"),
        Earning("e7", GigPlatform.UBER, "Oct 22", EarningType.PAYOUT, 450.0, "Weekly payout"),
        Earning("e8", GigPlatform.SWIGGY, "Oct 22", EarningType.FEE_REVERSAL, 12.40, "Fee reversal — dispute won"),
    )

    val supportedLanguages = listOf(
        "English" to "en",
        "हिंदी" to "hi",
        "தமிழ்" to "ta",
        "తెలుగు" to "te",
        "ಕನ್ನಡ" to "kn",
        "मराठी" to "mr",
        "বাংলা" to "bn",
        "ગુજરાતી" to "gu",
    )

    // Health check status
    val healthStatus = "all_clear" // "all_clear" | "patterns_detected" | "action_needed"
    val healthMessage = "No suspicious patterns detected in your recent activity."

    val filesCount = 12
    val totalSizeMb = "4.2 MB"

    // ============================================================================
    // Collective Signal — Community alerts (backend-ready)
    // TODO: Replace with CollectiveSignalRepository.getActiveSignals() from API
    // ============================================================================

    val collectiveSignals = listOf(
        CollectiveSignal(
            id = 1,
            platform = "swiggy",
            patternType = "penalty",
            title = "Unfair Cancellation Penalty",
            description = "Multiple partners report identical ₹50 cancellation penalties for customer-initiated cancellations.",
            affectedCount = 742,
            regionLabel = "Mumbai Metro",
            region = "Mumbai Metro",
            detectedDate = "Oct 23, 2024",
            severity = "HIGH",
            isVerified = true,
        ),
        CollectiveSignal(
            id = 2,
            platform = "zomato",
            patternType = "hidden_restriction",
            title = "Reduced Order Visibility",
            description = "Partners in specific zones report 40% fewer order assignments compared to last week.",
            affectedCount = 318,
            regionLabel = "Pune Urban",
            region = "Pune Urban",
            detectedDate = "Oct 22, 2024",
            severity = "MEDIUM",
            isVerified = false,
        ),
        CollectiveSignal(
            id = 3,
            platform = "uber",
            patternType = "payout_issue",
            title = "Delayed Weekly Payout",
            description = "Week 42 payouts delayed by 3+ days for partners across multiple cities.",
            affectedCount = 1264,
            regionLabel = "Pan-India",
            region = "Pan-India",
            detectedDate = "Oct 24, 2024",
            severity = "HIGH",
            isVerified = true,
        ),
    )

    // AI Insights for Earnings Hub
    val earningsInsight = EarningsInsight(
        summary = "Your earnings this week are 14.2% higher than last week, driven primarily by peak hour incentives.",
        anomalies = listOf(
            AnomalyItem(platform = "swiggy", zScore = -2.1f, impact = "significant_drop"),
            AnomalyItem(platform = "zomato", zScore = -1.7f, impact = "significant_drop"),
        ),
        recommendation = "Consider filing a fee clarification request for the Oct 24 platform commission.",
        stats = mapOf("avg" to 450.5f, "std" to 85.2f),
    )

    // Account Health details
    val accountHealthData = AccountHealth(
        riskIndex = 94,
        orderDropPercent = "3.1%",
        reachScore = 87,
        activityBaseline = listOf(92, 88, 91, 85, 94, 90, 87),
        sachAnalysis = "Your account shows consistent performance above platform benchmarks. Minor dip in reach score correlates with zone reassignment on Oct 20.",
        nextSteps = listOf(
            "Monitor order flow for next 48 hours",
            "Document any further order drops",
            "Review payout summary for anomaly patterns",
        ),
    )
}
