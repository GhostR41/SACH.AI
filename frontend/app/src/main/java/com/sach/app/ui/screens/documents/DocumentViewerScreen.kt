package com.sach.app.ui.screens.documents

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sach.app.ui.components.*

@Composable
fun DocumentViewerScreen(
    documentId: String,
    onNavigateBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Box(modifier = Modifier.fillMaxSize().background(colors.surface)) {
        Column(modifier = Modifier.fillMaxSize()) {
            SachTopAppBar(
                title = "Document Viewer",
                showBackButton = true,
                onBackClick = onNavigateBack,
                actions = {
                    IconButton(onClick = { /* TODO */ }) {
                        Icon(Icons.Default.MoreVert, contentDescription = null, tint = colors.onSurfaceVariant)
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 20.dp)
                    .padding(bottom = 120.dp), // Space for bottom bar
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Metadata
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Legal_Appeal_2024_Draft.pdf",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.alpha(0.7f)
                    ) {
                        Surface(
                            color = colors.surfaceContainerHighest,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                "PDF",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text("•", style = MaterialTheme.typography.labelSmall)
                        Text("2.4 MB", style = MaterialTheme.typography.labelSmall)
                        Text("•", style = MaterialTheme.typography.labelSmall)
                        Text("Modified Oct 24, 2024", style = MaterialTheme.typography.labelSmall)
                    }
                }

                // Document Container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(8.dp))
                        .background(Color.White, RoundedCornerShape(8.dp))
                        .border(1.dp, colors.outlineVariant, RoundedCornerShape(8.dp))
                ) {
                    Column {
                        // View Controls
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.surfaceDim.copy(alpha = 0.3f))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .border(bottom = 1.dp, color = colors.outlineVariant),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Icon(Icons.Default.ZoomIn, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                Icon(Icons.Default.ZoomOut, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                Text("Page 1 of 4", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                            }
                            Icon(Icons.Default.Fullscreen, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(20.dp))
                        }

                        // Content
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Header
                            Text(
                                "IN THE SUPERIOR COURT OF APPEALS",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                letterSpacing = 1.5.sp
                            )
                            Text(
                                "SACH JURISDICTION - CIVIL DIVISION",
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            
                            Spacer(Modifier.height(16.dp))
                            Divider(color = colors.onSurface, thickness = 1.dp)
                            Spacer(Modifier.height(12.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("JOHN DOE,", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Text("Appellant,", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(start = 12.dp))
                                }
                                Text("CASE NO: 2024-CV-8821", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }

                            Spacer(Modifier.height(24.dp))
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(vertical = 1.dp, color = colors.outlineVariant)
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "NOTICE OF APPEAL AND STATEMENT OF EVIDENCE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(Modifier.height(16.dp))

                            Text(
                                "COMES NOW the Appellant, through counsel, and hereby files this Notice of Appeal regarding the final judgment entered on September 15, 2024. The Appellant asserts that the lower court erred in its interpretation of Article 4, Section 12 of the Digital Records Act.",
                                style = MaterialTheme.typography.bodySmall,
                                lineHeight = 18.sp,
                                color = colors.onSurfaceVariant
                            )

                            // Abstract lines for document look
                            Column(modifier = Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(colors.surfaceContainer, CircleShape))
                                Box(modifier = Modifier.fillMaxWidth(0.75f).height(4.dp).background(colors.surfaceContainer, CircleShape))
                            }

                            Spacer(Modifier.height(16.dp))

                            Text(
                                "The evidence presented in Exhibit A demonstrates a clear failure of procedural notice. Furthermore, the screenshots captured on October 24 (attached as supplemental evidence) confirm the system status at the time of the alleged discrepancy.",
                                style = MaterialTheme.typography.bodySmall,
                                lineHeight = 18.sp,
                                color = colors.onSurfaceVariant
                            )

                            // Signature block
                            Spacer(Modifier.height(48.dp))
                            Column(
                                modifier = Modifier.align(Alignment.End).width(120.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.onSurfaceVariant))
                                Text(
                                    "/s/ Alexander Vance",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Light,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                Text(
                                    "Counsel for Appellant",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Attachments
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Attachment, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        Text(
                            "ATTACHED EVIDENCE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceContainerLow)
                            .border(1.dp, colors.outlineVariant, RoundedCornerShape(12.dp))
                    ) {
                        // Image Placeholder
                        Box(modifier = Modifier.fillMaxSize().background(colors.onSurface.copy(alpha = 0.05f)), contentAlignment = Alignment.Center) {
                            Text("screenshot_24oct.jpg", style = MaterialTheme.typography.labelSmall, color = colors.outline)
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text("screenshot_24oct.jpg", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                Text("Captured 14:22 PM", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall, fontSize = 9.sp)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.OpenInFull, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        }
                    }
                }
            }
        }

        // Bottom Action Bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = colors.surface.copy(alpha = 0.8f),
            tonalElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .padding(bottom = 24.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Share
                Column(
                    modifier = Modifier.weight(1f).clickable { /* TODO */ },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = colors.onSurfaceVariant)
                    Text("SHARE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.onSurfaceVariant)
                }

                // Download (Primary)
                SachButton(
                    text = "Download PDF",
                    onClick = { /* TODO */ },
                    modifier = Modifier.weight(2f),
                    icon = Icons.Default.Download
                )

                // Print
                Column(
                    modifier = Modifier.weight(1f).clickable { /* TODO */ },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Print, contentDescription = null, tint = colors.onSurfaceVariant)
                    Text("PRINT", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.onSurfaceVariant)
                }
            }
        }
    }
}
