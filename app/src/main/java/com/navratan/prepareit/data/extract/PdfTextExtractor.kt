package com.navratan.prepareit.data.extract

import android.content.Context
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException
import com.tom_roush.pdfbox.rendering.ImageType
import com.tom_roush.pdfbox.rendering.PDFRenderer
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.File

/**
 * Extracts text from a PDF file entirely on-device.
 *
 * Text-based PDFs are read directly. If a PDF yields no usable text (typically a scanned
 * document of page images), its pages are rendered and passed through OCR instead.
 */
class PdfTextExtractor(
    appContext: Context,
    private val ocr: OcrTextRecognizer,
) {
    init {
        ensureResourceLoader(appContext)
    }

    suspend fun extract(file: File): ExtractionResult {
        val document = try {
            PDDocument.load(file)
        } catch (e: InvalidPasswordException) {
            return ExtractionResult.Failure("This PDF is password-protected and can't be read.")
        } catch (e: Exception) {
            return ExtractionResult.Failure("This PDF could not be opened. It may be corrupted.")
        }

        return document.use { doc ->
            val totalPages = doc.numberOfPages
            if (totalPages == 0) {
                return@use ExtractionResult.Failure("This PDF has no pages.")
            }

            val pages = minOf(totalPages, ExtractionConfig.MAX_PDF_PAGES)
            val warnings = mutableListOf<String>()
            if (totalPages > pages) {
                warnings += "Only the first $pages of $totalPages pages were processed."
            }

            val stripper = PDFTextStripper().apply {
                startPage = 1
                endPage = pages
            }
            val text = runCatching { stripper.getText(doc) }.getOrDefault("")

            if (text.countNonWhitespace() >= ExtractionConfig.MIN_USABLE_CHARS) {
                ExtractionResult.Success(
                    text = text.trim(),
                    source = ExtractionSource.PDF_TEXT,
                    pagesProcessed = pages,
                    warnings = warnings,
                )
            } else {
                extractByOcr(doc, pages, warnings)
            }
        }
    }

    private suspend fun extractByOcr(
        doc: PDDocument,
        pages: Int,
        warnings: MutableList<String>,
    ): ExtractionResult {
        val renderer = PDFRenderer(doc)
        val builder = StringBuilder()
        for (pageIndex in 0 until pages) {
            val bitmap = runCatching {
                renderer.renderImageWithDPI(
                    pageIndex,
                    ExtractionConfig.PDF_RENDER_DPI.toFloat(),
                    ImageType.RGB,
                )
            }.getOrNull() ?: continue
            val pageText = runCatching { ocr.recognize(bitmap) }.getOrDefault("")
            bitmap.recycle()
            if (pageText.isNotBlank()) builder.append(pageText).append("\n\n")
        }

        val ocrText = builder.toString().trim()
        if (ocrText.countNonWhitespace() < ExtractionConfig.MIN_USABLE_CHARS) {
            return ExtractionResult.Failure(
                "No readable text was found in this PDF, even after scanning the pages.",
            )
        }
        warnings += "This looks like a scanned PDF; text was recovered with OCR and may contain errors."
        return ExtractionResult.Success(
            text = ocrText,
            source = ExtractionSource.PDF_SCANNED_OCR,
            pagesProcessed = pages,
            warnings = warnings,
        )
    }

    private fun String.countNonWhitespace(): Int = count { !it.isWhitespace() }

    private companion object {
        @Volatile
        private var resourceLoaderReady = false

        @Synchronized
        fun ensureResourceLoader(context: Context) {
            if (!resourceLoaderReady) {
                PDFBoxResourceLoader.init(context.applicationContext)
                resourceLoaderReady = true
            }
        }
    }
}
