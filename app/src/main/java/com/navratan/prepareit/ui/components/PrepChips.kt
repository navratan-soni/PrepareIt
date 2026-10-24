package com.navratan.prepareit.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.navratan.prepareit.ui.theme.Pill
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.PrepareItTheme
import com.navratan.prepareit.ui.theme.Spacing

/**
 * Removable filter chip — pill with trailing ✕.
 * Selected = peach surfaceAlt fill, no border. Unselected = white + hairline border.
 */
@Composable
fun PrepFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRemove: (() -> Unit)? = null,
) {
    val colors = PrepTheme.colors
    val container = if (selected) colors.surfaceAlt else MaterialTheme.colorScheme.surface
    val border = if (selected) null else BorderStroke(1.dp, colors.hairline)
    Surface(
        onClick = onClick,
        shape = Pill,
        color = container,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = border,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Text(text = text, style = MaterialTheme.typography.labelLarge)
            if (onRemove != null) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Remove $text",
                    tint = colors.muted,
                    modifier = Modifier
                        .size(16.dp)
                        .clickableNoRipple(onRemove),
                )
            }
        }
    }
}

/** Selectable choice chip — pill with optional leading content. */
@Composable
fun PrepChoiceChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
) {
    val colors = PrepTheme.colors
    val container = if (selected) colors.surfaceAlt else MaterialTheme.colorScheme.surface
    val border = if (selected) BorderStroke(1.dp, colors.coral) else BorderStroke(1.dp, colors.hairline)
    val labelColor = if (selected) colors.coral else MaterialTheme.colorScheme.onSurface
    Surface(
        onClick = onClick,
        shape = Pill,
        color = container,
        contentColor = labelColor,
        border = border,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            if (leading != null) leading()
            Text(text = text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Small deep-green circle with a white number (e.g. "Diets ①"). */
@Composable
fun PrepCountBadge(
    count: Int,
    modifier: Modifier = Modifier,
) {
    val colors = PrepTheme.colors
    Surface(
        shape = CircleShape,
        color = colors.green,
        contentColor = MaterialTheme.colorScheme.onSecondary,
        modifier = modifier.size(18.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.sp),
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Light-green category tag pill (e.g. "Vegetarian"). */
@Composable
fun PrepCategoryTag(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = PrepTheme.colors
    Surface(
        shape = Pill,
        color = colors.greenTagFill,
        contentColor = colors.greenTagText,
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFBEFE3)
@Composable
private fun ChipsPreview() {
    PrepareItTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PrepFilterChip(text = "Vegan", selected = true, onClick = {}, onRemove = {})
            PrepChoiceChip(
                text = "Diets",
                selected = false,
                onClick = {},
                leading = { PrepCountBadge(count = 1) },
            )
            PrepCategoryTag(text = "Vegetarian")
        }
    }
}
