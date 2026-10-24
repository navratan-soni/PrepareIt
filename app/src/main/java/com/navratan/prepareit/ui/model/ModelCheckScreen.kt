package com.navratan.prepareit.ui.model

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.navratan.prepareit.InferenceViewModel
import com.navratan.prepareit.ai.ModelState
import com.navratan.prepareit.ui.components.PrepButton
import com.navratan.prepareit.ui.components.PrepScreen
import com.navratan.prepareit.ui.components.PrepTextField
import com.navratan.prepareit.ui.components.PrepTopBar
import com.navratan.prepareit.ui.components.MarkdownText
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.Spacing

/** Developer screen that loads the on-device model and runs a text prompt against it. */
@Composable
fun ModelCheckScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InferenceViewModel = viewModel(),
) {
    val state by viewModel.modelState.collectAsState()
    val output by viewModel.output.collectAsState()
    var prompt by remember { mutableStateOf("In one sentence, what is a Kotlin coroutine?") }

    val busy = state is ModelState.Initializing || state is ModelState.Generating

    PrepScreen(
        modifier = modifier,
        scrollable = true,
        topBar = { PrepTopBar(title = "On-device model check", onBack = onBack) },
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text(
            "Runs the packaged model locally with no network access.",
            style = MaterialTheme.typography.bodyMedium,
            color = PrepTheme.colors.muted,
        )
        Text("Model status: ${state.label()}", style = MaterialTheme.typography.titleMedium)

        if (state is ModelState.Error) {
            Text(
                (state as ModelState.Error).message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        PrepButton(
            text = "Load model",
            onClick = { viewModel.loadModel() },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
        )

        PrepTextField(
            value = prompt,
            onValueChange = { prompt = it },
            label = "Prompt",
            enabled = !busy,
        )

        PrepButton(
            text = "Run inference",
            onClick = { viewModel.runPrompt(prompt) },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
        )

        if (busy) {
            Spacer(Modifier.height(Spacing.xs))
            CircularProgressIndicator(color = PrepTheme.colors.coral)
        }

        if (output.isNotBlank()) {
            Text("Model response", style = MaterialTheme.typography.titleMedium)
            MarkdownText(output, modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(Spacing.md))
    }
}

private fun ModelState.label(): String = when (this) {
    ModelState.NotInitialized -> "Not initialized"
    ModelState.Initializing -> "Loading model…"
    ModelState.Ready -> "Ready"
    ModelState.Generating -> "Generating…"
    is ModelState.Error -> "Error"
}
