package com.example.locallanguagelearner.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import java.io.IOException

private const val TAG = "LocalRepository"
private const val LESSONS_ASSET = "lessons.json"

class LocalRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    private val db by lazy { AppDatabase.getInstance(context) }
    private val dao by lazy { db.userLessonDao() }

    /**
     * Load bundled lessons and merge DB user lessons (items + sample audio).
     */
    suspend fun loadLessons(): LessonBundle = withContext(Dispatchers.IO) {
        val baseBundle = try {
            context.assets.open(LESSONS_ASSET).bufferedReader().use { r ->
                val raw = r.readText()
                if (raw.isBlank()) sampleBundle() else try {
                    json.decodeFromString<LessonBundle>(raw)
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to parse lessons.json: ${e.message}", e)
                    sampleBundle()
                }
            }
        } catch (e: IOException) {
            Log.w(TAG, "lessons.json not found, using sample: ${e.message}")
            sampleBundle()
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected read error: ${e.message}", e)
            sampleBundle()
        }

        // load user lessons
        val userLessons = try { dao.getAllUserLessons() } catch (e: Exception) {
            Log.e(TAG, "Failed to load user lessons: ${e.message}", e)
            emptyList<UserLessonEntity>()
        }

        // merge
        val topicsById = baseBundle.topics.associateBy { it.id }.toMutableMap()

        userLessons.forEach { ue ->
            val items = ue.itemsJson?.let {
                try { Json.decodeFromString<List<LessonItem>>(it) } catch (_: Exception) { emptyList() }
            } ?: emptyList()

            val lesson = Lesson(id = ue.lessonId, title = ue.lessonTitle, items = items)
            val existing = topicsById[ue.topicId]
            if (existing != null) {
                if (existing.lessons.none { it.id == lesson.id }) {
                    topicsById[ue.topicId] = existing.copy(lessons = existing.lessons + lesson)
                }
            } else {
                topicsById[ue.topicId] = Topic(id = ue.topicId, title = ue.topicTitle, lessons = listOf(lesson))
            }
        }

        val merged = mutableListOf<Topic>()
        merged.addAll(baseBundle.topics)
        val dbOnly = topicsById.values.filter { t -> baseBundle.topics.none { it.id == t.id } }
        merged.addAll(dbOnly)
        LessonBundle(topics = merged)
    }

    /**
     * Add user lesson with items and optional sample audio path.
     */
    suspend fun addUserLessonWithItems(
        topicId: String,
        topicTitle: String,
        lessonId: String,
        lessonTitle: String,
        items: List<LessonItem> = emptyList(),
        sampleAudioPath: String? = null
    ) = withContext(Dispatchers.IO) {
        val itemsJson = if (items.isEmpty()) null else json.encodeToString(items)
        val entity = UserLessonEntity(
            topicId = topicId,
            topicTitle = topicTitle,
            lessonId = lessonId,
            lessonTitle = lessonTitle,
            itemsJson = itemsJson,
            sampleAudioPath = sampleAudioPath
        )
        dao.insertUserLesson(entity)
    }

    /**
     * Compatibility wrapper (older code used addUserLesson(...))
     */
    suspend fun addUserLesson(
        topicId: String,
        topicTitle: String,
        lessonId: String,
        lessonTitle: String
    ) = addUserLessonWithItems(
        topicId = topicId,
        topicTitle = topicTitle,
        lessonId = lessonId,
        lessonTitle = lessonTitle,
        items = emptyList(),
        sampleAudioPath = null
    )

    /**
     * Get sample audio file path if stored for a lessonId.
     */
    suspend fun getSampleAudioPathForLesson(lessonId: String): String? = withContext(Dispatchers.IO) {
        try {
            dao.getByLessonId(lessonId)?.sampleAudioPath
        } catch (e: Exception) {
            Log.e(TAG, "getSampleAudioPathForLesson failed: ${e.message}", e)
            null
        }
    }

    // sample fallback bundle
    private fun sampleBundle(): LessonBundle {
        val hello = LessonItem(
            id = "hello",
            word = "Moni",
            translation = "Hello",
            phonetic = "/ˈmɔni/",
            example = "Moni, muli bwanji? (Hello, how are you?)",
            audio = null
        )
        val lesson = Lesson(id = "greetings_basic", title = "Basic greetings", items = listOf(hello))
        val topic = Topic(id = "greetings", title = "Greetings", lessons = listOf(lesson))
        return LessonBundle(topics = listOf(topic))
    }
}
