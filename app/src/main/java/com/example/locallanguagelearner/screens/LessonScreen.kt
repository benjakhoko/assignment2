// app/src/main/java/com/example/locallanguagelearner/ui/screens/LessonScreen.kt
package com.example.locallanguagelearner.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.FloatingActionButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.locallanguagelearner.audio.AudioPlayer
import com.example.locallanguagelearner.audio.AudioRecorder
import com.example.locallanguagelearner.data.LocalRepository
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(lessonId: String, navController: NavController) {
    val ctx = LocalContext.current
    val repo = remember { LocalRepository(ctx) }
    val player = remember { AudioPlayer(ctx) }
    val scope = rememberCoroutineScope()

    var lesson by remember { mutableStateOf<com.example.locallanguagelearner.data.Lesson?>(null) }
    var recordingForItemId by remember { mutableStateOf<String?>(null) }
    var isRecording by remember { mutableStateOf(false) }

    // Load lesson once when lessonId changes
    LaunchedEffect(lessonId) {
        try {
            val bundle = repo.loadLessons()
            lesson = bundle.topics.flatMap { it.lessons }.firstOrNull { it.id == lessonId }
        } catch (e: Exception) {
            Log.e("LessonScreen", "Failed loading lesson", e)
        }
    }

    Scaffold(
        topBar = {
            // use CenterAlignedTopAppBar which is stable and available in Material3
            CenterAlignedTopAppBar(
                title = { Text(text = lesson?.title ?: "Lesson") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("quiz/$lessonId") }) {
                Text("Quiz")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(8.dp)
        ) {
            val items = lesson?.items ?: emptyList()
            if (items.isEmpty()) {
                item {
                    Text(
                        text = "No items in this lesson",
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                items.forEach { item ->
                    item {
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(text = item.word, style = MaterialTheme.typography.titleMedium)
                                if (!item.phonetic.isNullOrEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = item.phonetic!!, style = MaterialTheme.typography.bodySmall)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = "→ ${item.translation}", style = MaterialTheme.typography.bodyMedium)
                                if (!item.example.isNullOrEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = item.example!!, style = MaterialTheme.typography.bodySmall)
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    // Play: support raw resource or asset or fallback to file
                                    Button(onClick = {
                                        item.audio?.let { path ->
                                            if (path.startsWith("raw/")) {
                                                val name = path.substringAfter("raw/")
                                                val resId = ctx.resources.getIdentifier(name, "raw", ctx.packageName)
                                                if (resId != 0) player.playRaw(resId)
                                            } else {
                                                // try asset first, fallback to file path
                                                try {
                                                    player.playFromAsset(path)
                                                } catch (_: Exception) {
                                                    player.playFile(path)
                                                }
                                            }
                                        }
                                    }) { Text("Play") }

                                    // Record demo: records ~2 seconds to cache then plays it back
                                    Button(onClick = {
                                        val out = File(ctx.cacheDir, "record_${item.id}.m4a")
                                        if (!isRecording) {
                                            try {
                                                val recorder = AudioRecorder(out)
                                                recorder.start()
                                                recordingForItemId = item.id
                                                isRecording = true

                                                scope.launch {
                                                    // demo auto-stop after 2s
                                                    kotlinx.coroutines.delay(2000)
                                                    try { recorder.stop() } catch (_: Exception) {}
                                                    isRecording = false
                                                    recordingForItemId = null
                                                    player.playFile(out.absolutePath)
                                                }
                                            } catch (e: Exception) {
                                                // likely missing permission or prepare failed
                                                isRecording = false
                                                recordingForItemId = null
                                            }
                                        }
                                    }) {
                                        Text(if (isRecording && recordingForItemId == item.id) "Recording..." else "Record (demo)")
                                    }

                                    Button(onClick = {
                                        // TODO: favorite/room integration
                                    }) { Text("Favorite") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
