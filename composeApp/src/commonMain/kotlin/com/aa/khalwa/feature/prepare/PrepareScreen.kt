package com.aa.khalwa.feature.prepare

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aa.khalwa.designsystem.theme.KhalwaTheme

@Composable
fun PrepareScreen() {
    Box(
        Modifier.fillMaxSize().background(KhalwaTheme.colors.bg).safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BasicText(
                "خلوة",
                style = KhalwaTheme.typography.titleL.copy(color = KhalwaTheme.colors.brand),
            )
            BasicText(
                "بنجهّز الكتاب...",
                style = KhalwaTheme.typography.body.copy(color = KhalwaTheme.colors.inkMuted),
            )
        }
    }
}
