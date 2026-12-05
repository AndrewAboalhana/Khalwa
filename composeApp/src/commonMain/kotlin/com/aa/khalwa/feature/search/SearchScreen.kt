package com.aa.khalwa.feature.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.aa.khalwa.core.mvi.MviViewModel
import com.aa.khalwa.core.mvi.UiEffect
import com.aa.khalwa.core.mvi.UiIntent
import com.aa.khalwa.core.mvi.UiState
import com.aa.khalwa.data.BibleRepository
import com.aa.khalwa.data.normalizeArabic
import com.aa.khalwa.data.toArabicDigits
import com.aa.khalwa.designsystem.components.*
import com.aa.khalwa.designsystem.theme.KhalwaTheme
import com.aa.khalwa.designsystem.theme.Radius
import com.aa.khalwa.designsystem.theme.Spacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.compose.viewmodel.koinViewModel

data class SearchHit(val bookId: Long, val bookName: String, val chapter: Int, val verse: Int, val text: String)

data class SearchState(
    val query: String = "",
    val searching: Boolean = false,
    val error: Boolean = false,
    val hits: List<SearchHit> = emptyList(),
    val searched: Boolean = false,
) : UiState

sealed interface SearchIntent : UiIntent {
    data class QueryChanged(val query: String) : SearchIntent
}
sealed interface SearchEffect : UiEffect

class SearchViewModel(private val bible: BibleRepository) : MviViewModel<SearchState, SearchIntent, SearchEffect>(SearchState()) {
    private var job: Job? = null
    private var names: Map<Long, String> = emptyMap()

    override fun handle(intent: SearchIntent) {
        when (intent) {
            is SearchIntent.QueryChanged -> {
                setState { copy(query = intent.query, error = false) }
                job?.cancel()
                // Two letters or fewer matches too much to be useful.
                if (normalizeArabic(intent.query.trim()).length < 3) {
                    setState { copy(hits = emptyList(), searching = false, searched = false) }
                    return
                }
                job = viewModelScope.launch {
                    delay(250)
                    setState { copy(searching = true) }
                    try {
                        val hits = withContext(Dispatchers.IO) {
                            if (names.isEmpty()) names = bible.books().associate { it.id to it.name_ar }
                            bible.search(intent.query).map {
                                SearchHit(it.book_id, names[it.book_id] ?: "", it.chapter.toInt(), it.verse.toInt(), it.text)
                            }
                        }
                        setState { copy(hits = hits, searching = false, searched = true) }
                    } catch (_: Exception) {
                        setState { copy(searching = false, error = true) }
                    }
                }
            }
        }
    }
}

/** Screen P: search the whole Bible. Diacritics and alef/yeh variants are ignored. */
@Composable
fun SearchScreen(onBack: () -> Unit, onOpenVerse: (SearchHit) -> Unit, vm: SearchViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography
    Column(Modifier.fillMaxSize().background(c.bg).padding(horizontal = Spacing.s4)) {
        Row(Modifier.fillMaxWidth().padding(vertical = Spacing.s3)) {
            BasicText("رجوع", style = t.label.copy(color = c.brand), modifier = Modifier.clickable(onClick = onBack).padding(Spacing.s2))
        }
        BasicText("البحث", style = t.titleL.copy(color = c.ink))
        Spacer(Modifier.height(Spacing.s3))
        Box(Modifier.fillMaxWidth().background(c.surface, Radius.md).padding(horizontal = Spacing.s4, vertical = Spacing.s3)) {
            if (state.query.isEmpty()) BasicText("اكتب كلمة أو جملة", style = t.body.copy(color = c.inkMuted))
            BasicTextField(
                value = state.query, onValueChange = { vm.onIntent(SearchIntent.QueryChanged(it)) },
                textStyle = t.body.copy(color = c.ink), cursorBrush = SolidColor(c.brand), singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(Spacing.s3))
        when {
            state.error -> BentoCard { BasicText("حصلت مشكلة في البحث. جرّب تاني.", style = t.body.copy(color = c.ink)) }
            state.searching -> SkeletonCard(120.dp)
            state.searched && state.hits.isEmpty() -> BentoCard {
                BasicText("مفيش نتايج", style = t.titleM.copy(color = c.ink))
                BasicText("جرّب كلمة تانية أو أقصر.", style = t.body.copy(color = c.inkMuted))
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(bottom = Spacing.s6),
                verticalArrangement = Arrangement.spacedBy(Spacing.s2),
            ) {
                if (state.hits.isNotEmpty()) item {
                    BasicText(
                        if (state.hits.size >= 100) "أول ${100.toArabicDigits()} نتيجة" else "${state.hits.size.toArabicDigits()} نتيجة",
                        style = t.label.copy(color = c.inkMuted),
                    )
                }
                items(state.hits, key = { "${it.bookId}-${it.chapter}-${it.verse}" }) { h ->
                    Column(
                        Modifier.fillMaxWidth().background(c.surface, Radius.md).clickable { onOpenVerse(h) }.padding(Spacing.s4),
                        verticalArrangement = Arrangement.spacedBy(Spacing.s1),
                    ) {
                        BasicText("${h.bookName} ${h.chapter.toArabicDigits()}: ${h.verse.toArabicDigits()}", style = t.label.copy(color = c.goldInk))
                        BasicText(h.text, style = t.verse(20f).copy(color = c.ink), maxLines = 3)
                    }
                }
            }
        }
    }
}
