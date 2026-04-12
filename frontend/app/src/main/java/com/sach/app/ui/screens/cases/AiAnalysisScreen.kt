package com.sach.app.ui.screens.cases

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.sach.app.ui.components.*
import com.sach.app.ui.theme.StatusGreen
import com.sach.app.ui.theme.StatusGreenLight

@Composable
fun AiAnalysisScreen(
    onNavigateBack: () -> Unit,
    onGenerateAppeal: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface),
    ) {
        SachTopAppBar(
            title = "AI Legal Analysis",
            showBackButton = true,
            onBackClick = onNavigateBack,
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ── Status Badge ──
            item {
                SachCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(StatusGreenLight),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.CheckCircle, null, tint = StatusGreen, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                "SACH Review Complete",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.onSurface,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                "Analysis finished in 4.2 seconds",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // ── What SACH Detected ──
            item {
                SachCard(accentColor = colors.primary) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, null, tint = colors.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "What SACH Detected",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Based on your submitted evidence and account activity patterns, SACH has identified a potential algorithmic restriction on your Swiggy account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )
                    Spacer(Modifier.height(12.dp))
                    listOf(
                        "Order frequency dropped 47% after Oct 15 with no change in your schedule",
                        "Delivery radius appears artificially capped to 3km (normally 8km)",
                        "Peak hour assignments reduced despite high acceptance rate (94%)",
                    ).forEach { finding ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Text("•", color = colors.primary, modifier = Modifier.padding(end = 8.dp, top = 2.dp))
                            Text(
                                finding,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // ── Your Rights Under Indian Law ──
            item {
                SachCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Policy, null, tint = colors.tertiary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Your Rights Under Indian Law",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    listOf(
                        "DPDP Act 2023, Section 11" to "Right to request algorithmic transparency and explanation of automated decisions affecting your livelihood.",
                        "Consumer Protection Act" to "Platforms must not engage in unfair trade practices including opaque penalty systems.",
                        "Labour Code on Social Security" to "Gig workers have a right to timely payment and transparent work allocation.",
                    ).forEach { (title, desc) ->
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Text(
                                title,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primary,
                            )
                            Text(
                                desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // ── Evidence Summary ──
            item {
                SachCard {
                    Text(
                        "Evidence Analysis",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(8.dp))
                    listOf(
                        Triple("Order Drop Screenshots", "3 files analyzed", "Strong"),
                        Triple("Payout Summary Oct W3", "1 file analyzed", "Strong"),
                        Triple("Platform Response Email", "1 file analyzed", "Moderate"),
                    ).forEach { (title, subtitle, strength) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.AttachFile, null, tint = colors.outline, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.labelLarge, color = colors.onSurface)
                                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.outline)
                            }
                            SachBadge(
                                text = strength,
                                backgroundColor = if (strength == "Strong") StatusGreenLight else colors.secondaryContainer,
                                textColor = if (strength == "Strong") StatusGreen else colors.onSecondaryContainer,
                            )
                        }
                    }
                }
            }

            // ── Generate Appeal CTA ──
            item {
                SachButton(
                    text = "Generate Appeal Letter",
                    onClick = onGenerateAppeal,
                )
                Spacer(Modifier.height(8.dp))
                SachButton(
                    text = "Add More Evidence",
                    onClick = { /* TODO */ },
                    variant = ButtonVariant.Secondary,
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
