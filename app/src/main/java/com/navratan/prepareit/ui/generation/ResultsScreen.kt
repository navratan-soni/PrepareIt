package com.navratan.prepareit.ui.generation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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
    onFinish: () -> Unit = onBack,
    viewModel: GenerationViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val saveMessage by viewModel.saveMessage.collectAsState()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PrepTopBar(
                title = generationType.label,
                onBack = onBack,
                modifier = Modifier.padding(horizontal = Dimens.ScreenPadding),
            )
            Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                when (val current = state) {
                    GenerationUiState.Idle, GenerationUiState.Generating -> GeneratingStage()
                    is GenerationUiState.Error -> ErrorStage(current.message, onBack)
                    is GenerationUiState.Flashcards -> SavedContent(saveMessage) {
                        FlashcardsViewer(current.cards, Modifier.fillMaxSize(), onFinished = onFinish)
                    }
                    is GenerationUiState.Quiz -> SavedContent(saveMessage) {
                        QuizRunner(current.questions, Modifier.fillMaxSize(), onFinished = viewModel::onQuizFinished)
                    }
                    is GenerationUiState.Summary -> SavedContent(saveMessage) {
                        SummaryView(current.text, Modifier.fillMaxSize())
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedContent(
    saveMessage: String?,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (saveMessage != null) {
            Text(
                saveMessage,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ScreenPadding, vertical = Spacing.sm),
                style = MaterialTheme.typography.bodyMedium,
                color = PrepTheme.colors.green,
            )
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
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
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
