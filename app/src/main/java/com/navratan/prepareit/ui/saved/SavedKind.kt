package com.navratan.prepareit.ui.saved

/** The kind of saved item, used in navigation and loading. */
enum class SavedKind {
    DECK,
    QUIZ,
    SUMMARY;

    companion object {
        fun fromName(value: String?): SavedKind =
            entries.firstOrNull { it.name == value } ?: DECK
    }
}
