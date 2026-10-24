package com.navratan.prepareit.ui.theme

import androidx.compose.ui.graphics.Color

// ---------------------------------------------------------------------------
// PrepareIt brand palette — warm, editorial design language.
// ALL raw hex values live in this file only. Components must reference tokens
// via MaterialTheme.colorScheme or PrepTheme.colors — never hardcode hex.
// ---------------------------------------------------------------------------

// --- Light (sourced from the reference design) ---
val PrepBackgroundLight = Color(0xFFFBEFE3) // warm cream
val PrepSurfaceLight = Color(0xFFFFFFFF)    // card / sheet / surface
val PrepSurfaceAltLight = Color(0xFFF7E9DC) // soft peach (filled chips, steppers)
val PrepInkLight = Color(0xFF1C1A17)        // primary text
val PrepMutedLight = Color(0xFF8C857C)      // secondary text / placeholders
val PrepHairlineLight = Color(0xFFE7DCCF)   // borders / dividers
val PrepGreenLight = Color(0xFF1C5B3A)      // count badges / checked checkbox
val PrepGreenTagFillLight = Color(0xFFDCEFD6) // category tag background
val PrepGreenTagTextLight = Color(0xFF2F6B43) // category tag text

// --- Coral accent (shared across light & dark) ---
val PrepCoral = Color(0xFFEC5A3C)        // primary action, links, active tab, heart
val PrepCoralPressed = Color(0xFFD24A2E) // pressed / active coral
val PrepWhite = Color(0xFFFFFFFF)
val PrepError = Color(0xFFD64545)

// --- Dark (designed, not sourced) ---
val PrepBackgroundDark = Color(0xFF1E1B19)
val PrepSurfaceDark = Color(0xFF2A2622)
val PrepSurfaceAltDark = Color(0xFF332E29)
val PrepInkDark = Color(0xFFF3ECE4)
val PrepMutedDark = Color(0xFFA79E94)
val PrepHairlineDark = Color(0xFF3A342E)
val PrepGreenDark = Color(0xFF2E8257)
val PrepGreenTagFillDark = Color(0xFF24402C)   // designed, not sourced
val PrepGreenTagTextDark = Color(0xFFBfE3C4)    // designed, not sourced
