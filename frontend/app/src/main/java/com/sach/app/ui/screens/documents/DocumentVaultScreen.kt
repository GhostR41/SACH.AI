package com.sach.app.ui.screens.documents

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
import com.sach.app.data.model.Document
import com.sach.app.data.model.DocumentType
import com.sach.app.ui.components.*
import com.sach.app.ui.i18n.tr
import com.sach.app.viewmodel.DocumentsViewModel

@Composable
fun DocumentVaultScreen(
    onNavigateToEvidenceInput: () -> Unit,
    viewModel: DocumentsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface),
    ) {
        SachTopAppBar(title = tr("Document Vault"), showAvatar = true)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // ── Search ──
            item {
                SachSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = { viewModel.search(it) },
                    placeholder = tr("Search documents..."),
                    leadingIcon = Icons.Filled.Search,
                )
            }

            // ── Filter Chips ──
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PlatformFilterChip(label = tr("All"), selected = true, onClick = {})
                    PlatformFilterChip(label = tr("Appeals"), selected = false, onClick = {})
                    PlatformFilterChip(label = tr("Evidence"), selected = false, onClick = {})
                }
            }

            // ── Vault Stats ──
            item {
                SachCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(tr("Total Documents"), style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                            Text(
                                "${uiState.documents.size}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = colors.onBackground,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(tr("Total Size"), style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                            Text(
                                "${uiState.documents.sumOf { it.sizeKb }} KB",
                                style = MaterialTheme.typography.headlineSmall,
                                color = colors.onBackground,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // ── Upload Evidence CTA ──
            item {
                SachButton(
                    text = tr("Upload Evidence"),
                    onClick = onNavigateToEvidenceInput,
                )
            }

            // ── Document List ──
            item {
                Text(
                    tr("Recent Documents"),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                )
            }

            items(uiState.filteredDocuments) { doc ->
                DocumentRow(doc)
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun DocumentRow(document: Document) {
    val colors = MaterialTheme.colorScheme

    SachCard(onClick = { /* TODO: open document */ }) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        when (document.type) {
                            DocumentType.APPEAL -> colors.primaryContainer
                            DocumentType.EVIDENCE -> colors.tertiaryContainer
                            DocumentType.PLATFORM_RESPONSE -> colors.secondaryContainer
                            DocumentType.LEGAL_NOTICE -> colors.errorContainer
                            DocumentType.PAYOUT_SUMMARY -> colors.surfaceContainerHigh
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = when (document.type) {
                        DocumentType.APPEAL -> Icons.Filled.Description
                        DocumentType.EVIDENCE -> Icons.Filled.PhotoCamera
                        DocumentType.PLATFORM_RESPONSE -> Icons.Filled.Mail
                        DocumentType.LEGAL_NOTICE -> Icons.Filled.Policy
                        DocumentType.PAYOUT_SUMMARY -> Icons.Filled.ReceiptLong
                    },
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = when (document.type) {
                        DocumentType.APPEAL -> colors.primary
                        DocumentType.EVIDENCE -> colors.tertiary
                        DocumentType.PLATFORM_RESPONSE -> colors.secondary
                        DocumentType.LEGAL_NOTICE -> colors.error
                        DocumentType.PAYOUT_SUMMARY -> colors.onSurfaceVariant
                    },
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    document.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                )
                Text(
                    "${document.type.displayName} · ${document.createdAt}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.outline,
                )
            }
            Text(
                "${document.sizeKb} KB",
                style = MaterialTheme.typography.bodySmall,
                color = colors.outline,
            )
        }
    }
}
