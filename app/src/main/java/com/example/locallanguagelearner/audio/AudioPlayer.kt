package com.example.locallanguagelearner.audio

import android.content.Context
import android.net.Uri
import androidx.annotation.RawRes
import androidx.media3.common.MediaItem
import androidx.media3.datasource.RawResourceDataSource
import androidx.media3.exoplayer.ExoPlayer
import java.io.File

class AudioPlayer(private val context: Context) {
    private var player: ExoPlayer? = null

    fun playFile(path: String) {
        if (player == null) {
            player = ExoPlayer.Builder(context).build()
        }
        val mediaItem = MediaItem.fromUri(Uri.fromFile(File(path)))
        player?.setMediaItem(mediaItem)
        player?.prepare()
        player?.play()
    }

    fun playFromAsset(assetPath: String) {
        if (player == null) {
            player = ExoPlayer.Builder(context).build()
        }
        val mediaItem = MediaItem.fromUri("asset:///$assetPath")
        player?.setMediaItem(mediaItem)
        player?.prepare()
        player?.play()
    }

    fun playRaw(@RawRes resId: Int) {
        if (player == null) {
            player = ExoPlayer.Builder(context).build()
        }
        val uri = RawResourceDataSource.buildRawResourceUri(resId)
        val mediaItem = MediaItem.fromUri(uri)
        player?.setMediaItem(mediaItem)
        player?.prepare()
        player?.play()
    }

    fun stop() {
        player?.stop()
        player?.release()
        player = null
    }
}
