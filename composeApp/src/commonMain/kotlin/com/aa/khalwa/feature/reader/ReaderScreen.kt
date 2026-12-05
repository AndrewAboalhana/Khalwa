package com.aa.khalwa.feature.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aa.khalwa.core.platform.rememberCopyText
import com.aa.khalwa.core.platform.rememberShareText
import com.aa.khalwa.data.toArabicDigits
import com.aa.khalwa.designsystem.components.*
import com.aa.khalwa.designsystem.theme.KhalwaTheme
import com.aa.khalwa.designsystem.theme.Radius
import com.aa.khalwa.designsystem.theme.Spacing
import com.aa.khalwa.navigation.ReaderRoute
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun ReaderScreen(route: ReaderRoute, onBack: () -> Unit, onFinish: (String) -> Unit) {
    val vm: ReaderViewModel = koinViewModel(parameters = { parametersOf(route) })
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        vm.effects.collect { if (it is ReaderEffect.OpenReflection) onFinish(it.stopId) }
    }
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography

    Box(Modifier.fillMaxSize().background(c.bg)) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = Spacing.s4, vertical = Spacing.s3),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText("رجوع", style = t.label.copy(color = c.brand), modifier = Modifier.clickable(onClick = onBack).padding(Spacing.s2))
                Spacer(Modifier.weight(1f))
                BasicText(
                    "حجم الخط", style = t.label.copy(color = c.brand),
                    modifier = Modifier.clickable { vm.onIntent(ReaderIntent.ShowFontSheet(true)) }.padding(Spacing.s2),
                )
            }
            when {
                state.loading -> Box(Modifier.fillMaxSize().padding(Spacing.s4)) { SkeletonCard(240.dp) }
                state.error -> Column(Modifier.padding(Spacing.s4), verticalArrangement = Arrangement.spacedBy(Spacing.s3)) {
                    BentoCard {
                        BasicText("مقدرناش نفتح النص. مفيش حاجة ضاعت.", style = t.body.copy(color = c.ink))
                        KhalwaButton("جرّب تاني", { vm.onIntent(ReaderIntent.Load) })
                    }
                }
                else -> {
                    key(state.chapter) {
                    val listState = rememberLazyListState()
                    LaunchedEffect(state.verses.size) {
                        if (route.verse > 0 && state.chapter == route.chapter) {
                            val idx = state.verses.indexOfFirst { it.n == route.verse }
                            if (idx >= 0) listState.scrollToItem(idx + 1) // +1: header item
                        }
                    }
                    LazyColumn(
                        Modifier.weight(1f).fillMaxWidth(),
                        state = listState,
                        contentPadding = PaddingValues(horizontal = Spacing.s4, vertical = Spacing.s2),
                        verticalArrangement = Arrangement.spacedBy(Spacing.s2),
                    ) {
                        item {
                            BasicText(state.ref, style = t.label.copy(color = c.goldInk))
                            Spacer(Modifier.height(Spacing.s1))
                            BasicText(state.title, style = t.titleL.copy(color = c.ink))
                            if (state.context.isNotEmpty()) {
                                Spacer(Modifier.height(Spacing.s3))
                                BentoCard { BasicText(state.context, style = t.bodyS.copy(color = c.inkMuted)) }
                            }
                            Spacer(Modifier.height(Spacing.s3))
                        }
                        items(state.verses, key = { it.n }) { v ->
                            VerseRow(v, state.fontSize) { vm.onIntent(ReaderIntent.SelectVerse(v.n)) }
                        }
                        item { Spacer(Modifier.height(Spacing.s5)) }
                    } }
                    if (!state.isStop && state.chapterCount > 1) {
                        Row(Modifier.padding(Spacing.s4), horizontalArrangement = Arrangement.spacedBy(Spacing.s3)) {
                            if (state.chapter > 1) Box(Modifier.weight(1f)) {
                                KhalwaButton("السابق", { vm.onIntent(ReaderIntent.GoToChapter(state.chapter - 1)) }, kind = ButtonKind.Outline)
                            }
                            if (state.chapter < state.chapterCount) Box(Modifier.weight(1f)) {
                                KhalwaButton("التالي", { vm.onIntent(ReaderIntent.GoToChapter(state.chapter + 1)) })
                            }
                        }
                    }
                    if (state.isStop) {
                        Box(Modifier.padding(Spacing.s4)) {
                            KhalwaButton("كمّلت القراية", { vm.onIntent(ReaderIntent.Finish) }, kind = ButtonKind.Gold)
                        }
                    }
                }
            }
        }

        if (state.showFontSheet) {
            KhalwaSheet(onDismiss = { vm.onIntent(ReaderIntent.ShowFontSheet(false)) }) {
                FontSheetContent(state.fontSize) { vm.onIntent(ReaderIntent.SetFont(it)) }
            }
        }
        val selected = state.selectedVerse?.let { n -> state.verses.firstOrNull { it.n == n } }
        if (selected != null) {
            KhalwaSheet(onDismiss = { vm.onIntent(ReaderIntent.SelectVerse(null)) }) {
                VerseActionsContent(
                    verse = selected, bookName = state.bookName, chapter = state.chapter,
                    onToggleHighlight = { vm.onIntent(ReaderIntent.ToggleHighlight(selected.n)) },
                    onSaveNote = { vm.onIntent(ReaderIntent.SaveNote(selected.n, it)) },
                    onClose = { vm.onIntent(ReaderIntent.SelectVerse(null)) },
                )
            }
        }
    }
}

