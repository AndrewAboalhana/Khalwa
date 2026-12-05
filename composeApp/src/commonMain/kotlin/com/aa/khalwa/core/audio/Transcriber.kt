package com.aa.khalwa.core.audio

/** Turns a saved reflection recording into text. Best effort: null means "could not", never an exception. */
interface Transcriber {
    suspend fun transcribe(path: String): String?
}
