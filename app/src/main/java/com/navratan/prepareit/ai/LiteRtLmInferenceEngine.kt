package com.navratan.prepareit.ai

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * [LocalInferenceEngine] backed by the LiteRT-LM runtime
 * (com.google.ai.edge.litertlm), used to run Gemma 4 `.litertlm` models on-device.
 *
 * Uses the CPU backend so it works on devices and emulators without an OpenCL GPU driver;
 * on a capable physical device, switch to [Backend.GPU] for much higher throughput.
 * Model loading and generation both run off the main thread.
 */
class LiteRtLmInferenceEngine(
    private val appContext: Context,
    private val backend: Backend = Backend.CPU(),
) : LocalInferenceEngine {

    private var engine: Engine? = null

    override val isReady: Boolean
        get() = engine != null

    override suspend fun initialize(modelPath: String) = withContext(Dispatchers.IO) {
        if (engine != null) return@withContext
        val config = EngineConfig(
            modelPath = modelPath,
            backend = backend,
            cacheDir = appContext.cacheDir.path,
        )
        engine = Engine(config).also { it.initialize() }
    }

    override suspend fun generateText(prompt: String): String = withContext(Dispatchers.IO) {
        val activeEngine = engine
            ?: error("Engine not initialized. Call initialize() before generateText().")
        activeEngine.createConversation().use { conversation ->
            conversation.sendMessage(prompt).toString().trim()
        }
    }

    override fun close() {
        engine?.close()
        engine = null
    }
}
