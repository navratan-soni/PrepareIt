package com.navratan.prepareit.data.extract

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.navratan.prepareit.ai.InferenceMedia
import com.navratan.prepareit.util.decodeBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

/**
 * Loads an imported document as raw bytes suitable for sending directly to a multimodal model
 * (the "direct" path used when ML Kit interception is off).
 *
 *  - Images are decoded with a bounded dimension and re-encoded as JPEG, so the payload stays
 *    small regardless of the original file size.
 *  - PDFs are sent as-is with the `application/pdf` MIME type; the model reads them natively.
 */
object DocumentMediaLoader {

    suspend fun load(
        appContext: Context,
        uri: Uri,
        type: DocumentType,
    ): InferenceMedia? = withContext(Dispatchers.IO) {
        when (type) {
            DocumentType.IMAGE -> loadImage(appContext, uri)
            DocumentType.PDF -> loadRaw(appContext, uri, "application/pdf")
        }
    }

    private fun loadImage(appContext: Context, uri: Uri): InferenceMedia? {
        val bitmap = decodeBitmap(appContext, uri, ExtractionConfig.MAX_OCR_IMAGE_DIMENSION)
            ?: return null
        return try {
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)
            InferenceMedia(bytes = stream.toByteArray(), mimeType = "image/jpeg")
        } finally {
            bitmap.recycle()
        }
    }

    private fun loadRaw(appContext: Context, uri: Uri, mimeType: String): InferenceMedia? =
        runCatching {
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                InferenceMedia(bytes = input.readBytes(), mimeType = mimeType)
            }
        }.getOrNull()
}
