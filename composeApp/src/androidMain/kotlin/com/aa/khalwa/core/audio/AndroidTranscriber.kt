package com.aa.khalwa.core.audio

/**
 * Android's SpeechRecognizer only listens to the live microphone (file input needs raw PCM on API 33+),
 * so file transcription is not available yet. Returning null makes the app fall back to screen F:
 * the audio is kept and the user types. A Whisper-based implementation can replace this class.
 */
class AndroidTranscriber : Transcriber {
    override suspend fun transcribe(path: String): String? = null
}
