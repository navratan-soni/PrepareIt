package com.navratan.prepareit.ui.resources

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.navratan.prepareit.data.extract.DocumentType
import com.navratan.prepareit.ui.GenerationType
import com.navratan.prepareit.ui.components.PrepButton
import com.navratan.prepareit.ui.components.PrepCard
import com.navratan.prepareit.ui.components.PrepScreen
import com.navratan.prepareit.ui.components.PrepSectionHeader
import com.navratan.prepareit.ui.components.PrepTextButton
import com.navratan.prepareit.ui.components.PrepTopBar
import com.navratan.prepareit.ui.saved.SavedKind
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.Spacing

@Composable
fun ResourceDetailScreen(
    onBack: () -> Unit,
    onGenerate: (GenerationType, Uri, DocumentType) -> Unit,
    onOpenSaved: (SavedKind, Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ResourceDetailViewModel = viewModel(),
) {
    val resource by viewModel.resource.collectAsState()
    val decks by viewModel.decks.collectAsState()
    val quizzes by viewModel.quizzes.collectAsState()
    val summaries by viewModel.summaries.collectAsState()

    val current = resource
    val kind = current?.let { DocumentType.fromName(it.fileType) }
    val uri = current?.sourceUri?.let(Uri::parse)
    val canGenerate = uri != null && kind != null

    PrepScreen(
        modifier = modifier,
        scrollable = true,
        topBar = { PrepTopBar(title = current?.name ?: "Resource", onBack = onBack) },
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        PrepSectionHeader(title = "Create new")
        PrepButton(
            text = "Generate Flashcards",
            enabled = canGenerate,
            onClick = { if (uri != null && kind != null) onGenerate(GenerationType.FLASHCARDS, uri, kind) },
            modifier = Modifier.fillMaxWidth(),
        )
        PrepButton(
            text = "Generate Quiz",
            enabled = canGenerate,
            onClick = { if (uri != null && kind != null) onGenerate(GenerationType.QUIZ, uri, kind) },
            modifier = Modifier.fillMaxWidth(),
        )
        PrepButton(
            text = "Generate Summary",
            enabled = canGenerate,
            onClick = { if (uri != null && kind != null) onGenerate(GenerationType.SUMMARY, uri, kind) },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(Spacing.sm))
        PrepSectionHeader(title = "Previously created")

        if (decks.isEmpty() && quizzes.isEmpty() && summaries.isEmpty()) {
            Text(
                "Nothing yet. Generate flashcards, a quiz or a summary above.",
                style = MaterialTheme.typography.bodyMedium,
                color = PrepTheme.colors.muted,
            )
        } else {
            decks.forEach { deck ->
                MaterialRow(
                    emoji = "📚",
                    title = deck.deck.title,
                    subtitle = "Flashcards · ${deck.cardCount} cards",
                    actionLabel = "Study Again",
                ) { onOpenSaved(SavedKind.DECK, deck.deck.id) }
            }
            quizzes.forEach { quiz ->
                val score = quiz.bestScore?.let { "Best $it/${quiz.questionCount}" }
                    ?: "${quiz.questionCount} questions"
                MaterialRow(
                    emoji = "📝",
                    title = quiz.quiz.title,
                    subtitle = "Quiz · $score",
                    actionLabel = "Retake Quiz",
                ) { onOpenSaved(SavedKind.QUIZ, quiz.quiz.id) }
            }
            summaries.forEach { summary ->
                MaterialRow(
                    emoji = "📄",
                    title = summary.title,
                    subtitle = "Summary",
                    actionLabel = "Open",
                ) { onOpenSaved(SavedKind.SUMMARY, summary.id) }
            }
        }
        Spacer(Modifier.height(Spacing.md))
    }
}

@Composable
private fun MaterialRow(
    emoji: String,
    title: String,
    subtitle: String,
    actionLabel: String,
    onClick: () -> Unit,
) {
    PrepCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(emoji, style = MaterialTheme.typography.titleLarge)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = PrepTheme.colors.muted,
                )
            }
            PrepTextButton(text = actionLabel, onClick = onClick)
        }
    }
}
