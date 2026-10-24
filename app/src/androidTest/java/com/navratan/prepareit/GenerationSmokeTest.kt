package com.navratan.prepareit

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.navratan.prepareit.ai.AiGraph
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end on-device generation test: runs the real model over sample source text and
 * verifies it can produce a summary and structured study content. Requires a .task model at
 * /data/local/tmp/llm/model.task. No network is used.
 */
@RunWith(AndroidJUnit4::class)
class GenerationSmokeTest {

    private val sourceText = """
        Photosynthesis is the process by which green plants convert light energy into chemical
        energy. It occurs in the chloroplasts, using the green pigment chlorophyll. The overall
        reaction converts carbon dioxide and water into glucose and oxygen. The light-dependent
        reactions occur in the thylakoid membranes, while the Calvin cycle occurs in the stroma.
    """.trimIndent()

    private val generator by lazy {
        AiGraph.studyGenerator(
            InstrumentationRegistry.getInstrumentation().targetContext.applicationContext,
        )
    }

    @Test
    fun generatesSummary() = runBlocking {
        val result = generator.generateSummary(sourceText)
        Log.i(TAG, "SUMMARY>>>${result.getOrNull()}<<<")
        assertTrue("Summary should succeed: ${result.exceptionOrNull()?.message}", result.isSuccess)
        assertTrue(result.getOrThrow().isNotBlank())
    }

    @Test
    fun generatesFlashcards() = runBlocking {
        val result = generator.generateFlashcards(sourceText, count = 3)
        Log.i(TAG, "FLASHCARDS>>>${result.getOrNull()}<<< err=${result.exceptionOrNull()?.message}")
        assertTrue("Flashcards should succeed: ${result.exceptionOrNull()?.message}", result.isSuccess)
        assertTrue(result.getOrThrow().isNotEmpty())
    }

    @Test
    fun generatesQuiz() = runBlocking {
        // Longer, declarative passage (closer to real notes) to guard quiz generation.
        val quizSource = """
            The water cycle describes the continuous movement of water on, above, and below the
            surface of the Earth. Water evaporates from oceans and lakes into vapour using energy from
            the Sun, a process called evaporation. Plants release water vapour through transpiration.
            Rising vapour cools and condenses into clouds, then falls as precipitation such as rain or
            snow. Water that reaches the ground flows as runoff into rivers, or soaks into the soil
            through infiltration to replenish groundwater stored in aquifers.
        """.trimIndent()
        val result = generator.generateQuiz(quizSource, count = 3)
        Log.i(TAG, "QUIZ>>>${result.getOrNull()}<<< err=${result.exceptionOrNull()?.message}")
        assertTrue("Quiz should succeed: ${result.exceptionOrNull()?.message}", result.isSuccess)
        val quiz = result.getOrThrow()
        assertTrue(quiz.isNotEmpty())
        assertTrue("Each question needs 4 options", quiz.all { it.options.size == 4 })
    }

    private companion object {
        const val TAG = "GenerationSmoke"
    }
}
