package com.sach.app.ui.screens.cases

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sach.app.ui.components.*
import com.sach.app.ui.i18n.tr

@Composable
fun AppealReviewScreen(
    onNavigateBack: () -> Unit,
    onEdit: () -> Unit = {},
    onDownload: () -> Unit = {},
    onShare: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            SachTopAppBar(
                title = tr("Review Appeal"),
                showBackButton = true,
                onBackClick = onNavigateBack,
            ) {
                StepIndicator(currentStep = 3, totalSteps = 3)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Summary Card
                SachCard {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(colors.primaryContainer, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Gavel, contentDescription = null, tint = colors.onPrimaryContainer)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(tr("Identified Issue"), style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                                Text(tr("Low Acceptance Rate"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SachBadge(text = tr("DPDPA 2023 Sec 12"), backgroundColor = colors.secondaryContainer, textColor = colors.onSecondaryContainer)
                            SachBadge(text = tr("Right to Explanation"), backgroundColor = colors.secondaryContainer, textColor = colors.onSecondaryContainer)
                        }
                    }
                }

                SachCard(accentColor = colors.tertiary, elevated = false) {
                    Text(
                        tr("What to check before sending"),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(8.dp))
                    listOf(
                        tr("Confirm the issue matches your evidence."),
                        tr("Edit the appeal if the platform, date, or facts are wrong."),
                        tr("Download or share only after reviewing the final draft."),
                    ).forEachIndexed { index, step ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(colors.tertiaryContainer, RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onTertiaryContainer,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Document Preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(8.dp))
                        .background(colors.surfaceContainerLowest, RoundedCornerShape(8.dp))
                        .padding(24.dp)
                ) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(32.dp)
                            .background(colors.surfaceContainerHigh, RoundedCornerShape(8.dp))
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = tr("Edit appeal"), modifier = Modifier.size(16.dp), tint = colors.primary)
                    }

                    Column {
                        Text(tr("FORMAL APPEAL DRAFT"), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.outline)
                        Spacer(Modifier.height(4.dp))
                        Text(tr("Date: October 24, 2024"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            tr("To the Platform Compliance Team,\n\n" +
                            "I am writing to formally contest the recent automated decision regarding my account status, specifically citing a Low Acceptance Rate as the primary cause for restricted access.\n\n" +
                            "Under the DPDPA 2023 (Section 12) and the principle of the Right to Explanation, I request a comprehensive breakdown of the algorithmic factors that contributed to this determination. My records indicate that external circumstances beyond my control—including technical latency and safety concerns—influenced these metrics.\n\n" +
                            "Furthermore, I am exercising my right to human intervention in the review of this automated decision. I believe that a manual audit will demonstrate my continued commitment to the platform's service standards.\n\n" +
                            "I look forward to your detailed response within the legally mandated timeframe.\n\n" +
                            "Sincerely,"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface
                        )
                        Spacer(Modifier.height(24.dp))
                        Text(tr("Digital Signature Applied"), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.onSurface, modifier = Modifier.border(0.dp, colors.outline).padding(bottom = 4.dp))
                    }
                }
            }
        }

        // Bottom Actions
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(colors.surface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SachButton(
                text = tr("Download PDF"),
                onClick = onDownload,
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Filled.Download,
                variant = SachButtonVariant.PRIMARY
            )
            SachButton(
                text = tr("Share via WhatsApp"),
                onClick = onShare,
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Filled.Share,
                variant = SachButtonVariant.SECONDARY
            )
            Text(
                tr("GENERATED BY SACH AI"),
                style = MaterialTheme.typography.labelSmall,
                color = colors.outline,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp)
            )
        }
    }
}
