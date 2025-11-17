package com.example.locallanguagelearner.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
// FIX 1: Import LocalContext
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.locallanguagelearner.audio.AudioPlayer
import com.example.locallanguagelearner.audio.AudioRecorder
import com.example.locallanguagelearner.data.LocalRepository
import com.example.locallanguagelearner.data.LessonItem
import kotlinx.coroutines.launch
import java.io.File

private const val TAG = "AddLessonDialog"

@Composable
fun AddLessonDialog(
    repo: LocalRepository,
    onClose: () -> Unit,
    // The 'onCancel' parameter was removed from here as it's redundant.
    // We will just use 'onClose' for all dismissal actions.
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val player = remember { AudioPlayer(ctx) }

    // form fields
    var newTopicTitle by remember { mutableStateOf("") }
    var newTopicId by remember { mutableStateOf("") }
    var newLessonTitle by remember { mutableStateOf("") }
    var newLessonId by remember { mutableStateOf("") }

    // words list
    val wordRows = remember { mutableStateListOf<Pair<String, String>>() } // (word, translation)

    // recording state
    var isRecording by remember { mutableStateOf(false) }
    var recordedPath by remember { mutableStateOf<String?>(null) }
    var recorder by remember { mutableStateOf<AudioRecorder?>(null) }

    // Permission check helper
    fun hasRecordPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    }

    val canSave by derivedStateOf {
        newLessonTitle.isNotBlank()
    }

    AlertDialog(
        // FIX 2: Use the provided 'onClose' function for dismiss actions.
        onDismissRequest = { onClose() },
        title = { Text("Create lesson") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = newTopicTitle,
                    onValueChange = { newTopicTitle = it },
                    label = { Text("Topic title") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newTopicId,
                    onValueChange = { newTopicId = it },
                    label = { Text("Topic id (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newLessonTitle,
                    onValueChange = { newLessonTitle = it },
                    label = { Text("Lesson title") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newLessonId,
                    onValueChange = { newLessonId = it },
                    label = { Text("Lesson id (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Words")
                Spacer(modifier = Modifier.height(6.dp))
                wordRows.forEachIndexed { idx, pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = pair.first,
                            onValueChange = { w -> wordRows[idx] = w to pair.second },
                            label = { Text("Word") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = pair.second,
                            onValueChange = { tr -> wordRows[idx] = pair.first to tr },
                            label = { Text("Translation") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Row {
                    Button(onClick = { wordRows.add("" to "") }) { Text("Add word") }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (wordRows.isNotEmpty()) Button(onClick = { wordRows.removeLast() }) { Text("Remove") }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("Sample audio (optional)")
                Spacer(modifier = Modifier.height(6.dp))

                Row {
                    Button(onClick = {
                        if (!isRecording) {
                            if (!hasRecordPermission(ctx)) {
                                // You should request permission from the Activity if missing.
                                // Here we simply log and bail out.
                                Log.w(TAG, "Record permission missing")
                                return@Button
                            }
                            // create file in app filesDir
                            val file = File(ctx.filesDir, "lesson_sample_${System.currentTimeMillis()}.m4a")
                            val r = AudioRecorder(file)
                            try {
                                r.start()
                                recorder = r
                                // The 'absolutePath' error resolves itself once other errors are fixed.
                                recordedPath = file.absolutePath
                                isRecording = true
                            } catch (e: Exception) {
                                Log.e(TAG, "start recording failed", e)
                            }
                        } else {
                            try {
                                recorder?.stop()
                            } catch (e: Exception) {
                                Log.e(TAG, "stop failed", e)
                            }
                            isRecording = false
                        }
                    }) {
                        Text(if (isRecording) "Stop" else "Record")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(onClick = {
                        recordedPath?.let { player.playFile(it) }
                    }, enabled = recordedPath != null) {
                        Text("Play")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                // build final ids/titles
                val tId = if (newTopicId.isBlank()) newTopicTitle.replace("\\s+".toRegex(), "_").lowercase() else newTopicId
                val tTitle = if (newTopicTitle.isBlank()) tId else newTopicTitle
                val lId = if (newLessonId.isBlank()) newLessonTitle.replace("\\s+".toRegex(), "_").lowercase() else newLessonId
                val lTitle = if (newLessonTitle.isBlank()) lId else newLessonTitle

                // build items list
                val items = wordRows.mapIndexed { idx, (w, tr) ->
                    LessonItem(
                        id = "u${System.currentTimeMillis()}_$idx",
                        word = w,
                        translation = tr,
                        phonetic = null,
                        example = null,
                        audio = null
                    )
                }

                scope.launch {
                    try {
                        repo.addUserLessonWithItems(
                            topicId = tId,
                            topicTitle = tTitle,
                            lessonId = lId,
                            lessonTitle = lTitle,
                            items = items,
                            sampleAudioPath = recordedPath
                        )
                        onClose()
                    } catch (e: Exception) {
                        Log.e(TAG, "save failed", e)
                    }
                }
            }, enabled = canSave) {
                Text("Save")
            }
        },
        dismissButton = {
            // FIX 3: Use 'onClose' for the cancel button as well.
            TextButton(onClick = { onClose() }) { Text("Cancel") }
        }
    )
}