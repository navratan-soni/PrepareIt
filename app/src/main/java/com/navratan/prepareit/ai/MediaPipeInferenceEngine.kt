package com.navratan.prepareit.ai

import android.content.Context
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInference.LlmInferenceOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * [LocalInferenceEngine] backed by the MediaPipe LLM Inference API
 * (com.google.mediapipe:tasks-genai).
 *
 * Model loading and generation both run off the main thread.
 */
class MediaPipeInferenceEngine(
    private val appContext: Context,
    private val maxTokens: Int = 1024,
    private val topK: Int = 64,
) : LocalInferenceEngine {

    private var llmInference: LlmInference? = null

    override val isReady: Boolean
        get() = llmInference != null

    override suspend fun initialize(modelPath: String) = withContext(Dispatchers.IO) {
        if (llmInference != null) return@withContext

        val options = LlmInferenceOptions.builder()
            .setModelPath(modelPath)
            .setMaxTokens(maxTokens)
            .setMaxTopK(topK)
            .build()

        llmInference = LlmInference.createFromOptions(appContext, options)
    }

    override suspend fun generateText(prompt: String): String = withContext(Dispatchers.IO) {
        val engine = llmInference
            ?: error("Engine not initialized. Call initialize() before generateText().")
        engine.generateResponse(prompt).orEmpty()
    }

    override fun close() {
        llmInference?.close()
        llmInference = null
    }
}
