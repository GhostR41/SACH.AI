package com.sach.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sach.app.data.model.Earning
import com.sach.app.data.model.EarningType
import com.sach.app.ui.components.*
import com.sach.app.ui.theme.SachTheme
import com.sach.app.ui.theme.StatusAmber
import com.sach.app.ui.theme.StatusAmberLight
import com.sach.app.ui.theme.StatusGreen
import com.sach.app.ui.theme.StatusGreenLight
import com.sach.app.viewmodel.EarningsViewModel

@Composable
fun EarningsHubScreen(
    onNavigateBack: () -> Unit,
    viewModel: EarningsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = MaterialTheme.colorScheme
    val extended = SachTheme.extendedColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface),
    ) {
        SachTopAppBar(
            title = "Earnings Hub",
            showBackButton = true,
            onBackClick = onNavigateBack,
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ── Earnings Summary ──
            item {
                SachCard {
                    Text(
                        "Total Earnings",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Text(
                            uiState.totalEarnings,
                            style = MaterialTheme.typography.displaySmall,
                            color = colors.onBackground,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        SachBadge(
                            text = uiState.earningsChange,
                            backgroundColor = StatusGreenLight,
                            textColor = StatusGreen,
                        )
                    }
                }
            }

            // ── Period Selector ──
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("Day", "Week", "Month").forEach { period ->
                        val selected = (period == "Week" && uiState.period == "This Week") ||
                                uiState.period.contains(period, ignoreCase = true)
                        PlatformFilterChip(
                            label = period,
                            selected = selected || (period == "Week" && uiState.period == "This Week"),
                            onClick = { viewModel.selectPeriod("This $period") },
                        )
                    }
                }
            }

            // ── Bar Chart ──
            item {
                SachCard {
                    Text(
                        "Weekly Overview",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        val maxEarning = uiState.weeklyEarnings.maxOfOrNull { it.amount }?.coerceAtLeast(1f) ?: 1f
                        uiState.weeklyEarnings.forEachIndexed { i, earning ->
                            val heightFraction = earning.amount / maxEarning
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.7f)
                                        .fillMaxHeight(heightFraction)
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(
                                            if (i >= uiState.weeklyEarnings.size - 2)
                                                colors.primary
                                            else
                                                colors.primaryContainer
                                        ),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                    ) {
                        uiState.weeklyEarnings.forEach { earning ->
                            Text(
                                earning.day,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.outline,
                            )
                        }
                    }
                }
            }

            // ── SACH AI Insight ──
            item {
                SachCard(accentColor = colors.primary) {
                    val insight = uiState.insight
                    if (insight == null) {
                        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = colors.primary)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                null,
                                tint = colors.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "SACH Insight",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            insight.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface,
                        )

                        if (insight.anomalies.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "Anomalies Detected",
                                style = MaterialTheme.typography.labelLarge,
                                color = StatusAmber,
                            )
                            Spacer(Modifier.height(4.dp))
                            insight.anomalies.forEach { anomaly ->
                                Row(
                                    modifier = Modifier.padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Text("•", color = StatusAmber, modifier = Modifier.padding(end = 8.dp))
                                    Text(
                                        anomaly.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.primaryContainer.copy(alpha = 0.5f),
                        ) {
                            Text(
                                insight.recommendation ?: "No specific recommendation at this time.",
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = colors.primary,
                            )
                        }
                    }
                }
            }

            // ── Platform Filter ──
            item {
                Text(
                    "Breakdown by Platform",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PlatformFilterChip(
                        label = "All",
                        selected = uiState.selectedPlatform == null,
                        onClick = { viewModel.selectPlatform(null) },
                    )
                    PlatformFilterChip(
                        label = "Swiggy",
                        selected = uiState.selectedPlatform?.displayName == "Swiggy",
                        onClick = { viewModel.selectPlatform(com.sach.app.data.model.GigPlatform.SWIGGY) },
                    )
                    PlatformFilterChip(
                        label = "Zomato",
                        selected = uiState.selectedPlatform?.displayName == "Zomato",
                        onClick = { viewModel.selectPlatform(com.sach.app.data.model.GigPlatform.ZOMATO) },
                    )
                }
            }

            // ── Earnings List ──
            items(uiState.earnings) { earning ->
                EarningRow(earning)
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun EarningRow(earning: Earning) {
    val colors = MaterialTheme.colorScheme
    val extended = SachTheme.extendedColors
    val isNegative = earning.amount < 0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = when (earning.type) {
                    EarningType.BASE_PAY -> Icons.Filled.WorkOutline
                    EarningType.INCENTIVE -> Icons.Filled.TrendingUp
                    EarningType.BONUS -> Icons.Filled.EmojiEvents
                    EarningType.TIP -> Icons.Filled.Favorite
                    EarningType.PLATFORM_FEE -> Icons.Filled.RemoveCircle
                    EarningType.FEE_REVERSAL -> Icons.Filled.Replay
                    EarningType.PENALTY_DEDUCTION -> Icons.Filled.Warning
                    EarningType.PAYOUT -> Icons.Filled.AccountBalance
                },
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = colors.onSecondaryContainer,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                earning.description,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
            )
            Text(
                "${earning.platform.displayName} · ${earning.date}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.outline,
            )
        }
        Text(
            "${if (isNegative) "-" else "+"}₹${String.format("%.2f", kotlin.math.abs(earning.amount))}",
            style = MaterialTheme.typography.labelLarge,
            color = if (isNegative) colors.error else extended.statusGreen,
            fontWeight = FontWeight.Bold,
        )
    }
}
