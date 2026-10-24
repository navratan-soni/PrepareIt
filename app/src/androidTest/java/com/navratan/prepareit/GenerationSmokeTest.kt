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
        val result = generator.generateQuiz(sourceText, count = 3)
        Log.i(TAG, "QUIZ>>>${result.getOrNull()}<<< err=${result.exceptionOrNull()?.message}")
        assertTrue("Quiz should succeed: ${result.exceptionOrNull()?.message}", result.isSuccess)
        assertTrue(result.getOrThrow().isNotEmpty())
    }

    private companion object {
        const val TAG = "GenerationSmoke"
    }
}
