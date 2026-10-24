package com.navratan.prepareit.data.extract

import android.content.Context
import android.net.Uri
import com.navratan.prepareit.util.decodeBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Turns an imported document (image or PDF) into usable text, entirely on-device.
 * Chooses OCR or direct text extraction based on the document type and content.
 */
class DocumentContentExtractor(
    private val appContext: Context,
    private val ocr: OcrTextRecognizer = OcrTextRecognizer(),
) {
    private val pdfExtractor = PdfTextExtractor(appContext, ocr)

    suspend fun extract(uri: Uri, type: DocumentType): ExtractionResult = withContext(Dispatchers.IO) {
        when (type) {
            DocumentType.IMAGE -> extractImage(uri)
            DocumentType.PDF -> extractPdf(uri)
        }
    }

    private suspend fun extractImage(uri: Uri): ExtractionResult {
        val bitmap = decodeBitmap(appContext, uri, ExtractionConfig.MAX_OCR_IMAGE_DIMENSION)
            ?: return ExtractionResult.Failure("This image could not be read. Try another file.")

        val text = runCatching { ocr.recognize(bitmap) }
            .getOrElse { return ExtractionResult.Failure("Text recognition failed on this image.") }
        bitmap.recycle()

        if (text.count { !it.isWhitespace() } < ExtractionConfig.MIN_USABLE_CHARS) {
            return ExtractionResult.Failure(
                "No readable text was found in this image. Try a clearer photo.",
            )
        }
        return ExtractionResult.Success(text = text.trim(), source = ExtractionSource.IMAGE_OCR)
    }

    private suspend fun extractPdf(uri: Uri): ExtractionResult {
        val tempFile = copyToCache(uri)
            ?: return ExtractionResult.Failure("This PDF could not be opened.")
        return try {
            pdfExtractor.extract(tempFile)
        } finally {
            tempFile.delete()
        }
    }

    private fun copyToCache(uri: Uri): File? = runCatching {
        val file = File.createTempFile("import_", ".pdf", appContext.cacheDir)
        appContext.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        } ?: return null
        file
    }.getOrNull()
}
