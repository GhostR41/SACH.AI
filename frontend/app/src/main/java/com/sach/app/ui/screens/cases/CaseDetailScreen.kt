package com.sach.app.ui.screens.cases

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
import androidx.hilt.navigation.compose.hiltViewModel
import com.sach.app.data.model.TimelineEvent
import com.sach.app.data.model.TimelineEventType
import com.sach.app.ui.components.*
import com.sach.app.ui.theme.StatusAmber
import com.sach.app.ui.theme.StatusAmberLight
import com.sach.app.ui.theme.StatusGreen
import com.sach.app.ui.theme.StatusGreenLight
import com.sach.app.viewmodel.CasesViewModel

@Composable
fun CaseDetailScreen(
    caseId: String,
    onNavigateBack: () -> Unit,
    onNavigateToEvidenceInput: (String?) -> Unit,
    viewModel: CasesViewModel = hiltViewModel(),
) {
    val colors = MaterialTheme.colorScheme

    LaunchedEffect(caseId) { viewModel.selectCase(caseId) }
    val uiState by viewModel.uiState.collectAsState()
    val case = uiState.selectedCase

    Column(
        modifier = Modifier.fillMaxSize().background(colors.surface),
    ) {
        SachTopAppBar(
            title = "Case #${caseId}",
            showBackButton = true,
            onBackClick = onNavigateBack,
        )

        if (case == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = colors.primary)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // ── Case Header ──
                item {
                    SachCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    case.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.onSurface,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "${case.platform.displayName} · ${case.issueType.displayName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            SachBadge(
                                text = case.status.displayName,
                                backgroundColor = when {
                                    case.status.displayName.contains("Review") -> StatusAmberLight
                                    case.status.displayName == "Resolved" -> StatusGreenLight
                                    else -> colors.primaryContainer
                                },
                                textColor = when {
                                    case.status.displayName.contains("Review") -> StatusAmber
                                    case.status.displayName == "Resolved" -> StatusGreen
                                    else -> colors.primary
                                },
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            case.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface,
                        )
                    }
                }

                // ── Timeline ──
                if (case.timeline.isNotEmpty()) {
                    item {
                        Text(
                            "Timeline",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    items(case.timeline) { event ->
                        TimelineEventCard(event = event)
                    }
                }

                // ── Actions ──
                item {
                    Spacer(Modifier.height(8.dp))
                    SachButton(text = "Add Evidence", onClick = { onNavigateToEvidenceInput(case.id) })
                    Spacer(Modifier.height(8.dp))
                    SachButton(
                        text = "Send Follow-up",
                        onClick = { /* TODO */ },
                        variant = ButtonVariant.Secondary,
                    )
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun TimelineEventCard(event: TimelineEvent) {
    val colors = MaterialTheme.colorScheme

    val eventIcon = when (event.type) {
        TimelineEventType.APPEAL_GENERATED -> Icons.Filled.AutoAwesome
        TimelineEventType.APPEAL_SUBMITTED -> Icons.Filled.Send
        TimelineEventType.PLATFORM_RESPONSE -> Icons.Filled.Reply
        TimelineEventType.EVIDENCE_ADDED -> Icons.Filled.AttachFile
        TimelineEventType.FOLLOW_UP -> Icons.Filled.Schedule
        TimelineEventType.RESOLVED -> Icons.Filled.CheckCircle
    }

    Row(modifier = Modifier.fillMaxWidth()) {
        // Timeline dot + line
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(32.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(eventIcon, null, tint = colors.primary, modifier = Modifier.size(16.dp))
            }
        }

        Spacer(Modifier.width(12.dp))

        SachCard(modifier = Modifier.weight(1f)) {
            Text(
                event.title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                event.description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                event.date,
                style = MaterialTheme.typography.labelSmall,
                color = colors.outline,
            )
        }
    }
}
