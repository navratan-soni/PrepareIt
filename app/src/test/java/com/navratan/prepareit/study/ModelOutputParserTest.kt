package com.navratan.prepareit.study

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelOutputParserTest {

    private val parser = ModelOutputParser()

    @Test
    fun parsesFlashcardsFromFencedJson() {
        val raw = """
            Here are your cards:
            ```json
            [
              {"question":"What is OCR?","answer":"Optical character recognition","explanation":"Reads text from images."},
              {"question":"What is a coroutine?","answer":"A lightweight unit of async work"}
            ]
            ```
        """.trimIndent()

        val cards = parser.parseFlashcards(raw)

        assertEquals(2, cards.size)
        assertEquals("What is OCR?", cards[0].question)
        assertEquals("Reads text from images.", cards[0].explanation)
        assertEquals(null, cards[1].explanation)
    }

    @Test
    fun skipsMalformedFlashcardItems() {
        val raw = """[{"question":"Q only"},{"question":"Good","answer":"A"}]"""
        val cards = parser.parseFlashcards(raw)
        assertEquals(1, cards.size)
        assertEquals("Good", cards[0].question)
    }

    @Test
    fun returnsEmptyWhenNoJsonArray() {
        assertTrue(parser.parseFlashcards("I could not produce JSON.").isEmpty())
    }

    @Test
    fun parsesQuizFromCorrectAndDistractors() {
        val raw = """
            [{"question":"Where is chlorophyll found?","correct":"Chloroplast",
              "distractors":["Nucleus","Ribosome","Vacuole"],"explanation":"Stated in source."}]
        """.trimIndent()

        val quiz = parser.parseQuiz(raw)

        assertEquals(1, quiz.size)
        assertEquals(4, quiz[0].options.size)
        assertEquals("Chloroplast", quiz[0].correctAnswer)
        assertTrue(quiz[0].options.containsAll(listOf("Chloroplast", "Nucleus", "Ribosome", "Vacuole")))
    }

    @Test
    fun parsesQuizFromOptionsFallback() {
        val raw = """
            [{"question":"2+2?","options":["3","4","5","6"],"correctIndex":1,"explanation":"Basic math."}]
        """.trimIndent()

        val quiz = parser.parseQuiz(raw)

        assertEquals(1, quiz.size)
        assertEquals(4, quiz[0].options.size)
        assertEquals(1, quiz[0].correctIndex)
        assertEquals("4", quiz[0].correctAnswer)
    }

    @Test
    fun recoversFlashcardsFromNearMissJson() {
        // Missing comma between fields and no closing bracket — typical small-model output.
        val raw = """
            ```json
            [
              {"question": "What converts light to chemical energy?", "answer": "Photosynthesis" "explanation": "Stated in the source."}
            ```
        """.trimIndent()

        val cards = parser.parseFlashcards(raw)

        assertEquals(1, cards.size)
        assertEquals("What converts light to chemical energy?", cards[0].question)
        assertEquals("Photosynthesis", cards[0].answer)
    }

    @Test
    fun recoversQuizFromNearMissJson() {
        val raw = """
            [{"question": "Where does the Calvin cycle occur?" "options": ["Stroma", "Thylakoid", "Nucleus", "Membrane"] "correctIndex": 0 "explanation": "In the stroma."}
        """.trimIndent()

        val quiz = parser.parseQuiz(raw)

        assertEquals(1, quiz.size)
        assertEquals(4, quiz[0].options.size)
        assertEquals(0, quiz[0].correctIndex)
    }
}
