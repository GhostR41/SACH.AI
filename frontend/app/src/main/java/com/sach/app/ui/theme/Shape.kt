package com.sach.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * SACH Shape system — "The Resilient Sanctuary"
 * Softer, approachable corners. Minimum radius of 4dp (sm).
 * Everything feels "worker-friendly" and premium.
 */
val SachShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),   // Cards
    large = RoundedCornerShape(16.dp),    // Inputs, large sections
    extraLarge = RoundedCornerShape(24.dp),
)
