package com.aa.khalwa.feature.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aa.khalwa.designsystem.theme.KhalwaTheme

/** Screen A: the first thing on screen while the app wakes up. */
@Composable
fun SplashScreen() {
    val c = KhalwaTheme.colors
    Box(Modifier.fillMaxSize().background(c.brandDeep), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BasicText("خلوة", style = KhalwaTheme.typography.heroNumber.copy(color = c.onDeep))
            BasicText("وقفة هادية كل يوم", style = KhalwaTheme.typography.body.copy(color = c.gold))
        }
    }
}
