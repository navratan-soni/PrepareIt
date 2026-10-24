package com.navratan.prepareit.ui.activity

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
import com.navratan.prepareit.data.db.ActivityItem
import com.navratan.prepareit.ui.components.PrepCard
import com.navratan.prepareit.ui.components.PrepEmptyState
import com.navratan.prepareit.ui.components.PrepScreen
import com.navratan.prepareit.ui.components.PrepSectionHeader
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.Spacing
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ActivityScreen(
    modifier: Modifier = Modifier,
    viewModel: ActivityViewModel = viewModel(),
) {
    val activity by viewModel.activity.collectAsState()

    PrepScreen(
        modifier = modifier,
        scrollable = true,
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Spacer(Modifier.height(Spacing.sm))
        PrepSectionHeader(title = "Activity")

        if (activity.isEmpty()) {
            PrepEmptyState(
                title = "No activity yet",
                description = "Take a quiz and your scores will appear here.",
            )
        } else {
            activity.forEach { item -> ActivityRow(item) }
        }
        Spacer(Modifier.height(Spacing.md))
    }
}

@Composable
private fun ActivityRow(item: ActivityItem) {
    PrepCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text("📝", style = MaterialTheme.typography.titleLarge)
            Column(Modifier.weight(1f)) {
                Text(item.quizTitle, style = MaterialTheme.typography.titleSmall)
                Text(
                    formatDate(item.completedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = PrepTheme.colors.muted,
                )
            }
            Text(
                "${item.score}/${item.totalQuestions}",
                style = MaterialTheme.typography.titleMedium,
                color = PrepTheme.colors.coral,
            )
        }
    }
}

private fun formatDate(epochMillis: Long): String =
    SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(epochMillis))
