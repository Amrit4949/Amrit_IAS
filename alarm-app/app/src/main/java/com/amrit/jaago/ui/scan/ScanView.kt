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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.ui.Perms
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.LocalStill

/** The button of the torch, and the room the words at the very bottom need. */
private val LAMP = 68.dp
private val FOOT = 62.dp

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
    val context = LocalContext.current
    val torch = remember { Torch() }
    var broken by remember { mutableStateOf(false) }
    var asked by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!leave.granted) {
            asked = true
            leave.request()
        }
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF0A1014))) {
        val top = page.height * .365f
        // On a short phone the window gives way, so that the lamp and the words below it have room.
        val below = page.height - page.bottom - FOOT - LAMP - top
        val tall = minOf(270.dp, below - 44.dp)
        if (leave.granted && !broken) {
            CodeCamera(torch, Modifier.fillMaxSize(), onFailure = { broken = true; onFailure() }, onCode = onCode)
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
        if (!leave.granted || broken) Column(
            Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                if (broken) "The camera would not open. Another app may be using it."
                else "Arise needs the camera to read the code. Choose “While using the app”. Nothing it sees leaves your phone.",
                style = Type.of(16.0, 520, 1.4, align = TextAlign.Center), color = Hue.Snow
            )
            Spacer(Modifier.height(18.dp))
            BigButton(if (broken) "Try again" else "Allow the camera") {
                if (broken) broken = false else leave.request()
            }
            if (!broken && asked) {
                Spacer(Modifier.height(10.dp))
                BigButton("Open the app’s settings", tint = Tint.QUIET) { Perms.openAppDetails(context) }
            }
        }
        if (leave.granted && torch.exists && !broken) {
            val back by animateColorAsState(if (torch.on) Hue.Sun else Color(0xB30A1820), label = "torch")
            Box(
                Modifier.align(Alignment.TopCenter).padding(top = top + tall + minOf(58.dp, below - tall)).size(LAMP)
                    .tap(if (torch.on) "Torch off" else "Torch on", dip = .92f) { torch.toggle() }
                    .background(back, CircleShape),
                contentAlignment = Alignment.Center
            ) { Sym(R.drawable.ic_flashlight_on_fill, 30.dp, if (torch.on) Hue.OnSun else Hue.Snow, "Torch") }
        }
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
        corners(w, u, frame)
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

private fun DrawScope.corners(w: Rect, u: Float, color: Color) {
    val r = 26 * u
    val arm = 58 * u
    val p = Path().apply {
        moveTo(w.left, w.top + arm)
        lineTo(w.left, w.top + r)
        arcTo(Rect(w.left, w.top, w.left + 2 * r, w.top + 2 * r), 180f, 90f, false)
        lineTo(w.left + arm, w.top)
        moveTo(w.right - arm, w.top)
        lineTo(w.right - r, w.top)
        arcTo(Rect(w.right - 2 * r, w.top, w.right, w.top + 2 * r), 270f, 90f, false)
        lineTo(w.right, w.top + arm)
        moveTo(w.right, w.bottom - arm)
        lineTo(w.right, w.bottom - r)
        arcTo(Rect(w.right - 2 * r, w.bottom - 2 * r, w.right, w.bottom), 0f, 90f, false)
        lineTo(w.right - arm, w.bottom)
        moveTo(w.left + arm, w.bottom)
        lineTo(w.left + r, w.bottom)
        arcTo(Rect(w.left, w.bottom - 2 * r, w.left + 2 * r, w.bottom), 90f, 90f, false)
        lineTo(w.left, w.bottom - arm)
    }
    drawPath(p, color, style = Stroke(5.5f * u, cap = StrokeCap.Round))
}
