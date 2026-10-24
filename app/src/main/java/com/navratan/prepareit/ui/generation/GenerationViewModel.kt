package com.navratan.prepareit.ui.generation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.navratan.prepareit.ai.AiGraph
import com.navratan.prepareit.study.Flashcard
import com.navratan.prepareit.study.QuizQuestion
import com.navratan.prepareit.ui.GenerationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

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

    private val _state = MutableStateFlow<GenerationUiState>(GenerationUiState.Idle)
    val state: StateFlow<GenerationUiState> = _state.asStateFlow()

    fun generate(sourceText: String, type: GenerationType) {
        if (_state.value is GenerationUiState.Generating) return
        _state.value = GenerationUiState.Generating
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
}
