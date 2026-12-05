package com.aa.khalwa.core.audio

import androidx.compose.runtime.Composable

/** Plays a saved reflection recording. One clip at a time: starting another stops the current one. */
interface AudioPlayer {
    /** Starts playing [path]. [onFinished] runs when it ends or is stopped. Returns false if it cannot play. */
    fun play(path: String, onFinished: () -> Unit): Boolean
    fun stop()
}

@Composable
expect fun rememberAudioPlayer(): AudioPlayer
