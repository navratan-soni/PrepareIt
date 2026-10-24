package com.navratan.prepareit.ai

import android.content.Context
import com.navratan.prepareit.study.StudyGenerator

/**
 * Minimal manual service locator for the on-device AI stack.
 *
 * Holds a single [LocalModelManager] for the whole process so the model is loaded into memory
 * only once and shared across screens, and exposes a [StudyGenerator] built on top of it.
 */
object AiGraph {

    @Volatile
    private var modelManager: LocalModelManager? = null

    @Volatile
    private var studyGenerator: StudyGenerator? = null

    fun modelManager(context: Context): LocalModelManager =
        modelManager ?: synchronized(this) {
            modelManager ?: LocalModelManager(
                modelSource = DevicePathModelSource(),
                engine = MediaPipeInferenceEngine(context.applicationContext),
            ).also { modelManager = it }
        }

    fun studyGenerator(context: Context): StudyGenerator =
        studyGenerator ?: synchronized(this) {
            studyGenerator ?: StudyGenerator(modelManager(context)).also { studyGenerator = it }
        }
}
