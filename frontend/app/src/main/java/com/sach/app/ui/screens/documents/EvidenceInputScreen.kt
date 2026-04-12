package com.sach.app.ui.screens.documents

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sach.app.ui.components.*

@Composable
fun EvidenceInputScreen(
    onNavigateBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var selectedType by remember { mutableStateOf("Screenshot") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface),
    ) {
        SachTopAppBar(
            title = "Add Evidence",
            showBackButton = true,
            onBackClick = onNavigateBack,
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ── Evidence Type Selector ──
            item {
                Text(
                    "Evidence Type",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("Screenshot", "Document", "Email", "Other").forEach { type ->
                        PlatformFilterChip(
                            label = type,
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                        )
                    }
                }
            }

            // ── Upload Area ──
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 2.dp,
                            color = colors.outlineVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(16.dp),
                        )
                        .background(colors.surfaceContainerLow)
                        .clickable { /* TODO: Launch file picker */ },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            Icons.Filled.CloudUpload,
                            null,
                            tint = colors.primary,
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Tap to upload or drag files here",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "PNG, JPG, PDF up to 10MB",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.outline,
                        )
                    }
                }
            }

            // ── Platform Selector ──
            item {
                Text(
                    "Related Platform",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                SachTextField(
                    value = "",
                    onValueChange = {},
                    placeholder = "Select platform (e.g., Swiggy, Zomato)",
                    leadingIcon = Icons.Filled.Business,
                )
            }

            // ── Description ──
            item {
                Text(
                    "Description",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                SachTextField(
                    value = "",
                    onValueChange = {},
                    placeholder = "Describe what this evidence shows...",
                    singleLine = false,
                    maxLines = 4,
                )
            }

            // ── Link to Case (Optional) ──
            item {
                Text(
                    "Link to Case (Optional)",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                SachTextField(
                    value = "",
                    onValueChange = {},
                    placeholder = "Select an existing case",
                    leadingIcon = Icons.Filled.Link,
                )
            }

            // ── Tips Card ──
            item {
                SachCard(accentColor = colors.primary, elevated = false) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lightbulb, null, tint = colors.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Evidence Tips",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primary,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    listOf(
                        "Include timestamps in screenshots",
                        "Capture the full screen including platform branding",
                        "Save email communications as PDF for best results",
                        "Include order/trip IDs when visible",
                    ).forEach { tip ->
                        Row(modifier = Modifier.padding(vertical = 2.dp)) {
                            Text("•", color = colors.primary, modifier = Modifier.padding(end = 8.dp))
                            Text(tip, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                    }
                }
            }

            // ── Submit CTA ──
            item {
                SachButton(
                    text = "Upload Evidence",
                    onClick = { /* TODO */ },
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
