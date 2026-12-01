package com.navratan.prepareit.ai

import java.io.File

/** Raised when the model artifact cannot be located by a [ModelSource]. */
class ModelNotAvailableException(message: String) : Exception(message)

/**
 * Resolves the local file path of the model artifact.
 *
 * This boundary decouples *where* the model comes from (packaged asset, app-private
 * storage, downloaded + verified file) from how it is loaded or used. The rest of the
 * app only ever sees a resolved file path, so the delivery mechanism can change behind
 * this interface without affecting callers.
 */
interface ModelSource {
    /**
     * Returns the absolute path to a ready-to-load model file.
     * @throws ModelNotAvailableException if no usable artifact is present.
     */
    suspend fun resolveModelPath(): String
}

/**
 * Resolves a model file from the shared, app-independent folder at
 * [SharedModelStore.displayPath] (e.g. `adb push` or a file manager puts it there), matching the
 * convention shared by the organisation's other apps.
 *
 * Alternative sources (copying the model out of packaged assets, or resolving a
 * downloaded and integrity-checked file) can implement [ModelSource] without changing
 * any caller.
 */
class DevicePathModelSource(
    private val modelPath: String = defaultModelPath(),
) : ModelSource {

    override suspend fun resolveModelPath(): String {
        val file = File(modelPath)
        if (!file.exists()) {
            throw ModelNotAvailableException(
                "Model file not found at $modelPath. Add a Gemma .task or .litertlm model to " +
                    "${SharedModelStore.displayPath(SharedModelStore.GEMMA_FAMILY)} first."
            )
        }
        if (file.length() == 0L) {
            throw ModelNotAvailableException("Model file at $modelPath is empty.")
        }
        return modelPath
    }

    companion object {
        /**
         * Default device path: whichever MediaPipe `.task` model is found in the shared
         * `models/gemma` folder, or a placeholder path naming that folder when none is present
         * yet (so the "not found" error above points at the right place).
         */
        fun defaultModelPath(): String =
            SharedModelStore.findMediaPipeModel()?.absolutePath
                ?: File(SharedModelStore.familyDir(SharedModelStore.GEMMA_FAMILY), "model.task").absolutePath
    }
}
