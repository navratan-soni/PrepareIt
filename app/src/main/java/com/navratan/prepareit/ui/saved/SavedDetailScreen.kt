package com.navratan.prepareit.ui.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.navratan.prepareit.ui.generation.FlashcardsViewer
import com.navratan.prepareit.ui.generation.QuizRunner
import com.navratan.prepareit.ui.generation.SummaryView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SavedDetailViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val attempts by viewModel.attempts.collectAsState()

    val title = when (viewModel.kind) {
        SavedKind.DECK -> "Flashcards"
        SavedKind.QUIZ -> "Quiz"
        SavedKind.SUMMARY -> "Summary"
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = { OutlinedButton(onClick = onBack) { Text("Back") } },
            )
        },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (val current = state) {
                SavedDetailState.Loading -> Centered { CircularProgressIndicator() }
                SavedDetailState.Missing -> Centered {
                    Text("This item is no longer available.", style = MaterialTheme.typography.bodyMedium)
                }
                is SavedDetailState.Deck -> FlashcardsViewer(current.cards, Modifier.fillMaxSize())
                is SavedDetailState.Quiz -> Column(Modifier.fillMaxSize()) {
                    if (attempts.isNotEmpty()) {
                        val best = attempts.maxByOrNull { it.score }
                        Text(
                            "Previous attempts: ${attempts.size}" +
                                (best?.let { " · best ${it.score}/${it.totalQuestions}" } ?: ""),
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    QuizRunner(
                        questions = current.questions,
                        modifier = Modifier.fillMaxSize(),
                        onFinished = viewModel::recordAttempt,
                    )
                }
                is SavedDetailState.Summary -> SummaryView(current.text, Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun Centered(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) { content() }
}
