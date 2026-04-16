package com.sach.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.sach.app.ui.i18n.tr

/**
 * SACH TextField — "The Resilient Sanctuary"
 *
 * Tonal background: surfaceContainerLow → surfaceContainerLowest on focus.
 * No visible border by default. Uses OutlinedTextField with transparent outline.
 * Consistent rounded corners (12dp).
 */
@Composable
fun SachTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    label: String? = null,
    isPassword: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    enabled: Boolean = true,
    isError: Boolean = false,
    supportingText: String? = null,
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = tr(placeholder),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant.copy(alpha = 0.6f),
            )
        },
        label = if (label != null) {
            {
                Text(
                    text = tr(label),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        } else null,
        leadingIcon = if (leadingIcon != null) {
            {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                )
            }
        } else null,
        trailingIcon = if (isPassword) {
            {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = tr(if (passwordVisible) "Hide password" else "Show password"),
                        tint = colors.onSurfaceVariant,
                    )
                }
            }
        } else trailingIcon,
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (isPassword) KeyboardType.Password else keyboardType),
        singleLine = singleLine,
        maxLines = maxLines,
        enabled = enabled,
        isError = isError,
        supportingText = if (supportingText != null) {
            {
                Text(
                    text = tr(supportingText),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        } else null,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colors.surfaceContainerLowest,
            unfocusedContainerColor = colors.surfaceContainerLow,
            disabledContainerColor = colors.surfaceContainerLow.copy(alpha = 0.5f),
            focusedBorderColor = colors.primary.copy(alpha = 0.4f),
            unfocusedBorderColor = Color.Transparent,
            cursorColor = colors.primary,
        ),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
    )
}
