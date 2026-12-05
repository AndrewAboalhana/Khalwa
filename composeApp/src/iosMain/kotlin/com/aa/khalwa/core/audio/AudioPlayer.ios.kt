package com.aa.khalwa.core.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioPlayerDelegateProtocol
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.Foundation.NSURL
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
private class IosAudioPlayer : NSObject(), AudioPlayer, AVAudioPlayerDelegateProtocol {
    private var player: AVAudioPlayer? = null
    private var finished: (() -> Unit)? = null

    override fun play(path: String, onFinished: () -> Unit): Boolean {
        stop()
        return try {
            val session = AVAudioSession.sharedInstance()
            session.setCategory(AVAudioSessionCategoryPlayback, null)
            session.setActive(true, null)
            val p = AVAudioPlayer(contentsOfURL = NSURL.fileURLWithPath(path), error = null) ?: return false
            p.delegate = this
            if (!p.play()) return false
            player = p
            finished = onFinished
            true
        } catch (_: Throwable) {
            false
        }
    }

    override fun stop() {
        val cb = finished
        finished = null
        player?.stop()
        player = null
        cb?.invoke()
    }

    override fun audioPlayerDidFinishPlaying(player: AVAudioPlayer, successfully: Boolean) = stop()
}

@Composable
actual fun rememberAudioPlayer(): AudioPlayer {
    val p = remember { IosAudioPlayer() }
    DisposableEffect(Unit) { onDispose { p.stop() } }
    return p
}
