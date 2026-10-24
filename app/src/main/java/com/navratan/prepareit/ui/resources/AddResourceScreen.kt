package com.navratan.prepareit.ui.resources

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.navratan.prepareit.data.extract.DocumentType
import com.navratan.prepareit.ui.components.PrepButton
import com.navratan.prepareit.ui.components.PrepCard
import com.navratan.prepareit.ui.components.PrepScreen
import com.navratan.prepareit.ui.components.PrepSecondaryButton
import com.navratan.prepareit.ui.components.PrepTopBar
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.Spacing
import com.navratan.prepareit.util.loadImageThumbnail
import com.navratan.prepareit.util.queryDisplayName

private data class SelectedDoc(val uri: Uri, val kind: DocumentType, val name: String)

@Composable
fun AddResourceScreen(
    onBack: () -> Unit,
    onResourceCreated: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ResourcesViewModel = viewModel(),
) {
    val context = LocalContext.current
    var selected by remember { mutableStateOf<SelectedDoc?>(null) }
    var thumbnail by remember { mutableStateOf<ImageBitmap?>(null) }
    var saving by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            selected = SelectedDoc(uri, DocumentType.IMAGE, queryDisplayName(context, uri) ?: "Image")
        }
    }
    val pdfPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            selected = SelectedDoc(uri, DocumentType.PDF, queryDisplayName(context, uri) ?: "Document.pdf")
        }
    }

    LaunchedEffect(selected) {
        val current = selected
        thumbnail = if (current != null && current.kind == DocumentType.IMAGE) {
            loadImageThumbnail(context, current.uri)
        } else {
            null
        }
    }

    PrepScreen(
        modifier = modifier,
        scrollable = true,
        topBar = { PrepTopBar(title = "Add new resource", onBack = onBack) },
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text(
            "Upload a photo of your notes or a PDF. You can then create flashcards, quizzes and summaries from it.",
            style = MaterialTheme.typography.bodyMedium,
            color = PrepTheme.colors.muted,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            PrepButton(
                text = "Select Image",
                onClick = {
                    imagePicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
                modifier = Modifier.weight(1f),
            )
            PrepSecondaryButton(
                text = "Import PDF",
                onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                modifier = Modifier.weight(1f),
            )
        }

        selected?.let { doc ->
            Spacer(Modifier.height(Spacing.xs))
            PrepCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(doc.name, style = MaterialTheme.typography.titleSmall)
                    val bitmap = thumbnail
                    when {
                        doc.kind == DocumentType.PDF ->
                            Text("PDF document selected", style = MaterialTheme.typography.bodyMedium)
                        bitmap != null -> Image(
                            bitmap = bitmap,
                            contentDescription = "Selected image preview",
                            modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
                            contentScale = ContentScale.Fit,
                        )
                        else -> Text(
                            "Loading preview…",
                            style = MaterialTheme.typography.bodySmall,
                            color = PrepTheme.colors.muted,
                        )
                    }
                }
            }
            PrepButton(
                text = "Add resource",
                enabled = !saving,
                onClick = {
                    saving = true
                    viewModel.createResource(doc.uri, doc.kind, doc.name, onResourceCreated)
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(Spacing.md))
    }
}
