package com.navratan.prepareit.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.PrepareItTheme
import com.navratan.prepareit.ui.theme.Spacing

/** Peach rounded-square − and + buttons with the value in the middle. */
@Composable
fun PrepStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 0,
    max: Int = Int.MAX_VALUE,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        StepperButton(
            onClick = { if (value > min) onValueChange(value - 1) },
            enabled = value > min,
        ) {
            // Minus glyph drawn as a hairline bar (no Remove icon in material-icons-core).
            Surface(
                color = PrepTheme.colors.coral,
                shape = RoundedCornerShape(1.dp),
                modifier = Modifier.size(width = 14.dp, height = 2.dp),
            ) {}
        }
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 28.dp),
        )
        StepperButton(
            onClick = { if (value < max) onValueChange(value + 1) },
            enabled = value < max,
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Increase",
                tint = PrepTheme.colors.coral,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun StepperButton(
    onClick: () -> Unit,
    enabled: Boolean,
    content: @Composable () -> Unit,
) {
    val colors = PrepTheme.colors
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceAlt,
        modifier = Modifier.size(40.dp),
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFBEFE3)
@Composable
private fun PrepStepperPreview() {
    PrepareItTheme {
        var count by remember { mutableIntStateOf(2) }
        Box(Modifier.padding(16.dp)) {
            PrepStepper(value = count, onValueChange = { count = it }, min = 0, max = 10)
        }
    }
}
