package com.sach.app.ui.screens.cases

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.sach.app.data.model.IssueType
import com.sach.app.ui.components.*
import com.sach.app.ui.i18n.tr
import com.sach.app.ui.theme.StatusAmber
import com.sach.app.ui.theme.StatusAmberLight
import com.sach.app.ui.theme.StatusRed
import com.sach.app.ui.theme.StatusRedLight

@Composable
fun AppealGeneratorScreen(
    onNavigateBack: () -> Unit,
    onNavigateNext: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var selectedIssue by remember { mutableStateOf<IssueType?>(null) }
    val issueCategories = listOf(
        Triple(IssueType.HIDDEN_RESTRICTION, tr("Your orders or trips suddenly dropped without explanation"), "High"),
        Triple(IssueType.ACCOUNT_WARNING, tr("You received a warning or notice on your account"), "Medium"),
        Triple(IssueType.PENALTY, tr("An unfair fine or deduction was applied to your earnings"), "High"),
        Triple(IssueType.PAYOUT_ISSUE, tr("Missing, delayed, or incorrect payout amounts"), "Medium"),
        Triple(IssueType.ORDER_DROP, tr("Sudden decrease in order/trip assignments"), "Medium"),
    )

    Column(
        modifier = Modifier.fillMaxSize().background(colors.surface),
    ) {
        SachTopAppBar(
            title = tr("Appeal Generator"),
            showBackButton = true,
            onBackClick = onNavigateBack,
        ) {
            StepIndicator(currentStep = 1, totalSteps = 3)
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // ── Step Title ──
            item {
                Text(
                    tr("Identify the Issue"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onSurface,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    tr("Select the type of issue you're experiencing. SACH will guide you through building a legally sound appeal."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }

            // ── Issue Type Cards ──
            items(issueCategories) { (issueType, description, severity) ->
                val isSelected = selectedIssue == issueType
                SachCard(
                    onClick = { selectedIssue = issueType },
                    accentColor = if (isSelected) colors.primary else null,
                    elevated = isSelected,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) colors.primaryContainer
                                    else colors.surfaceContainerHigh
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = when (issueType) {
                                    IssueType.HIDDEN_RESTRICTION -> Icons.Filled.VisibilityOff
                                    IssueType.ACCOUNT_WARNING -> Icons.Filled.Warning
                                    IssueType.PENALTY -> Icons.Filled.Gavel
                                    IssueType.PAYOUT_ISSUE -> Icons.Filled.AccountBalance
                                    IssueType.ORDER_DROP -> Icons.Filled.TrendingDown
                                },
                                contentDescription = null,
                                tint = if (isSelected) colors.primary else colors.onSurfaceVariant,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    tr(issueType.displayName),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.onSurface,
                                    fontWeight = FontWeight.Bold,
                                )
                                SachBadge(
                                    text = tr(severity),
                                    backgroundColor = if (severity == "High") StatusRedLight else StatusAmberLight,
                                    textColor = if (severity == "High") StatusRed else StatusAmber,
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                description,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // ── Next Button ──
            item {
                Spacer(Modifier.height(8.dp))
                SachButton(
                    text = tr("Next →"),
                    onClick = onNavigateNext,
                    enabled = selectedIssue != null,
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
