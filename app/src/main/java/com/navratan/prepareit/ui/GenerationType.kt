package com.navratan.prepareit.ui

/** The kind of study material the user wants to generate from a document. */
enum class GenerationType(val label: String) {
    FLASHCARDS("Flashcards"),
    QUIZ("Quiz"),
    SUMMARY("Summary");

    companion object {
        fun fromName(value: String?): GenerationType =
            entries.firstOrNull { it.name == value } ?: FLASHCARDS
    }
}
