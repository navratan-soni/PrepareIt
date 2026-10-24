package com.navratan.prepareit.ai

/**
 * Abstraction over the on-device inference runtime.
 *
 * This is the stable seam that the rest of the application (study-generation use cases, UI)
 * depends on. The concrete runtime (MediaPipe LLM Inference) and the model-delivery
 * mechanism can change without touching callers.
 */
interface LocalInferenceEngine {

    /** True once a model has been loaded and the engine can serve [generateText]. */
    val isReady: Boolean

    /**
     * Loads the model from the given absolute file path and prepares the runtime.
     * Safe to call once; callers should avoid re-initializing an already-ready engine.
     */
    suspend fun initialize(modelPath: String)

    /** Runs a single text-to-text generation and returns the model's actual response. */
    suspend fun generateText(prompt: String): String

    /** Releases native resources held by the runtime. */
    fun close()
}
