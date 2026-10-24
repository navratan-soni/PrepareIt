package com.navratan.prepareit.ai

import android.content.Context
import com.navratan.prepareit.study.StudyGenerator
import java.io.File

/**
 * Minimal manual service locator for the AI stack.
 *
 * Holds a single [LocalModelManager] for the whole process so the model is loaded into memory
 * only once and shared across screens, and exposes a [StudyGenerator] built on top of it.
 *
 * [BACKEND] routes inference between:
 *  - [Backend.LOCAL]  — fully offline on-device model, auto-selected by the provisioned file:
 *        a `.litertlm` → Gemma 4 via LiteRT-LM (8 GB+ device); else `.task` → Gemma 3 via MediaPipe.
 *  - [Backend.GEMINI] — Gemma 4 via the hosted Gemini API (needs network + GEMINI_API_KEY).
 *
 * Only this file changes to switch backends; the UI and study-generation logic are unaffected.
 */
object AiGraph {

    enum class Backend { LOCAL, GEMINI }

    /** Flip to [Backend.GEMINI] to route generation through the Gemini API instead of the local model. */
    private val BACKEND = Backend.GEMINI

    private const val LITERT_MODEL_PATH = "/data/local/tmp/llm/model.litertlm"
    private const val MEDIAPIPE_MODEL_PATH = "/data/local/tmp/llm/model.task"

    @Volatile
    private var modelManager: LocalModelManager? = null

    @Volatile
    private var studyGenerator: StudyGenerator? = null

    fun modelManager(context: Context): LocalModelManager =
        modelManager ?: synchronized(this) {
            modelManager ?: buildModelManager(context.applicationContext).also { modelManager = it }
        }

    fun studyGenerator(context: Context): StudyGenerator =
        studyGenerator ?: synchronized(this) {
            studyGenerator ?: StudyGenerator(modelManager(context)).also { studyGenerator = it }
        }

    private fun buildModelManager(appContext: Context): LocalModelManager = when (BACKEND) {
        Backend.GEMINI ->
            LocalModelManager(RemoteModelSource(), GeminiInferenceEngine())
        Backend.LOCAL ->
            if (File(LITERT_MODEL_PATH).exists()) {
                LocalModelManager(DevicePathModelSource(LITERT_MODEL_PATH), LiteRtLmInferenceEngine(appContext))
            } else {
                LocalModelManager(DevicePathModelSource(MEDIAPIPE_MODEL_PATH), MediaPipeInferenceEngine(appContext))
            }
    }
}
