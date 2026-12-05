package com.aa.khalwa.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.aa.khalwa.core.mvi.MviViewModel
import com.aa.khalwa.core.mvi.UiEffect
import com.aa.khalwa.core.mvi.UiIntent
import com.aa.khalwa.core.mvi.UiState
import com.aa.khalwa.core.notifications.ReminderScheduler
import com.aa.khalwa.core.notifications.rememberNotificationPermission
import com.aa.khalwa.data.UserRepository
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

enum class OnboardingStep { Welcome, Reminder, Permission }

data class OnboardingState(
    val step: OnboardingStep = OnboardingStep.Welcome,
    val goal: Int = 3,
    val hour: Int = 21,
    val minute: Int = 0,
    val saving: Boolean = false,
) : UiState

sealed interface OnboardingIntent : UiIntent {
    data class SetGoal(val goal: Int) : OnboardingIntent
    data class SetTime(val hour: Int, val minute: Int) : OnboardingIntent
    data object Next : OnboardingIntent
    data object Back : OnboardingIntent
    /** Finish onboarding; [enableReminder] is true only after the user granted permission. */
    data class Finish(val enableReminder: Boolean) : OnboardingIntent
}

sealed interface OnboardingEffect : UiEffect { data object Done : OnboardingEffect }

class OnboardingViewModel(
    private val user: UserRepository,
    private val scheduler: ReminderScheduler,
) : MviViewModel<OnboardingState, OnboardingIntent, OnboardingEffect>(OnboardingState()) {

    override fun handle(intent: OnboardingIntent) {
        when (intent) {
            is OnboardingIntent.SetGoal -> setState { copy(goal = intent.goal) }
            is OnboardingIntent.SetTime -> setState { copy(hour = intent.hour, minute = intent.minute) }
            OnboardingIntent.Next -> setState {
                copy(step = if (step == OnboardingStep.Welcome) OnboardingStep.Reminder else OnboardingStep.Permission)
            }
            OnboardingIntent.Back -> setState {
                copy(step = if (step == OnboardingStep.Permission) OnboardingStep.Reminder else OnboardingStep.Welcome)
            }
            is OnboardingIntent.Finish -> {
                if (state.value.saving) return
                setState { copy(saving = true) }
                viewModelScope.launch {
                    val s = state.value
                    withContext(Dispatchers.IO) {
                        user.setWeekGoal(s.goal)
                        user.saveReminder(intent.enableReminder, s.hour, s.minute)
                        user.putSetting("onboarded", "1")
                    }
                    com.aa.khalwa.core.analytics.Telemetry.log("onboarding_done", mapOf("goal" to s.goal.toString(), "reminder" to intent.enableReminder.toString()))
                    if (intent.enableReminder) scheduler.schedule(s.hour, s.minute) else scheduler.cancel()
                    emit(OnboardingEffect.Done)
                }
            }
        }
    }
}

@Composable
fun OnboardingScreen(onDone: () -> Unit, vm: OnboardingViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.effects.collect { if (it is OnboardingEffect.Done) onDone() } }
    val permission = rememberNotificationPermission { granted -> vm.onIntent(OnboardingIntent.Finish(granted)) }
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography

    Column(
        Modifier.fillMaxSize().background(c.bg).safeDrawingPadding().padding(Spacing.s4),
        verticalArrangement = Arrangement.spacedBy(Spacing.s3),
    ) {
        Spacer(Modifier.height(Spacing.s6))
        when (state.step) {
            OnboardingStep.Welcome -> {
                // Screen 1
                BasicText("أهلاً بيك في خلوة", style = t.titleL.copy(color = c.ink))
                BasicText("كل يوم وقفة قصيرة مع كلمة ربنا. على مهلك، من غير ضغط.", style = t.body.copy(color = c.inkMuted))
                Spacer(Modifier.height(Spacing.s3))
                BentoCard {
                    BasicText("هدفك في الأسبوع", style = t.label.copy(color = c.inkMuted))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s2)) {
                        listOf(2, 3, 4).forEach { g ->
                            val on = state.goal == g
                            Box(
                                Modifier.background(if (on) c.brand else c.surfaceSunken, Radius.pill)
                                    .clickable { vm.onIntent(OnboardingIntent.SetGoal(g)) }
                                    .padding(horizontal = Spacing.s4, vertical = Spacing.s3),
                            ) {
                                BasicText("${g.toArabicDigits()} أيام", style = t.label.copy(color = if (on) c.onBrand else c.inkMuted))
                            }
                        }
                    }
                    BasicText("لو فاتك يوم، مفيش مشكلة. الأسابيع اللي حققتها بتفضل معاك.", style = t.bodyS.copy(color = c.inkMuted))
                }
                Spacer(Modifier.weight(1f))
                KhalwaButton("كمّل", { vm.onIntent(OnboardingIntent.Next) }, kind = ButtonKind.Gold)
            }
            OnboardingStep.Reminder -> {
                // Screen I
                BasicText("تحب نفكّرك امتى؟", style = t.titleL.copy(color = c.ink))
                BasicText("تذكير واحد بس في اليوم، بهدوء.", style = t.body.copy(color = c.inkMuted))
                Spacer(Modifier.height(Spacing.s3))
                BentoCard {
                    ReminderTimePicker(state.hour, state.minute, onChange = { h, m -> vm.onIntent(OnboardingIntent.SetTime(h, m)) })
                }
                Spacer(Modifier.weight(1f))
                KhalwaButton("كمّل", { vm.onIntent(OnboardingIntent.Next) }, kind = ButtonKind.Gold)
                KhalwaButton("من غير تذكير", { vm.onIntent(OnboardingIntent.Finish(false)) }, kind = ButtonKind.Outline)
                KhalwaButton("رجوع", { vm.onIntent(OnboardingIntent.Back) }, kind = ButtonKind.Outline)
            }
            OnboardingStep.Permission -> {
                // Screen J
                BasicText("محتاجين إذن الإشعارات", style = t.titleL.copy(color = c.ink))
                BasicText(
                    "عشان نبعتلك التذكير اليومي. إشعار واحد بس، ومفيش رسايل تانية.",
                    style = t.body.copy(color = c.inkMuted),
                )
                Spacer(Modifier.weight(1f))
                KhalwaButton("اسمح بالإشعارات", { permission.request() }, kind = ButtonKind.Gold)
                KhalwaButton("مش دلوقتي", { vm.onIntent(OnboardingIntent.Finish(false)) }, kind = ButtonKind.Outline)
                KhalwaButton("رجوع", { vm.onIntent(OnboardingIntent.Back) }, kind = ButtonKind.Outline)
            }
        }
    }
}
