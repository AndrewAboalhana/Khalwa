package com.aa.khalwa.core.audio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.io.File

class AndroidAudioRecorder(private val context: Context) : AudioRecorder {
    private var recorder: MediaRecorder? = null
    private var current: File? = null

    override fun start(fileName: String): Boolean {
        cancel()
        return try {
            val dir = File(context.filesDir, "reflections").apply { mkdirs() }
            val file = File(dir, "$fileName.m4a")
            @Suppress("DEPRECATION")
            val r = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else MediaRecorder()
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioEncodingBitRate(64_000)
            r.setAudioSamplingRate(44_100)
            r.setOutputFile(file.absolutePath)
            r.prepare()
            r.start()
            recorder = r
            current = file
            true
        } catch (_: Exception) {
            cancel()
            false
        }
    }

    override fun stop(): String? {
        val r = recorder ?: return null
        val file = current
        recorder = null
        current = null
        return try {
            r.stop()
            r.release()
            file?.takeIf { it.exists() && it.length() > 0 }?.absolutePath
        } catch (_: Exception) {
            // stop() throws if nothing was captured (e.g. stopped immediately)
            runCatching { r.release() }
            file?.delete()
            null
        }
    }

    override fun cancel() {
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        current?.delete()
        recorder = null
        current = null
    }

    override fun delete(path: String) {
        runCatching { File(path).delete() }
    }
}

@Composable
actual fun rememberMicPermission(onResult: (Boolean) -> Unit): MicPermission {
    val ctx = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission(), onResult)
    return remember(ctx, launcher) {
        object : MicPermission {
            override fun isGranted() =
                ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

            override fun request() = launcher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
}
