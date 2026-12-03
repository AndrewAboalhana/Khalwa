package com.aa.khalwa.feature.placeholder

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.aa.khalwa.designsystem.theme.KhalwaTheme

@Composable
fun PlaceholderScreen(title: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        BasicText(title, style = KhalwaTheme.typography.titleL.copy(color = KhalwaTheme.colors.ink))
    }
}
