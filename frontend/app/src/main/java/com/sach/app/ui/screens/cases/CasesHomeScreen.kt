package com.sach.app.ui.screens.cases

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sach.app.data.model.Case
import com.sach.app.data.model.CaseStatus
import com.sach.app.ui.components.*
import com.sach.app.ui.theme.StatusAmber
import com.sach.app.ui.theme.StatusAmberLight
import com.sach.app.ui.theme.StatusGreen
import com.sach.app.ui.theme.StatusGreenLight
import com.sach.app.viewmodel.CasesViewModel

@Composable
fun CasesHomeScreen(
    onNavigateToCaseDetail: (String) -> Unit,
    onNavigateToAppealGenerator: () -> Unit,
    viewModel: CasesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier.fillMaxSize().background(colors.surface),
    ) {
        SachTopAppBar(title = "Cases", showAvatar = true)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // ── New Appeal CTA ──
            item {
                SachButton(
                    text = "Start New Appeal",
                    onClick = onNavigateToAppealGenerator,
                )
            }

            // ── Active Cases ──
            if (uiState.activeCases.isNotEmpty()) {
                item {
                    Text(
                        "Active Cases",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                }
                items(uiState.activeCases) { case ->
                    CaseCard(case = case, onClick = { onNavigateToCaseDetail(case.id) })
                }
            }

            // ── Closed Cases ──
            if (uiState.closedCases.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Resolved",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                }
                items(uiState.closedCases) { case ->
                    CaseCard(case = case, onClick = { onNavigateToCaseDetail(case.id) })
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun CaseCard(case: Case, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme

    val statusColor = when (case.status) {
        CaseStatus.UNDER_REVIEW, CaseStatus.SUBMITTED -> StatusAmber
        CaseStatus.RESOLVED -> StatusGreen
        else -> colors.outline
    }
    val statusBg = when (case.status) {
        CaseStatus.UNDER_REVIEW, CaseStatus.SUBMITTED -> StatusAmberLight
        CaseStatus.RESOLVED -> StatusGreenLight
        else -> colors.surfaceContainerHigh
    }

    SachCard(
        onClick = onClick,
        accentColor = when (case.status) {
            CaseStatus.RESOLVED -> StatusGreen
            CaseStatus.UNDER_REVIEW -> StatusAmber
            else -> colors.primary
        },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "#${case.id}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        case.platform.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.outline,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    case.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    case.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                )
            }
            Spacer(Modifier.width(8.dp))
            SachBadge(
                text = case.status.displayName,
                backgroundColor = statusBg,
                textColor = statusColor,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "Updated ${case.lastUpdated}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.outline,
            )
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                null,
                tint = colors.outline,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
