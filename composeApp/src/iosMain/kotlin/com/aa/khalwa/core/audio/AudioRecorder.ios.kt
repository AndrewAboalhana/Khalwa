package com.aa.khalwa.core.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFAudio.AVAudioRecorder
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayAndRecord
import platform.AVFAudio.AVAudioSessionRecordPermissionGranted
import platform.AVFAudio.AVFormatIDKey
import platform.AVFAudio.setActive
import platform.AVFAudio.AVNumberOfChannelsKey
import platform.AVFAudio.AVSampleRateKey
import platform.CoreAudioTypes.kAudioFormatMPEG4AAC
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@OptIn(ExperimentalForeignApi::class)
class IosAudioRecorder : AudioRecorder {
    private var recorder: AVAudioRecorder? = null
    private var currentPath: String? = null

    private fun dir(): String {
        val docs = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true).first() as String
        val d = "$docs/reflections"
        NSFileManager.defaultManager.createDirectoryAtPath(d, true, null, null)
        return d
    }

    override fun start(fileName: String): Boolean {
        cancel()
        return try {
            val session = AVAudioSession.sharedInstance()
            session.setCategory(AVAudioSessionCategoryPlayAndRecord, null)
            session.setActive(true, null)
            val path = "${dir()}/$fileName.m4a"
            val settings: Map<Any?, Any?> = mapOf(
                AVFormatIDKey to kAudioFormatMPEG4AAC.toInt(),
                AVSampleRateKey to 44100.0,
                AVNumberOfChannelsKey to 1,
            )
            val r = AVAudioRecorder(NSURL.fileURLWithPath(path), settings, null)
            if (r == null || !r.record()) return false
            recorder = r
            currentPath = path
            true
        } catch (_: Throwable) {
            false
        }
    }

    override fun stop(): String? {
        val r = recorder ?: return null
        val path = currentPath
        recorder = null
        currentPath = null
        r.stop()
        runCatching { AVAudioSession.sharedInstance().setActive(false, null) }
        return path?.takeIf { NSFileManager.defaultManager.fileExistsAtPath(it) }
    }

    override fun cancel() {
        recorder?.stop()
        currentPath?.let { NSFileManager.defaultManager.removeItemAtPath(it, null) }
        recorder = null
        currentPath = null
    }

    override fun delete(path: String) {
        NSFileManager.defaultManager.removeItemAtPath(path, null)
    }
}

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberMicPermission(onResult: (Boolean) -> Unit): MicPermission {
    val callback = rememberUpdatedState(onResult)
    return remember {
        object : MicPermission {
            override fun isGranted() =
                AVAudioSession.sharedInstance().recordPermission == AVAudioSessionRecordPermissionGranted

            override fun request() {
                AVAudioSession.sharedInstance().requestRecordPermission { granted ->
                    dispatch_async(dispatch_get_main_queue()) { callback.value(granted) }
                }
            }
        }
    }
}
