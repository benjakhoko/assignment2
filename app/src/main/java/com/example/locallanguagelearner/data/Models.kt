package com.example.locallanguagelearner.data

import kotlinx.serialization.Serializable

@Serializable
data class LessonItem(
    val id: String,
    val word: String,
    val translation: String,
    val phonetic: String? = null,
    val example: String? = null,
    val audio: String? = null // e.g. "raw/sample_audio_placeholder" or "audio/hello.mp3"
)

@Serializable
data class Lesson(
    val id: String,
    val title: String,
    val items: List<LessonItem> = emptyList()
)

@Serializable
data class Topic(
    val id: String,
    val title: String,
    val lessons: List<Lesson> = emptyList()
)

@Serializable
data class LessonBundle(
    val topics: List<Topic> = emptyList()
)
