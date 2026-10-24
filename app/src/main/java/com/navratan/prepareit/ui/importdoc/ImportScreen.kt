package com.navratan.prepareit.ui.importdoc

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import com.navratan.prepareit.data.extract.DocumentType
import com.navratan.prepareit.ui.GenerationType
import com.navratan.prepareit.util.loadImageThumbnail
import com.navratan.prepareit.util.queryDisplayName

private data class SelectedDoc(val uri: Uri, val kind: DocumentType, val name: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportScreen(
    generationType: GenerationType,
    onBack: () -> Unit,
    onContinue: (Uri, DocumentType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var selected by remember { mutableStateOf<SelectedDoc?>(null) }
    var thumbnail by remember { mutableStateOf<ImageBitmap?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            val name = queryDisplayName(context, uri) ?: "Image"
            selected = SelectedDoc(uri, DocumentType.IMAGE, name)
        }
    }

    val pdfPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val name = queryDisplayName(context, uri) ?: "Document.pdf"
            selected = SelectedDoc(uri, DocumentType.PDF, name)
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

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Import for ${generationType.label}") },
                navigationIcon = {
                    OutlinedButton(onClick = onBack) { Text("Back") }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Select a photo of your notes or a PDF to generate ${generationType.label.lowercase()}.",
                style = MaterialTheme.typography.bodyMedium,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        imagePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    modifier = Modifier.weight(1f),
                ) { Text("Select Image") }

                Button(
                    onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                    modifier = Modifier.weight(1f),
                ) { Text("Import PDF") }
            }

            selected?.let { doc ->
                Spacer(Modifier.height(4.dp))
                DocumentPreview(doc = doc, thumbnail = thumbnail)
                Button(
                    onClick = { onContinue(doc.uri, doc.kind) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Continue") }
            }
        }
    }
}

@Composable
private fun DocumentPreview(doc: SelectedDoc, thumbnail: ImageBitmap?) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(doc.name, style = MaterialTheme.typography.titleSmall)
            when (doc.kind) {
                DocumentType.IMAGE -> {
                    val bitmap = thumbnail
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = "Selected image preview",
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp),
                            contentScale = ContentScale.Fit,
                        )
                    } else {
                        Text("Loading preview…", style = MaterialTheme.typography.bodySmall)
                    }
                }

                DocumentType.PDF -> {
                    Text("PDF document selected", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
