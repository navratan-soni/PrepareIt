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
import com.navratan.prepareit.ui.components.PrepButton
import com.navratan.prepareit.ui.components.PrepCard
import com.navratan.prepareit.ui.components.PrepSectionHeader
import com.navratan.prepareit.ui.components.PrepScreen
import com.navratan.prepareit.ui.resources.ResourcesViewModel
import com.navratan.prepareit.ui.resources.fileTypeEmoji
import com.navratan.prepareit.ui.resources.fileTypeLabel
import com.navratan.prepareit.ui.resources.formatDate
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.Spacing

@Composable
fun HomeScreen(
    onAddResource: () -> Unit,
    onOpenResource: (Long) -> Unit,
    modifier: Modifier = Modifier,
    resourcesViewModel: ResourcesViewModel = viewModel(),
) {
    val resources by resourcesViewModel.resources.collectAsState()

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
            text = "+ Add new resource",
            onClick = onAddResource,
            modifier = Modifier.fillMaxWidth(),
        )

        if (resources.isNotEmpty()) {
            Spacer(Modifier.height(Spacing.sm))
            PrepSectionHeader(title = "Recent resources")
            resources.take(5).forEach { resource ->
                PrepCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenResource(resource.id) }) {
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
        }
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
