package com.navratan.prepareit.ui.saved

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.navratan.prepareit.data.DataGraph
import com.navratan.prepareit.data.db.FlashcardDeckEntity
import com.navratan.prepareit.data.db.QuizEntity
import com.navratan.prepareit.data.db.SummaryEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SavedLibrary(
    val decks: List<FlashcardDeckEntity> = emptyList(),
    val quizzes: List<QuizEntity> = emptyList(),
    val summaries: List<SummaryEntity> = emptyList(),
) {
    val isEmpty: Boolean get() = decks.isEmpty() && quizzes.isEmpty() && summaries.isEmpty()
}

/** Exposes the user's saved study material for the home screen. */
class SavedViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DataGraph.studyRepository(application.applicationContext)

    val library: StateFlow<SavedLibrary> = combine(
        repository.observeDecks(),
        repository.observeQuizzes(),
        repository.observeSummaries(),
    ) { decks, quizzes, summaries -> SavedLibrary(decks, quizzes, summaries) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SavedLibrary())

    fun deleteDeck(id: Long) = viewModelScope.launch { repository.deleteDeck(id) }
    fun deleteQuiz(id: Long) = viewModelScope.launch { repository.deleteQuiz(id) }
    fun deleteSummary(id: Long) = viewModelScope.launch { repository.deleteSummary(id) }
}
