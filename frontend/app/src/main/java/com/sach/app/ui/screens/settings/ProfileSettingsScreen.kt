package com.sach.app.ui.screens.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sach.app.ui.components.*
import com.sach.app.viewmodel.ProfileSettingsViewModel

@Composable
fun ProfileSettingsScreen(
    onNavigateToHelpSupport: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToEditProfile: () -> Unit,
    onNavigateToLanguage: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileSettingsViewModel = hiltViewModel(),
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val user = uiState.user

    if (uiState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.surface),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = colors.primary)
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(colors.surface)) {
        SachTopAppBar(title = "Profile", showAvatar = false)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // ── Profile Card ──
            item {
                SachCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(colors.primaryContainer)
                                .border(2.dp, colors.primary.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                user?.fullName?.firstOrNull()?.toString() ?: "?",
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(
                                user?.fullName ?: "",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.onSurface,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                "${user?.primaryPlatform?.displayName ?: ""} Partner · ${user?.city ?: ""}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                            )
                            Text(
                                user?.email ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.outline,
                            )
                        }
                    }
                }
            }

            // ── Account Section ──
            item {
                Text(
                    "Account",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
            item {
                SachCard {
                    SettingsRow(
                        icon = Icons.Outlined.Person,
                        label = "Edit Profile",
                        subtitle = "Name, phone, platform",
                        onClick = onNavigateToEditProfile,
                    )
                    SettingsRow(
                        icon = Icons.Outlined.Language,
                        label = "Language",
                        subtitle = "English",
                        badge = "EN",
                        onClick = onNavigateToLanguage,
                    )
                    SettingsRow(
                        icon = Icons.Outlined.Notifications,
                        label = "Notifications",
                        subtitle = "Push, WhatsApp alerts",
                        onClick = {
                            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            }
                            context.startActivity(intent)
                        },
                    )
                }
            }

            // ── Legal & Support Section ──
            item {
                Text(
                    "Legal & Support",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
            item {
                SachCard {
                    SettingsRow(
                        icon = Icons.Outlined.Lock,
                        label = "Privacy & Data",
                        subtitle = "Data controls, permissions",
                        onClick = onNavigateToPrivacy,
                    )
                    SettingsRow(
                        icon = Icons.Outlined.HelpOutline,
                        label = "Help & Support",
                        subtitle = "FAQ, contact us",
                        onClick = onNavigateToHelpSupport,
                    )
                    SettingsRow(
                        icon = Icons.Outlined.Policy,
                        label = "Terms of Service",
                        onClick = { /* TODO */ },
                    )
                }
            }

            // ── Logout ──
            item {
                Spacer(Modifier.height(8.dp))
                SachButton(
                    text = "Log Out",
                    onClick = onLogout,
                    variant = ButtonVariant.Secondary,
                )
            }

            // ── Version ──
            item {
                Text(
                    "SACH v1.0.0 · Build 1",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.outlineVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    textAlign = TextAlign.Center,
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