@Composable
private fun VerseRow(v: VerseUi, fontSize: Float, onClick: () -> Unit) {
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography
    val text = buildAnnotatedString {
        withStyle(SpanStyle(color = c.goldInk, fontSize = (fontSize * 0.6f).sp)) { append(v.n.toArabicDigits()) }
        append("  ")
        append(v.text)
    }
    Column(
        Modifier.fillMaxWidth()
            .background(if (v.highlighted) c.goldWash else androidx.compose.ui.graphics.Color.Transparent, Radius.sm)
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.s2, vertical = Spacing.s1),
    ) {
        BasicText(text, style = t.verse(fontSize).copy(color = c.ink))
        if (!v.note.isNullOrBlank()) {
            Spacer(Modifier.height(Spacing.s1))
            BasicText("ملاحظتي: ${v.note}", style = t.bodyS.copy(color = c.inkMuted))
        }
    }
}

@Composable
private fun FontSheetContent(size: Float, onChange: (Float) -> Unit) {
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography
    BasicText("حجم الخط", style = t.titleM.copy(color = c.ink))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.s3)) {
        Box(Modifier.weight(1f)) { KhalwaButton("أصغر", { onChange(size - 2f) }, kind = ButtonKind.Outline) }
        BasicText(size.toInt().toArabicDigits(), style = t.titleM.copy(color = c.ink, textAlign = TextAlign.Center))
        Box(Modifier.weight(1f)) { KhalwaButton("أكبر", { onChange(size + 2f) }, kind = ButtonKind.Outline) }
    }
    BentoCard {
        BasicText("فِي ٱلْبَدْءِ كَانَ ٱلْكَلِمَةُ", style = t.verse(size).copy(color = c.ink))
    }
}

@Composable
private fun VerseActionsContent(
    verse: VerseUi, bookName: String, chapter: Int,
    onToggleHighlight: () -> Unit, onSaveNote: (String) -> Unit, onClose: () -> Unit,
) {
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography
    val copy = rememberCopyText()
    val share = rememberShareText()
    val citation = "${verse.text}\n— $bookName ${chapter.toArabicDigits()}: ${verse.n.toArabicDigits()}"
    var note by remember(verse.n) { mutableStateOf(verse.note ?: "") }

    BasicText("$bookName ${chapter.toArabicDigits()}: ${verse.n.toArabicDigits()}", style = t.titleM.copy(color = c.ink))
    KhalwaButton(if (verse.highlighted) "شيل التظليل" else "ظلّل الآية", onToggleHighlight, kind = ButtonKind.Outline)
    BentoCard {
        BasicText("ملاحظتي", style = t.label.copy(color = c.inkMuted))
        BasicTextField(
            value = note, onValueChange = { note = it },
            textStyle = t.body.copy(color = c.ink),
            cursorBrush = SolidColor(c.brand),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        )
        KhalwaButton("احفظ الملاحظة", { onSaveNote(note); onClose() }, kind = ButtonKind.Primary)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s3)) {
        Box(Modifier.weight(1f)) { KhalwaButton("انسخ", { copy(citation); onClose() }, kind = ButtonKind.Outline) }
        Box(Modifier.weight(1f)) { KhalwaButton("شارك", { share(citation); onClose() }, kind = ButtonKind.Outline) }
    }
}
