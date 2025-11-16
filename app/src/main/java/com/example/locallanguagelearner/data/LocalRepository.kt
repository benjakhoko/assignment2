package com.example.locallanguagelearner.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import java.io.IOException

private const val TAG = "LocalRepository"
private const val LESSONS_ASSET = "lessons.json"

/**
 * Loads lessons JSON from assets and parses it. If the file is missing or parsing fails,
 * returns a small embedded sample bundle so the UI shows content for development.
 */
class LocalRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun loadLessons(): LessonBundle = withContext(Dispatchers.IO) {
        // Try to open file from assets
        try {
            context.assets.open(LESSONS_ASSET).bufferedReader().use { reader ->
                val raw = reader.readText()
                // Quick guard: empty file -> fall back
                if (raw.isBlank()) {
                    Log.w(TAG, "lessons.json is empty — falling back to sample data.")
                    return@withContext sampleBundle()
                }
                return@withContext try {
                    json.decodeFromString<LessonBundle>(raw)
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to parse lessons.json: ${e.message}", e)
                    // write raw contents to log (shortened)
                    Log.d(TAG, "lessons.json (first 1k chars): ${raw.take(1024)}")
                    sampleBundle()
                }
            }
        } catch (e: IOException) {
            Log.w(TAG, "lessons.json not found in assets. Falling back to sample. (${e.message})")
            return@withContext sampleBundle()
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error reading lessons.json: ${e.message}", e)
            return@withContext sampleBundle()
        }
    }

    private fun sampleBundle(): LessonBundle {
        // Minimal example data (Chichewa greetings)
        val hello = LessonItem(
            id = "hello",
            word = "Moni",
            translation = "Hello",
            phonetic = "/ˈmɔni/",
            example = "Moni, muli bwanji? (Hello, how are you?)",
            audio = null // no audio in sample; replace with "raw/hello" if you add R.raw.hello
        )
        val thanks = LessonItem(
            id = "thanks",
            word = "Zikomo",
            translation = "Thank you",
            phonetic = "/ziˈkɔmɔ/",
            example = "Zikomo chifukwa cha thandizo lanu.",
            audio = null
        )
        val lesson = Lesson(id = "greetings_basic", title = "Basic greetings", items = listOf(hello, thanks))
        val topic = Topic(id = "greetings", title = "Greetings", lessons = listOf(lesson))
        return LessonBundle(topics = listOf(topic))
    }
}
