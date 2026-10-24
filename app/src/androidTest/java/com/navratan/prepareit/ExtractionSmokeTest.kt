package com.navratan.prepareit

import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.navratan.prepareit.data.extract.DocumentContentExtractor
import com.navratan.prepareit.data.extract.DocumentType
import com.navratan.prepareit.data.extract.ExtractionResult
import com.navratan.prepareit.data.extract.ExtractionSource
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Verifies on-device document content extraction. Requires test files pushed to
 * /data/local/tmp/extract/ (notes_text.pdf, notes.png). No network is used.
 */
@RunWith(AndroidJUnit4::class)
class ExtractionSmokeTest {

    private val extractor by lazy {
        DocumentContentExtractor(
            InstrumentationRegistry.getInstrumentation().targetContext.applicationContext,
        )
    }

    @Test
    fun extractsTextFromTextPdf() = runBlocking {
        val file = File("/data/local/tmp/extract/notes_text.pdf")
        assertTrue("Missing test PDF", file.exists())

        val result = extractor.extract(Uri.fromFile(file), DocumentType.PDF)
        assertTrue("Expected success, got $result", result is ExtractionResult.Success)
        result as ExtractionResult.Success
        assertEquals(ExtractionSource.PDF_TEXT, result.source)
        assertTrue(
            "Extracted text should mention photosynthesis: ${result.text.take(120)}",
            result.text.contains("Photosynthesis", ignoreCase = true),
        )
    }

    @Test
    fun extractsTextFromImageWithOcr() = runBlocking {
        val file = File("/data/local/tmp/extract/notes.png")
        assertTrue("Missing test image", file.exists())

        val result = extractor.extract(Uri.fromFile(file), DocumentType.IMAGE)
        assertTrue("Expected success, got $result", result is ExtractionResult.Success)
        result as ExtractionResult.Success
        assertEquals(ExtractionSource.IMAGE_OCR, result.source)
        assertTrue("OCR text should not be blank", result.text.isNotBlank())
    }
}
