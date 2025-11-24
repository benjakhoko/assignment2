@file:OptIn(UnstableApi::class)

package com.example.locallanguagelearner.audio

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.annotation.RawRes
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import java.io.File

class AudioPlayer(private val context: Context) {
    private var player: ExoPlayer? = null

    fun playFile(path: String) {
        if (player == null) {
            player = ExoPlayer.Builder(context).build()
        }
        val mediaItem = MediaItem.Builder().setUri(Uri.fromFile(File(path))).build()
        player?.setMediaItem(mediaItem)
        player?.prepare()
        player?.play()
    }

    fun playFromAsset(assetPath: String) {
        if (player == null) {
            player = ExoPlayer.Builder(context).build()
        }
        val mediaItem = MediaItem.Builder().setUri("asset:///$assetPath").build()
        player?.setMediaItem(mediaItem)
        player?.prepare()
        player?.play()
    }

    fun playRaw(@RawRes resId: Int) {
        if (player == null) {
            player = ExoPlayer.Builder(context).build()
        }
        val packageName = context.packageName
        val uri = Uri.parse("android.resource://$packageName/$resId")
        val mediaItem = MediaItem.Builder().setUri(uri).build()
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
