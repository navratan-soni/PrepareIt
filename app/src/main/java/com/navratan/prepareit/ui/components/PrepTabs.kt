package com.navratan.prepareit.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.PrepareItTheme
import com.navratan.prepareit.ui.theme.Spacing

/**
 * Row of text tabs. Active tab = coral label + 2dp coral underline; inactive = ink.
 * The underline animates horizontally between tabs.
 */
@Composable
fun PrepTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PrepTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xl),
        ) {
            tabs.forEachIndexed { index, title ->
                val active = index == selectedIndex
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickableNoRipple { onSelect(index) },
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = if (active) colors.coral else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = Spacing.sm),
                    )
                    val underline by animateDpAsState(
                        targetValue = if (active) 2.dp else 0.dp,
                        label = "underline",
                    )
                    Box(
                        modifier = Modifier
                            .height(underline)
                            .width(24.dp),
                    ) {
                        if (active) {
                            Surface(
                                color = colors.coral,
                                shape = RoundedCornerShape(2.dp),
                                modifier = Modifier.fillMaxWidth().height(2.dp),
                            ) {}
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFBEFE3)
@Composable
private fun PrepTabsPreview() {
    PrepareItTheme {
        var selected by remember { mutableIntStateOf(0) }
        Box(Modifier.padding(16.dp)) {
            PrepTabs(
                tabs = listOf("Flashcards", "Quiz", "Summary"),
                selectedIndex = selected,
                onSelect = { selected = it },
            )
        }
    }
}
