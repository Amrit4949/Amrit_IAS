package com.amrit.jaago.ui.kit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Lets a list run out into the ground behind the navigation. */
@Composable
fun BoxScope.BottomFade(ground: () -> Color, height: Dp = 128.dp) {
    Canvas(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(height)) {
        val g = ground()
        drawRect(Brush.verticalGradient(0f to g.copy(alpha = 0f), .5f to g.copy(alpha = .9f), 1f to g))
    }
}

/** Hides what has scrolled up under the clock of the status bar. */
@Composable
fun BoxScope.TopFade(ground: () -> Color, scroll: ScrollState, height: Dp = 92.dp) {
    Canvas(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(height)) {
        val shown = ((scroll.value - 250.dp.toPx()) / 90.dp.toPx()).coerceIn(0f, 1f)
        if (shown > 0f) {
            val g = ground()
            drawRect(Brush.verticalGradient(0f to g, .45f to g.copy(alpha = .94f), 1f to g.copy(alpha = 0f)), alpha = shown)
        }
    }
}
