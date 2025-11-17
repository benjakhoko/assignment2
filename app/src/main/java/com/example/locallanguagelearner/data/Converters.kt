package com.example.locallanguagelearner.data

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString

/**
 * Converts List<LessonItem> <-> JSON String for Room storage.
 * Uses kotlinx.serialization (ensure plugin + dependency present).
 */
object Converters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    @JvmStatic
    fun lessonItemsToJson(items: List<LessonItem>?): String? {
        if (items == null) return null
        return json.encodeToString(items)
    }

    @TypeConverter
    @JvmStatic
    fun jsonToLessonItems(data: String?): List<LessonItem>? {
        if (data == null) return null
        return try {
            json.decodeFromString<List<LessonItem>>(data)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
