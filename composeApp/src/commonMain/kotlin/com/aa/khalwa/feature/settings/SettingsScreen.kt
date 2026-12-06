package com.aa.khalwa.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.aa.khalwa.core.audio.AudioRecorder
import com.aa.khalwa.core.mvi.MviViewModel
import com.aa.khalwa.core.mvi.UiEffect
import com.aa.khalwa.core.mvi.UiIntent
import com.aa.khalwa.core.mvi.UiState
import com.aa.khalwa.core.notifications.ReminderScheduler
import com.aa.khalwa.core.notifications.rememberNotificationPermission
import com.aa.khalwa.core.platform.rememberOpenAppSettings
import com.aa.khalwa.data.ReadingPlans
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

data class SettingsState(
    val loading: Boolean = true,
    val goal: Int = 3,
    val fontSize: Float = 24f,
    val reminderEnabled: Boolean = false,
    val hour: Int = 21,
    val minute: Int = 0,
    val notificationsBlocked: Boolean = false,
    val confirmWipe: Boolean = false,
    val planMode: String = "mark",
    val analytics: Boolean = true,
) : UiState

sealed interface SettingsIntent : UiIntent {
    data object Load : SettingsIntent
    data class SetGoal(val goal: Int) : SettingsIntent
    data class SetFont(val size: Float) : SettingsIntent
    data class SetReminder(val enabled: Boolean) : SettingsIntent
    data class SetTime(val hour: Int, val minute: Int) : SettingsIntent
    data object NotificationsDenied : SettingsIntent
    data class SetTheme(val mode: String) : SettingsIntent
    data class SetPlan(val mode: String) : SettingsIntent
    data class SetAnalytics(val on: Boolean) : SettingsIntent
    data object AskWipe : SettingsIntent
    data object DismissWipe : SettingsIntent
    data object ConfirmWipe : SettingsIntent
}

sealed interface SettingsEffect : UiEffect { data object Wiped : SettingsEffect }

class SettingsViewModel(
    private val user: UserRepository,
    private val scheduler: ReminderScheduler,
    private val recorder: AudioRecorder,
) : MviViewModel<SettingsState, SettingsIntent, SettingsEffect>(SettingsState()) {
    init { onIntent(SettingsIntent.Load) }

    override fun handle(intent: SettingsIntent) {
        when (intent) {
            SettingsIntent.Load -> viewModelScope.launch {
                val s = withContext(Dispatchers.IO) {
                    SettingsState(
                        loading = false, goal = user.weekGoal(), fontSize = user.fontSize(),
                        planMode = user.planMode(), analytics = user.analyticsEnabled(), reminderEnabled = user.reminderEnabled(), hour = user.reminderHour(), minute = user.reminderMinute(),
                    )
                }
                setState { s }
            }
            is SettingsIntent.SetGoal -> {
                setState { copy(goal = intent.goal) }
                io { user.setWeekGoal(intent.goal) }
            }
            is SettingsIntent.SetFont -> {
                val v = intent.size.coerceIn(18f, 36f)
                setState { copy(fontSize = v) }
                io { user.setFontSize(v) }
            }
            is SettingsIntent.SetReminder -> {
                setState { copy(reminderEnabled = intent.enabled, notificationsBlocked = false) }
                val s = state.value
                io { user.saveReminder(intent.enabled, s.hour, s.minute) }
                if (intent.enabled) scheduler.schedule(s.hour, s.minute) else scheduler.cancel()
            }
            is SettingsIntent.SetTime -> {
                setState { copy(hour = intent.hour, minute = intent.minute) }
                val s = state.value
                io { user.saveReminder(s.reminderEnabled, intent.hour, intent.minute) }
                if (s.reminderEnabled) scheduler.schedule(intent.hour, intent.minute)
            }
            SettingsIntent.NotificationsDenied -> setState { copy(reminderEnabled = false, notificationsBlocked = true) }
            is SettingsIntent.SetAnalytics -> {
                setState { copy(analytics = intent.on) }
                com.aa.khalwa.core.analytics.Telemetry.enabled = intent.on
                io { user.setAnalyticsEnabled(intent.on) }
            }
            is SettingsIntent.SetPlan -> {
                com.aa.khalwa.core.analytics.Telemetry.log("plan_changed", mapOf("plan" to intent.mode))
                setState { copy(planMode = intent.mode) }
                io { user.setPlanMode(intent.mode) }
            }
            is SettingsIntent.SetTheme -> io { user.setThemeMode(intent.mode) }
            SettingsIntent.AskWipe -> setState { copy(confirmWipe = true) }
            SettingsIntent.DismissWipe -> setState { copy(confirmWipe = false) }
            SettingsIntent.ConfirmWipe -> viewModelScope.launch {
                withContext(Dispatchers.IO) { user.wipeAll().forEach { recorder.delete(it) } }
                scheduler.cancel()
                emit(SettingsEffect.Wiped)
            }
        }
    }

    private fun io(block: () -> Unit) { viewModelScope.launch(Dispatchers.IO) { block() } }
}

