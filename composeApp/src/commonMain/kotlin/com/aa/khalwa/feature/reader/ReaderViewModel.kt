package com.aa.khalwa.feature.reader

import androidx.lifecycle.viewModelScope
import com.aa.khalwa.core.mvi.MviViewModel
import com.aa.khalwa.data.BibleRepository
import com.aa.khalwa.data.BookCodes
import com.aa.khalwa.data.PlanRepository
import com.aa.khalwa.data.UserRepository
import com.aa.khalwa.navigation.ReaderRoute
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ReaderViewModel(
    private val route: ReaderRoute,
    private val bible: BibleRepository,
    private val plan: PlanRepository,
    private val user: UserRepository,
) : MviViewModel<ReaderState, ReaderIntent, ReaderEffect>(ReaderState()) {

    private var bookId = 0L
    private var chapter = 0
    private var chapterOverride: Int? = null

    init { onIntent(ReaderIntent.Load) }

    override fun handle(intent: ReaderIntent) {
        when (intent) {
            ReaderIntent.Load -> load()
            is ReaderIntent.SetFont -> {
                val size = intent.size.coerceIn(18f, 36f)
                setState { copy(fontSize = size) }
                viewModelScope.launch(Dispatchers.IO) { user.setFontSize(size) }
            }
            is ReaderIntent.ShowFontSheet -> setState { copy(showFontSheet = intent.show) }
            is ReaderIntent.SelectVerse -> setState { copy(selectedVerse = intent.n) }
            is ReaderIntent.ToggleHighlight -> updateMark(intent.n) { it.copy(highlighted = !it.highlighted) }
            is ReaderIntent.SaveNote -> updateMark(intent.n) { it.copy(note = intent.note.takeIf { n -> n.isNotBlank() }) }
            is ReaderIntent.GoToChapter -> { chapterOverride = intent.chapter; load() }
            ReaderIntent.Finish -> emit(ReaderEffect.OpenReflection(state.value.stopId))
        }
    }

    private fun load() = viewModelScope.launch {
        setState { copy(loading = true, error = false) }
        try {
            val stop = if (route.stopId.isNotEmpty()) plan.stopById(route.stopId) else null
            bookId = stop?.let { BookCodes.idOf(it.book) } ?: route.bookId
            chapter = stop?.chapter ?: chapterOverride ?: route.chapter
            val from = stop?.verseStart ?: 1
            val to = stop?.verseEnd ?: Int.MAX_VALUE
            val data = withContext(Dispatchers.IO) {
                val rows = bible.chapter(bookId, chapter.toLong()).filter { it.verse.toInt() in from..to }
                val marks = user.marks(bookId, chapter.toLong()).associateBy { it.verse.toInt() }
                Triple(rows, marks, Triple(bible.bookName(bookId), user.fontSize(), bible.books().firstOrNull { it.id == bookId }?.chapters?.toInt() ?: 0))
            }
            val (rows, marks, extra) = data
            if (rows.isEmpty()) {
                setState { copy(loading = false, error = true) }
                return@launch
            }
            val (name, font, chapterCount) = extra
            // Locals: inside setState{} a bare `chapter` would resolve to the state field, not this ViewModel.
            val ch = chapter
            setState {
                copy(
                    loading = false,
                    stopId = stop?.id ?: "",
                    title = stop?.title ?: "$name $ch",
                    ref = stop?.ref ?: "$name $ch",
                    context = stop?.context ?: "",
                    bookName = name,
                    chapter = ch,
                    chapterCount = chapterCount,
                    fontSize = font,
                    verses = rows.map {
                        val m = marks[it.verse.toInt()]
                        VerseUi(it.verse.toInt(), it.text, m?.highlighted == 1L, m?.note)
                    },
                )
            }
        } catch (_: Exception) {
            setState { copy(loading = false, error = true) }
        }
    }

    private fun updateMark(n: Int, change: (VerseUi) -> VerseUi) {
        val current = state.value.verses.firstOrNull { it.n == n } ?: return
        val next = change(current)
        setState { copy(verses = verses.map { if (it.n == n) next else it }) }
        viewModelScope.launch(Dispatchers.IO) {
            user.saveMark(bookId, chapter.toLong(), n.toLong(), next.highlighted, next.note)
        }
    }
}
