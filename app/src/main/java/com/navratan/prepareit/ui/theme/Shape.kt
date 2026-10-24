package com.navratan.prepareit.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Material3 shape scale for PrepareIt.
val PrepShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),   // inputs
    medium = RoundedCornerShape(16.dp),  // cards
    large = RoundedCornerShape(20.dp),   // large cards
    extraLarge = RoundedCornerShape(28.dp),
)

// Fully rounded pill used for chips / tags.
val Pill = RoundedCornerShape(50)
