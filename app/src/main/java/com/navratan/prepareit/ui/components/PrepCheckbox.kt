package com.navratan.prepareit.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.PrepareItTheme
import com.navratan.prepareit.ui.theme.Spacing

/** Rounded-square checkbox — unchecked = white + hairline; checked = green fill + white tick. */
@Composable
fun PrepCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PrepTheme.colors
    val shape = RoundedCornerShape(6.dp)
    Surface(
        onClick = { onCheckedChange(!checked) },
        shape = shape,
        color = if (checked) colors.green else MaterialTheme.colorScheme.surface,
        border = if (checked) null else BorderStroke(1.dp, colors.hairline),
        modifier = modifier.size(22.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (checked) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

/** Labeled checkbox row — label strikes through when checked. */
@Composable
fun PrepCheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PrepTheme.colors
    Row(
        modifier = modifier.clickableNoRipple { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        PrepCheckbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (checked) colors.muted else MaterialTheme.colorScheme.onSurface,
            textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFBEFE3)
@Composable
private fun PrepCheckboxPreview() {
    PrepareItTheme {
        var a by remember { mutableStateOf(true) }
        var b by remember { mutableStateOf(false) }
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PrepCheckboxRow(label = "Shuffle cards", checked = a, onCheckedChange = { a = it })
            PrepCheckboxRow(label = "Timed quiz", checked = b, onCheckedChange = { b = it })
        }
    }
}