@Composable
fun SettingsScreen(
    onBack: () -> Unit, onOpenJourney: () -> Unit, onWiped: () -> Unit,
    themeMode: String, onThemeChanged: (String) -> Unit,
    vm: SettingsViewModel = koinViewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.effects.collect { if (it is SettingsEffect.Wiped) onWiped() } }
    val permission = rememberNotificationPermission { granted ->
        vm.onIntent(if (granted) SettingsIntent.SetReminder(true) else SettingsIntent.NotificationsDenied)
    }
    val openSettings = rememberOpenAppSettings()
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography

    Box(Modifier.fillMaxSize().background(c.bg)) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.s4, vertical = Spacing.s3)) {
                BasicText("رجوع", style = t.label.copy(color = c.brand), modifier = Modifier.clickable(onClick = onBack).padding(Spacing.s2))
            }
            if (state.loading) {
                Box(Modifier.padding(Spacing.s4)) { SkeletonCard() }
            } else Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Spacing.s4),
                verticalArrangement = Arrangement.spacedBy(Spacing.s3),
            ) {
                BasicText("الإعدادات", style = t.titleL.copy(color = c.ink))

                BentoCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BasicText("إحصائيات مجهولة", style = t.body.copy(color = c.ink), modifier = Modifier.weight(1f))
                        KhalwaSwitch(state.analytics, onChange = { vm.onIntent(SettingsIntent.SetAnalytics(it)) })
                    }
                    BasicText("بتساعدنا نعرف إيه بيتستخدم. بنبعت عدّادات بسيطة ومعرّف مجهول للتطبيق، ومن غير نصوص ولا تسجيلات.", style = t.bodyS.copy(color = c.inkMuted))
                }

                BentoCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BasicText("التذكير اليومي", style = t.body.copy(color = c.ink), modifier = Modifier.weight(1f))
                        KhalwaSwitch(state.reminderEnabled, onChange = { on ->
                            if (on) permission.request() else vm.onIntent(SettingsIntent.SetReminder(false))
                        })
                    }
                    if (state.reminderEnabled) {
                        ReminderTimePicker(state.hour, state.minute, onChange = { h, m -> vm.onIntent(SettingsIntent.SetTime(h, m)) })
                    }
                    if (state.notificationsBlocked) {
                        BasicText("الإشعارات مقفولة من إعدادات الموبايل.", style = t.bodyS.copy(color = c.inkMuted))
                        KhalwaButton("افتح الإعدادات", openSettings, kind = ButtonKind.Outline)
                    }
                }

                BentoCard {
                    BasicText("قراءة النهارده", style = t.label.copy(color = c.inkMuted))
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.s2)) {
                        ReadingPlans.forEach { plan ->
                            val on = state.planMode == plan.id
                            Column(
                                Modifier.fillMaxWidth()
                                    .background(if (on) c.brand else c.surfaceSunken, Radius.md)
                                    .clickable { vm.onIntent(SettingsIntent.SetPlan(plan.id)) }
                                    .padding(horizontal = Spacing.s4, vertical = Spacing.s3),
                            ) {
                                BasicText(plan.title, style = t.label.copy(color = if (on) c.onBrand else c.ink))
                                BasicText(plan.subtitle, style = t.bodyS.copy(color = if (on) c.onBrand else c.inkMuted))
                            }
                        }
                    }
                    BasicText("تقدّمك في كل خطة بيتحفظ لوحده. تقدر ترجع لأي خطة وتكمل من حيث وقفت.", style = t.bodyS.copy(color = c.inkMuted))
                }

                BentoCard {
                    BasicText("المظهر", style = t.label.copy(color = c.inkMuted))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s2)) {
                        listOf("system" to "تلقائي", "light" to "فاتح", "dark" to "داكن").forEach { (mode, label) ->
                            val on = themeMode == mode
                            Box(
                                Modifier.background(if (on) c.brand else c.surfaceSunken, Radius.pill)
                                    .clickable { vm.onIntent(SettingsIntent.SetTheme(mode)); onThemeChanged(mode) }
                                    .padding(horizontal = Spacing.s4, vertical = Spacing.s3),
                            ) {
                                BasicText(label, style = t.label.copy(color = if (on) c.onBrand else c.inkMuted))
                            }
                        }
                    }
                }

                BentoCard {
                    BasicText("هدفك في الأسبوع", style = t.label.copy(color = c.inkMuted))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s2)) {
                        listOf(2, 3, 4).forEach { g ->
                            val on = state.goal == g
                            Box(
                                Modifier.background(if (on) c.brand else c.surfaceSunken, Radius.pill)
                                    .clickable { vm.onIntent(SettingsIntent.SetGoal(g)) }
                                    .padding(horizontal = Spacing.s4, vertical = Spacing.s3),
                            ) {
                                BasicText("${g.toArabicDigits()} أيام", style = t.label.copy(color = if (on) c.onBrand else c.inkMuted))
                            }
                        }
                    }
                }

                BentoCard {
                    BasicText("حجم الخط", style = t.label.copy(color = c.inkMuted))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.s3)) {
                        Box(Modifier.weight(1f)) { KhalwaButton("أصغر", { vm.onIntent(SettingsIntent.SetFont(state.fontSize - 2f)) }, kind = ButtonKind.Outline) }
                        BasicText(state.fontSize.toInt().toArabicDigits(), style = t.titleM.copy(color = c.ink, textAlign = TextAlign.Center))
                        Box(Modifier.weight(1f)) { KhalwaButton("أكبر", { vm.onIntent(SettingsIntent.SetFont(state.fontSize + 2f)) }, kind = ButtonKind.Outline) }
                    }
                    BasicText("فِي ٱلْبَدْءِ كَانَ ٱلْكَلِمَةُ", style = t.verse(state.fontSize).copy(color = c.ink))
                }

                KhalwaButton("تأملاتي", onOpenJourney, kind = ButtonKind.Outline)

                BentoCard {
                    BasicText("عن خلوة", style = t.label.copy(color = c.inkMuted))
                    BasicText("خلوة ٠.١.٠", style = t.body.copy(color = c.ink))
                    BasicText("نص الكتاب المقدس: ترجمة فان دايك (ملكية عامة). كل بياناتك على موبايلك بس.", style = t.bodyS.copy(color = c.inkMuted))
                }

                KhalwaButton("امسح كل بياناتي", { vm.onIntent(SettingsIntent.AskWipe) }, kind = ButtonKind.Outline)
                Spacer(Modifier.height(Spacing.s6))
            }
        }
        if (state.confirmWipe) {
            KhalwaSheet(onDismiss = { vm.onIntent(SettingsIntent.DismissWipe) }) {
                BasicText("تمسح كل بياناتك؟", style = t.titleM.copy(color = c.ink))
                BasicText("هيتمسح تقدمك وتأملاتك وملاحظاتك وتسجيلاتك من الموبايل. مش هينفع نرجّعهم.", style = t.body.copy(color = c.inkMuted))
                KhalwaButton("امسح كل حاجة", { vm.onIntent(SettingsIntent.ConfirmWipe) })
                KhalwaButton("خليهم", { vm.onIntent(SettingsIntent.DismissWipe) }, kind = ButtonKind.Outline)
            }
        }
    }
}
