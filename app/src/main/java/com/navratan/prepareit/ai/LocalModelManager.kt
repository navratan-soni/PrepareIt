package com.navratan.prepareit.ai

import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Owns the model lifecycle: resolves the artifact via a [ModelSource], initializes the
 * [LocalInferenceEngine] once, tracks state, and serves generation requests.
 *
 * Keeping this separate from the UI and from the study-generation use cases means the
 * model-delivery mechanism can change without touching the rest of the application.
 */
class LocalModelManager(
    private val modelSource: ModelSource,
    private val engine: LocalInferenceEngine,
) {
    private val _state = MutableStateFlow<ModelState>(ModelState.NotInitialized)
    val state: StateFlow<ModelState> = _state.asStateFlow()

    /** Loads the model if it is not already loaded. Idempotent. */
    suspend fun ensureReady() {
        if (engine.isReady) {
            _state.value = ModelState.Ready
            return
        }
        if (_state.value is ModelState.Initializing) return

        _state.value = ModelState.Initializing
        try {
            val path = modelSource.resolveModelPath()
            engine.initialize(path)
            _state.value = ModelState.Ready
        } catch (e: ModelNotAvailableException) {
            Log.e(TAG, "Model artifact unavailable", e)
            _state.value = ModelState.Error(e.message ?: "Model artifact unavailable.")
        } catch (e: Exception) {
            Log.e(TAG, "Model initialization failed", e)
            _state.value = ModelState.Error(e.message ?: "Model initialization failed.")
        }
    }

    /** Runs a single generation. Requires a prior successful [ensureReady]. */
    suspend fun generate(prompt: String): Result<String> {
        if (!engine.isReady) {
            return Result.failure(IllegalStateException("Model is not ready."))
        }
        _state.value = ModelState.Generating
        return try {
            val output = engine.generateText(prompt)
            _state.value = ModelState.Ready
            Result.success(output)
        } catch (e: Exception) {
            Log.e(TAG, "Generation failed", e)
            _state.value = ModelState.Error(e.message ?: "Generation failed.")
            Result.failure(e)
        }
    }

    /** True if the underlying engine can accept binary media (images/PDF) alongside a prompt. */
    val supportsMedia: Boolean
        get() = engine.supportsMedia

    /** Runs a single generation from a prompt plus binary [media]. Requires a prior [ensureReady]. */
    suspend fun generateFromMedia(prompt: String, media: List<InferenceMedia>): Result<String> {
        if (!engine.isReady) {
            return Result.failure(IllegalStateException("Model is not ready."))
        }
        if (!engine.supportsMedia) {
            return Result.failure(IllegalStateException("This backend cannot read documents directly."))
        }
        _state.value = ModelState.Generating
        return try {
            val output = engine.generateFromMedia(prompt, media)
            _state.value = ModelState.Ready
            Result.success(output)
        } catch (e: Exception) {
            Log.e(TAG, "Media generation failed", e)
            _state.value = ModelState.Error(e.message ?: "Generation failed.")
            Result.failure(e)
        }
    }

    fun release() {
        engine.close()
        _state.value = ModelState.NotInitialized
    }

    private companion object {
        const val TAG = "LocalModelManager"
    }
}
