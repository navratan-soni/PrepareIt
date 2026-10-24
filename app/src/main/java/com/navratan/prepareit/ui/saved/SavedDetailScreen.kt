package com.navratan.prepareit.ui.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.navratan.prepareit.ui.components.PrepEmptyState
import com.navratan.prepareit.ui.components.PrepTopBar
import com.navratan.prepareit.ui.generation.FlashcardsViewer
import com.navratan.prepareit.ui.generation.QuizRunner
import com.navratan.prepareit.ui.generation.SummaryView
import com.navratan.prepareit.ui.theme.Dimens
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.Spacing

@Composable
fun SavedDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onFinish: () -> Unit = onBack,
    viewModel: SavedDetailViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val attempts by viewModel.attempts.collectAsState()

    val title = when (viewModel.kind) {
        SavedKind.DECK -> "Flashcards"
        SavedKind.QUIZ -> "Quiz"
        SavedKind.SUMMARY -> "Summary"
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PrepTopBar(
                title = title,
                onBack = onBack,
                modifier = Modifier.padding(horizontal = Dimens.ScreenPadding),
            )
            Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                when (val current = state) {
                    SavedDetailState.Loading -> Centered {
                        CircularProgressIndicator(color = PrepTheme.colors.coral)
                    }
                    SavedDetailState.Missing -> Centered {
                        PrepEmptyState(
                            title = "No longer available",
                            description = "This saved item has been removed and can't be opened.",
                        )
                    }
                    is SavedDetailState.Deck -> FlashcardsViewer(
                        current.cards,
                        Modifier.fillMaxSize(),
                        onFinished = onFinish,
                    )
                    is SavedDetailState.Quiz -> Column(Modifier.fillMaxSize()) {
                        if (attempts.isNotEmpty()) {
                            val best = attempts.maxByOrNull { it.score }
                            Text(
                                "Previous attempts: ${attempts.size}" +
                                    (best?.let { " · best ${it.score}/${it.totalQuestions}" } ?: ""),
                                modifier = Modifier.padding(
                                    horizontal = Dimens.ScreenPadding,
                                    vertical = Spacing.sm,
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = PrepTheme.colors.muted,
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
}

@Composable
private fun Centered(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(Dimens.ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) { content() }
}
