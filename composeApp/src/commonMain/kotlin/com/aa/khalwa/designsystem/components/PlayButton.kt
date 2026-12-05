package com.aa.khalwa.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.aa.khalwa.core.audio.rememberAudioPlayer

/** "اسمع التسجيل" / "وقّف" toggle for a saved recording. */
@Composable
fun PlayButton(path: String) {
    val player = rememberAudioPlayer()
    var playing by remember(path) { mutableStateOf(false) }
    var failed by remember(path) { mutableStateOf(false) }
    KhalwaButton(
        if (failed) "مقدرناش نشغّل التسجيل" else if (playing) "وقّف" else "اسمع التسجيل",
        {
            if (playing) player.stop()
            else if (player.play(path) { playing = false }) { playing = true; failed = false }
            else failed = true
        },
        kind = ButtonKind.Outline,
    )
}
