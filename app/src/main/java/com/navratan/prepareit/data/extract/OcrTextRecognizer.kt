package com.navratan.prepareit.data.extract

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * On-device OCR using ML Kit text recognition. The Latin model is bundled in the APK, so
 * recognition runs entirely offline with no model download.
 */
class OcrTextRecognizer {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    /** Recognizes text in [bitmap]. Returns the recognized text (possibly empty). */
    suspend fun recognize(bitmap: Bitmap): String = suspendCancellableCoroutine { cont ->
        val image = InputImage.fromBitmap(bitmap, 0)
        recognizer.process(image)
            .addOnSuccessListener { result -> cont.resume(result.text) }
            .addOnFailureListener { error -> cont.resumeWithException(error) }
        cont.invokeOnCancellation { /* ML Kit has no direct cancel; result is ignored */ }
    }
}
