package com.navratan.prepareit.study

/**
 * Validates parsed study content, discarding items that fail integrity checks rather than
 * surfacing malformed questions to the user.
 */
class ModelOutputValidator(private val requiredOptionCount: Int = 4) {

    /** Keeps non-blank, de-duplicated flashcards (matched case-insensitively by question). */
    fun validateFlashcards(cards: List<Flashcard>): List<Flashcard> {
        val seen = mutableSetOf<String>()
        val result = mutableListOf<Flashcard>()
        for (card in cards) {
            val question = card.question.trim()
            val answer = card.answer.trim()
            if (question.isBlank() || answer.isBlank()) continue
            if (!seen.add(question.lowercase())) continue
            result += card.copy(question = question, answer = answer)
        }
        return result
    }

    /**
     * Keeps quiz questions that have exactly [requiredOptionCount] distinct, non-blank options,
     * a correct index that points at one of them, a non-blank explanation, and a question not
     * already seen. Invalid questions are dropped.
     */
    fun validateQuiz(questions: List<QuizQuestion>): List<QuizQuestion> {
        val seen = mutableSetOf<String>()
        val result = mutableListOf<QuizQuestion>()
        for (q in questions) {
            val question = q.question.trim()
            if (question.isBlank()) continue
            val options = q.options.map { it.trim() }
            if (options.size != requiredOptionCount) continue
            if (options.any { it.isBlank() }) continue
            if (options.map { it.lowercase() }.toSet().size != requiredOptionCount) continue
            if (q.correctIndex !in options.indices) continue
            if (q.explanation.isBlank()) continue
            if (!seen.add(question.lowercase())) continue
            result += q.copy(question = question, options = options)
        }
        return result
    }
}
