package com.aa.khalwa.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.aa.khalwa.designsystem.theme.KhalwaTheme
import com.aa.khalwa.designsystem.theme.Spacing

/** Bottom sheet drawn as an overlay inside the screen. Tap the scrim to dismiss. */
@Composable
fun KhalwaSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val c = KhalwaTheme.colors
    val scrimSource = remember { MutableInteractionSource() }
    val sheetSource = remember { MutableInteractionSource() }
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f))
                .clickable(interactionSource = scrimSource, indication = null, onClick = onDismiss),
        )
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(c.surface, RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                .clickable(interactionSource = sheetSource, indication = null, onClick = {})
                .navigationBarsPadding()
                .padding(Spacing.s4),
            verticalArrangement = Arrangement.spacedBy(Spacing.s3),
            content = content,
        )
    }
}
