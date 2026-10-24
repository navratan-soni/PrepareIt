package com.navratan.prepareit.ui.generation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.navratan.prepareit.study.Flashcard
import com.navratan.prepareit.study.QuizQuestion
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
                is GenerationUiState.Flashcards -> FlashcardsViewer(current.cards)
                is GenerationUiState.Quiz -> QuizRunner(current.questions)
                is GenerationUiState.Summary -> SummaryView(current.text)
            }
        }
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

@Composable
private fun FlashcardsViewer(cards: List<Flashcard>) {
    var index by remember { mutableIntStateOf(0) }
    var showAnswer by remember { mutableStateOf(false) }
    val card = cards[index]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Card ${index + 1} of ${cards.size}", style = MaterialTheme.typography.labelLarge)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Q: ${card.question}", style = MaterialTheme.typography.titleMedium)
                if (showAnswer) {
                    Text("A: ${card.answer}", style = MaterialTheme.typography.bodyLarge)
                    card.explanation?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Button(
            onClick = { showAnswer = !showAnswer },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (showAnswer) "Hide answer" else "Reveal answer") }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { if (index > 0) { index--; showAnswer = false } },
                enabled = index > 0,
                modifier = Modifier.weight(1f),
            ) { Text("Previous") }
            OutlinedButton(
                onClick = { if (index < cards.size - 1) { index++; showAnswer = false } },
                enabled = index < cards.size - 1,
                modifier = Modifier.weight(1f),
            ) { Text("Next") }
        }
    }
}

@Composable
private fun QuizRunner(questions: List<QuizQuestion>) {
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var submitted by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    if (finished) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("Quiz complete", style = MaterialTheme.typography.headlineSmall)
            Text(
                "You scored $score of ${questions.size}",
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        return
    }

    val question = questions[index]
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Question ${index + 1} of ${questions.size}", style = MaterialTheme.typography.labelLarge)
        Text(question.question, style = MaterialTheme.typography.titleMedium)

        question.options.forEachIndexed { optionIndex, option ->
            val isCorrect = optionIndex == question.correctIndex
            val highlight = when {
                !submitted -> Color.Unspecified
                isCorrect -> MaterialTheme.colorScheme.primaryContainer
                optionIndex == selected -> MaterialTheme.colorScheme.errorContainer
                else -> Color.Unspecified
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = highlight),
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = selected == optionIndex,
                        enabled = !submitted,
                        onClick = { selected = optionIndex },
                    ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = selected == optionIndex,
                        onClick = { if (!submitted) selected = optionIndex },
                        enabled = !submitted,
                    )
                    Text(option, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        if (submitted) {
            Text(question.explanation, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(4.dp))
        if (!submitted) {
            Button(
                onClick = {
                    submitted = true
                    if (selected == question.correctIndex) score++
                },
                enabled = selected != null,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Submit answer") }
        } else {
            Button(
                onClick = {
                    if (index < questions.size - 1) {
                        index++
                        selected = null
                        submitted = false
                    } else {
                        finished = true
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (index < questions.size - 1) "Next question" else "See results") }
        }
    }
}

@Composable
private fun SummaryView(text: String) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Summary", style = MaterialTheme.typography.titleMedium)
        Text(text, style = MaterialTheme.typography.bodyLarge)
        Button(
            onClick = { copyToClipboard(context, text) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Copy") }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Summary", text))
}
