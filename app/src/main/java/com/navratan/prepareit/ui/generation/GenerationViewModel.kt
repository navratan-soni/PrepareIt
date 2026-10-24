package com.navratan.prepareit.ui.generation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.navratan.prepareit.ai.AiGraph
import com.navratan.prepareit.data.DataGraph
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

/** Runs on-device study generation and exposes the result. Shared across the review/result screens. */
class GenerationViewModel(application: Application) : AndroidViewModel(application) {

    private val generator = AiGraph.studyGenerator(application.applicationContext)
    private val repository = DataGraph.studyRepository(application.applicationContext)

    private val _state = MutableStateFlow<GenerationUiState>(GenerationUiState.Idle)
    val state: StateFlow<GenerationUiState> = _state.asStateFlow()

    private val _saveMessage = MutableStateFlow<String?>(null)
    val saveMessage: StateFlow<String?> = _saveMessage.asStateFlow()

    private var savedQuizId: Long? = null

    fun generate(sourceText: String, type: GenerationType) {
        if (_state.value is GenerationUiState.Generating) return
        _state.value = GenerationUiState.Generating
        _saveMessage.value = null
        savedQuizId = null
        viewModelScope.launch {
            _state.value = when (type) {
                GenerationType.FLASHCARDS -> generator.generateFlashcards(sourceText).fold(
                    onSuccess = { GenerationUiState.Flashcards(it) },
                    onFailure = { GenerationUiState.Error(it.message ?: "Generation failed.") },
                )
                GenerationType.QUIZ -> generator.generateQuiz(sourceText).fold(
                    onSuccess = { GenerationUiState.Quiz(it) },
                    onFailure = { GenerationUiState.Error(it.message ?: "Generation failed.") },
                )
                GenerationType.SUMMARY -> generator.generateSummary(sourceText).fold(
                    onSuccess = { GenerationUiState.Summary(it) },
                    onFailure = { GenerationUiState.Error(it.message ?: "Generation failed.") },
                )
            }
        }
    }

    fun saveFlashcards() {
        val cards = (_state.value as? GenerationUiState.Flashcards)?.cards ?: return
        viewModelScope.launch {
            repository.saveDeck(autoTitle("Flashcards"), cards)
            _saveMessage.value = "Saved to your library."
        }
    }

    fun saveQuiz() {
        val questions = (_state.value as? GenerationUiState.Quiz)?.questions ?: return
        viewModelScope.launch {
            savedQuizId = repository.saveQuiz(autoTitle("Quiz"), questions)
            _saveMessage.value = "Saved to your library. Your scores will be kept."
        }
    }

    fun saveSummary() {
        val text = (_state.value as? GenerationUiState.Summary)?.text ?: return
        viewModelScope.launch {
            repository.saveSummary(autoTitle("Summary"), text)
            _saveMessage.value = "Saved to your library."
        }
    }

    fun onQuizFinished(score: Int, total: Int) {
        val quizId = savedQuizId ?: return
        viewModelScope.launch { repository.saveAttempt(quizId, score, total) }
    }

    private fun autoTitle(prefix: String): String =
        "$prefix • ${SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date())}"
}
