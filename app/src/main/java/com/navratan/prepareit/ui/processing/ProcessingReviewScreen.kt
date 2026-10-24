package com.navratan.prepareit.ui.processing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.navratan.prepareit.data.extract.ExtractionSource
import com.navratan.prepareit.ui.GenerationType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProcessingReviewScreen(
    generationType: GenerationType,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExtractionViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val text by viewModel.text.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Review text") },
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
                )
            }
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
        CircularProgressIndicator()
        Text(
            "Reading document and extracting text…",
            modifier = Modifier.padding(top = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun ErrorStage(reason: String, onRetry: () -> Unit, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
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
            modifier = Modifier.padding(top = 8.dp, bottom = 20.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
        Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Try again") }
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) { Text("Choose another document") }
    }
}

@Composable
private fun ReviewStage(
    generationType: GenerationType,
    review: ExtractionUiState.Review,
    text: String,
    onTextChange: (String) -> Unit,
) {
    var generateNotice by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            "Extracted with ${review.source.label()}. Review and edit the text before generating.",
            style = MaterialTheme.typography.bodyMedium,
        )

        if (review.warnings.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    review.warnings.forEach { warning ->
                        Text("• $warning", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            label = { Text("Extracted text") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 6,
        )

        Button(
            onClick = { generateNotice = true },
            enabled = text.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Generate ${generationType.label}") }

        if (generateNotice) {
            Text(
                "On-device generation from this text is added in the next step.",
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
            )
        }
    }
}

private fun ExtractionSource.label(): String = when (this) {
    ExtractionSource.IMAGE_OCR -> "on-device OCR"
    ExtractionSource.PDF_TEXT -> "PDF text"
    ExtractionSource.PDF_SCANNED_OCR -> "on-device OCR (scanned PDF)"
}
