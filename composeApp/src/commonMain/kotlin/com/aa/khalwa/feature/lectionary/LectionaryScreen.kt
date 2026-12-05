package com.aa.khalwa.feature.lectionary

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.aa.khalwa.core.mvi.MviViewModel
import com.aa.khalwa.core.mvi.UiEffect
import com.aa.khalwa.core.mvi.UiIntent
import com.aa.khalwa.core.mvi.UiState
import com.aa.khalwa.data.UserRepository
import com.aa.khalwa.data.katameros.KReading
import com.aa.khalwa.data.katameros.KatamerosRepository
import com.aa.khalwa.data.katameros.KatamerosResponse
import com.aa.khalwa.data.katameros.stripHtml
import com.aa.khalwa.data.nowMillis
import com.aa.khalwa.data.todayLocalDate
import com.aa.khalwa.data.toArabicDigits
import com.aa.khalwa.designsystem.components.*
import com.aa.khalwa.designsystem.theme.KhalwaTheme
import com.aa.khalwa.designsystem.theme.Spacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.compose.viewmodel.koinViewModel

data class LectionaryState(
    val loading: Boolean = true,
    val error: Boolean = false,
    val data: KatamerosResponse? = null,
    val saving: Boolean = false,
) : UiState

sealed interface LectionaryIntent : UiIntent {
    data object Load : LectionaryIntent
    data object Finish : LectionaryIntent
}
sealed interface LectionaryEffect : UiEffect { data object Done : LectionaryEffect }

class LectionaryViewModel(
    private val repo: KatamerosRepository,
    private val user: UserRepository,
) : MviViewModel<LectionaryState, LectionaryIntent, LectionaryEffect>(LectionaryState()) {
    init { onIntent(LectionaryIntent.Load) }

    override fun handle(intent: LectionaryIntent) {
        when (intent) {
            LectionaryIntent.Load -> viewModelScope.launch {
                setState { copy(loading = true, error = false) }
                try {
                    val d = withContext(Dispatchers.IO) { repo.readings(todayLocalDate()) }
                    setState { copy(loading = false, data = d) }
                } catch (_: Exception) {
                    setState { copy(loading = false, error = true) }
                }
            }
            LectionaryIntent.Finish -> {
                val data = state.value.data ?: return
                if (state.value.saving) return
                setState { copy(saving = true) }
                viewModelScope.launch {
                    // Record the first Gospel passage of the day (book ids 40-43), else the first passage.
                    val passages = data.sections.flatMap { it.subSections }.flatMap { it.readings }.flatMap { it.passages.orEmpty() }
                    val p = passages.firstOrNull { it.bookId in 40..43 } ?: passages.firstOrNull()
                    withContext(Dispatchers.IO) {
                        user.markDayDone(todayLocalDate().toString(), (p?.bookId ?: 0).toLong(), (p?.chapter ?: 0).toLong(), nowMillis())
                    }
                    com.aa.khalwa.core.analytics.Telemetry.log("reading_completed", mapOf("plan" to "church"))
                    emit(LectionaryEffect.Done)
                }
            }
        }
    }
}

/** Today's church readings (Katameros). Reading never needs the network once the day is cached. */
@Composable
fun LectionaryScreen(onBack: () -> Unit, onDone: () -> Unit, vm: LectionaryViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.effects.collect { if (it is LectionaryEffect.Done) onDone() } }
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography
    Column(Modifier.fillMaxSize().background(c.bg)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.s4, vertical = Spacing.s3)) {
            BasicText("رجوع", style = t.label.copy(color = c.brand), modifier = Modifier.clickable(onClick = onBack).padding(Spacing.s2))
        }
        when {
            state.loading -> Box(Modifier.padding(Spacing.s4)) { SkeletonCard(240.dp) }
            state.error || state.data == null -> Column(Modifier.padding(Spacing.s4), verticalArrangement = Arrangement.spacedBy(Spacing.s3)) {
                OfflineBanner()
                BentoCard {
                    BasicText("مقدرناش نجيب قراءات النهارده", style = t.titleM.copy(color = c.ink))
                    BasicText("محتاجة إنترنت أول مرة في اليوم. القراءات اللي فتحتها قبل كده بتفضل معاك.", style = t.body.copy(color = c.inkMuted))
                    KhalwaButton("جرّب تاني", { vm.onIntent(LectionaryIntent.Load) })
                }
            }
            else -> {
                val data = state.data!!
                LazyColumn(
                    Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = Spacing.s4, vertical = Spacing.s2),
                    verticalArrangement = Arrangement.spacedBy(Spacing.s3),
                ) {
                    item {
                        BasicText("قراءات النهارده", style = t.titleL.copy(color = c.ink))
                        data.copticDate?.let { BasicText("التاريخ القبطي: $it", style = t.bodyS.copy(color = c.inkMuted)) }
                    }
                    // Keys are positional: the API reuses ids across sections, which crashed LazyColumn.
                    var n = 0
                    for (section in data.sections) {
                        item(key = "h${n++}") { BasicText(section.title, style = t.titleM.copy(color = c.goldInk)) }
                        for (sub in section.subSections) for (reading in sub.readings) {
                            item(key = "r${n++}") { ReadingCard(sub.title, reading) }
                        }
                    }
                    item { Spacer(Modifier.height(Spacing.s2)) }
                }
                Box(Modifier.padding(Spacing.s4)) {
                    KhalwaButton("كمّلت القراية", { vm.onIntent(LectionaryIntent.Finish) }, kind = ButtonKind.Gold)
                }
            }
        }
    }
}

@Composable
private fun ReadingCard(subTitle: String?, reading: KReading) {
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography
    BentoCard {
        val title = reading.title ?: subTitle
        if (!title.isNullOrBlank()) BasicText(title, style = t.label.copy(color = c.inkMuted))
        reading.introduction?.takeIf { it.isNotBlank() }?.let { BasicText(it, style = t.bodyS.copy(color = c.inkMuted)) }
        reading.passages?.forEach { p ->
            val label = listOfNotNull(p.bookTranslation, p.ref).joinToString(" ")
            if (label.isNotBlank()) BasicText(label, style = t.label.copy(color = c.goldInk))
            val text = p.verses.joinToString(" ") { "${it.number.toArabicDigits()} ${it.text}" }
            BasicText(text, style = t.verse(22f).copy(color = c.ink))
        }
        reading.html?.let { BasicText(stripHtml(it), style = t.body.copy(color = c.ink)) }
        reading.conclusion?.takeIf { it.isNotBlank() }?.let { BasicText(it, style = t.bodyS.copy(color = c.inkMuted)) }
    }
}
