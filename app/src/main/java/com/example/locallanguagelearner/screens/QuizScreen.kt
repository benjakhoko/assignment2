package com.example.locallanguagelearner.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedCard
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.locallanguagelearner.audio.AudioPlayer
import com.example.locallanguagelearner.data.LocalRepository
import androidx.compose.ui.platform.LocalContext
import com.example.locallanguagelearner.data.Lesson
import kotlinx.coroutines.launch

@Composable
fun QuizScreen(navController: NavController, lessonId: String) {
    val ctx = LocalContext.current
    val repo = remember { LocalRepository(ctx) }
    val player = remember { AudioPlayer(ctx) }
    var lesson by remember { mutableStateOf<Lesson?>(null) }
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        onDispose {
            player.stop()
        }
    }

    LaunchedEffect(lessonId) {
        scope.launch {
            try {
                lesson = repo.loadLessons().topics.flatMap { it.lessons }.firstOrNull { it.id == lessonId }
            } catch (_: Exception) { /* ignore */ }
        }
    }

    val items = lesson?.items ?: emptyList()
    var index by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }
    var answered by remember { mutableStateOf(false) }
    var lastCorrect by remember { mutableStateOf<String?>(null) }

    if (items.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text("No quiz items found", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = { navController.popBackStack() }) { Text("Back") }
        }
        return
    }

    val current = items[index % items.size]
    // Build simple choices: correct translation + 3 random translations
    val choices = remember(current, items) {
        val pool = items.map { it.translation }.shuffled().toMutableList()
        val result = mutableListOf<String>()
        result.add(current.translation)
        pool.remove(current.translation)
        while (result.size < 4 && pool.isNotEmpty()) {
            result.add(pool.removeAt(0))
        }
        result.shuffled()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Question ${index + 1} of ${items.size}", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            // Play audio if available
            current.audio?.let { path ->
                if (path.startsWith("raw/")) {
                    val name = path.substringAfter("raw/")
                    val resId = ctx.resources.getIdentifier(name, "raw", ctx.packageName)
                    if (resId != 0) player.playRaw(resId)
                } else {
                    player.playFromAsset(path)
                }
            }
        }) { Text("Play audio") }

        Spacer(modifier = Modifier.height(16.dp))

        choices.forEach { choice ->
            OutlinedCard(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Button(onClick = {
                    if (!answered) {
                        answered = true
                        if (choice == current.translation) {
                            score++
                            lastCorrect = "Correct"
                        } else {
                            lastCorrect = "Wrong — correct: ${current.translation}"
                        }
                        // Prepare next
                        scope.launch {
                            kotlinx.coroutines.delay(700)
                            index++
                            answered = false
                            lastCorrect = null
                        }
                    }
                }, modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                    Text(choice)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("Score: $score", style = MaterialTheme.typography.bodyLarge)
        lastCorrect?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(modifier = Modifier.height(18.dp))
        Button(onClick = { navController.popBackStack() }) { Text("Finish") }
    }
}
