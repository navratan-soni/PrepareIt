package com.navratan.prepareit.study

/**
 * Parses model output into study models.
 *
 * Small on-device models frequently emit *almost*-valid JSON (code fences, missing commas, an
 * unclosed array) and sometimes malformed structures. Parsing therefore tolerates those cases by
 * extracting fields per object rather than requiring strict JSON, and skips items it cannot read.
 *
 * Quizzes are requested as {question, correct, distractors[]} rather than {options, correctIndex},
 * because small models reliably name the correct answer but not its numeric index. The options and
 * correct index are assembled and shuffled here.
 */
class ModelOutputParser {

    fun parseFlashcards(raw: String): List<Flashcard> =
        questionSegments(raw).mapNotNull { segment ->
            val question = segment.stringField("question") ?: return@mapNotNull null
            val answer = segment.stringField("answer") ?: return@mapNotNull null
            Flashcard(
                question = question,
                answer = answer,
                explanation = segment.stringField("explanation"),
                sourceReference = segment.stringField("sourceReference"),
            )
        }

    fun parseQuiz(raw: String): List<QuizQuestion> =
        questionSegments(raw).mapNotNull { segment -> parseQuizBlock(segment) }

    private fun parseQuizBlock(block: String): QuizQuestion? {
        val question = block.stringField("question") ?: return null
        val explanation = block.stringField("explanation")

        val correct = block.stringField("correct")
        val distractors = block.stringArrayField("distractors")
        if (correct != null && distractors != null) {
            return assemble(question, correct, distractors, explanation)
        }

        // Fallback for the older {options, correctIndex} shape.
        val options = block.stringArrayField("options")
        val correctIndex = block.intField("correctIndex")
        if (options != null && correctIndex != null && correctIndex in options.indices) {
            return QuizQuestion(
                question = question,
                options = options,
                correctIndex = correctIndex,
                explanation = explanation ?: "Correct answer: ${options[correctIndex]}.",
            )
        }
        return null
    }

    private fun assemble(
        question: String,
        correct: String,
        distractors: List<String>,
        explanation: String?,
    ): QuizQuestion? {
        val correctTrimmed = correct.trim()
        val options = (listOf(correctTrimmed) + distractors.map { it.trim() })
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
        if (options.size < 4) return null
        val four = options.take(4).shuffled()
        val index = four.indexOfFirst { it.equals(correctTrimmed, ignoreCase = true) }
        if (index < 0) return null
        return QuizQuestion(
            question = question,
            options = four,
            correctIndex = index,
            explanation = explanation ?: "Correct answer: $correctTrimmed.",
        )
    }

    /**
     * Splits output into one segment per question, bounded by each "question" key. This is
     * brace-agnostic, so it tolerates models that misplace object braces while still keeping each
     * question's fields grouped with it.
     */
    private fun questionSegments(raw: String): List<String> {
        val starts = QUESTION_KEY.findAll(raw).map { it.range.first }.toList()
        if (starts.isEmpty()) return emptyList()
        return starts.mapIndexed { i, start ->
            val end = if (i + 1 < starts.size) starts[i + 1] else raw.length
            raw.substring(start, end)
        }
    }

    private fun String.stringField(key: String): String? {
        val match = Regex("\"$key\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").find(this) ?: return null
        return match.groupValues[1].unescapeJson().trim().ifBlank { null }
    }

    private fun String.intField(key: String): Int? =
        Regex("\"$key\"\\s*:\\s*(\\d+)").find(this)?.groupValues?.get(1)?.toIntOrNull()

    private fun String.stringArrayField(key: String): List<String>? {
        val inside = Regex("\"$key\"\\s*:\\s*\\[(.*?)\\]", RegexOption.DOT_MATCHES_ALL)
            .find(this)?.groupValues?.get(1) ?: return null
        val values = Regex("\"((?:\\\\.|[^\"\\\\])*)\"").findAll(inside)
            .map { it.groupValues[1].unescapeJson().trim() }
            .filter { it.isNotBlank() }
            .toList()
        return values.ifEmpty { null }
    }

    private fun String.unescapeJson(): String =
        replace("\\\"", "\"").replace("\\n", "\n").replace("\\t", "\t").replace("\\\\", "\\")

    private companion object {
        val QUESTION_KEY = Regex("\"question\"\\s*:")
    }
}
