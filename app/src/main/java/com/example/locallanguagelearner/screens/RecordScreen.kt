package com.example.locallanguagelearner.screens

import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.locallanguagelearner.audio.AudioPlayer
import com.example.locallanguagelearner.audio.AudioRecorder
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import java.io.File

private const val TAG = "RecordScreen"

@Composable
fun RecordScreen() {
    val ctx = LocalContext.current
    val player = remember { AudioPlayer(ctx) }

    var isRecording by remember { mutableStateOf(false) }
    var recordedPath by remember { mutableStateOf<String?>(null) }
    var transcribedText by remember { mutableStateOf("") }
    var translatedText by remember { mutableStateOf("") }

    val speechRecognizer = remember {
        SpeechRecognizer.createSpeechRecognizer(ctx)
    }

    val speechRecognizerIntent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
        }
    }

    val translation = remember {
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.ENGLISH)
            .setTargetLanguage(TranslateLanguage.FRENCH) // Example: Change to target language
            .build()
        Translation.getClient(options)
    }

    speechRecognizer.setRecognitionListener(object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onError(error: Int) {
            Log.e(TAG, "Speech recognition error: $error")
        }

        override fun onResults(results: Bundle?) {
            val data = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            transcribedText = data?.get(0) ?: ""
        }

        override fun onPartialResults(partialResults: Bundle?) {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    })

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = {
                if (!isRecording) {
                    val file = File(ctx.filesDir, "recording.mp3")
                    val recorder = AudioRecorder(file)
                    recorder.start()
                    recordedPath = file.absolutePath
                    isRecording = true
                    speechRecognizer.startListening(speechRecognizerIntent)
                } else {
                    speechRecognizer.stopListening()
                    isRecording = false
                }
            }) {
                Text(if (isRecording) "Stop Recording" else "Start Recording")
            }

            Button(onClick = {
                recordedPath?.let { player.playFile(it) }
            }, enabled = recordedPath != null) {
                Text("Play Recording")
            }
        }

        OutlinedTextField(
            value = transcribedText,
            onValueChange = { transcribedText = it },
            label = { Text("Transcribed Text") },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true
        )

        Button(onClick = {
            translation.translate(transcribedText)
                .addOnSuccessListener { result ->
                    translatedText = result
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Translation error: ", e)
                }
        }) {
            Text("Translate")
        }

        OutlinedTextField(
            value = translatedText,
            onValueChange = { translatedText = it },
            label = { Text("Translated Text") },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true
        )
    }
}
