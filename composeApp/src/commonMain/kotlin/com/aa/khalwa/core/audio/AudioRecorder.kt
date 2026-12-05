package com.aa.khalwa.core.audio

import androidx.compose.runtime.Composable

/** Records voice reflections to a file inside the app's private storage. */
interface AudioRecorder {
    /** Starts recording. Returns false if the recorder could not start. */
    fun start(fileName: String): Boolean

    /** Stops and returns the absolute file path, or null if nothing usable was recorded. */
    fun stop(): String?

    /** Stops and deletes the partial file. */
    fun cancel()

    /** Deletes a previously recorded file. */
    fun delete(path: String)
}

interface MicPermission {
    fun isGranted(): Boolean
    fun request()
}

/** Microphone permission; [onResult] is called on the main thread after the system prompt. */
@Composable
expect fun rememberMicPermission(onResult: (Boolean) -> Unit): MicPermission
