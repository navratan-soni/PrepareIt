package com.navratan.prepareit.ui.resources

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.navratan.prepareit.data.DataGraph
import com.navratan.prepareit.data.db.ResourceEntity
import com.navratan.prepareit.data.extract.DocumentType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Lists saved resources and creates new ones from an imported document. */
class ResourcesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DataGraph.studyRepository(application.applicationContext)

    val resources: StateFlow<List<ResourceEntity>> =
        repository.observeResources()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun createResource(uri: Uri, kind: DocumentType, name: String, onCreated: (Long) -> Unit) {
        persistReadAccess(uri)
        viewModelScope.launch {
            val id = repository.createResource(
                name = name,
                fileType = kind.name,
                sourceUri = uri.toString(),
                extractedText = null,
            )
            onCreated(id)
        }
    }

    fun deleteResource(id: Long) = viewModelScope.launch { repository.deleteResource(id) }

    /** Best-effort: keep read access to the document across process restarts (works for PDFs). */
    private fun persistReadAccess(uri: Uri) {
        try {
            getApplication<Application>().contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        } catch (_: SecurityException) {
            // Photo-picker URIs aren't persistable; access lasts for this session only.
        }
    }
}
