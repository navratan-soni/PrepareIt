package com.navratan.prepareit.ai

/** Explicit lifecycle states for the on-device model, surfaced to the UI. */
sealed interface ModelState {
    data object NotInitialized : ModelState
    data object Initializing : ModelState
    data object Ready : ModelState
    data object Generating : ModelState
    data class Error(val message: String) : ModelState
}
