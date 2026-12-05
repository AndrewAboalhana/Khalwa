package com.aa.khalwa.core.audio

import android.media.MediaPlayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember

private class AndroidAudioPlayer : AudioPlayer {
    private var player: MediaPlayer? = null
    private var finished: (() -> Unit)? = null

    override fun play(path: String, onFinished: () -> Unit): Boolean {
        stop()
        return try {
            val mp = MediaPlayer()
            mp.setDataSource(path)
            mp.prepare()
            mp.setOnCompletionListener { stop() }
            mp.start()
            player = mp
            finished = onFinished
            true
        } catch (_: Throwable) {
            false
        }
    }

    override fun stop() {
        val cb = finished
        finished = null
        player?.let { runCatching { it.stop() }; it.release() }
        player = null
        cb?.invoke()
    }
}

@Composable
actual fun rememberAudioPlayer(): AudioPlayer {
    val p = remember { AndroidAudioPlayer() }
    DisposableEffect(Unit) { onDispose { p.stop() } }
    return p
}
