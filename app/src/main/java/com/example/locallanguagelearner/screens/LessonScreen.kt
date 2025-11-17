package com.example.locallanguagelearner.ui.screens


import android.util.Log
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.locallanguagelearner.audio.AudioPlayer
import com.example.locallanguagelearner.data.LocalRepository
import com.example.locallanguagelearner.data.LessonItem
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(navController: NavController, lessonId: String) {
    val ctx = LocalContext.current
    val repo = remember { LocalRepository(ctx) }
    val player = remember { AudioPlayer(ctx) }
    val scope = rememberCoroutineScope()

    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var lessonTitle by remember { mutableStateOf("") }
    var items by remember { mutableStateOf<List<LessonItem>>(emptyList()) }
    var sampleAudioPath by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(lessonId) {
        loading = true
        try {
            val bundle = repo.loadLessons()
            val lesson = bundle.topics.flatMap { it.lessons }.firstOrNull { it.id == lessonId }
            if (lesson != null) {
                lessonTitle = lesson.title
                items = lesson.items
            } else {
                error = "Lesson not found"
            }
            sampleAudioPath = repo.getSampleAudioPathForLesson(lessonId)
        } catch (e: Exception) {
            Log.e("LessonScreen", "load failed", e)
            error = e.localizedMessage ?: e.message
        } finally {
            loading = false
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text(lessonTitle.ifBlank { "Lesson" }) }) }) { inner ->
        Box(Modifier.padding(inner).fillMaxSize().padding(12.dp)) {
            if (loading) {
                CircularProgressIndicator()
            } else if (error != null) {
                Text("Error: $error")
            } else {
                Column {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { sampleAudioPath?.let { player.playFile(it) } }, enabled = sampleAudioPath != null) {
                            Text("Play lesson sample")
                        }
                        Button(onClick = { /* TODO: record/attach new sample */ }) {
                            Text("Record sample")
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Text("Words", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))

                    LazyColumn {
                        items(items) { item ->
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(item.word, style = MaterialTheme.typography.titleMedium)
                                    Text(item.translation, style = MaterialTheme.typography.bodyMedium)
                                    item.example?.let { ex -> Text(ex, style = MaterialTheme.typography.bodySmall) }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row {
                                        Button(onClick = { /* play item.audio if present */ item.audio?.let { player.playFromAsset(it) } }) {
                                            Text("Play word")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
