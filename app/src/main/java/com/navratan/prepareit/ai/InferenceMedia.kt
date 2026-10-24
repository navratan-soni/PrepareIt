package com.navratan.prepareit.ai

/**
 * A single piece of binary media (an image or a PDF) to send to a multimodal model as raw
 * bytes, alongside an instruction prompt. Used only by the "direct" path that bypasses
 * on-device OCR/text extraction and lets the model read the document itself.
 */
data class InferenceMedia(
    val bytes: ByteArray,
    val mimeType: String,
) {
    override fun equals(other: Any?): Boolean =
        this === other ||
            (other is InferenceMedia && mimeType == other.mimeType && bytes.contentEquals(other.bytes))

    override fun hashCode(): Int = 31 * bytes.contentHashCode() + mimeType.hashCode()
}
