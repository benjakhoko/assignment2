package com.example.locallanguagelearner.audio

import android.content.Context
import android.media.MediaPlayer
import java.io.File
import java.io.IOException

/**
 * Simple MediaPlayer wrapper that supports:
 *  - Playing raw resources by resource id (R.raw.file)
 *  - Playing files from assets by asset path (e.g. "audio/hello.mp3")
 *  - Playing arbitrary file paths (e.g. recorded files)
 *
 * The class releases the previous player before starting a new one.
 */
class AudioPlayer(private val context: Context) {

    private var player: MediaPlayer? = null

    @Synchronized
    fun stop() {
        try {
            player?.reset()
            player?.release()
        } catch (_: Exception) { }
        player = null
    }

    @Synchronized
    fun playRaw(resId: Int, onComplete: (() -> Unit)? = null) {
        stop()
        try {
            player = MediaPlayer.create(context, resId).apply {
                setOnCompletionListener {
                    onComplete?.invoke()
                    stop()
                }
                start()
            }
        } catch (e: Exception) {
            stop()
        }
    }

    @Synchronized
    fun playFromAsset(assetPath: String, onComplete: (() -> Unit)? = null) {
        stop()
        try {
            val afd = context.assets.openFd(assetPath)
            player = MediaPlayer().apply {
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                prepare()
                setOnCompletionListener {
                    onComplete?.invoke()
                    stop()
                }
                start()
            }
        } catch (e: IOException) {
            stop()
        } catch (e: Exception) {
            stop()
        }
    }

    /**
     * Play an arbitrary file path (absolute file path).
     * Useful for playing recorded files saved to cacheDir or filesDir.
     */
    @Synchronized
    fun playFile(filePath: String, onComplete: (() -> Unit)? = null) {
        stop()
        try {
            val f = File(filePath)
            if (!f.exists()) return
            player = MediaPlayer().apply {
                setDataSource(filePath)
                prepare()
                setOnCompletionListener {
                    onComplete?.invoke()
                    stop()
                }
                start()
            }
        } catch (e: Exception) {
            stop()
        }
    }
}
