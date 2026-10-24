package com.navratan.prepareit.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// ---------------------------------------------------------------------------
// Extra brand tokens that Material3's ColorScheme cannot hold.
// Access via PrepTheme.colors inside composables.
// ---------------------------------------------------------------------------
data class PrepColors(
    val coral: Color,
    val coralPressed: Color,
    val muted: Color,
    val hairline: Color,
    val surfaceAlt: Color,
    val green: Color,
    val greenTagFill: Color,
    val greenTagText: Color,
)

private val LightPrepColors = PrepColors(
    coral = PrepCoral,
    coralPressed = PrepCoralPressed,
    muted = PrepMutedLight,
    hairline = PrepHairlineLight,
    surfaceAlt = PrepSurfaceAltLight,
    green = PrepGreenLight,
    greenTagFill = PrepGreenTagFillLight,
    greenTagText = PrepGreenTagTextLight,
)

private val DarkPrepColors = PrepColors(
    coral = PrepCoral,
    coralPressed = PrepCoralPressed,
    muted = PrepMutedDark,
    hairline = PrepHairlineDark,
    surfaceAlt = PrepSurfaceAltDark,
    green = PrepGreenDark,
    greenTagFill = PrepGreenTagFillDark,
    greenTagText = PrepGreenTagTextDark,
)

val LocalPrepColors = staticCompositionLocalOf { LightPrepColors }

// Accessor object for brand tokens, mirroring MaterialTheme's shape.
object PrepTheme {
    val colors: PrepColors
        @Composable
        get() = LocalPrepColors.current
}

private val LightColorScheme = lightColorScheme(
    primary = PrepCoral,
    onPrimary = PrepWhite,
    secondary = PrepGreenLight,
    onSecondary = PrepWhite,
    background = PrepBackgroundLight,
    onBackground = PrepInkLight,
    surface = PrepSurfaceLight,
    onSurface = PrepInkLight,
    surfaceVariant = PrepSurfaceAltLight,
    onSurfaceVariant = PrepMutedLight,
    outline = PrepHairlineLight,
    error = PrepError,
    onError = PrepWhite,
)

private val DarkColorScheme = darkColorScheme(
    primary = PrepCoral,
    onPrimary = PrepWhite,
    secondary = PrepGreenDark,
    onSecondary = PrepWhite,
    background = PrepBackgroundDark,
    onBackground = PrepInkDark,
    surface = PrepSurfaceDark,
    onSurface = PrepInkDark,
    surfaceVariant = PrepSurfaceAltDark,
    onSurfaceVariant = PrepMutedDark,
    outline = PrepHairlineDark,
    error = PrepError,
    onError = PrepWhite,
)

@Composable
fun PrepareItTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Warm brand identity is the default; dynamic color is opt-in to keep the
    // cream + coral language consistent across devices.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val prepColors = if (darkTheme) DarkPrepColors else LightPrepColors

    CompositionLocalProvider(LocalPrepColors provides prepColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = PrepShapes,
            content = content,
        )
    }
}
