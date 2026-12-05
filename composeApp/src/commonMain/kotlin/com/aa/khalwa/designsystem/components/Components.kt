package com.aa.khalwa.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ColorFilter
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.graphics.Color
import com.aa.khalwa.designsystem.theme.KhalwaTheme
import com.aa.khalwa.designsystem.theme.Radius
import com.aa.khalwa.designsystem.theme.Spacing

enum class ButtonKind { Primary, Gold, Outline }

@Composable
fun KhalwaButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, kind: ButtonKind = ButtonKind.Primary) {
    val c = KhalwaTheme.colors
    val (bg, fg) = when (kind) {
        ButtonKind.Primary -> c.brand to c.onBrand
        ButtonKind.Gold -> c.gold to c.onGold
        ButtonKind.Outline -> Color.Transparent to c.brand
    }
    Box(
        modifier = modifier.fillMaxWidth().height(if (kind == ButtonKind.Outline) 48.dp else 56.dp)
            .background(bg, Radius.md).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(text, style = KhalwaTheme.typography.body.copy(color = fg, textAlign = TextAlign.Center))
    }
}

/** The deep slab: today's stop. Text on it is cream. */
@Composable
fun HeroCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier.fillMaxWidth().background(KhalwaTheme.colors.brandDeep, Radius.lg).padding(Spacing.s5),
        verticalArrangement = Arrangement.spacedBy(Spacing.s2),
        content = content,
    )
}

@Composable
fun BentoCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val c = KhalwaTheme.colors
    Column(
        modifier = modifier.shadow(8.dp, Radius.lg, clip = false, ambientColor = c.ink.copy(alpha = .1f), spotColor = c.ink.copy(alpha = .1f))
            .background(c.surface, Radius.lg).border(BorderStroke(1.dp, c.line), Radius.lg).padding(Spacing.s4),
        verticalArrangement = Arrangement.spacedBy(Spacing.s2),
        content = content,
    )
}

/** Weekly goal dots. Missed days are never red: empty slots just stay sunken. */
@Composable
fun WeekStreak(done: Int, goal: Int, modifier: Modifier = Modifier) {
    val c = KhalwaTheme.colors
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(Spacing.s2)) {
        repeat(goal) { i ->
            Box(Modifier.size(18.dp).background(if (i < done) c.gold else c.surfaceSunken, CircleShape))
        }
    }
}

data class TabItem(val key: String, val label: String, val icon: DrawableResource? = null)

@Composable
fun GlassTabBar(items: List<TabItem>, selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val c = KhalwaTheme.colors
    Row(
        modifier = modifier.fillMaxWidth().height(68.dp)
            .shadow(8.dp, Radius.pill, clip = false, ambientColor = c.ink.copy(alpha = .1f), spotColor = c.ink.copy(alpha = .1f))
            .background(c.surface.copy(alpha = .9f), Radius.pill).border(BorderStroke(1.dp, c.line), Radius.pill)
            .padding(horizontal = Spacing.s2),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { t ->
            val on = t.key == selected
            Box(
                Modifier.background(if (on) c.brand else Color.Transparent, Radius.pill)
                    .clickable { onSelect(t.key) }.padding(horizontal = Spacing.s3, vertical = Spacing.s3),
                contentAlignment = Alignment.Center,
            ) {
                val fg = if (on) c.onBrand else c.inkMuted
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.s2)) {
                    if (t.icon != null) Image(painterResource(t.icon), null, Modifier.size(20.dp), colorFilter = ColorFilter.tint(fg))
                    BasicText(t.label, style = KhalwaTheme.typography.label.copy(color = fg), softWrap = false, maxLines = 1)
                }
            }
        }
    }
}
