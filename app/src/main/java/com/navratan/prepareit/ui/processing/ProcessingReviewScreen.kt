package com.navratan.prepareit.ui.processing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.navratan.prepareit.data.extract.ExtractionSource
import com.navratan.prepareit.ui.GenerationType
import com.navratan.prepareit.ui.components.PrepButton
import com.navratan.prepareit.ui.components.PrepCard
import com.navratan.prepareit.ui.components.PrepScreen
import com.navratan.prepareit.ui.components.PrepSecondaryButton
import com.navratan.prepareit.ui.components.PrepTextField
import com.navratan.prepareit.ui.components.PrepTopBar
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.Spacing

@Composable
fun ProcessingReviewScreen(
    generationType: GenerationType,
    onBack: () -> Unit,
    onGenerate: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExtractionViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val text by viewModel.text.collectAsState()

    PrepScreen(
        modifier = modifier,
        topBar = { PrepTopBar(title = "Review text", onBack = onBack) },
        verticalArrangement = Arrangement.Top,
    ) {
        when (val current = state) {
            ExtractionUiState.Loading -> LoadingStage()
            is ExtractionUiState.Error -> ErrorStage(
                reason = current.reason,
                onRetry = viewModel::runExtraction,
                onBack = onBack,
            )
            is ExtractionUiState.Review -> ReviewStage(
                generationType = generationType,
                review = current,
                text = text,
                onTextChange = viewModel::onTextChange,
                onGenerate = onGenerate,
            )
        }
    }
}

@Composable
private fun LoadingStage() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(color = PrepTheme.colors.coral)
        Text(
            "Reading document and extracting text…",
            modifier = Modifier.padding(top = Spacing.lg),
            style = MaterialTheme.typography.bodyMedium,
            color = PrepTheme.colors.muted,
        )
    }
}

@Composable
private fun ErrorStage(reason: String, onRetry: () -> Unit, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "Couldn't read this document",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.error,
        )
        Text(
            reason,
            modifier = Modifier.padding(Spacing.sm),
            style = MaterialTheme.typography.bodyMedium,
            color = PrepTheme.colors.muted,
        )
        Spacer(Modifier.height(Spacing.md))
        PrepButton(text = "Try again", onClick = onRetry, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(Spacing.sm))
        PrepSecondaryButton(
            text = "Choose another document",
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ReviewStage(
    generationType: GenerationType,
    review: ExtractionUiState.Review,
    text: String,
    onTextChange: (String) -> Unit,
    onGenerate: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text(
            "Extracted with ${review.source.label()}. Review and edit the text before generating.",
            style = MaterialTheme.typography.bodyMedium,
            color = PrepTheme.colors.muted,
        )

        if (review.warnings.isNotEmpty()) {
            PrepCard(modifier = Modifier.fillMaxWidth()) {
                review.warnings.forEach { warning ->
                    Text(
                        "• $warning",
                        style = MaterialTheme.typography.bodySmall,
                        color = PrepTheme.colors.muted,
                    )
                }
            }
        }

        PrepTextField(
            value = text,
            onValueChange = onTextChange,
            label = "Extracted text",
            minLines = 6,
        )

        PrepButton(
            text = "Generate ${generationType.label}",
            onClick = { onGenerate(text) },
            enabled = text.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(Spacing.md))
    }
}

private fun ExtractionSource.label(): String = when (this) {
    ExtractionSource.IMAGE_OCR -> "on-device OCR"
    ExtractionSource.PDF_TEXT -> "PDF text"
    ExtractionSource.PDF_SCANNED_OCR -> "on-device OCR (scanned PDF)"
}
