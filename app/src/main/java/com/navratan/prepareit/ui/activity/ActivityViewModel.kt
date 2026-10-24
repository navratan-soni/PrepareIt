package com.navratan.prepareit.ui.activity

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.navratan.prepareit.data.DataGraph
import com.navratan.prepareit.data.db.ActivityItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** Exposes the feed of quiz attempts for the Activity screen. */
class ActivityViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DataGraph.studyRepository(application.applicationContext)

    val activity: StateFlow<List<ActivityItem>> =
        repository.observeActivity()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
