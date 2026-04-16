package com.sach.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sach.app.ui.theme.SachTheme
import com.sach.app.ui.i18n.tr

enum class ButtonVariant { Primary, Secondary, Tertiary }

/**
 * Alias so callers can reference `SachButtonVariant.PRIMARY` / `.SECONDARY`
 * without colliding with the internal `ButtonVariant` enum.
 */
object SachButtonVariant {
    val PRIMARY = ButtonVariant.Primary
    val SECONDARY = ButtonVariant.Secondary
    val TERTIARY = ButtonVariant.Tertiary
}

/**
 * SACH Brand Button — "The Resilient Sanctuary"
 *
 * Primary: Gradient (primary → primaryDim), rounded-full, ambient shadow.
 * Secondary: surfaceContainerHigh bg, onSurface text, rounded-full.
 * Tertiary: Text-only, primary color.
 */
@Composable
fun SachButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Primary,
    fullWidth: Boolean = true,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.96f else 1f, label = "btn_scale")

    val colors = MaterialTheme.colorScheme
    val extended = SachTheme.extendedColors
    val buttonShape = RoundedCornerShape(50)

    when (variant) {
        ButtonVariant.Primary -> {
            Box(
                modifier = modifier
                    .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
                    .scale(scale)
                    .shadow(
                        elevation = 8.dp,
                        shape = buttonShape,
                        ambientColor = colors.primary.copy(alpha = 0.25f),
                        spotColor = colors.primary.copy(alpha = 0.25f),
                    )
                    .clip(buttonShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(colors.primary, extended.primaryDim)
                        )
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = enabled && !loading,
                        onClick = onClick,
                    )
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = colors.onPrimary,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        if (icon != null) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = colors.onPrimary,
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            text = tr(text),
                            color = colors.onPrimary,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }
        }

        ButtonVariant.Secondary -> {
            Box(
                modifier = modifier
                    .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
                    .scale(scale)
                    .clip(buttonShape)
                    .background(colors.surfaceContainerHigh)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = enabled && !loading,
                        onClick = onClick,
                    )
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = colors.onSurface,
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = tr(text),
                        color = colors.onSurface,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }

        ButtonVariant.Tertiary -> {
            TextButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = colors.primary,
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = tr(text),
                    color = colors.primary,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}
