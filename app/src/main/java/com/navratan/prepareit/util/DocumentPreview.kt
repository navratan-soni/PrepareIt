package com.navratan.prepareit.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max

/** Returns the user-visible display name for a content [uri], or null if unavailable. */
fun queryDisplayName(context: Context, uri: Uri): String? =
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else null
        }

/**
 * Decodes a downscaled thumbnail for an image [uri] so previews never load a full-resolution
 * bitmap into memory. Runs off the main thread. Returns null if the image cannot be decoded.
 */
suspend fun loadImageThumbnail(
    context: Context,
    uri: Uri,
    maxDimensionPx: Int = 1024,
): ImageBitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }
        val largest = max(bounds.outWidth, bounds.outHeight)
        if (largest <= 0) return@runCatching null

        var sample = 1
        while (largest / sample > maxDimensionPx) sample *= 2

        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        }?.asImageBitmap()
    }.getOrNull()
}

/**
 * Decodes a downscaled [Bitmap] (longest side at most [maxDimensionPx]) for an image [uri],
 * bounding memory use. Runs on the caller's thread; invoke from a background dispatcher.
 * Returns null if the image cannot be decoded.
 */
fun decodeBitmap(context: Context, uri: Uri, maxDimensionPx: Int): Bitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, bounds)
    }
    val largest = max(bounds.outWidth, bounds.outHeight)
    if (largest <= 0) return@runCatching null

    var sample = 1
    while (largest / sample > maxDimensionPx) sample *= 2

    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, options)
    }
}.getOrNull()
