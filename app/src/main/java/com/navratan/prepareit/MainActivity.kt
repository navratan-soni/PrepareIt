package com.navratan.prepareit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.navratan.prepareit.ai.ModelState
import com.navratan.prepareit.ui.theme.PrepareItTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PrepareItTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    InferenceScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun InferenceScreen(
    modifier: Modifier = Modifier,
    viewModel: InferenceViewModel = viewModel(),
) {
    val state by viewModel.modelState.collectAsState()
    val output by viewModel.output.collectAsState()
    var prompt by remember { mutableStateOf("In one sentence, what is a Kotlin coroutine?") }

    val busy = state is ModelState.Initializing || state is ModelState.Generating

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("StudyMind AI", style = MaterialTheme.typography.headlineSmall)
        Text(
            "On-device model inference via MediaPipe LLM Inference. Runs fully offline.",
            style = MaterialTheme.typography.bodyMedium,
        )

        Text("Model status: ${state.label()}", style = MaterialTheme.typography.titleMedium)

        if (state is ModelState.Error) {
            Text(
                (state as ModelState.Error).message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Button(onClick = { viewModel.loadModel() }, enabled = !busy) {
            Text("Load model")
        }

        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it },
            label = { Text("Prompt") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !busy,
        )

        Button(onClick = { viewModel.runPrompt(prompt) }, enabled = !busy) {
            Text("Run inference")
        }

        if (busy) {
            Spacer(Modifier.height(4.dp))
            CircularProgressIndicator()
        }

        if (output.isNotBlank()) {
            Text("Model response", style = MaterialTheme.typography.titleMedium)
            Text(output, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

private fun ModelState.label(): String = when (this) {
    ModelState.NotInitialized -> "Not initialized"
    ModelState.Initializing -> "Loading model…"
    ModelState.Ready -> "Ready"
    ModelState.Generating -> "Generating…"
    is ModelState.Error -> "Error"
}