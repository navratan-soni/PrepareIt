package com.navratan.prepareit.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.PrepareItTheme
import com.navratan.prepareit.ui.theme.Spacing

/**
 * Circular avatar slot + bold title + muted subtitle, inside a hairline card
 * (famous-chefs style). The [avatar] slot lets callers supply an image or initials.
 */
@Composable
fun PrepAvatarRow(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    avatar: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    PrepCard(modifier = modifier, onClick = onClick) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            Surface(
                shape = CircleShape,
                color = PrepTheme.colors.surfaceAlt,
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (avatar != null) {
                        avatar()
                    } else {
                        Text(
                            text = title.take(1).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = PrepTheme.colors.coral,
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PrepTheme.colors.muted,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFBEFE3)
@Composable
private fun PrepAvatarRowPreview() {
    PrepareItTheme {
        PrepAvatarRow(
            title = "On-device model",
            subtitle = "Gemma 2B · ready",
            modifier = Modifier.padding(16.dp),
        )
    }
}
