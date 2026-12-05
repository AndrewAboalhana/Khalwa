package com.aa.khalwa.feature.done

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aa.khalwa.core.mvi.UiEffect
import com.aa.khalwa.core.mvi.UiIntent
import com.aa.khalwa.core.mvi.UiState
import com.aa.khalwa.core.mvi.MviViewModel
import com.aa.khalwa.data.StreakCalculator
import com.aa.khalwa.data.UserRepository
import com.aa.khalwa.data.toArabicDigits
import com.aa.khalwa.data.todayLocalDate
import com.aa.khalwa.designsystem.components.*
import com.aa.khalwa.designsystem.theme.KhalwaTheme
import com.aa.khalwa.designsystem.theme.Spacing
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.compose.viewmodel.koinViewModel

data class DoneState(
    val loading: Boolean = true,
    val weekDone: Int = 0,
    val weekGoal: Int = 3,
    val totalGoalWeeks: Int = 0,
) : UiState

sealed interface DoneIntent : UiIntent { data object Load : DoneIntent }
sealed interface DoneEffect : UiEffect

class DoneViewModel(private val user: UserRepository) : MviViewModel<DoneState, DoneIntent, DoneEffect>(DoneState()) {
    init { onIntent(DoneIntent.Load) }

    override fun handle(intent: DoneIntent) {
        viewModelScope.launch {
            val today = todayLocalDate()
            val (done, goal, weeks) = withContext(Dispatchers.IO) {
                val days = user.completedDays()
                val g = user.weekGoal()
                Triple(StreakCalculator.weekDone(days, today), g, StreakCalculator.totalGoalWeeks(days, g, today))
            }
            setState { copy(loading = false, weekDone = done, weekGoal = goal, totalGoalWeeks = weeks) }
        }
    }
}

@Composable
fun DoneScreen(onBackToToday: () -> Unit, vm: DoneViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography
    Column(
        Modifier.fillMaxSize().padding(Spacing.s4),
        verticalArrangement = Arrangement.spacedBy(Spacing.s3),
    ) {
        Spacer(Modifier.height(Spacing.s6))
        HeroCard {
            BasicText("الوقفة تمّت", style = t.label.copy(color = c.onDeep))
            BasicText("كمّلت وقفة النهارده", style = t.titleL.copy(color = c.onDeep))
            BasicText("اللي قريته النهارده بيفضل معاك.", style = t.bodyS.copy(color = c.onDeep))
        }
        if (!state.loading) {
            BentoCard {
                BasicText("أسبوعك", style = t.label.copy(color = c.inkMuted))
                WeekStreak(done = state.weekDone, goal = state.weekGoal)
                val line = if (state.weekDone >= state.weekGoal) "هدف الأسبوع تمّ. ربنا يبارك."
                else "${state.weekDone.toArabicDigits()} من ${state.weekGoal.toArabicDigits()} الأسبوع ده."
                BasicText(line, style = t.body.copy(color = c.ink))
            }
            if (state.totalGoalWeeks > 0) {
                BentoCard {
                    BasicText("أسابيع حققت فيها هدفك", style = t.label.copy(color = c.inkMuted))
                    BasicText(state.totalGoalWeeks.toArabicDigits(), style = t.titleL.copy(color = c.goldInk))
                }
            }
        }
        Spacer(Modifier.weight(1f))
        KhalwaButton("رجوع للنهارده", onBackToToday, kind = ButtonKind.Gold)
        Spacer(Modifier.height(Spacing.s2))
    }
}
