package com.navratan.prepareit.ui.generation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.navratan.prepareit.study.Flashcard
import com.navratan.prepareit.study.QuizQuestion
import com.navratan.prepareit.ui.components.PrepButton
import com.navratan.prepareit.ui.components.PrepCard
import com.navratan.prepareit.ui.components.PrepSecondaryButton
import com.navratan.prepareit.ui.components.MarkdownText
import com.navratan.prepareit.ui.theme.Pill
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.Spacing

/** One-card-at-a-time flashcard viewer with tap-to-flip and progress. */
@Composable
fun FlashcardsViewer(
    cards: List<Flashcard>,
    modifier: Modifier = Modifier,
    onFinished: () -> Unit = {},
) {
    val colors = PrepTheme.colors
    var index by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    val card = cards[index]
    val density = LocalDensity.current.density
    val isLast = index == cards.size - 1
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(durationMillis = 420),
        label = "cardFlip",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(
                "Card ${index + 1} of ${cards.size}",
                style = MaterialTheme.typography.labelLarge,
                color = colors.muted,
            )
            LinearProgressIndicator(
                progress = { (index + 1f) / cards.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(Pill),
                color = colors.coral,
                trackColor = colors.hairline,
                gapSize = 0.dp,
                drawStopIndicator = {},
            )
        }

        // The box claims the free space; the card itself only wraps its content.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter,
        ) {
        PrepCard(
            contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.lg),
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 14f * density
                }
                .clickable { flipped = !flipped },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                if (rotation <= 90f) {
                    FlashcardFace(
                        label = "QUESTION",
                        accent = colors.coral,
                        body = { Text(card.question, style = MaterialTheme.typography.titleMedium) },
                        hint = "Tap to reveal answer",
                    )
                } else {
                    // Counter-rotate the back so its text is not mirrored.
                    Column(modifier = Modifier.graphicsLayer { rotationY = 180f }) {
                        FlashcardFace(
                            label = "ANSWER",
                            accent = colors.green,
                            body = {
                                Text(
                                    card.answer,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                card.explanation?.let {
                                    Text(
                                        it,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.muted,
                                    )
                                }
                            },
                            hint = "Tap to flip back",
                        )
                    }
                }
            }
        }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            PrepSecondaryButton(
                text = "Previous",
                onClick = { if (index > 0) { index--; flipped = false } },
                enabled = index > 0,
                modifier = Modifier.weight(1f),
            )
            if (isLast) {
                PrepButton(
                    text = "Done",
                    onClick = onFinished,
                    modifier = Modifier.weight(1f),
                )
            } else {
                PrepButton(
                    text = "Next",
                    onClick = { index++; flipped = false },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun FlashcardFace(
    label: String,
    accent: androidx.compose.ui.graphics.Color,
    body: @Composable () -> Unit,
    hint: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = accent,
        )
        body()
        Text(hint, style = MaterialTheme.typography.bodySmall, color = PrepTheme.colors.muted)
    }
}

/** Interactive quiz: select, submit, see explanation, advance, and report the final score. */
@Composable
fun QuizRunner(
    questions: List<QuizQuestion>,
    modifier: Modifier = Modifier,
    onFinished: (score: Int, total: Int) -> Unit = { _, _ -> },
) {
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var submitted by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(finished) {
        if (finished) onFinished(score, questions.size)
    }

    if (finished) {
        Column(
            modifier = modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("Quiz complete", style = MaterialTheme.typography.headlineSmall)
            Text(
                "You scored $score of ${questions.size}",
                modifier = Modifier.padding(top = Spacing.sm),
                style = MaterialTheme.typography.titleMedium,
                color = PrepTheme.colors.green,
            )
        }
        return
    }

    val question = questions[index]
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text(
            "Question ${index + 1} of ${questions.size}",
            style = MaterialTheme.typography.labelLarge,
            color = PrepTheme.colors.muted,
        )
        Text(question.question, style = MaterialTheme.typography.titleMedium)

        question.options.forEachIndexed { optionIndex, option ->
            QuizOption(
                text = option,
                selected = selected == optionIndex,
                submitted = submitted,
                correct = optionIndex == question.correctIndex,
                onClick = { if (!submitted) selected = optionIndex },
            )
        }

        if (submitted) {
            Text(question.explanation, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(Spacing.xs))
        if (!submitted) {
            PrepButton(
                text = "Submit answer",
                onClick = {
                    submitted = true
                    if (selected == question.correctIndex) score++
                },
                enabled = selected != null,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            PrepButton(
                text = if (index < questions.size - 1) "Next question" else "See results",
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
            )
        }
    }
}

@Composable
private fun QuizOption(
    text: String,
    selected: Boolean,
    submitted: Boolean,
    correct: Boolean,
    onClick: () -> Unit,
) {
    val colors = PrepTheme.colors
    val isWrongChoice = submitted && selected && !correct
    val isCorrect = submitted && correct
    val container = when {
        isCorrect -> colors.greenTagFill
        isWrongChoice -> MaterialTheme.colorScheme.error.copy(alpha = 0.10f)
        else -> MaterialTheme.colorScheme.surface
    }
    val border = when {
        isCorrect -> colors.green
        isWrongChoice -> MaterialTheme.colorScheme.error
        selected -> colors.coral
        else -> colors.hairline
    }
    Surface(
        shape = MaterialTheme.shapes.small,
        color = container,
        border = BorderStroke(1.dp, border),
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, enabled = !submitted, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(
                selected = selected,
                onClick = { if (!submitted) onClick() },
                enabled = !submitted,
                colors = RadioButtonDefaults.colors(
                    selectedColor = colors.coral,
                    unselectedColor = colors.muted,
                ),
            )
            Text(text, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

/** Shows a summary with a copy-to-clipboard action. */
@Composable
fun SummaryView(text: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text("Summary", style = MaterialTheme.typography.titleMedium)
        MarkdownText(text, modifier = Modifier.fillMaxWidth())
        PrepButton(
            text = "Copy",
            onClick = { copyToClipboard(context, text) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Summary", text))
}
