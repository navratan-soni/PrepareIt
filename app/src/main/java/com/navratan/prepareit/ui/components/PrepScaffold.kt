package com.navratan.prepareit.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.navratan.prepareit.ui.theme.Dimens
import com.navratan.prepareit.ui.theme.PrepareItTheme
import com.navratan.prepareit.ui.theme.Spacing

/**
 * Screen wrapper: cream background, status-bar-safe insets, 20dp horizontal
 * padding. Optionally hosts a fixed [topBar] above a (optionally) scrolling body.
 * Content is laid out in a vertical [Column].
 */
@Composable
fun PrepScreen(
    modifier: Modifier = Modifier,
    topBar: (@Composable () -> Unit)? = null,
    scrollable: Boolean = false,
    horizontalPadding: Dp = Dimens.ScreenPadding,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(Spacing.lg),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
        ) {
            if (topBar != null) {
                Column(modifier = Modifier.padding(horizontal = horizontalPadding)) {
                    topBar()
                }
            }
            val bodyBase = Modifier
                .fillMaxWidth()
                .then(if (topBar != null) Modifier.weight(1f) else Modifier.fillMaxSize())
            val bodyModifier = if (scrollable) {
                bodyBase.verticalScroll(rememberScrollState())
            } else {
                bodyBase
            }
            Column(
                modifier = bodyModifier.padding(horizontal = horizontalPadding),
                verticalArrangement = verticalArrangement,
                content = content,
            )
        }
    }
}

/**
 * Lower-level wrapper that only applies the cream background + insets, leaving
 * the inner [PaddingValues] to the caller (e.g. for full-bleed content).
 */
@Composable
fun PrepScaffold(
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        content(PaddingValues(horizontal = Dimens.ScreenPadding))
    }
}

@Preview(showBackground = true)
@Composable
private fun PrepScreenPreview() {
    PrepareItTheme {
        PrepScreen {
            Text("PrepareIt", style = MaterialTheme.typography.displayLarge)
            Text(
                "Turn notes into flashcards on-device.",
                style = MaterialTheme.typography.bodyLarge,
            )
            PrepButton(text = "Get started", onClick = {})
        }
    }
}
