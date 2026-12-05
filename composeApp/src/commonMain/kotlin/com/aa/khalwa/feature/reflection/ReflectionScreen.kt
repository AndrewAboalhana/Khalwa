package com.aa.khalwa.feature.reflection

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aa.khalwa.core.audio.rememberMicPermission
import com.aa.khalwa.core.platform.rememberOpenAppSettings
import com.aa.khalwa.data.toArabicDigits
import com.aa.khalwa.designsystem.components.*
import com.aa.khalwa.designsystem.theme.KhalwaTheme
import com.aa.khalwa.designsystem.theme.Spacing
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private fun clock(seconds: Int): String =
    "${(seconds / 60).toArabicDigits()}:${(seconds % 60).toString().padStart(2, '0').map { '٠' + (it - '0') }.joinToString("")}"

@Composable
fun ReflectionScreen(stopId: String, onBack: () -> Unit, onDone: () -> Unit) {
    val vm: ReflectionViewModel = koinViewModel(parameters = { parametersOf(stopId) })
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.effects.collect { if (it is ReflectionEffect.Done) onDone() } }

    val perm = rememberMicPermission { granted ->
        vm.onIntent(if (granted) ReflectionIntent.StartRecording else ReflectionIntent.MicDenied)
    }
    val openSettings = rememberOpenAppSettings()
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography

    Box(Modifier.fillMaxSize().background(c.bg)) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.s4, vertical = Spacing.s3)) {
                BasicText("رجوع", style = t.label.copy(color = c.brand), modifier = Modifier.clickable(onClick = onBack).padding(Spacing.s2))
            }
            when {
                state.loading -> Box(Modifier.padding(Spacing.s4)) { SkeletonCard(200.dp) }
                state.error -> Box(Modifier.padding(Spacing.s4)) {
                    BentoCard {
                        BasicText("حصلت مشكلة. مفيش حاجة ضاعت.", style = t.body.copy(color = c.ink))
                        KhalwaButton("جرّب تاني", { vm.onIntent(ReflectionIntent.Load) })
                    }
                }
                else -> Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Spacing.s4),
                    verticalArrangement = Arrangement.spacedBy(Spacing.s3),
                ) {
                    BasicText("وقفة تأمّل", style = t.label.copy(color = c.goldInk))
                    BasicText(state.title, style = t.titleL.copy(color = c.ink))
                    BasicText(state.ref, style = t.bodyS.copy(color = c.inkMuted))
                    state.prompts?.let { p ->
                        PromptCard("أصلّي", p.pray)
                        PromptCard("أطبّق", p.apply)
                        PromptCard("لاحظت", p.notice)
                    }
                    RecorderCard(
                        state = state,
                        onStart = { if (perm.isGranted()) vm.onIntent(ReflectionIntent.StartRecording) else perm.request() },
                        onStop = { vm.onIntent(ReflectionIntent.StopRecording) },
                        onDelete = { vm.onIntent(ReflectionIntent.AskDelete) },
                    )
                    BentoCard {
                        BasicText("أو اكتب هنا", style = t.label.copy(color = c.inkMuted))
                        BasicTextField(
                            value = state.text, onValueChange = { vm.onIntent(ReflectionIntent.TextChanged(it)) },
                            textStyle = t.body.copy(color = c.ink), cursorBrush = SolidColor(c.brand),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 96.dp),
                        )
                    }
                    Spacer(Modifier.height(Spacing.s2))
                }
            }
            if (!state.loading && !state.error) {
                Box(Modifier.padding(Spacing.s4)) {
                    KhalwaButton("خلّصت", { vm.onIntent(ReflectionIntent.Save) }, kind = ButtonKind.Gold)
                }
            }
        }

        if (state.showMicDenied) {
            KhalwaSheet(onDismiss = { vm.onIntent(ReflectionIntent.DismissSheets) }) {
                BasicText("محتاجين إذن الميكروفون", style = t.titleM.copy(color = c.ink))
                BasicText(
                    "عشان نسجّل صوتك. التسجيل بيتحفظ على موبايلك بس. تقدر تكتب بدل ما تسجّل.",
                    style = t.body.copy(color = c.inkMuted),
                )
                KhalwaButton("افتح الإعدادات", { openSettings(); vm.onIntent(ReflectionIntent.DismissSheets) })
                KhalwaButton("هكتب بدل كده", { vm.onIntent(ReflectionIntent.DismissSheets) }, kind = ButtonKind.Outline)
            }
        }
        if (state.showRecordFailed) {
            KhalwaSheet(onDismiss = { vm.onIntent(ReflectionIntent.DismissSheets) }) {
                BasicText("مقدرناش نسجّل", style = t.titleM.copy(color = c.ink))
                BasicText("مفيش حاجة ضاعت. تقدر تكتب تأملك هنا بدل التسجيل.", style = t.body.copy(color = c.inkMuted))
                KhalwaButton("تمام", { vm.onIntent(ReflectionIntent.DismissSheets) })
            }
        }
        if (state.showTranscribeFailed) {
            KhalwaSheet(onDismiss = { vm.onIntent(ReflectionIntent.DismissSheets) }) {
                BasicText("مقدرناش نحوّله لكلام", style = t.titleM.copy(color = c.ink))
                BasicText("التسجيل محفوظ عندك. تقدر تكتب تأملك بنفسك لو حبيت.", style = t.body.copy(color = c.inkMuted))
                KhalwaButton("تمام", { vm.onIntent(ReflectionIntent.DismissSheets) })
            }
        }
        if (state.confirmDelete) {
            KhalwaSheet(onDismiss = { vm.onIntent(ReflectionIntent.DismissSheets) }) {
                BasicText("تمسح التسجيل؟", style = t.titleM.copy(color = c.ink))
                BasicText("التسجيل ده هيتمسح من موبايلك.", style = t.body.copy(color = c.inkMuted))
                KhalwaButton("امسح", { vm.onIntent(ReflectionIntent.ConfirmDelete) })
                KhalwaButton("خليه", { vm.onIntent(ReflectionIntent.DismissSheets) }, kind = ButtonKind.Outline)
            }
        }
    }
}

@Composable
private fun PromptCard(label: String, text: String) {
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography
    BentoCard {
        BasicText(label, style = t.label.copy(color = c.goldInk))
        BasicText(text, style = t.body.copy(color = c.ink))
    }
}

@Composable
private fun RecorderCard(state: ReflectionState, onStart: () -> Unit, onStop: () -> Unit, onDelete: () -> Unit) {
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography
    BentoCard {
        when (state.rec) {
            RecState.Idle -> {
                BasicText("سجّل بصوتك", style = t.label.copy(color = c.inkMuted))
                KhalwaButton("ابدأ التسجيل", onStart)
            }
            RecState.Recording -> {
                BasicText("بيسجّل… ${clock(state.seconds)}", style = t.body.copy(color = c.ink))
                KhalwaButton("وقّف", onStop)
            }
            RecState.Recorded -> {
                BasicText("اتسجّل ${clock(state.seconds)}", style = t.body.copy(color = c.growth))
                state.audioPath?.let { PlayButton(it) }
                KhalwaButton("امسح التسجيل", onDelete, kind = ButtonKind.Outline)
            }
        }
    }
}
