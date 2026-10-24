package com.navratan.prepareit.data.extract

/** Where extracted text came from, so the UI can describe the process honestly. */
enum class ExtractionSource {
    IMAGE_OCR,
    PDF_TEXT,
    PDF_SCANNED_OCR,
}

/** Outcome of extracting usable text from an imported document. */
sealed interface ExtractionResult {
    /**
     * Text was extracted. [warnings] communicate limitations (e.g. a page limit was applied,
     * or OCR was used on a scanned PDF) without failing the operation.
     */
    data class Success(
        val text: String,
        val source: ExtractionSource,
        val pagesProcessed: Int = 1,
        val warnings: List<String> = emptyList(),
    ) : ExtractionResult

    /** Extraction could not produce usable content. [reason] is a user-facing message. */
    data class Failure(val reason: String) : ExtractionResult
}

/** Tunable limits for document processing; kept in one place so they are easy to adjust. */
object ExtractionConfig {
    /** Maximum PDF pages processed in a single operation. */
    const val MAX_PDF_PAGES = 10

    /** Below this many non-whitespace characters, extracted text is treated as unusable. */
    const val MIN_USABLE_CHARS = 16

    /** Largest image dimension (px) decoded for OCR, to bound memory use and speed up recognition. */
    const val MAX_OCR_IMAGE_DIMENSION = 1536

    /** Render DPI for scanned PDF pages before OCR. */
    const val PDF_RENDER_DPI = 150
}
