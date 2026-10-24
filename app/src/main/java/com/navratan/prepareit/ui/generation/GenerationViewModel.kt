package com.navratan.prepareit.ui.generation

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.navratan.prepareit.ai.AiGraph
import com.navratan.prepareit.data.DataGraph
import com.navratan.prepareit.data.extract.DocumentMediaLoader
import com.navratan.prepareit.data.extract.DocumentType
import com.navratan.prepareit.study.Flashcard
import com.navratan.prepareit.study.QuizQuestion
import com.navratan.prepareit.ui.GenerationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface GenerationUiState {
    data object Idle : GenerationUiState
    data object Generating : GenerationUiState
    data class Flashcards(val cards: List<Flashcard>) : GenerationUiState
    data class Quiz(val questions: List<QuizQuestion>) : GenerationUiState
    data class Summary(val text: String) : GenerationUiState
    data class Error(val message: String) : GenerationUiState
}

/**
 * Runs study generation and persists the result. Generated material is saved automatically,
 * linked to the active resource (see [setResource]), so reopening it never regenerates.
 */
class GenerationViewModel(application: Application) : AndroidViewModel(application) {

    private val generator = AiGraph.studyGenerator(application.applicationContext)
    private val repository = DataGraph.studyRepository(application.applicationContext)

    private val _state = MutableStateFlow<GenerationUiState>(GenerationUiState.Idle)
    val state: StateFlow<GenerationUiState> = _state.asStateFlow()

    private val _saveMessage = MutableStateFlow<String?>(null)
    val saveMessage: StateFlow<String?> = _saveMessage.asStateFlow()

    private var currentResourceId: Long? = null
    private var savedQuizId: Long? = null

    /** Associates subsequent generation output with a saved resource. */
    fun setResource(resourceId: Long) {
        currentResourceId = resourceId
    }

    fun generate(sourceText: String, type: GenerationType) {
        if (_state.value is GenerationUiState.Generating) return
        startGenerating()
        viewModelScope.launch {
            val result = when (type) {
                GenerationType.FLASHCARDS -> generator.generateFlashcards(sourceText).toState()
                GenerationType.QUIZ -> generator.generateQuiz(sourceText).toState()
                GenerationType.SUMMARY -> generator.generateSummary(sourceText).toState()
            }
            applyResult(result, type)
        }
    }

    /**
     * Direct path: sends the imported document (image/PDF) straight to a multimodal model,
     * which reads it and produces the study material. Used when ML Kit interception is off.
     */
    fun generateFromDocument(uri: Uri, docType: DocumentType, type: GenerationType) {
        if (_state.value is GenerationUiState.Generating) return
        startGenerating()
        viewModelScope.launch {
            val media = DocumentMediaLoader.load(getApplication(), uri, docType)
            if (media == null) {
                _state.value = GenerationUiState.Error("This document could not be read.")
                return@launch
            }
            val parts = listOf(media)
            val result = when (type) {
                GenerationType.FLASHCARDS -> generator.generateFlashcards(parts).toState()
                GenerationType.QUIZ -> generator.generateQuiz(parts).toState()
                GenerationType.SUMMARY -> generator.generateSummary(parts).toState()
            }
            applyResult(result, type)
        }
    }

    private fun startGenerating() {
        _state.value = GenerationUiState.Generating
        _saveMessage.value = null
        savedQuizId = null
    }

    private fun Result<List<Flashcard>>.toState(): GenerationUiState = fold(
        onSuccess = { GenerationUiState.Flashcards(it) },
        onFailure = { GenerationUiState.Error(it.message ?: "Generation failed.") },
    )

    @JvmName("quizToState")
    private fun Result<List<QuizQuestion>>.toState(): GenerationUiState = fold(
        onSuccess = { GenerationUiState.Quiz(it) },
        onFailure = { GenerationUiState.Error(it.message ?: "Generation failed.") },
    )

    @JvmName("summaryToState")
    private fun Result<String>.toState(): GenerationUiState = fold(
        onSuccess = { GenerationUiState.Summary(it) },
        onFailure = { GenerationUiState.Error(it.message ?: "Generation failed.") },
    )

    /** Publishes the result and, on success, saves it (linked to the active resource). */
    private suspend fun applyResult(result: GenerationUiState, type: GenerationType) {
        _state.value = result
        val resourceId = currentResourceId
        when (result) {
            is GenerationUiState.Flashcards -> {
                repository.saveDeck(autoTitle("Flashcards"), result.cards, resourceId)
                _saveMessage.value = "Saved."
            }
            is GenerationUiState.Quiz -> {
                savedQuizId = repository.saveQuiz(autoTitle("Quiz"), result.questions, resourceId)
                _saveMessage.value = "Saved."
            }
            is GenerationUiState.Summary -> {
                repository.saveSummary(autoTitle("Summary"), result.text, resourceId)
                _saveMessage.value = "Saved."
            }
            else -> Unit
        }
        if (result !is GenerationUiState.Error) resourceId?.let { repository.touchResource(it) }
    }

    fun onQuizFinished(score: Int, total: Int) {
        val quizId = savedQuizId ?: return
        viewModelScope.launch { repository.saveAttempt(quizId, score, total) }
    }

    private fun autoTitle(prefix: String): String =
        "$prefix • ${SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date())}"
}
