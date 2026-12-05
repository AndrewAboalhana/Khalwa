package com.aa.khalwa.feature.journey

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.aa.khalwa.core.mvi.MviViewModel
import com.aa.khalwa.core.mvi.UiEffect
import com.aa.khalwa.core.mvi.UiIntent
import com.aa.khalwa.core.mvi.UiState
import androidx.compose.foundation.clickable
import com.aa.khalwa.data.BibleRepository
import com.aa.khalwa.data.StreakCalculator
import com.aa.khalwa.data.UserRepository
import com.aa.khalwa.data.formatDate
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

data class ReflectionItem(val id: Long, val ref: String, val date: String, val text: String, val audioPath: String?)
data class NoteItem(val bookId: Long, val chapter: Int, val verse: Int, val ref: String, val note: String)

data class JourneyState(
    val loading: Boolean = true,
    val error: Boolean = false,
    val totalDays: Int = 0,
    val weekDone: Int = 0,
    val weekGoal: Int = 3,
    val totalGoalWeeks: Int = 0,
    val daysAway: Int = 0,
    val reflections: List<ReflectionItem> = emptyList(),
    val notes: List<NoteItem> = emptyList(),
) : UiState {
    val isEmpty: Boolean get() = totalDays == 0 && reflections.isEmpty()
}

sealed interface JourneyIntent : UiIntent { data object Load : JourneyIntent }
sealed interface JourneyEffect : UiEffect

class JourneyViewModel(private val user: UserRepository, private val bible: BibleRepository) : MviViewModel<JourneyState, JourneyIntent, JourneyEffect>(JourneyState()) {
    init { onIntent(JourneyIntent.Load) }

    override fun handle(intent: JourneyIntent) {
        viewModelScope.launch {
            try {
                val today = todayLocalDate()
                val next = withContext(Dispatchers.IO) {
                    val days = user.completedDays()
                    val goal = user.weekGoal()
                    JourneyState(
                        loading = false,
                        totalDays = days.size,
                        weekDone = StreakCalculator.weekDone(days, today),
                        weekGoal = goal,
                        totalGoalWeeks = StreakCalculator.totalGoalWeeks(days, goal, today),
                        daysAway = user.daysSinceLastReading(today) ?: 0,
                        reflections = user.reflections().map {
                            ReflectionItem(
                                id = it.id, ref = it.ref, date = formatDate(it.created_at),
                                text = it.text ?: "", audioPath = it.audio_path,
                            )
                        },
                        notes = user.notes().map {
                            val book = bible.bookName(it.book_id)
                            NoteItem(it.book_id, it.chapter.toInt(), it.verse.toInt(), "$book ${it.chapter.toInt().toArabicDigits()}: ${it.verse.toInt().toArabicDigits()}", it.note ?: "")
                        },
                    )
                }
                setState { next }
            } catch (_: Exception) {
                setState { copy(loading = false, error = true) }
            }
        }
    }
}

@Composable
fun JourneyScreen(onStartToday: () -> Unit, onOpenVerse: (bookId: Long, chapter: Int, verse: Int) -> Unit, vm: JourneyViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(Unit) {
        vm.onIntent(JourneyIntent.Load)
        onPauseOrDispose {}
    }
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = Spacing.s4, end = Spacing.s4, top = Spacing.s6, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(Spacing.s3),
    ) {
        item { BasicText("رحلتي", style = t.titleL.copy(color = c.ink)) }
        when {
            state.loading -> item { SkeletonCard(160.dp) }
            state.error -> item {
                BentoCard {
                    BasicText("حصلت مشكلة. مفيش حاجة ضاعت.", style = t.body.copy(color = c.ink))
                    KhalwaButton("جرّب تاني", { vm.onIntent(JourneyIntent.Load) })
                }
            }
            state.isEmpty -> item {
                // Screen G: empty journey
                BentoCard {
                    BasicText("رحلتك لسه في أولها", style = t.titleM.copy(color = c.ink))
                    BasicText("أول وقفة هتبدأ الرحلة. خدها على مهلك.", style = t.body.copy(color = c.inkMuted))
                    KhalwaButton("ابدأ وقفة النهارده", onStartToday, kind = ButtonKind.Gold)
                }
            }
            else -> {
                if (state.daysAway >= 7) item { WelcomeBackCard(state.totalGoalWeeks) }
                item {
                    HeroCard {
                        BasicText("أسابيع حققت فيها هدفك", style = t.label.copy(color = c.onDeep))
                        BasicText(state.totalGoalWeeks.toArabicDigits(), style = t.heroNumber.copy(color = c.onDeep))
                        BasicText("${state.totalDays.toArabicDigits()} وقفة اتقرأت كلها", style = t.bodyS.copy(color = c.onDeep))
                    }
                }
                item {
                    BentoCard {
                        BasicText("أسبوعك", style = t.label.copy(color = c.inkMuted))
                        WeekStreak(done = state.weekDone, goal = state.weekGoal)
                    }
                }
                if (state.reflections.isNotEmpty()) {
                    item { BasicText("تأملاتي", style = t.titleM.copy(color = c.ink)) }
                    items(state.reflections, key = { it.id }) { r ->
                        BentoCard {
                            BasicText("${r.ref} · ${r.date}", style = t.label.copy(color = c.goldInk))
                            if (r.text.isNotEmpty()) BasicText(r.text, style = t.body.copy(color = c.ink))
                            r.audioPath?.let { PlayButton(it) }
                        }
                    }
                }
                if (state.notes.isNotEmpty()) {
                    item { BasicText("ملاحظاتي على الآيات", style = t.titleM.copy(color = c.ink)) }
                    items(state.notes.size, key = { "n$it" }) { i ->
                        val n = state.notes[i]
                        BentoCard(Modifier.clickable { onOpenVerse(n.bookId, n.chapter, n.verse) }) {
                            BasicText(n.ref, style = t.label.copy(color = c.goldInk))
                            BasicText(n.note, style = t.body.copy(color = c.ink))
                        }
                    }
                }
            }
        }
    }
}

/** Screen H: shown after a long absence. Never blames. */
@Composable
fun WelcomeBackCard(totalGoalWeeks: Int, modifier: Modifier = Modifier) {
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography
    BentoCard(modifier) {
        BasicText("رجعت. حلو.", style = t.titleM.copy(color = c.ink))
        BasicText(
            if (totalGoalWeeks > 0) "أسابيعك اللي حققتها (${totalGoalWeeks.toArabicDigits()}) كلها لسه معاك. كمّل من حيث وقفت."
            else "كمّل من حيث وقفت. مفيش حاجة ضاعت.",
            style = t.body.copy(color = c.inkMuted),
        )
    }
}
