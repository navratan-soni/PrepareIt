package com.navratan.prepareit.ui.generation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.navratan.prepareit.ui.GenerationType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    generationType: GenerationType,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GenerationViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val saveMessage by viewModel.saveMessage.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(generationType.label) },
                navigationIcon = { OutlinedButton(onClick = onBack) { Text("Back") } },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            when (val current = state) {
                GenerationUiState.Idle, GenerationUiState.Generating -> GeneratingStage()
                is GenerationUiState.Error -> ErrorStage(current.message, onBack)
                is GenerationUiState.Flashcards -> SavableContent(
                    saveLabel = "Save deck",
                    saveMessage = saveMessage,
                    onSave = viewModel::saveFlashcards,
                ) { FlashcardsViewer(current.cards, Modifier.fillMaxSize()) }
                is GenerationUiState.Quiz -> SavableContent(
                    saveLabel = "Save quiz",
                    saveMessage = saveMessage,
                    onSave = viewModel::saveQuiz,
                ) { QuizRunner(current.questions, Modifier.fillMaxSize(), onFinished = viewModel::onQuizFinished) }
                is GenerationUiState.Summary -> SavableContent(
                    saveLabel = "Save summary",
                    saveMessage = saveMessage,
                    onSave = viewModel::saveSummary,
                ) { SummaryView(current.text, Modifier.fillMaxSize()) }
            }
        }
    }
}

@Composable
private fun SavableContent(
    saveLabel: String,
    saveMessage: String?,
    onSave: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (saveMessage == null) {
                Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) { Text(saveLabel) }
            } else {
                Text(saveMessage, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Box(modifier = Modifier.weight(1f)) { content() }
    }
}

@Composable
private fun GeneratingStage() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator()
        Text(
            "Generating on your device…",
            modifier = Modifier.padding(top = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun ErrorStage(message: String, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "Couldn't generate study material",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.error,
        )
        Text(
            message,
            modifier = Modifier.padding(top = 8.dp, bottom = 20.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to review")
        }
    }
}
