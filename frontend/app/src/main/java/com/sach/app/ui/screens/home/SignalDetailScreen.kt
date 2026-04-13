package com.sach.app.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sach.app.ui.components.*

@Composable
fun SignalDetailScreen(
    signalId: String,
    onNavigateBack: () -> Unit,
    onNavigateToAppealFlow: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Box(modifier = Modifier.fillMaxSize().background(colors.surface)) {
        Column(modifier = Modifier.fillMaxSize()) {
            SachTopAppBar(
                title = "Signal Analysis",
                showBackButton = true,
                onBackClick = onNavigateBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 140.dp, start = 16.dp, end = 16.dp, top = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Summary Card
                item {
                    SachCard {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "Late Delivery Penalty",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurface
                                )
                                SachBadge(
                                    text = "High Severity",
                                    backgroundColor = colors.errorContainer,
                                    textColor = colors.onErrorContainer
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "SACH detected an unexplained penalty applied to your Zomato account on Oct 24.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }

                // Impact Card: Bento Style
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.primaryContainer.copy(alpha = 0.1f))
                            .border(1.dp, colors.primary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = "Order Drop vs Baseline",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "-22%",
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.primary
                                )
                            }
                            
                            // Simple Chart Mockup
                            Row(
                                modifier = Modifier.height(64.dp),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(32.dp)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                        .background(colors.primary.copy(alpha = 0.4f))
                                )
                                Box(
                                    modifier = Modifier
                                        .width(32.dp)
                                        .fillMaxHeight(0.78f)
                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                        .background(colors.error)
                                )
                            }
                        }
                    }
                }

                // Legal Context Card
                item {
                    SachCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Gavel, contentDescription = null, tint = colors.tertiary, modifier = Modifier.size(24.dp))
                                Text(
                                    text = "Legal Basis & Rights",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurface
                                )
                            }
                            Text(
                                text = "Under Section 4(2) of DPDPA 2023, you have the right to a human-readable explanation for automated decisions that impact your work.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SachBadge(text = "Right to Explanation", backgroundColor = colors.secondaryContainer, textColor = colors.onSecondaryContainer)
                                SachBadge(text = "Procedural Fairness", backgroundColor = colors.secondaryContainer, textColor = colors.onSecondaryContainer)
                            }
                        }
                    }
                }

                // Evidence Preview
                item {
                    SachCard {
                        Column {
                            Text(
                                "Evidence: Warning Notice",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.77f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.surfaceContainerLow)
                                    .border(1.dp, colors.outlineVariant, RoundedCornerShape(8.dp))
                            ) {
                                // Placeholder for evidence image
                                Box(modifier = Modifier.fillMaxSize().background(colors.onSurface.copy(alpha = 0.05f)), contentAlignment = Alignment.Center) {
                                    Text("Preview: Penalty Notification", style = MaterialTheme.typography.labelSmall, color = colors.outline)
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))))
                                        .padding(12.dp)
                                ) {
                                    Text("Uploaded Oct 25", color = Color.White, style = MaterialTheme.typography.labelSmall)
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.9f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.ZoomIn, contentDescription = null, modifier = Modifier.size(16.dp), tint = colors.onSurface)
                                }
                            }
                        }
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
                .padding(16.dp)
                .padding(bottom = 24.dp), // Safe area
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SachButton(
                text = "Generate Appeal Letter",
                onClick = onNavigateToAppealFlow,
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(
                onClick = { /* TODO */ },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    "View Full Legal Basis",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary
                )
            }
        }
    }
}
