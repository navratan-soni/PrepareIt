package com.navratan.prepareit.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.navratan.prepareit.ui.theme.Pill
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.PrepareItTheme
import com.navratan.prepareit.ui.theme.Spacing

private val ButtonMinHeight = 52.dp

/**
 * Primary action button — solid coral fill, white Inter-SemiBold label, 0 elevation.
 * Press state darkens to coralPressed.
 */
@Composable
fun PrepButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    pill: Boolean = false,
    leadingIcon: ImageVector? = null,
) {
    val colors = PrepTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shape: Shape = if (pill) Pill else RoundedCornerShape(14.dp)
    val container = when {
        !enabled -> colors.coral.copy(alpha = 0.4f)
        pressed -> colors.coralPressed
        else -> colors.coral
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        color = container,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        interactionSource = interactionSource,
        modifier = modifier.heightIn(min = ButtonMinHeight),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.xxl, vertical = Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null)
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Secondary button — white fill, hairline/coral outline, ink/coral label. */
@Composable
fun PrepSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    pill: Boolean = false,
    coralOutline: Boolean = false,
) {
    val colors = PrepTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shape: Shape = if (pill) Pill else RoundedCornerShape(14.dp)
    val border = if (coralOutline) colors.coral else colors.hairline
    val labelColor = when {
        coralOutline && pressed -> colors.coralPressed
        coralOutline -> colors.coral
        else -> MaterialTheme.colorScheme.onSurface
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        contentColor = labelColor,
        border = BorderStroke(1.dp, border),
        interactionSource = interactionSource,
        modifier = modifier.heightIn(min = ButtonMinHeight),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = Spacing.xxl, vertical = Spacing.md),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Text-only button — coral label, no fill, no border. */
@Composable
fun PrepTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = PrepTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = Pill,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0f),
        contentColor = if (pressed) colors.coralPressed else colors.coral,
        interactionSource = interactionSource,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFBEFE3)
@Composable
private fun PrepButtonsPreview() {
    PrepareItTheme {
        Box(Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PrepButton(text = "Generate", onClick = {})
                PrepSecondaryButton(text = "Cancel", onClick = {})
                PrepTextButton(text = "See all", onClick = {})
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFBEFE3)
@Composable
private fun PrepButtonFullWidthPreview() {
    PrepareItTheme {
        PrepButton(
            text = "Create Flashcards",
            onClick = {},
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
        )
    }
}
