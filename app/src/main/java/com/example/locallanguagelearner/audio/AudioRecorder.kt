package com.example.locallanguagelearner.audio

import android.media.MediaRecorder
import java.io.File

/**
 * Small wrapper around MediaRecorder that records to the provided output File.
 * Usage:
 *   val recorder = AudioRecorder(outFile)
 *   recorder.start()
 *   // later
 *   recorder.stop()
 *
 * Note: Caller is responsible for checking/requesting RECORD_AUDIO permission.
 */
class AudioRecorder(private val outFile: File) {
    private var recorder: MediaRecorder? = null

    fun start() {
        stopIfRunning()
        recorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(outFile.absolutePath)
            try {
                prepare()
                start()
            } catch (e: Exception) {
                // cleanup on failure
                try { stop(); release() } catch (_: Exception) {}
                recorder = null
                throw e
            }
        }
    }

    fun stop() {
        recorder?.apply {
            try { stop() } catch (_: Exception) {}
            try { release() } catch (_: Exception) {}
        }
        recorder = null
    }

    private fun stopIfRunning() {
        recorder?.let {
            try { it.stop() } catch (_: Exception) {}
            try { it.release() } catch (_: Exception) {}
        }
        recorder = null
    }
}
