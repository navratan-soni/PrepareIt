package com.navratan.prepareit.ui.saved

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.navratan.prepareit.data.DataGraph
import com.navratan.prepareit.data.db.QuizAttemptEntity
import com.navratan.prepareit.study.Flashcard
import com.navratan.prepareit.study.QuizQuestion
import com.navratan.prepareit.ui.Destinations
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SavedDetailState {
    data object Loading : SavedDetailState
    data object Missing : SavedDetailState
    data class Deck(val cards: List<Flashcard>) : SavedDetailState
    data class Quiz(val questions: List<QuizQuestion>) : SavedDetailState
    data class Summary(val text: String) : SavedDetailState
}

/** Loads a single saved item (deck, quiz, or summary) by id for the detail screen. */
class SavedDetailViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val repository = DataGraph.studyRepository(application.applicationContext)

    val kind: SavedKind = SavedKind.fromName(savedStateHandle.get<String>(Destinations.ARG_KIND))
    private val id: Long = savedStateHandle.get<String>(Destinations.ARG_ID)?.toLongOrNull() ?: -1L

    private val _state = MutableStateFlow<SavedDetailState>(SavedDetailState.Loading)
    val state: StateFlow<SavedDetailState> = _state.asStateFlow()

    val attempts: StateFlow<List<QuizAttemptEntity>> =
        repository.observeAttempts(id)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _state.value = when (kind) {
                SavedKind.DECK -> repository.loadDeck(id)
                    ?.let { SavedDetailState.Deck(it) } ?: SavedDetailState.Missing
                SavedKind.QUIZ -> repository.loadQuiz(id)
                    ?.let { SavedDetailState.Quiz(it) } ?: SavedDetailState.Missing
                SavedKind.SUMMARY -> repository.loadSummaryText(id)
                    ?.let { SavedDetailState.Summary(it) } ?: SavedDetailState.Missing
            }
        }
    }

    fun recordAttempt(score: Int, total: Int) {
        if (kind != SavedKind.QUIZ || id < 0) return
        viewModelScope.launch { repository.saveAttempt(id, score, total) }
    }
}
