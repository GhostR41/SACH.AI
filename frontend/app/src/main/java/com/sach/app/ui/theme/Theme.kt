package com.sach.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ============================================================================
// Extended Colors — tokens that don't map to standard M3 roles
// ============================================================================

@Immutable
data class SachExtendedColors(
    val primaryDim: Color = Color.Unspecified,
    val surfaceContainerLowest: Color = Color.Unspecified,
    val surfaceContainerLow: Color = Color.Unspecified,
    val onPrimaryFixed: Color = Color.Unspecified,
    val statusGreen: Color = StatusGreen,
    val statusGreenLight: Color = StatusGreenLight,
    val statusGreenDark: Color = StatusGreenDark,
    val statusRed: Color = StatusRed,
    val statusRedLight: Color = StatusRedLight,
    val statusAmber: Color = StatusAmber,
    val statusAmberLight: Color = StatusAmberLight,
)

val LocalSachColors = staticCompositionLocalOf { SachExtendedColors() }

// ============================================================================
// SACH Color Scheme — "The Resilient Sanctuary"
// ============================================================================

private fun sachColorScheme(): ColorScheme = lightColorScheme(
    primary = Sach_Primary,
    onPrimary = Sach_OnPrimary,
    primaryContainer = Sach_PrimaryContainer,
    onPrimaryContainer = Sach_OnPrimaryContainer,
    inversePrimary = Sach_InversePrimary,

    secondary = Sach_Secondary,
    onSecondary = Sach_OnSecondary,
    secondaryContainer = Sach_SecondaryContainer,
    onSecondaryContainer = Sach_OnSecondaryContainer,

    tertiary = Sach_Tertiary,
    onTertiary = Sach_OnTertiary,
    tertiaryContainer = Sach_TertiaryContainer,
    onTertiaryContainer = Sach_OnTertiaryContainer,

    error = Sach_Error,
    onError = Sach_OnError,
    errorContainer = Sach_ErrorContainer,
    onErrorContainer = Sach_OnErrorContainer,

    surface = Sach_Surface,
    onSurface = Sach_OnSurface,
    surfaceVariant = Sach_SurfaceVariant,
    onSurfaceVariant = Sach_OnSurfaceVariant,
    surfaceTint = Sach_SurfaceTint,
    inverseSurface = Sach_InverseSurface,
    inverseOnSurface = Sach_InverseOnSurface,
    surfaceBright = Sach_SurfaceBright,
    surfaceDim = Sach_SurfaceDim,
    surfaceContainer = Sach_SurfaceContainer,
    surfaceContainerHigh = Sach_SurfaceContainerHigh,
    surfaceContainerHighest = Sach_SurfaceContainerHighest,
    surfaceContainerLow = Sach_SurfaceContainerLow,
    surfaceContainerLowest = Sach_SurfaceContainerLowest,

    background = Sach_Background,
    onBackground = Sach_OnBackground,

    outline = Sach_Outline,
    outlineVariant = Sach_OutlineVariant,
)

private val sachExtended = SachExtendedColors(
    primaryDim = Sach_PrimaryDim,
    surfaceContainerLowest = Sach_SurfaceContainerLowest,
    surfaceContainerLow = Sach_SurfaceContainerLow,
    onPrimaryFixed = Sach_OnPrimaryFixed,
)

// ============================================================================
// SachTheme Composable — Unified, no theme switching
// ============================================================================

@Composable
fun SachTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalSachColors provides sachExtended) {
        MaterialTheme(
            colorScheme = sachColorScheme(),
            typography = SachTypography,
            shapes = SachShapes,
            content = content,
        )
    }
}

/**
 * Access extended SACH colors that go beyond standard Material3 tokens.
 */
object SachTheme {
    val extendedColors: SachExtendedColors
        @Composable
        get() = LocalSachColors.current
}
