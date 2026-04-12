package com.sach.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sach.app.ui.theme.SachTheme

/**
 * SACH Card — "The Resilient Sanctuary"
 *
 * Tonal layering: surfaceContainerLowest (#FFFFFF) on surface (#F7F9FB).
 * Ambient shadow, ghost border at 10% outlineVariant.
 * Optional 4dp left accent bar for color-coded utility.
 */
@Composable
fun SachCard(
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    elevated: Boolean = true,
    onClick: (() -> Unit)? = null,
    cornerRadius: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(cornerRadius)

    val bgColor = if (elevated) colors.surfaceContainerLowest else colors.surfaceContainerLow

    Row(
        modifier = modifier
            .then(
                if (elevated) Modifier.shadow(
                    elevation = 2.dp,
                    shape = shape,
                    ambientColor = colors.onSurface.copy(alpha = 0.06f),
                    spotColor = colors.onSurface.copy(alpha = 0.06f),
                ) else Modifier
            )
            .clip(shape)
            .background(bgColor)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.1f), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        // Optional accent bar (4dp width for color-coded utility)
        if (accentColor != null) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .align(Alignment.CenterVertically)
                    .background(accentColor),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            content = content,
        )
    }
}
