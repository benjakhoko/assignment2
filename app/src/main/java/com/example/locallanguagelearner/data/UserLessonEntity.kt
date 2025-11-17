package com.example.locallanguagelearner.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Persisted user-created lesson. Contains JSON blob for lesson items and optional sample audio path.
 */
@Entity(tableName = "user_lessons")
data class UserLessonEntity(
    @PrimaryKey(autoGenerate = true) val uid: Long = 0L,
    val topicId: String,
    val topicTitle: String,
    val lessonId: String,
    val lessonTitle: String,
    val itemsJson: String? = null,          // JSON string for List<LessonItem>
    val sampleAudioPath: String? = null,    // absolute file path to recorded sample (optional)
    val createdAt: Long = System.currentTimeMillis()
)
