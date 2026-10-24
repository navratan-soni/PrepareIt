package com.navratan.prepareit.ui.resources

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.navratan.prepareit.data.DataGraph
import com.navratan.prepareit.data.db.DeckSummary
import com.navratan.prepareit.data.db.QuizSummary
import com.navratan.prepareit.data.db.ResourceEntity
import com.navratan.prepareit.data.db.SummaryEntity
import com.navratan.prepareit.ui.Destinations
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Loads a single resource and the study material generated from it. */
class ResourceDetailViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val repository = DataGraph.studyRepository(application.applicationContext)

    val resourceId: Long =
        savedStateHandle.get<String>(Destinations.ARG_RESOURCE_ID)?.toLongOrNull() ?: -1L

    private val _resource = MutableStateFlow<ResourceEntity?>(null)
    val resource: StateFlow<ResourceEntity?> = _resource.asStateFlow()

    val decks: StateFlow<List<DeckSummary>> =
        repository.observeDecksForResource(resourceId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val quizzes: StateFlow<List<QuizSummary>> =
        repository.observeQuizzesForResource(resourceId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val summaries: StateFlow<List<SummaryEntity>> =
        repository.observeSummariesForResource(resourceId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch { _resource.value = repository.getResource(resourceId) }
    }
}
