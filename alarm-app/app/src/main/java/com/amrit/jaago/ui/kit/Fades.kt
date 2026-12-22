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

/**
 * Lets a list run out into the ground above whatever stands at the bottom. From the
 * top of that [bar] downwards it is solid, so nothing peeks out beside the buttons.
 */
@Composable
fun BoxScope.BottomFade(ground: () -> Color, bar: Dp = 60.dp) {
    val soft = 46.dp
    Canvas(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(LocalPage.current.bottom + bar + soft)) {
        val g = ground()
        val solid = soft.toPx() / size.height
        drawRect(Brush.verticalGradient(0f to g.copy(alpha = 0f), solid * .5f to g.copy(alpha = .62f), solid to g, 1f to g))
    }
}

/**
 * Hides what has scrolled up under the clock of the status bar and, with [buttons],
 * under the row of buttons below it. It comes in once the page has moved by [after].
 */
@Composable
fun BoxScope.TopFade(ground: () -> Color, scroll: ScrollState, buttons: Boolean = false, after: Dp = 250.dp) {
    val solid = LocalPage.current.top + if (buttons) 84.dp else 40.dp
    Canvas(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(solid + 30.dp)) {
        val shown = ((scroll.value - after.toPx()) / (if (after > 100.dp) 60 else 20).dp.toPx()).coerceIn(0f, 1f)
        if (shown > 0f) {
            val g = ground()
            drawRect(
                Brush.verticalGradient(0f to g, solid.toPx() / size.height to g.copy(alpha = .97f), 1f to g.copy(alpha = 0f)),
                alpha = shown
            )
        }
    }
}
