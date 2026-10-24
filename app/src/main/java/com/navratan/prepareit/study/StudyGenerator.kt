package com.navratan.prepareit.study

import com.navratan.prepareit.ai.InferenceMedia
import com.navratan.prepareit.ai.LocalModelManager
import com.navratan.prepareit.ai.ModelState

/**
 * Generates study material from source text using the on-device model.
 *
 * For structured output (flashcards, quizzes) it parses and validates the model response and,
 * if nothing usable comes back, makes a single bounded regeneration attempt before failing.
 * It never fabricates content to reach a requested count.
 *
 * Two input modes share the same parse/validate pipeline:
 *  - text: source text (produced by on-device OCR/PDF extraction) is embedded in the prompt.
 *  - media: the raw image/PDF is sent to a multimodal backend, which reads it directly
 *    (the "direct" path used when ML Kit interception is off).
 */
class StudyGenerator(
    private val modelManager: LocalModelManager,
    private val promptBuilder: PromptBuilder = PromptBuilder(),
    private val parser: ModelOutputParser = ModelOutputParser(),
    private val validator: ModelOutputValidator = ModelOutputValidator(),
) {
    suspend fun generateFlashcards(sourceText: String, count: Int = 6): Result<List<Flashcard>> =
        generateStructured(
            runGenerate = { modelManager.generate(promptBuilder.flashcards(sourceText, count)) },
            parseAndValidate = { validator.validateFlashcards(parser.parseFlashcards(it)) },
            emptyMessage = "The model couldn't produce valid flashcards from this text.",
        )

    suspend fun generateQuiz(sourceText: String, count: Int = 5): Result<List<QuizQuestion>> =
        generateStructured(
            runGenerate = { modelManager.generate(promptBuilder.quiz(sourceText, count)) },
            parseAndValidate = { validator.validateQuiz(parser.parseQuiz(it)) },
            emptyMessage = "The model couldn't produce a valid quiz from this text.",
        )

    suspend fun generateSummary(
        sourceText: String,
        style: SummaryStyle = SummaryStyle.SHORT,
    ): Result<String> = generateSummaryWith(
        runGenerate = { modelManager.generate(promptBuilder.summary(sourceText, style)) },
    )

    // --- Direct (media) generation ---------------------------------------------------------

    suspend fun generateFlashcards(
        media: List<InferenceMedia>,
        count: Int = 6,
    ): Result<List<Flashcard>> = generateStructured(
        runGenerate = { modelManager.generateFromMedia(promptBuilder.flashcardsFromDocument(count), media) },
        parseAndValidate = { validator.validateFlashcards(parser.parseFlashcards(it)) },
        emptyMessage = "The model couldn't produce valid flashcards from this document.",
    )

    suspend fun generateQuiz(
        media: List<InferenceMedia>,
        count: Int = 5,
    ): Result<List<QuizQuestion>> = generateStructured(
        runGenerate = { modelManager.generateFromMedia(promptBuilder.quizFromDocument(count), media) },
        parseAndValidate = { validator.validateQuiz(parser.parseQuiz(it)) },
        emptyMessage = "The model couldn't produce a valid quiz from this document.",
    )

    suspend fun generateSummary(
        media: List<InferenceMedia>,
        style: SummaryStyle = SummaryStyle.SHORT,
    ): Result<String> = generateSummaryWith(
        runGenerate = { modelManager.generateFromMedia(promptBuilder.summaryFromDocument(style), media) },
    )

    private suspend fun generateSummaryWith(
        runGenerate: suspend () -> Result<String>,
    ): Result<String> {
        val ready = ensureReady()
        if (ready != null) return Result.failure(ready)
        return runGenerate().mapCatching { output ->
            output.trim().ifBlank { error("The model returned an empty summary.") }
        }
    }

    private suspend fun <T> generateStructured(
        runGenerate: suspend () -> Result<String>,
        parseAndValidate: (String) -> List<T>,
        emptyMessage: String,
    ): Result<List<T>> {
        val ready = ensureReady()
        if (ready != null) return Result.failure(ready)

        repeat(2) { attempt ->
            val output = runGenerate().getOrElse {
                if (attempt == 1) return Result.failure(it) else return@repeat
            }
            val items = parseAndValidate(output)
            if (items.isNotEmpty()) return Result.success(items)
        }
        return Result.failure(IllegalStateException(emptyMessage))
    }

    private suspend fun ensureReady(): Throwable? {
        modelManager.ensureReady()
        return when (val state = modelManager.state.value) {
            is ModelState.Error -> IllegalStateException(state.message)
            ModelState.Ready, ModelState.Generating -> null
            else -> IllegalStateException("The on-device model is not ready.")
        }
    }
}
