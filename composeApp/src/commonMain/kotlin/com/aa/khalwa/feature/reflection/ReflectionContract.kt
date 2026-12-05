package com.aa.khalwa.feature.reflection

import com.aa.khalwa.core.mvi.UiEffect
import com.aa.khalwa.core.mvi.UiIntent
import com.aa.khalwa.core.mvi.UiState
import com.aa.khalwa.data.StopPrompts

enum class RecState { Idle, Recording, Recorded }

data class ReflectionState(
    val loading: Boolean = true,
    val error: Boolean = false,
    val ref: String = "",
    val title: String = "",
    val prompts: StopPrompts? = null,
    val rec: RecState = RecState.Idle,
    val seconds: Int = 0,
    val audioPath: String? = null,
    val text: String = "",
    val showMicDenied: Boolean = false,   // screen E
    val showRecordFailed: Boolean = false, // screen F
    val confirmDelete: Boolean = false,    // screen S
    val transcribing: Boolean = false,
    val showTranscribeFailed: Boolean = false,
    val saving: Boolean = false,
) : UiState

sealed interface ReflectionIntent : UiIntent {
    data object Load : ReflectionIntent
    data object StartRecording : ReflectionIntent
    data object StopRecording : ReflectionIntent
    data object MicDenied : ReflectionIntent
    data object DismissSheets : ReflectionIntent
    data object AskDelete : ReflectionIntent
    data object ConfirmDelete : ReflectionIntent
    data class TextChanged(val text: String) : ReflectionIntent
    data object Save : ReflectionIntent
}

sealed interface ReflectionEffect : UiEffect {
    data object Done : ReflectionEffect
}
