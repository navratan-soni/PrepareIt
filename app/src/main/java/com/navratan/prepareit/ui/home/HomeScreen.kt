package com.navratan.prepareit.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.navratan.prepareit.ui.GenerationType

@Composable
fun HomeScreen(
    onGenerate: (GenerationType) -> Unit,
    onOpenModelCheck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("StudyMind AI", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Turn your notes, textbook pages and PDFs into flashcards, quizzes and summaries. " +
                "All AI runs on your device — no internet required.",
            style = MaterialTheme.typography.bodyMedium,
        )

        Spacer(Modifier.height(4.dp))

        Button(
            onClick = { onGenerate(GenerationType.FLASHCARDS) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Create Flashcards") }

        Button(
            onClick = { onGenerate(GenerationType.QUIZ) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Create Quiz") }

        Button(
            onClick = { onGenerate(GenerationType.SUMMARY) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Generate Summary") }

        Spacer(Modifier.height(8.dp))
        Text("Saved study material", style = MaterialTheme.typography.titleMedium)
        SavedEmptyState()

        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onOpenModelCheck,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("On-device model check") }
    }
}

@Composable
private fun SavedEmptyState() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Text(
            "Nothing saved yet. Generate flashcards or a quiz to get started.",
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
