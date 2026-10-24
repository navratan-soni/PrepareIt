package com.navratan.prepareit.ai

import android.content.Context
import com.navratan.prepareit.study.StudyGenerator
import java.io.File

/**
 * Minimal manual service locator for the on-device AI stack.
 *
 * Holds a single [LocalModelManager] for the whole process so the model is loaded into memory
 * only once and shared across screens, and exposes a [StudyGenerator] built on top of it.
 *
 * The runtime is chosen automatically by which model is provisioned on the device:
 *  - a Gemma 4 `.litertlm` model → LiteRT-LM runtime (needs an 8 GB+ device; stronger model),
 *  - otherwise a Gemma 3 `.task` model → MediaPipe LLM Inference (runs on ~4 GB RAM / emulators).
 * Only the model source/runtime changes here — the UI and study-generation logic are unaffected.
 */
object AiGraph {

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

    private fun buildModelManager(appContext: Context): LocalModelManager =
        if (File(LITERT_MODEL_PATH).exists()) {
            LocalModelManager(
                DevicePathModelSource(LITERT_MODEL_PATH),
                LiteRtLmInferenceEngine(appContext),
            )
        } else {
            LocalModelManager(
                DevicePathModelSource(MEDIAPIPE_MODEL_PATH),
                MediaPipeInferenceEngine(appContext),
            )
        }
}
