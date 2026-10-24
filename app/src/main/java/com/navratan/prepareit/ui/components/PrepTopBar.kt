package com.navratan.prepareit.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.PrepareItTheme
import com.navratan.prepareit.ui.theme.Spacing

private val BackButtonSize = 40.dp

/**
 * Circular outlined back button — white fill, 1dp hairline border, ink arrow.
 * Mirrors the reference app's rounded back affordance. Darkens to coral on press.
 */
@Composable
fun PrepBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Back",
) {
    val colors = PrepTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        contentColor = if (pressed) colors.coral else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, colors.hairline),
        interactionSource = interactionSource,
        modifier = modifier.size(BackButtonSize),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = contentDescription,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * Flat top bar: optional circular back button, bold Poppins title, optional
 * trailing actions. No shadow — sits on the cream background like the reference.
 */
@Composable
fun PrepTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        if (onBack != null) {
            PrepBackButton(onClick = onBack)
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (actions != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                content = actions,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFBEFE3)
@Composable
private fun PrepTopBarPreview() {
    PrepareItTheme {
        PrepTopBar(
            title = "Review text",
            onBack = {},
            modifier = Modifier.padding(horizontal = 20.dp),
        )
    }
}
