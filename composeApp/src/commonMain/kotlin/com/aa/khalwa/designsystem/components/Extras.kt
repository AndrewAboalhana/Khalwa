package com.aa.khalwa.designsystem.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aa.khalwa.designsystem.theme.KhalwaTheme
import com.aa.khalwa.designsystem.theme.Radius
import com.aa.khalwa.designsystem.theme.Spacing

/** Screen C: soft pulsing placeholder while content loads. */
@Composable
fun SkeletonCard(height: Dp = 160.dp, modifier: Modifier = Modifier) {
    val alpha = rememberInfiniteTransition(label = "skeleton").animateFloat(
        initialValue = 0.45f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "alpha",
    )
    Box(
        modifier.fillMaxWidth().height(height).alpha(alpha.value)
            .background(KhalwaTheme.colors.surfaceSunken, Radius.lg),
    )
}

/** Screen Q: shown when a feature needs the internet and there is none. Reading never needs it. */
@Composable
fun OfflineBanner(modifier: Modifier = Modifier) {
    val c = KhalwaTheme.colors
    Box(modifier.fillMaxWidth().background(c.goldWash, Radius.md).padding(Spacing.s3)) {
        BasicText(
            "مفيش إنترنت دلوقتي. القراية شغّالة عادي.",
            style = KhalwaTheme.typography.bodyS.copy(color = c.goldInk),
        )
    }
}

@Composable
fun KhalwaSwitch(checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val c = KhalwaTheme.colors
    Box(
        modifier.width(52.dp).height(30.dp)
            .background(if (checked) c.brand else c.surfaceSunken, Radius.pill)
            .clickable { onChange(!checked) }.padding(3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(Modifier.size(24.dp).background(c.surface, CircleShape))
    }
}
