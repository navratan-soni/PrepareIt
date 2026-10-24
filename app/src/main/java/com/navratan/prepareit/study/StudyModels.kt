package com.navratan.prepareit.study

/** A single generated flashcard. */
data class Flashcard(
    val question: String,
    val answer: String,
    val explanation: String? = null,
    val sourceReference: String? = null,
)

/**
 * A multiple-choice question with exactly four options.
 * [correctIndex] is the 0-based index into [options] of the correct answer.
 */
data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
) {
    val correctAnswer: String get() = options[correctIndex]
}
