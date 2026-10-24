package com.navratan.prepareit.study

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelOutputValidatorTest {

    private val validator = ModelOutputValidator()

    @Test
    fun dropsBlankAndDuplicateFlashcards() {
        val cards = listOf(
            Flashcard("What is OCR?", "Optical character recognition"),
            Flashcard("what is ocr?", "Duplicate question, different case"),
            Flashcard("Blank answer", "   "),
            Flashcard("Valid second", "Yes"),
        )

        val result = validator.validateFlashcards(cards)

        assertEquals(2, result.size)
        assertEquals("What is OCR?", result[0].question)
        assertEquals("Valid second", result[1].question)
    }

    @Test
    fun keepsValidQuizQuestion() {
        val q = QuizQuestion("2+2?", listOf("3", "4", "5", "6"), 1, "Math.")
        assertEquals(1, validator.validateQuiz(listOf(q)).size)
    }

    @Test
    fun dropsQuizWithWrongOptionCount() {
        val q = QuizQuestion("Only three", listOf("a", "b", "c"), 0, "x")
        assertTrue(validator.validateQuiz(listOf(q)).isEmpty())
    }

    @Test
    fun dropsQuizWithDuplicateOptions() {
        val q = QuizQuestion("Dup", listOf("a", "a", "b", "c"), 0, "x")
        assertTrue(validator.validateQuiz(listOf(q)).isEmpty())
    }

    @Test
    fun dropsQuizWithCorrectIndexOutOfRange() {
        val q = QuizQuestion("Bad index", listOf("a", "b", "c", "d"), 7, "x")
        assertTrue(validator.validateQuiz(listOf(q)).isEmpty())
    }

    @Test
    fun dropsQuizWithBlankExplanation() {
        val q = QuizQuestion("No explanation", listOf("a", "b", "c", "d"), 0, "  ")
        assertTrue(validator.validateQuiz(listOf(q)).isEmpty())
    }

    @Test
    fun dropsFlashcardWithIdenticalQuestionAndAnswer() {
        val cards = listOf(Flashcard("Photosynthesis", "Photosynthesis"))
        assertTrue(validator.validateFlashcards(cards).isEmpty())
    }

    @Test
    fun dropsFlashcardWithPlaceholderContent() {
        val cards = listOf(
            Flashcard("....", "...."),
            Flashcard("What is evaporation?", "..."),
        )
        assertTrue(validator.validateFlashcards(cards).isEmpty())
    }

    @Test
    fun dropsVagueContextFreeQuestion() {
        val cards = listOf(Flashcard("What does it say", "It explains the topic."))
        assertTrue(validator.validateFlashcards(cards).isEmpty())
    }

    @Test
    fun keepsMeaningfulQuestionWithNumbers() {
        val cards = listOf(Flashcard("What is 2 + 2?", "4"))
        assertEquals(1, validator.validateFlashcards(cards).size)
    }

    @Test
    fun dropsQuizWithVagueQuestion() {
        val q = QuizQuestion("What is this", listOf("a1", "b2", "c3", "d4"), 0, "because")
        assertTrue(validator.validateQuiz(listOf(q)).isEmpty())
    }
}
