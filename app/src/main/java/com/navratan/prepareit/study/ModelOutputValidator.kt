package com.navratan.prepareit.study

/**
 * Validates parsed study content, discarding items that fail integrity checks rather than
 * surfacing malformed questions to the user.
 *
 * Validation has two layers:
 *  1. Structural — non-blank, de-duplicated, correct option count / index, etc.
 *  2. Semantic (heuristic) — rejects content that is technically well-formed but meaningless:
 *     a question identical to its answer, placeholder garbage ("....", "n/a"), or vague,
 *     context-free questions ("What does it say") that carry no subject.
 */
class ModelOutputValidator(private val requiredOptionCount: Int = 4) {

    /** Keeps non-blank, de-duplicated, meaningful flashcards (matched case-insensitively by question). */
    fun validateFlashcards(cards: List<Flashcard>): List<Flashcard> {
        val seen = mutableSetOf<String>()
        val result = mutableListOf<Flashcard>()
        for (card in cards) {
            val question = card.question.trim()
            val answer = card.answer.trim()
            if (question.isBlank() || answer.isBlank()) continue
            if (!isMeaningfulQuestion(question)) continue
            if (!hasRealContent(answer)) continue
            if (normalize(question) == normalize(answer)) continue
            if (!seen.add(normalize(question))) continue
            result += card.copy(question = question, answer = answer)
        }
        return result
    }

    /**
     * Keeps quiz questions that have exactly [requiredOptionCount] distinct, non-blank, meaningful
     * options, a correct index that points at one of them, a non-blank explanation, a meaningful
     * question, and a question not already seen. Invalid questions are dropped.
     */
    fun validateQuiz(questions: List<QuizQuestion>): List<QuizQuestion> {
        val seen = mutableSetOf<String>()
        val result = mutableListOf<QuizQuestion>()
        for (q in questions) {
            val question = q.question.trim()
            if (question.isBlank()) continue
            if (!isMeaningfulQuestion(question)) continue
            val options = q.options.map { it.trim() }
            if (options.size != requiredOptionCount) continue
            if (options.any { it.isBlank() || !hasRealContent(it) }) continue
            if (options.map { it.lowercase() }.toSet().size != requiredOptionCount) continue
            if (q.correctIndex !in options.indices) continue
            if (q.explanation.isBlank()) continue
            if (!seen.add(normalize(question))) continue
            result += q.copy(question = question, options = options)
        }
        return result
    }

    // --- Semantic heuristics ---

    /** A question must have real content and carry a subject (a content word or a number). */
    private fun isMeaningfulQuestion(text: String): Boolean {
        if (alnumCount(text) < 2) return false
        if (BLOCKLIST.contains(normalize(text))) return false
        return hasContentWord(text) || text.any { it.isDigit() }
    }

    /** Non-placeholder text: at least one letter or digit (rejects "....", "-", "?"). */
    private fun hasRealContent(text: String): Boolean = alnumCount(text) >= 1

    /** True if the text has a word of >= 3 letters that is not a generic stop/question word. */
    private fun hasContentWord(text: String): Boolean =
        WORD.findAll(text.lowercase())
            .map { it.value }
            .any { it.length >= 3 && it !in STOPWORDS }

    private fun alnumCount(text: String): Int = text.count { it.isLetterOrDigit() }

    private fun normalize(text: String): String =
        text.lowercase().filter { it.isLetterOrDigit() || it.isWhitespace() }.trim().replace(Regex("\\s+"), " ")

    private companion object {
        val WORD = Regex("[a-z]+")

        val STOPWORDS = setOf(
            "what", "which", "who", "whom", "whose", "when", "where", "why", "how",
            "is", "are", "was", "were", "be", "am", "do", "does", "did",
            "the", "a", "an", "this", "that", "these", "those", "it", "its",
            "they", "them", "to", "of", "in", "on", "at", "for", "and", "or", "but",
            "say", "says", "said", "mean", "means", "about", "here", "there",
        )

        val BLOCKLIST = setOf(
            "what does it say", "what is this", "what does this mean", "what does this say",
            "what is it", "what is it about", "explain this", "describe this",
            "what happens", "what is the answer", "what does it mean", "tell me more",
        )
    }
}
