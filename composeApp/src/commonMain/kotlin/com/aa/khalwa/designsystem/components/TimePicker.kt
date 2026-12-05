package com.aa.khalwa.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.aa.khalwa.data.formatTime
import com.aa.khalwa.designsystem.theme.KhalwaTheme
import com.aa.khalwa.designsystem.theme.Radius
import com.aa.khalwa.designsystem.theme.Spacing

/** Reminder time: quick presets plus 30-minute steps. Minutes are always 00 or 30. */
@Composable
fun ReminderTimePicker(hour: Int, minute: Int, onChange: (Int, Int) -> Unit, modifier: Modifier = Modifier) {
    val c = KhalwaTheme.colors
    val t = KhalwaTheme.typography
    fun step(deltaMinutes: Int) {
        val total = ((hour * 60 + minute + deltaMinutes) % (24 * 60) + 24 * 60) % (24 * 60)
        onChange(total / 60, total % 60)
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.s3)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.s3)) {
            Box(Modifier.weight(1f)) { KhalwaButton("أبكر", { step(-30) }, kind = ButtonKind.Outline) }
            BasicText(formatTime(hour, minute), style = t.titleL.copy(color = c.ink, textAlign = TextAlign.Center))
            Box(Modifier.weight(1f)) { KhalwaButton("أتأخر", { step(30) }, kind = ButtonKind.Outline) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s2)) {
            listOf(6 to 0, 8 to 0, 13 to 0, 21 to 0).forEach { (h, m) ->
                val on = h == hour && m == minute
                Box(
                    Modifier.background(if (on) c.brand else c.surfaceSunken, Radius.pill).clickable { onChange(h, m) }
                        .padding(horizontal = Spacing.s3, vertical = Spacing.s2),
                ) {
                    BasicText(formatTime(h, m), style = t.label.copy(color = if (on) c.onBrand else c.inkMuted))
                }
            }
        }
    }
}
