package com.navratan.prepareit.ui.generation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.navratan.prepareit.R
import com.navratan.prepareit.ui.GenerationType
import com.navratan.prepareit.ui.components.LottieLoader
import com.navratan.prepareit.ui.components.PrepButton
import com.navratan.prepareit.ui.components.PrepSecondaryButton
import com.navratan.prepareit.ui.components.PrepTopBar
import com.navratan.prepareit.ui.theme.Dimens
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.Spacing

@Composable
fun ResultsScreen(
    generationType: GenerationType,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GenerationViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val saveMessage by viewModel.saveMessage.collectAsState()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            PrepTopBar(
                title = generationType.label,
                onBack = onBack,
                modifier = Modifier.padding(horizontal = Dimens.ScreenPadding),
            )
            Box(modifier = Modifier.fillMaxSize().weight(1f)) {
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
                .padding(horizontal = Dimens.ScreenPadding, vertical = Spacing.sm),
        ) {
            if (saveMessage == null) {
                PrepButton(text = saveLabel, onClick = onSave, modifier = Modifier.fillMaxWidth())
            } else {
                Text(
                    saveMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PrepTheme.colors.green,
                )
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
        LottieLoader(resId = R.raw.reading_book, size = 200.dp)
        Text(
            "Generating…",
            modifier = Modifier.padding(top = Spacing.sm),
            style = MaterialTheme.typography.bodyMedium,
            color = PrepTheme.colors.muted,
        )
    }
}

@Composable
private fun ErrorStage(message: String, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.ScreenPadding),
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
            modifier = Modifier.padding(top = Spacing.sm, bottom = Spacing.xl),
            style = MaterialTheme.typography.bodyMedium,
            color = PrepTheme.colors.muted,
        )
        Spacer(Modifier.height(Spacing.xs))
        PrepSecondaryButton(
            text = "Back to review",
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
