package com.navratan.prepareit.ui.resources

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
import com.navratan.prepareit.data.db.ResourceEntity
import com.navratan.prepareit.ui.components.PrepButton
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
fun RecentResourcesScreen(
    onAddResource: () -> Unit,
    onOpenResource: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ResourcesViewModel = viewModel(),
) {
    val resources by viewModel.resources.collectAsState()

    PrepScreen(
        modifier = modifier,
        scrollable = true,
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Spacer(Modifier.height(Spacing.sm))
        PrepSectionHeader(title = "Recent resources")
        PrepButton(
            text = "+ Add new resource",
            onClick = onAddResource,
            modifier = Modifier.fillMaxWidth(),
        )

        if (resources.isEmpty()) {
            PrepEmptyState(
                title = "No resources yet",
                description = "Add a PDF or photo of your notes to get started.",
            )
        } else {
            resources.forEach { resource ->
                ResourceRow(resource) { onOpenResource(resource.id) }
            }
        }
        Spacer(Modifier.height(Spacing.md))
    }
}

@Composable
private fun ResourceRow(resource: ResourceEntity, onClick: () -> Unit) {
    PrepCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(fileTypeEmoji(resource.fileType), style = MaterialTheme.typography.titleLarge)
            Column(Modifier.weight(1f)) {
                Text(resource.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    "${fileTypeLabel(resource.fileType)} · Last used ${formatDate(resource.lastUsedAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PrepTheme.colors.muted,
                )
            }
        }
    }
}

internal fun fileTypeEmoji(fileType: String): String = if (fileType == "PDF") "📄" else "🖼️"

internal fun fileTypeLabel(fileType: String): String = if (fileType == "PDF") "PDF" else "Image"

internal fun formatDate(epochMillis: Long): String =
    SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(epochMillis))
