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
 * Resolves a model that has been provisioned to a fixed on-device path, e.g. via
 * `adb push` to /data/local/tmp/llm/ during development, matching the official
 * MediaPipe LLM Inference developer workflow.
 *
 * Alternative sources (copying the model out of packaged assets, or resolving a
 * downloaded and integrity-checked file) can implement [ModelSource] without changing
 * any caller.
 */
class DevicePathModelSource(
    private val modelPath: String = DEFAULT_MODEL_PATH,
) : ModelSource {

    override suspend fun resolveModelPath(): String {
        val file = File(modelPath)
        if (!file.exists()) {
            throw ModelNotAvailableException(
                "Model file not found at $modelPath. Push a Gemma .task model to the device first."
            )
        }
        if (file.length() == 0L) {
            throw ModelNotAvailableException("Model file at $modelPath is empty.")
        }
        return modelPath
    }

    companion object {
        const val DEFAULT_MODEL_PATH = "/data/local/tmp/llm/model.task"
    }
}
