package com.navratan.prepareit.data.extract

/** The kind of document the user imported. */
enum class DocumentType {
    IMAGE,
    PDF;

    companion object {
        fun fromName(value: String?): DocumentType =
            entries.firstOrNull { it.name == value } ?: IMAGE
    }
}
