package com.navratan.prepareit

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.navratan.prepareit.ai.DevicePathModelSource
import com.navratan.prepareit.ai.LocalModelManager
import com.navratan.prepareit.ai.MediaPipeInferenceEngine
import com.navratan.prepareit.ai.ModelState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * View model that loads the on-device model and runs a text-generation prompt,
 * exposing model state and output to the UI.
 */
class InferenceViewModel(application: Application) : AndroidViewModel(application) {

    private val manager = LocalModelManager(
        modelSource = DevicePathModelSource(),
        engine = MediaPipeInferenceEngine(application.applicationContext),
    )

    val modelState: StateFlow<ModelState> = manager.state

    private val _output = MutableStateFlow("")
    val output: StateFlow<String> = _output.asStateFlow()

    fun loadModel() {
        viewModelScope.launch { manager.ensureReady() }
    }

    fun runPrompt(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            manager.ensureReady()
            if (manager.state.value is ModelState.Error) return@launch
            _output.value = ""
            manager.generate(prompt)
                .onSuccess { _output.value = it }
                .onFailure { _output.value = "" }
        }
    }

    override fun onCleared() {
        manager.release()
        super.onCleared()
    }
}
