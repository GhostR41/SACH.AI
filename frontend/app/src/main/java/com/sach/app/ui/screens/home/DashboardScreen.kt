package com.sach.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sach.app.data.model.CollectiveSignal
import com.sach.app.data.model.SignalSeverity
import com.sach.app.data.model.Transaction
import com.sach.app.ui.components.SachBadge
import com.sach.app.ui.components.SachCard
import com.sach.app.ui.theme.SachTheme
import com.sach.app.ui.theme.StatusGreen
import com.sach.app.ui.theme.StatusGreenLight
import com.sach.app.ui.theme.StatusAmber
import com.sach.app.ui.theme.StatusAmberLight
import com.sach.app.ui.theme.StatusRed
import com.sach.app.ui.theme.StatusRedLight
import com.sach.app.ui.i18n.tr
import com.sach.app.viewmodel.DashboardViewModel

@Composable
fun DashboardScreen(
    onNavigateToEarnings: () -> Unit,
    onNavigateToHealthCheck: () -> Unit,
    onNavigateToDocumentVault: () -> Unit,
    onNavigateToAppealGenerator: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = MaterialTheme.colorScheme
    val extended = SachTheme.extendedColors

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // ── Greeting ──
        item {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Text(
                    text = tr("Good morning,"),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = uiState.userName,
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.onBackground,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(StatusGreen),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr("All systems synced"),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }

        // ── Next Step Card ──
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(colors.primaryContainer, colors.primary.copy(alpha = 0.85f))
                        )
                    )
                    .padding(24.dp),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = colors.onPrimaryContainer,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            tr("NEXT STEP"),
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                            color = colors.onPrimaryContainer,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        uiState.nextStepTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.onPrimaryContainer,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        uiState.nextStepDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onPrimaryContainer.copy(alpha = 0.8f),
                    )
                    Spacer(Modifier.height(20.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surfaceContainerLowest.copy(alpha = 0.9f),
                    ) {
                        Text(
                            tr("Take Action →"),
                            modifier = Modifier
                                .clickable { /* TODO */ }
                                .padding(vertical = 14.dp)
                                .fillMaxWidth(),
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = colors.primary,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        // ── Earnings Hub Card ──
        item {
            SachCard(onClick = onNavigateToEarnings) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column {
                        Text(
                            tr("This Week's Earnings"),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                        )
                        Text(
                            uiState.totalEarnings,
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.onBackground,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    SachBadge(
                        text = uiState.earningsChange,
                        backgroundColor = StatusGreenLight,
                        textColor = StatusGreen,
                    )
                }
                Spacer(Modifier.height(12.dp))
                // Mini bar chart
                Row(
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    val maxEarning = uiState.weeklyEarnings.maxOfOrNull { it.amount }?.coerceAtLeast(1f) ?: 1f
                    uiState.weeklyEarnings.forEachIndexed { i, earning ->
                        val heightFraction = earning.amount / maxEarning
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(heightFraction)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(
                                    if (i >= uiState.weeklyEarnings.size - 2)
                                        colors.primary.copy(alpha = 0.7f)
                                    else
                                        colors.primaryContainer.copy(alpha = 0.5f)
                                ),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(tr("View Breakdown"), style = MaterialTheme.typography.titleSmall, color = colors.onSurfaceVariant)
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = colors.primary, modifier = Modifier.size(20.dp))
                }
            }
        }

        // ── Health Check + Document Vault row ──
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Health Check
                SachCard(
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToHealthCheck,
                ) {
                    Icon(Icons.Outlined.Security, null, tint = colors.primary)
                    Spacer(Modifier.height(8.dp))
                    Text(tr("Health Check"), style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                    Text(tr("Restriction Scan"), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(StatusGreen),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(tr("All Clear"), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = StatusGreen)
                    }
                }

                // Document Vault
                SachCard(
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToDocumentVault,
                ) {
                    Icon(Icons.Filled.FolderOpen, null, tint = colors.tertiary)
                    Spacer(Modifier.height(8.dp))
                    Text(tr("Case History"), style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                    Text(tr("Document Vault"), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "${uiState.filesCount} Files · ${uiState.totalSize}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }

        // ── Appeal Generator Card ──
        item {
            SachCard(onClick = onNavigateToAppealGenerator, elevated = false) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.AutoAwesome, null, tint = colors.primary, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tr("Appeal Generator"), style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                        Text(tr("AI-powered legal drafting"), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = colors.outline)
                }
            }
        }

        // ── Collective Signal Section ──
        if (uiState.collectiveSignals.isNotEmpty()) {
            item {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            tr("Collective Signal"),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            tr("Community-sourced platform alerts"),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    SachBadge(
                        text = "${uiState.collectiveSignals.size} Active",
                        backgroundColor = StatusAmberLight,
                        textColor = StatusAmber,
                    )
                }
            }

            items(uiState.collectiveSignals) { signal ->
                CollectiveSignalCard(signal = signal)
            }
        }

        // ── Recent Transactions ──
        item {
            Spacer(Modifier.height(8.dp))
            Text(
                tr("Recent Transactions"),
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface,
                fontWeight = FontWeight.Bold,
            )
        }

        items(uiState.recentTransactions) { txn ->
            TransactionRow(txn)
        }

        // Bottom spacer for nav bar
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

// ============================================================================
// Collective Signal Card
// ============================================================================

@Composable
private fun CollectiveSignalCard(signal: CollectiveSignal) {
    val colors = MaterialTheme.colorScheme
    val extended = SachTheme.extendedColors

    val severityColor = when (signal.severityLevel) {
        SignalSeverity.HIGH -> StatusRed
        SignalSeverity.MEDIUM -> StatusAmber
        SignalSeverity.LOW -> StatusGreen
    }
    val severityBg = when (signal.severityLevel) {
        SignalSeverity.HIGH -> StatusRedLight
        SignalSeverity.MEDIUM -> StatusAmberLight
        SignalSeverity.LOW -> StatusGreenLight
    }

    SachCard(accentColor = severityColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        signal.platformDisplay,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                    )
                    Spacer(Modifier.width(8.dp))
                    if (signal.isVerified == true) {
                        SachBadge(
                            text = "Verified",
                            backgroundColor = StatusGreenLight,
                            textColor = StatusGreen,
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    signal.title.ifEmpty { signal.patternType ?: "Signal" },
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    signal.description ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                )
            }
            Spacer(Modifier.width(12.dp))
            SachBadge(
                text = signal.severityLevel.name,
                backgroundColor = severityBg,
                textColor = severityColor,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "${signal.affectedCount} partners affected",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = severityColor,
            )
            Text(
                signal.regionLabel.ifEmpty { signal.region ?: "" },
                style = MaterialTheme.typography.bodySmall,
                color = colors.outline,
            )
        }
    }
}

// ============================================================================
// Transaction Row
// ============================================================================

@Composable
private fun TransactionRow(txn: Transaction) {
    val colors = MaterialTheme.colorScheme
    val extended = SachTheme.extendedColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.AccountBalance,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = colors.onSecondaryContainer,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(txn.title, style = MaterialTheme.typography.labelLarge, color = colors.onSurface)
            Text(txn.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.outline)
        }
        Text(
            txn.amount,
            style = MaterialTheme.typography.labelLarge,
            color = if (txn.isPositive) extended.statusGreen else colors.error,
        )
    }
}
