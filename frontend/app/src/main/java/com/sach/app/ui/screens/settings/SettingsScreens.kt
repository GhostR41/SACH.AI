package com.sach.app.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sach.app.ui.components.*
import com.sach.app.ui.i18n.tr

// ============================================================================
// Help & Support Screen
// ============================================================================

@Composable
fun HelpSupportScreen(
    onNavigateBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val faqs = listOf(
        tr("How does SACH protect my data?") to tr("SACH uses end-to-end encryption for all sensitive data. Your evidence files are stored securely and never shared with platforms without your explicit consent."),
        tr("What happens after I file an appeal?") to tr("SACH generates a legally-structured appeal letter using AI. You review it, add your signature, and we help you send it through the proper channels."),
        tr("Is SACH free to use?") to tr("SACH's core features — Health Check, Appeal Generator, and Collective Signal — are free for all gig workers. Premium features like priority legal review are coming soon."),
        tr("Can SACH guarantee results?") to tr("SACH helps you exercise your existing legal rights. While we can't guarantee outcomes, our AI-powered appeals have a significantly higher success rate than unstructured complaints."),
        tr("How does Collective Signal work?") to tr("When multiple workers on the same platform report similar issues, SACH aggregates and verifies these reports anonymously. This helps identify systemic problems."),
    )

    Column(modifier = Modifier.fillMaxSize().background(colors.surface)) {
        SachTopAppBar(title = tr("Help & Support"), showBackButton = true, onBackClick = onNavigateBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // ── Search ──
            item {
                SachSearchBar(
                    query = "",
                    onQueryChange = {},
                    placeholder = tr("Search help articles..."),
                    leadingIcon = Icons.Filled.Search,
                )
            }

            // ── Quick Actions ──
            item {
                Text(
                    tr("Quick Actions"),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SachCard(modifier = Modifier.weight(1f), onClick = { /* TODO: WhatsApp */ }) {
                        Icon(Icons.Filled.Chat, null, tint = colors.primary)
                        Spacer(Modifier.height(8.dp))
                        Text(tr("Chat with Us"), style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                        Text(tr("WhatsApp support"), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    SachCard(modifier = Modifier.weight(1f), onClick = { /* TODO: Email */ }) {
                        Icon(Icons.Filled.Email, null, tint = colors.tertiary)
                        Spacer(Modifier.height(8.dp))
                        Text(tr("Email Support"), style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                        Text("help@sach.app", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                }
            }

            // ── FAQ Section ──
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    tr("Frequently Asked Questions"),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                )
            }

            faqs.forEach { (question, answer) ->
                item {
                    FaqItem(question = question, answer = answer)
                }
            }

            // ── Community Links ──
            item {
                Spacer(Modifier.height(8.dp))
                SachCard {
                    SettingsRow(
                        icon = Icons.Outlined.Group,
                        label = tr("Join SACH Community"),
                        subtitle = tr("Connect with other gig workers"),
                        onClick = { /* TODO */ },
                    )
                    SettingsRow(
                        icon = Icons.Outlined.School,
                        label = tr("Know Your Rights"),
                        subtitle = tr("Legal education resources"),
                        onClick = { /* TODO */ },
                    )
                    SettingsRow(
                        icon = Icons.Outlined.BugReport,
                        label = tr("Report a Bug"),
                        subtitle = tr("Help us improve SACH"),
                        onClick = { /* TODO */ },
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun FaqItem(question: String, answer: String) {
    var expanded by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    SachCard(onClick = { expanded = !expanded }) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                question,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = colors.outline,
            )
        }
        if (expanded) {
            Spacer(Modifier.height(8.dp))
            Text(
                answer,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

// ============================================================================
// Privacy & Data Screen
// ============================================================================

@Composable
fun PrivacyDataScreen(
    onNavigateBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    Column(modifier = Modifier.fillMaxSize().background(colors.surface)) {
        SachTopAppBar(title = "Privacy & Data", showBackButton = true, onBackClick = onNavigateBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // ── Data Controls ──
            item {
                Text(
                    "Data Controls",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                )
            }
            item {
                SachCard {
                    SachToggle(
                        label = "Analytics",
                        subtitle = "Help improve SACH with anonymous usage data",
                        checked = true,
                        onCheckedChange = { /* TODO */ },
                    )
                    SachToggle(
                        label = "Crash Reports",
                        subtitle = "Automatically send crash data",
                        checked = true,
                        onCheckedChange = { /* TODO */ },
                    )
                    SachToggle(
                        label = "Personalized Insights",
                        subtitle = "Allow SACH AI to analyze your patterns",
                        checked = true,
                        onCheckedChange = { /* TODO */ },
                    )
                }
            }

            // ── Permissions ──
            item {
                Text(
                    "Permissions",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                )
            }
            item {
                SachCard {
                    SettingsRow(
                        icon = Icons.Outlined.PhotoCamera,
                        label = "Camera",
                        subtitle = "For evidence capture",
                        onClick = { /* TODO */ },
                    )
                    SettingsRow(
                        icon = Icons.Outlined.FolderOpen,
                        label = "Storage",
                        subtitle = "For document uploads",
                        onClick = { /* TODO */ },
                    )
                    SettingsRow(
                        icon = Icons.Outlined.LocationOn,
                        label = "Location",
                        subtitle = "For Collective Signal accuracy",
                        onClick = { /* TODO */ },
                    )
                }
            }

            // ── Data Management ──
            item {
                Text(
                    "Your Data",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                )
            }
            item {
                SachCard {
                    SettingsRow(
                        icon = Icons.Outlined.Download,
                        label = "Download My Data",
                        subtitle = "Export all your SACH data",
                        onClick = { /* TODO */ },
                    )
                    SettingsRow(
                        icon = Icons.Outlined.DeleteOutline,
                        label = "Delete Account",
                        subtitle = "Permanently remove all data",
                        iconTint = colors.error,
                        onClick = { /* TODO */ },
                    )
                }
            }

            // ── Legal ──
            item {
                SachCard(elevated = false) {
                    Text(
                        "SACH is committed to protecting your privacy. Your data is encrypted and never shared with gig platforms without your explicit consent.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Compliant with DPDP Act 2023 and IT Act 2000.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.outline,
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
