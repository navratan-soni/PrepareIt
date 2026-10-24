package com.navratan.prepareit

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.navratan.prepareit.ai.DevicePathModelSource
import com.navratan.prepareit.ai.LiteRtLmInferenceEngine
import com.navratan.prepareit.ai.LocalModelManager
import com.navratan.prepareit.study.StudyGenerator
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end Gemma 4 test via the LiteRT-LM runtime. Requires a `.litertlm` model at
 * /data/local/tmp/llm/model.litertlm and an 8 GB+ device. No network is used.
 */
@RunWith(AndroidJUnit4::class)
class LiteRtLmSmokeTest {

    private val modelPath = "/data/local/tmp/llm/model.litertlm"

    private val sourceText = """
        The water cycle describes the continuous movement of water on, above, and below the
        surface of the Earth. Water evaporates from oceans and lakes into vapour using energy from
        the Sun (evaporation). Plants release water vapour through transpiration. Rising vapour cools
        and condenses into clouds, then falls as precipitation such as rain or snow. Water that reaches
        the ground flows as runoff into rivers, or soaks into the soil through infiltration to
        replenish groundwater stored in aquifers.
    """.trimIndent()

    @Test
    fun gemma4GeneratesStudyMaterial() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext
        val manager = LocalModelManager(DevicePathModelSource(modelPath), LiteRtLmInferenceEngine(context))
        val generator = StudyGenerator(manager)

        val summary = generator.generateSummary(sourceText)
        Log.i(TAG, "GEMMA4_SUMMARY>>>${summary.getOrNull()}<<< err=${summary.exceptionOrNull()?.message}")
        assertTrue("summary: ${summary.exceptionOrNull()?.message}", summary.isSuccess)

        val flashcards = generator.generateFlashcards(sourceText, count = 3)
        Log.i(TAG, "GEMMA4_FLASHCARDS>>>${flashcards.getOrNull()}<<< err=${flashcards.exceptionOrNull()?.message}")
        assertTrue("flashcards: ${flashcards.exceptionOrNull()?.message}", flashcards.isSuccess)

        val quiz = generator.generateQuiz(sourceText, count = 3)
        Log.i(TAG, "GEMMA4_QUIZ>>>${quiz.getOrNull()}<<< err=${quiz.exceptionOrNull()?.message}")
        assertTrue("quiz: ${quiz.exceptionOrNull()?.message}", quiz.isSuccess)

        manager.release()
    }

    private companion object {
        const val TAG = "Gemma4Smoke"
    }
}
