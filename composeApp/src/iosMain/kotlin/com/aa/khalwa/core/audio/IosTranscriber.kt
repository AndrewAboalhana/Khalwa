package com.aa.khalwa.core.audio

import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSLocale
import platform.Foundation.NSURL
import platform.Speech.SFSpeechRecognizer
import platform.Speech.SFSpeechRecognizerAuthorizationStatus
import platform.Speech.SFSpeechURLRecognitionRequest

/** Apple's speech recognizer on the saved m4a. Accuracy on Egyptian Arabic is not guaranteed. */
class IosTranscriber : Transcriber {
    override suspend fun transcribe(path: String): String? = suspendCancellableCoroutine { cont ->
        fun finish(value: String?) { if (cont.isActive) cont.resume(value) }
        SFSpeechRecognizer.requestAuthorization { status ->
            if (status != SFSpeechRecognizerAuthorizationStatus.SFSpeechRecognizerAuthorizationStatusAuthorized) {
                finish(null)
                return@requestAuthorization
            }
            val recognizer = SFSpeechRecognizer(locale = NSLocale("ar-EG"))
            if (!recognizer.isAvailable()) {
                finish(null)
                return@requestAuthorization
            }
            val request = SFSpeechURLRecognitionRequest(uRL = NSURL.fileURLWithPath(path))
            recognizer.recognitionTaskWithRequest(request) { result, error ->
                when {
                    result != null && result.isFinal() -> finish(result.bestTranscription.formattedString.takeIf { it.isNotBlank() })
                    error != null -> finish(null)
                }
            }
        }
    }
}
