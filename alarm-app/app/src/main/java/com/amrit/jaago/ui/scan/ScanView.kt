package com.amrit.jaago.ui.scan

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.scene.LocalStill

/** What the frame around the code says. */
enum class ScanMood { LOOKING, WRONG, FOUND }

/**
 * The whole screen is the camera. Used when a code is saved and again when it has
 * to be found in the morning. [foot] goes at the very bottom.
 */
@Composable
fun ScanView(
    title: String,
    sub: String,
    mood: ScanMood,
    onFailure: () -> Unit,
    onCode: (value: String, format: String) -> Unit,
    leave: CameraLeave = rememberCameraLeave(),
    foot: @Composable BoxScope.() -> Unit
) {
    val page = LocalPage.current
    val lens = rememberLens(leave)
    val found by rememberUpdatedState(onCode)

    Box(Modifier.fillMaxSize().background(Color(0xFF0A1014))) {
        val top = page.height * .365f
        // On a short phone the window gives way, so that the lamp and the words below it have room.
        val below = page.height - page.bottom - FOOT - LAMP - top
        val tall = minOf(270.dp, below - 44.dp)
        if (lens.sees) {
            LiveCamera(lens.torch, Modifier.fillMaxSize(), onFailure = { lens.broken = true; onFailure() }) { context ->
                codeEye(context) { value, format -> found(value, format) }
            }
            Finder(mood, top.value, tall.value)
        }
        Column(
            Modifier.fillMaxWidth().padding(top = page.top + page.height * .15f, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = Type.of(31.0, 660, 1.12, -.03, align = TextAlign.Center), color = Hue.Snow)
            Spacer(Modifier.height(6.dp))
            Text(sub, style = Type.of(15.0, 500, 1.35, align = TextAlign.Center), color = Hue.Snow.copy(alpha = .82f))
        }
        if (!lens.sees) LensTrouble(lens, "to read the code", Modifier.align(Alignment.Center).padding(horizontal = 24.dp))
        else if (lens.torch.exists) Lamp(
            lens.torch, Modifier.align(Alignment.TopCenter).padding(top = top + tall + minOf(58.dp, below - tall))
        )
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = page.bottom + 12.dp),
            contentAlignment = Alignment.Center
        ) { foot() }
    }
}

/** Darkens everything but a window, marks its corners, and sweeps a line of sun across it. */
@Composable
private fun Finder(mood: ScanMood, top: Float, tall: Float) {
    val still = LocalStill.current
    val sweep = if (still) .5f else {
        val t by rememberInfiniteTransition(label = "finder").animateFloat(
            0f, 1f, infiniteRepeatable(tween(2100, easing = LinearEasing), RepeatMode.Reverse), label = "sweep"
        )
        t
    }
    val frame by animateColorAsState(
        when (mood) {
            ScanMood.LOOKING -> Color(0xFFFFF6E2)
            ScanMood.WRONG -> Hue.Rose
            ScanMood.FOUND -> Hue.Leaf
        }, label = "frame"
    )
    Canvas(Modifier.fillMaxSize()) {
        val u = size.width / 360f
        val w = Rect(60 * u, top * u, 300 * u, (top + tall) * u)
        val hole = Path().apply { addRoundRect(RoundRect(w, CornerRadius(26 * u))) }
        clipPath(hole, ClipOp.Difference) { drawRect(Color(0xFF071015), alpha = .56f) }
        corners(w, 26 * u, u, frame)
        if (mood != ScanMood.FOUND) {
            val y = w.top + 26 * u + (w.height - 52 * u) * sweep
            drawRect(
                Brush.verticalGradient(listOf(Hue.Sun.copy(alpha = 0f), Hue.Sun.copy(alpha = .26f)), y - 26 * u, y),
                Offset(w.left + 15 * u, y - 26 * u), Size(w.width - 30 * u, 26 * u)
            )
            drawLine(Hue.Sun, Offset(w.left + 13 * u, y), Offset(w.right - 13 * u, y), 3 * u, StrokeCap.Round)
        }
    }
}
