package com.aa.khalwa.feature.today

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aa.khalwa.feature.journey.WelcomeBackCard
import com.aa.khalwa.designsystem.components.*
import com.aa.khalwa.designsystem.theme.KhalwaTheme
import com.aa.khalwa.designsystem.theme.Spacing
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TodayScreen(onOpenReader: (String) -> Unit, onOpenSettings: () -> Unit, vm: TodayViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        vm.effects.collect { if (it is TodayEffect.OpenReader) onOpenReader(it.stopId) }
    }
    LifecycleResumeEffect(Unit) {
        vm.onIntent(TodayIntent.Refresh)
        onPauseOrDispose {}
    }
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography
    Column(Modifier.fillMaxSize().padding(Spacing.s4), verticalArrangement = Arrangement.spacedBy(Spacing.s3)) {
        Spacer(Modifier.height(Spacing.s6))
        Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            BasicText("النهارده", style = t.titleL.copy(color = c.ink), modifier = Modifier.weight(1f))
            BasicText(
                "إعدادات", style = t.label.copy(color = c.brand),
                modifier = Modifier.clickable(onClick = onOpenSettings).padding(Spacing.s2),
            )
        }
        when {
            state.loading -> SkeletonCard(180.dp)
            state.error -> BentoCard {
                BasicText("حصلت مشكلة. مفيش حاجة ضاعت.", style = t.body.copy(color = c.ink))
                KhalwaButton("جرّب تاني", { vm.onIntent(TodayIntent.Load) })
            }
            else -> {
                if (state.daysAway >= 7 && !state.todayDone) WelcomeBackCard(state.totalGoalWeeks)
                HeroCard {
                    BasicText(if (state.todayDone) "وقفة النهارده تمّت" else "وقفة النهارده", style = t.label.copy(color = c.onDeep))
                    BasicText(state.stopRef, style = t.titleL.copy(color = c.onDeep))
                    BasicText("${state.stopTitle} . ${state.minutes} دقايق", style = t.bodyS.copy(color = c.onDeep))
                }
                BentoCard {
                    BasicText("أسبوعك", style = t.label.copy(color = c.inkMuted))
                    WeekStreak(done = state.weekDone, goal = state.weekGoal)
                }
                if (state.todayDone) KhalwaButton("اقرأها تاني", { vm.onIntent(TodayIntent.StartStop) }, kind = ButtonKind.Outline)
                else KhalwaButton("ابدأ الوقفة", { vm.onIntent(TodayIntent.StartStop) }, kind = ButtonKind.Gold)
            }
        }
    }
}
