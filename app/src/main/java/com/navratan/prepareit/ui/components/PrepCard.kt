package com.navratan.prepareit.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.PrepareItTheme
import com.navratan.prepareit.ui.theme.Spacing

/** White surface card — 16dp radius, 1dp hairline border, 0 elevation. */
@Composable
fun PrepCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: androidx.compose.foundation.layout.PaddingValues =
        androidx.compose.foundation.layout.PaddingValues(Spacing.lg),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = PrepTheme.colors
    val shape = MaterialTheme.shapes.medium
    val border = BorderStroke(1.dp, colors.hairline)
    val container = MaterialTheme.colorScheme.surface
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = container,
            border = border,
            modifier = modifier,
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            shape = shape,
            color = container,
            border = border,
            modifier = modifier,
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFBEFE3)
@Composable
private fun PrepCardPreview() {
    PrepareItTheme {
        PrepCard(modifier = Modifier.padding(16.dp)) {
            Text("Biology — Chapter 4", style = MaterialTheme.typography.titleMedium)
            Text(
                "24 flashcards · generated on-device",
                style = MaterialTheme.typography.bodyMedium,
                color = PrepTheme.colors.muted,
            )
        }
    }
}
