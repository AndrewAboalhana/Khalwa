package com.aa.khalwa.feature.reader

import com.aa.khalwa.core.mvi.UiEffect
import com.aa.khalwa.core.mvi.UiIntent
import com.aa.khalwa.core.mvi.UiState

data class VerseUi(
    val n: Int,
    val text: String,
    val highlighted: Boolean = false,
    val note: String? = null,
)

data class ReaderState(
    val loading: Boolean = true,
    val error: Boolean = false,
    val title: String = "",
    val ref: String = "",
    val context: String = "",
    val stopId: String = "",
    val verses: List<VerseUi> = emptyList(),
    val fontSize: Float = 24f,
    val showFontSheet: Boolean = false,
    val selectedVerse: Int? = null,
    val bookName: String = "",
    val chapter: Int = 0,
    val chapterCount: Int = 0,
) : UiState {
    val isStop: Boolean get() = stopId.isNotEmpty()
}

sealed interface ReaderIntent : UiIntent {
    data object Load : ReaderIntent
    data class SetFont(val size: Float) : ReaderIntent
    data class ShowFontSheet(val show: Boolean) : ReaderIntent
    data class SelectVerse(val n: Int?) : ReaderIntent
    data class ToggleHighlight(val n: Int) : ReaderIntent
    data class SaveNote(val n: Int, val note: String) : ReaderIntent
    data object Finish : ReaderIntent
    data class GoToChapter(val chapter: Int) : ReaderIntent
}

sealed interface ReaderEffect : UiEffect {
    data class OpenReflection(val stopId: String) : ReaderEffect
}
