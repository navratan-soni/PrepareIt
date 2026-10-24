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

    /**
     * True if this engine can accept binary media (images/PDF) alongside a prompt. Only
     * multimodal backends (e.g. Gemini) override this; on-device text engines leave it false.
     */
    val supportsMedia: Boolean
        get() = false

    /**
     * Runs a single generation from an instruction [prompt] plus one or more pieces of binary
     * [media] (the model reads the document directly). Only valid when [supportsMedia] is true.
     */
    suspend fun generateFromMedia(prompt: String, media: List<InferenceMedia>): String =
        error("This inference engine does not support media input.")

    /** Releases native resources held by the runtime. */
    fun close()
}
