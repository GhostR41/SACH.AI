package com.sach.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.sach.app.ui.i18n.tr

enum class BottomTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    Home("Home", Icons.Filled.Home, Icons.Outlined.Home),
    Cases("Cases", Icons.Filled.Gavel, Icons.Outlined.Gavel),
    Documents("Vault", Icons.Filled.Description, Icons.Outlined.Description),
    Support("Support", Icons.Filled.ContactSupport, Icons.Outlined.ContactSupport),
    Profile("Profile", Icons.Filled.Person, Icons.Outlined.Person),
}

/**
 * SACH Bottom Navigation Bar — "The Resilient Sanctuary"
 *
 * Floating "island" style with rounded corners.
 * surfaceContainerLowest at 95% opacity.
 * Active tab: primaryContainer bg highlight + filled icon.
 * 5 tabs: Home, Cases, Vault, Support, Profile.
 */
@Composable
fun SachBottomNavBar(
    activeTab: BottomTab,
    onTabSelected: (BottomTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(24.dp),
                    ambientColor = colors.onSurface.copy(alpha = 0.05f),
                )
                .clip(RoundedCornerShape(24.dp))
                .background(colors.surfaceContainerLowest.copy(alpha = 0.95f))
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomTab.entries.forEach { tab ->
                val isActive = tab == activeTab
                val iconColor by animateColorAsState(
                    if (isActive) colors.primary else colors.outlineVariant,
                    animationSpec = tween(200),
                    label = "tab_color",
                )
                val bgColor by animateColorAsState(
                    if (isActive) colors.primaryContainer.copy(alpha = 0.5f)
                    else colors.surfaceContainerLowest.copy(alpha = 0f),
                    animationSpec = tween(200),
                    label = "tab_bg",
                )

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(bgColor)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onTabSelected(tab) },
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = if (isActive) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tr(tab.label),
                        tint = iconColor,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tr(tab.label),
                        style = MaterialTheme.typography.labelSmall,
                        color = iconColor,
                    )
                }
            }
        }
    }
}
