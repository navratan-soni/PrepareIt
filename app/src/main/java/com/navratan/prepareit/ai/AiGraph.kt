package com.navratan.prepareit.ai

import android.content.Context
import com.navratan.prepareit.BuildConfig
import com.navratan.prepareit.study.StudyGenerator

/**
 * Minimal manual service locator for the AI stack.
 *
 * Holds a single [LocalModelManager] for the whole process so the model is loaded into memory
 * only once and shared across screens, and exposes a [StudyGenerator] built on top of it.
 *
 * [BACKEND] routes inference between:
 *  - [Backend.LOCAL]  — fully offline on-device model, auto-selected by whichever file is
 *        found in the shared [SharedModelStore] folder: a `.litertlm` → Gemma 4 via LiteRT-LM
 *        (8 GB+ device); else `.task` → Gemma 3 via MediaPipe.
 *  - [Backend.GEMINI] — Gemma 4 via the hosted Gemini API (needs network + GEMINI_API_KEY).
 *
 * Only this file changes to switch backends; the UI and study-generation logic are unaffected.
 */
object AiGraph {

    enum class Backend { LOCAL, GEMINI }

    /** Flip to [Backend.GEMINI] to route generation through the Gemini API instead of the local model. */
    private val BACKEND = Backend.GEMINI

    /**
     * When `true` (default), imported documents are intercepted by on-device ML Kit / PDF text
     * extraction first, and only the extracted text is sent to the model (fully offline-friendly,
     * reviewable, works with every backend).
     *
     * When `false`, extraction is skipped and the raw image/PDF is sent straight to the model,
     * which reads the document itself. This "direct" path requires a multimodal backend
     * ([Backend.GEMINI]); with [Backend.LOCAL] (text-only on-device engines) the app
     * automatically falls back to the ML Kit flow, so it never breaks.
     */
    private const val INTERCEPT_WITH_MLKIT = false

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

    /**
     * True when imported documents should be sent directly to the model (skipping ML Kit/PDF
     * text extraction). Requires both the interception flag to be off and a multimodal backend;
     * otherwise callers should use the standard extraction flow.
     */
    fun useDirectMedia(context: Context): Boolean =
        !INTERCEPT_WITH_MLKIT && modelManager(context).supportsMedia

    /** A human-readable snapshot of the active AI configuration, for the Config screen. */
    data class ConfigInfo(
        val backend: String,
        val model: String,
        val requiresNetwork: Boolean,
        val mlkitIntercepting: Boolean,
        val directMedia: Boolean,
        val modelFolderPath: String,
        val hasStorageAccess: Boolean,
    )

    fun configInfo(context: Context): ConfigInfo {
        val directMedia = useDirectMedia(context)
        val modelFolderPath = SharedModelStore.displayPath(SharedModelStore.GEMMA_FAMILY)
        val hasStorageAccess = SharedModelStore.hasStorageAccess(context)
        return when (BACKEND) {
            Backend.GEMINI -> ConfigInfo(
                backend = "Gemini API (online)",
                model = BuildConfig.GEMINI_MODEL,
                requiresNetwork = true,
                mlkitIntercepting = !directMedia,
                directMedia = directMedia,
                modelFolderPath = modelFolderPath,
                hasStorageAccess = hasStorageAccess,
            )
            Backend.LOCAL -> ConfigInfo(
                backend = "On-device (offline)",
                model = if (SharedModelStore.findLiteRtModel() != null) {
                    "Gemma 4 E2B · LiteRT-LM"
                } else {
                    "Gemma 3 1B · MediaPipe"
                },
                requiresNetwork = false,
                mlkitIntercepting = !directMedia,
                directMedia = directMedia,
                modelFolderPath = modelFolderPath,
                hasStorageAccess = hasStorageAccess,
            )
        }
    }

    private fun buildModelManager(appContext: Context): LocalModelManager = when (BACKEND) {
        Backend.GEMINI ->
            LocalModelManager(RemoteModelSource(), GeminiInferenceEngine())
        Backend.LOCAL -> {
            val liteRtModel = SharedModelStore.findLiteRtModel()
            if (liteRtModel != null) {
                LocalModelManager(DevicePathModelSource(liteRtModel.absolutePath), LiteRtLmInferenceEngine(appContext))
            } else {
                val mediaPipeModel = SharedModelStore.findMediaPipeModel()?.absolutePath
                    ?: DevicePathModelSource.defaultModelPath()
                LocalModelManager(DevicePathModelSource(mediaPipeModel), MediaPipeInferenceEngine(appContext))
            }
        }
    }
}
