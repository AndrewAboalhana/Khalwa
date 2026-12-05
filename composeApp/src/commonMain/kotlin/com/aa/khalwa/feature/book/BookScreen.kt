package com.aa.khalwa.feature.book

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.aa.khalwa.core.mvi.MviViewModel
import com.aa.khalwa.core.mvi.UiEffect
import com.aa.khalwa.core.mvi.UiIntent
import com.aa.khalwa.core.mvi.UiState
import com.aa.khalwa.data.BibleRepository
import com.aa.khalwa.data.toArabicDigits
import com.aa.khalwa.designsystem.components.*
import com.aa.khalwa.designsystem.theme.KhalwaTheme
import com.aa.khalwa.designsystem.theme.Radius
import com.aa.khalwa.designsystem.theme.Spacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.compose.viewmodel.koinViewModel

data class BookItem(val id: Long, val name: String, val chapters: Int, val isNewTestament: Boolean)

data class BookState(
    val loading: Boolean = true,
    val error: Boolean = false,
    val books: List<BookItem> = emptyList(),
    val showNew: Boolean = true,
) : UiState

sealed interface BookIntent : UiIntent {
    data object Load : BookIntent
    data class ShowTestament(val newTestament: Boolean) : BookIntent
}
sealed interface BookEffect : UiEffect

class BookViewModel(private val bible: BibleRepository) : MviViewModel<BookState, BookIntent, BookEffect>(BookState()) {
    init { onIntent(BookIntent.Load) }

    override fun handle(intent: BookIntent) {
        when (intent) {
            BookIntent.Load -> viewModelScope.launch {
                try {
                    val items = withContext(Dispatchers.IO) {
                        bible.books().map { BookItem(it.id, it.name_ar, it.chapters.toInt(), it.testament == "NT") }
                    }
                    setState { copy(loading = false, error = false, books = items) }
                } catch (_: Exception) {
                    setState { copy(loading = false, error = true) }
                }
            }
            is BookIntent.ShowTestament -> setState { copy(showNew = intent.newTestament) }
        }
    }
}

/** Screen K: the whole Bible, book by book. */
@Composable
fun BookScreen(onOpenBook: (Long) -> Unit, onSearch: () -> Unit, vm: BookViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography
    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.s4)) {
        Spacer(Modifier.height(Spacing.s6))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BasicText("الكتاب", style = t.titleL.copy(color = c.ink), modifier = Modifier.weight(1f))
            BasicText("بحث", style = t.label.copy(color = c.brand), modifier = Modifier.clickable(onClick = onSearch).padding(Spacing.s2))
        }
        Spacer(Modifier.height(Spacing.s3))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s2)) {
            TestamentChip("العهد الجديد", state.showNew) { vm.onIntent(BookIntent.ShowTestament(true)) }
            TestamentChip("العهد القديم", !state.showNew) { vm.onIntent(BookIntent.ShowTestament(false)) }
        }
        Spacer(Modifier.height(Spacing.s3))
        when {
            state.loading -> SkeletonCard(160.dp)
            state.error -> BentoCard {
                BasicText("حصلت مشكلة. مفيش حاجة ضاعت.", style = t.body.copy(color = c.ink))
                KhalwaButton("جرّب تاني", { vm.onIntent(BookIntent.Load) })
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(Spacing.s2),
            ) {
                items(state.books.filter { it.isNewTestament == state.showNew }, key = { it.id }) { b ->
                    Row(
                        Modifier.fillMaxWidth().background(c.surface, Radius.md).clickable { onOpenBook(b.id) }
                            .padding(horizontal = Spacing.s4, vertical = Spacing.s3),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BasicText(b.name, style = t.body.copy(color = c.ink), modifier = Modifier.weight(1f))
                        BasicText("${b.chapters.toArabicDigits()} إصحاح", style = t.bodyS.copy(color = c.inkMuted))
                    }
                }
            }
        }
    }
}

@Composable
private fun TestamentChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val c = KhalwaTheme.colors
    Box(
        Modifier.background(if (selected) c.brand else c.surfaceSunken, Radius.pill).clickable(onClick = onClick)
            .padding(horizontal = Spacing.s4, vertical = Spacing.s2),
    ) {
        BasicText(label, style = KhalwaTheme.typography.label.copy(color = if (selected) c.onBrand else c.inkMuted))
    }
}

/** Screen L: choose a chapter of one book. */
@Composable
fun ChapterPickerScreen(bookId: Long, onBack: () -> Unit, onOpenChapter: (Long, Int) -> Unit, vm: BookViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography
    val book = state.books.firstOrNull { it.id == bookId }
    Column(Modifier.fillMaxSize().background(c.bg).padding(horizontal = Spacing.s4)) {
        Row(Modifier.fillMaxWidth().padding(vertical = Spacing.s3)) {
            BasicText("رجوع", style = t.label.copy(color = c.brand), modifier = Modifier.clickable(onClick = onBack).padding(Spacing.s2))
        }
        if (book == null) {
            BentoCard(Modifier.height(120.dp)) {}
        } else {
            BasicText(book.name, style = t.titleL.copy(color = c.ink))
            BasicText("اختار الإصحاح", style = t.bodyS.copy(color = c.inkMuted))
            Spacer(Modifier.height(Spacing.s3))
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                contentPadding = PaddingValues(bottom = Spacing.s6),
                horizontalArrangement = Arrangement.spacedBy(Spacing.s2),
                verticalArrangement = Arrangement.spacedBy(Spacing.s2),
            ) {
                gridItems((1..book.chapters).toList()) { n ->
                    Box(
                        Modifier.fillMaxWidth().height(56.dp).background(c.surface, Radius.sm)
                            .clickable { onOpenChapter(book.id, n) },
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText(n.toArabicDigits(), style = t.body.copy(color = c.ink, textAlign = TextAlign.Center))
                    }
                }
            }
        }
    }
}
