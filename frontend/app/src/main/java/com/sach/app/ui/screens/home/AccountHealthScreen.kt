package com.sach.app.ui.screens.home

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
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sach.app.ui.components.*
import com.sach.app.ui.i18n.tr
import com.sach.app.ui.theme.SachTheme
import com.sach.app.ui.theme.StatusGreen
import com.sach.app.ui.theme.StatusGreenLight
import com.sach.app.ui.theme.StatusAmber
import com.sach.app.ui.theme.StatusAmberLight
import com.sach.app.viewmodel.AccountHealthViewModel

@Composable
fun AccountHealthScreen(
    onNavigateBack: () -> Unit,
    onStartAppeal: () -> Unit,
    viewModel: AccountHealthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val health = uiState.health
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface),
    ) {
        SachTopAppBar(
            title = tr("Account Health"),
            showBackButton = true,
            onBackClick = onNavigateBack,
        )

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = colors.primary)
            }
            return@Column
        }

        if (uiState.error != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = uiState.error ?: tr("Failed to load account health"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.error,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SachButton(text = tr("Retry"), onClick = viewModel::refresh)
                }
            }
            return@Column
        }

        if (health == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = colors.primary)
            }
            return@Column
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ── Risk Index ──
            item {
                SachCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column {
                            Text(
                                "Risk Index",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                            Text(
                                "${health.riskIndex}",
                                style = MaterialTheme.typography.displaySmall,
                                color = colors.onBackground,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                "out of 100",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.outline,
                            )
                        }
                        SachBadge(
                            text = if (health.riskIndex >= 90) "Excellent" else if (health.riskIndex >= 70) "Good" else "At Risk",
                            backgroundColor = if (health.riskIndex >= 90) StatusGreenLight else StatusAmberLight,
                            textColor = if (health.riskIndex >= 90) StatusGreen else StatusAmber,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    // Progress bar
                    LinearProgressIndicator(
                        progress = { health.riskIndex.toFloat() / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (health.riskIndex >= 90) StatusGreen else StatusAmber,
                        trackColor = colors.surfaceContainerHigh,
                    )
                }
            }

            // ── Metrics Row ──
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SachCard(modifier = Modifier.weight(1f)) {
                        Text("Order Drop", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                        Text(
                            "${health.orderDropPercent}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.onBackground,
                            fontWeight = FontWeight.Bold,
                        )
                        Text("Last 7 days", style = MaterialTheme.typography.bodySmall, color = colors.outline)
                    }
                    SachCard(modifier = Modifier.weight(1f)) {
                        Text("Reach Score", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                        Text(
                            "${health.reachScore}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.onBackground,
                            fontWeight = FontWeight.Bold,
                        )
                        Text("Visibility index", style = MaterialTheme.typography.bodySmall, color = colors.outline)
                    }
                }
            }

            // ── Activity Baseline ──
            item {
                SachCard {
                    Text(
                        "Activity Baseline",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "7-day performance trend",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().height(80.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        val max = health.activityBaseline.maxOrNull()?.toFloat()?.coerceAtLeast(1f) ?: 1f
                        health.activityBaseline.forEachIndexed { i, value ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(value.toFloat() / max)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(
                                        if (i == health.activityBaseline.lastIndex)
                                            colors.primary
                                        else
                                            colors.primaryContainer
                                    ),
                            )
                        }
                    }
                }
            }

            item {
                SachCard(accentColor = colors.primary) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, null, tint = colors.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            tr("What SACH Thinks"),
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        health.sachAnalysis,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )
                }
            }

            item {
                SachCard {
                    Text(
                        tr("Recommended Next Steps"),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(8.dp))
                    health.nextSteps.forEachIndexed { i, step ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(colors.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "${i + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primary,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            item {
                SachButton(
                    text = tr("Recommended Next Steps"),
                    onClick = onStartAppeal,
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
