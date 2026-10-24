package com.navratan.prepareit.ui.home

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.navratan.prepareit.ui.GenerationType
import com.navratan.prepareit.ui.components.PrepButton
import com.navratan.prepareit.ui.components.PrepCard
import com.navratan.prepareit.ui.components.PrepEmptyState
import com.navratan.prepareit.ui.components.PrepScreen
import com.navratan.prepareit.ui.components.PrepSecondaryButton
import com.navratan.prepareit.ui.components.PrepSectionHeader
import com.navratan.prepareit.ui.components.PrepTextButton
import com.navratan.prepareit.ui.saved.SavedKind
import com.navratan.prepareit.ui.saved.SavedViewModel
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.Spacing
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    onGenerate: (GenerationType) -> Unit,
    onOpenModelCheck: () -> Unit,
    onOpenSaved: (SavedKind, Long) -> Unit,
    modifier: Modifier = Modifier,
    savedViewModel: SavedViewModel = viewModel(),
) {
    val library by savedViewModel.library.collectAsState()

    PrepScreen(
        modifier = modifier,
        scrollable = true,
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Spacer(Modifier.height(Spacing.sm))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Image(
                bitmap = rememberAppIcon(),
                contentDescription = null,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp)),
            )
            Text(
                "PrepareIt",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Text(
            "Flashcards, quizzes and summaries from your notes, textbook pages and PDFs.",
            style = MaterialTheme.typography.bodyMedium,
            color = PrepTheme.colors.muted,
        )

        Spacer(Modifier.height(Spacing.xs))
        PrepButton(
            text = "Create Flashcards",
            onClick = { onGenerate(GenerationType.FLASHCARDS) },
            modifier = Modifier.fillMaxWidth(),
        )
        PrepButton(
            text = "Create Quiz",
            onClick = { onGenerate(GenerationType.QUIZ) },
            modifier = Modifier.fillMaxWidth(),
        )
        PrepButton(
            text = "Generate Summary",
            onClick = { onGenerate(GenerationType.SUMMARY) },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(Spacing.sm))
        PrepSectionHeader(title = "Saved study material")

        if (library.isEmpty) {
            PrepEmptyState(
                title = "Nothing saved yet",
                description = "Generate flashcards, a quiz or a summary and it'll show up here.",
            )
        } else {
            library.decks.forEach { deck ->
                SavedRow(deck.title, "Flashcards · ${formatDate(deck.createdAt)}") {
                    onOpenSaved(SavedKind.DECK, deck.id)
                }
            }
            library.quizzes.forEach { quiz ->
                SavedRow(quiz.title, "Quiz · ${formatDate(quiz.createdAt)}") {
                    onOpenSaved(SavedKind.QUIZ, quiz.id)
                }
            }
            library.summaries.forEach { summary ->
                SavedRow(summary.title, "Summary · ${formatDate(summary.createdAt)}") {
                    onOpenSaved(SavedKind.SUMMARY, summary.id)
                }
            }
        }

        Spacer(Modifier.height(Spacing.sm))
        PrepSecondaryButton(
            text = "Test chat (on-device model)",
            onClick = onOpenModelCheck,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(Spacing.lg))
    }
}

/** Renders the app's launcher icon (adaptive) to a bitmap for use in Compose. */
@Composable
private fun rememberAppIcon(): ImageBitmap {
    val context = LocalContext.current
    return remember {
        val drawable = context.packageManager.getApplicationIcon(context.applicationInfo)
        val size = 108
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, size, size)
        drawable.draw(canvas)
        bitmap.asImageBitmap()
    }
}

@Composable
private fun SavedRow(title: String, subtitle: String, onClick: () -> Unit) {
    PrepCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = PrepTheme.colors.muted,
                )
            }
            PrepTextButton(text = "Open", onClick = onClick)
        }
    }
}

private fun formatDate(epochMillis: Long): String =
    SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(epochMillis))
