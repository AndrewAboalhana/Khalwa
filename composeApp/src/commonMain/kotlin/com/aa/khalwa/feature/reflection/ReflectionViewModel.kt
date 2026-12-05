package com.aa.khalwa.feature.reflection

import androidx.lifecycle.viewModelScope
import com.aa.khalwa.core.audio.AudioRecorder
import com.aa.khalwa.core.audio.Transcriber
import com.aa.khalwa.core.mvi.MviViewModel
import com.aa.khalwa.data.BookCodes
import com.aa.khalwa.data.PlanRepository
import com.aa.khalwa.data.Stop
import com.aa.khalwa.data.UserRepository
import com.aa.khalwa.data.nowMillis
import com.aa.khalwa.data.todayLocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_SECONDS = 180

class ReflectionViewModel(
    private val stopId: String,
    private val plan: PlanRepository,
    private val user: UserRepository,
    private val recorder: AudioRecorder,
    private val transcriber: Transcriber,
) : MviViewModel<ReflectionState, ReflectionIntent, ReflectionEffect>(ReflectionState()) {

    private var stop: Stop? = null
    private var timer: Job? = null

    init { onIntent(ReflectionIntent.Load) }

    override fun handle(intent: ReflectionIntent) {
        when (intent) {
            ReflectionIntent.Load -> viewModelScope.launch {
                val s = try { plan.stopById(stopId) } catch (_: Exception) { null }
                stop = s
                if (s == null) setState { copy(loading = false, error = true) }
                else setState { copy(loading = false, error = false, ref = s.ref, title = s.title, prompts = s.prompts) }
            }
            ReflectionIntent.StartRecording -> startRecording()
            ReflectionIntent.StopRecording -> stopRecording()
            ReflectionIntent.MicDenied -> setState { copy(showMicDenied = true) }
            ReflectionIntent.DismissSheets ->
                setState { copy(showMicDenied = false, showRecordFailed = false, confirmDelete = false, showTranscribeFailed = false) }
            ReflectionIntent.AskDelete -> setState { copy(confirmDelete = true) }
            ReflectionIntent.ConfirmDelete -> {
                state.value.audioPath?.let { recorder.delete(it) }
                setState { copy(audioPath = null, rec = RecState.Idle, seconds = 0, confirmDelete = false) }
            }
            is ReflectionIntent.TextChanged -> setState { copy(text = intent.text) }
            ReflectionIntent.Save -> save()
        }
    }

    private fun startRecording() {
        if (state.value.rec == RecState.Recording) return
        val ok = recorder.start("refl-${nowMillis()}")
        if (!ok) {
            setState { copy(showRecordFailed = true) }
            return
        }
        setState { copy(rec = RecState.Recording, seconds = 0, audioPath = null) }
        timer = viewModelScope.launch {
            while (state.value.rec == RecState.Recording) {
                delay(1000)
                setState { copy(seconds = seconds + 1) }
                if (state.value.seconds >= MAX_SECONDS) { stopRecording(); break }
            }
        }
    }

    private fun stopRecording() {
        timer?.cancel()
        val path = recorder.stop()
        if (path == null) setState { copy(rec = RecState.Idle, seconds = 0, showRecordFailed = true) }
        else {
            setState { copy(rec = RecState.Recorded, audioPath = path, transcribing = true) }
            viewModelScope.launch {
                val text = try { withContext(Dispatchers.IO) { transcriber.transcribe(path) } } catch (_: Exception) { null }
                // Ignore a late result if the user deleted or re-recorded in the meantime.
                if (state.value.audioPath != path) return@launch
                if (text == null) setState { copy(transcribing = false, showTranscribeFailed = true) }
                else setState { copy(transcribing = false, text = if (this.text.isBlank()) text else this.text + "\n" + text) }
            }
        }
    }

    private fun save() {
        val s = stop ?: return
        if (state.value.saving) return
        if (state.value.rec == RecState.Recording) stopRecording()
        setState { copy(saving = true) }
        viewModelScope.launch {
            val st = state.value
            withContext(Dispatchers.IO) {
                val now = nowMillis()
                val text = st.text.trim().takeIf { it.isNotEmpty() }
                // Reflection is optional: a stop can be completed without recording or writing anything.
                if (st.audioPath != null || text != null) user.addReflection(now, s.ref, st.audioPath, text)
                user.markDay(todayLocalDate().toString(), BookCodes.idOf(s.book), s.chapter.toLong(), now)
                user.advancePlan(PlanRepository.planOfStopId(s.id), s.order)
            }
            com.aa.khalwa.core.analytics.Telemetry.log("reading_completed", mapOf("plan" to "mark", "reflection" to if (st.audioPath != null) "audio" else if (st.text.isNotBlank()) "text" else "none"))
            emit(ReflectionEffect.Done)
        }
    }

    override fun onCleared() {
        timer?.cancel()
        if (state.value.rec == RecState.Recording) recorder.cancel()
        super.onCleared()
    }
}
