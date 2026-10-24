package com.navratan.prepareit.ui.processing

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.navratan.prepareit.data.extract.DocumentContentExtractor
import com.navratan.prepareit.data.extract.DocumentType
import com.navratan.prepareit.data.extract.ExtractionResult
import com.navratan.prepareit.data.extract.ExtractionSource
import com.navratan.prepareit.ui.Destinations
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ExtractionUiState {
    data object Loading : ExtractionUiState
    data class Review(
        val source: ExtractionSource,
        val pagesProcessed: Int,
        val warnings: List<String>,
    ) : ExtractionUiState
    data class Error(val reason: String) : ExtractionUiState
}

/** Runs on-device content extraction for an imported document and exposes an editable result. */
class ExtractionViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val uri: Uri =
        Uri.parse(savedStateHandle.get<String>(Destinations.ARG_URI).orEmpty())
    private val type: DocumentType =
        DocumentType.fromName(savedStateHandle.get<String>(Destinations.ARG_KIND))

    private val extractor = DocumentContentExtractor(application.applicationContext)

    private val _state = MutableStateFlow<ExtractionUiState>(ExtractionUiState.Loading)
    val state: StateFlow<ExtractionUiState> = _state.asStateFlow()

    private val _text = MutableStateFlow("")
    val text: StateFlow<String> = _text.asStateFlow()

    init {
        runExtraction()
    }

    fun runExtraction() {
        _state.value = ExtractionUiState.Loading
        viewModelScope.launch {
            when (val result = extractor.extract(uri, type)) {
                is ExtractionResult.Success -> {
                    _text.value = result.text
                    _state.value = ExtractionUiState.Review(
                        source = result.source,
                        pagesProcessed = result.pagesProcessed,
                        warnings = result.warnings,
                    )
                }

                is ExtractionResult.Failure -> {
                    _state.value = ExtractionUiState.Error(result.reason)
                }
            }
        }
    }

    fun onTextChange(value: String) {
        _text.value = value
    }
}
