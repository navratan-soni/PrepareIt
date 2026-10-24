package com.navratan.prepareit.study

/**
 * Builds prompts for on-device study generation. Prompts instruct the model to use only the
 * supplied source material, avoid inventing facts, and return structured JSON so the output
 * can be parsed and validated.
 */
class PromptBuilder(
    /** Maximum source characters included in a prompt, to avoid oversized inputs. */
    private val maxSourceChars: Int = 1800,
) {
    fun flashcards(sourceText: String, count: Int): String {
        val source = clip(sourceText)
        return """
            You create study flashcards from the SOURCE below.
            Rules:
            - Use ONLY facts stated in the SOURCE. Do not invent information.
            - Write clear, concise questions with direct answers.
            - No duplicate questions.
            - Produce at most $count flashcards; fewer is fine if the SOURCE is limited.
            Return ONLY a JSON array, no prose, in exactly this shape:
            [{"question":"...","answer":"...","explanation":"..."}]

            SOURCE:
            $source
        """.trimIndent()
    }

    fun quiz(sourceText: String, count: Int): String {
        val source = clip(sourceText)
        return """
            You write multiple-choice quiz questions from the SOURCE below.
            Each question is a JSON object with these fields:
            - "question": a real question that ends with "?" (do NOT just restate a whole sentence)
            - "correct": the right answer, as a SHORT phrase (a few words)
            - "distractors": exactly THREE wrong but plausible SHORT answers
            - "explanation": one sentence saying why the correct answer is right
            Use ONLY facts from the SOURCE. Do not invent facts. All four answers must be short and different from each other.

            Example of the exact format:
            [{"question":"What process turns liquid water into water vapour?","correct":"Evaporation","distractors":["Condensation","Precipitation","Infiltration"],"explanation":"Evaporation uses the Sun's energy to turn liquid water into vapour."}]

            Now write up to $count questions for the SOURCE below as a JSON array in exactly that format, and output nothing else.

            SOURCE:
            $source
        """.trimIndent()
    }

    fun summary(sourceText: String, style: SummaryStyle): String {
        val source = clip(sourceText)
        val instruction = when (style) {
            SummaryStyle.SHORT -> "Write a short summary of 2-3 sentences."
            SummaryStyle.DETAILED -> "Write a detailed summary of one paragraph."
            SummaryStyle.KEY_POINTS -> "Write the key revision points as a short bulleted list."
        }
        return """
            You summarize study material. Use ONLY facts stated in the SOURCE; do not invent information.
            $instruction
            Return ONLY the summary text, with no preamble.

            SOURCE:
            $source
        """.trimIndent()
    }

    private fun clip(text: String): String {
        val trimmed = text.trim()
        return if (trimmed.length <= maxSourceChars) trimmed else trimmed.take(maxSourceChars)
    }

    // --- Direct-document variants ----------------------------------------------------------
    // Used by the "direct" path (ML Kit interception off): the model reads the attached image
    // or PDF itself, so these prompts reference the DOCUMENT instead of an inline SOURCE block.

    fun flashcardsFromDocument(count: Int): String = """
        You create study flashcards from the attached DOCUMENT (an image or PDF of study notes).
        Rules:
        - First read all text and diagrams in the DOCUMENT.
        - Use ONLY facts found in the DOCUMENT. Do not invent information.
        - Write clear, concise questions with direct answers.
        - No duplicate questions.
        - Produce at most $count flashcards; fewer is fine if the DOCUMENT is limited.
        Return ONLY a JSON array, no prose, in exactly this shape:
        [{"question":"...","answer":"...","explanation":"..."}]
    """.trimIndent()

    fun quizFromDocument(count: Int): String = """
        You write multiple-choice quiz questions from the attached DOCUMENT (an image or PDF).
        First read all text in the DOCUMENT. Each question is a JSON object with these fields:
        - "question": a real question that ends with "?" (do NOT just restate a whole sentence)
        - "correct": the right answer, as a SHORT phrase (a few words)
        - "distractors": exactly THREE wrong but plausible SHORT answers
        - "explanation": one sentence saying why the correct answer is right
        Use ONLY facts from the DOCUMENT. Do not invent facts. All four answers must be short and different from each other.

        Example of the exact format:
        [{"question":"What process turns liquid water into water vapour?","correct":"Evaporation","distractors":["Condensation","Precipitation","Infiltration"],"explanation":"Evaporation uses the Sun's energy to turn liquid water into vapour."}]

        Now write up to $count questions for the attached DOCUMENT as a JSON array in exactly that format, and output nothing else.
    """.trimIndent()

    fun summaryFromDocument(style: SummaryStyle): String {
        val instruction = when (style) {
            SummaryStyle.SHORT -> "Write a short summary of 2-3 sentences."
            SummaryStyle.DETAILED -> "Write a detailed summary of one paragraph."
            SummaryStyle.KEY_POINTS -> "Write the key revision points as a short bulleted list."
        }
        return """
            You summarize study material in the attached DOCUMENT (an image or PDF).
            First read all text in the DOCUMENT. Use ONLY facts stated in the DOCUMENT; do not invent information.
            $instruction
            Return ONLY the summary text, with no preamble.
        """.trimIndent()
    }
}

enum class SummaryStyle { SHORT, DETAILED, KEY_POINTS }
