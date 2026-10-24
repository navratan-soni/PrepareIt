package com.navratan.prepareit.data.db

import androidx.room.TypeConverter
import org.json.JSONArray

/** Stores a quiz question's options as a JSON array string, keeping them a validated list. */
class StringListConverter {

    @TypeConverter
    fun fromList(values: List<String>): String {
        val array = JSONArray()
        values.forEach { array.put(it) }
        return array.toString()
    }

    @TypeConverter
    fun toList(encoded: String): List<String> {
        if (encoded.isBlank()) return emptyList()
        val array = JSONArray(encoded)
        return (0 until array.length()).map { array.getString(it) }
    }
}
