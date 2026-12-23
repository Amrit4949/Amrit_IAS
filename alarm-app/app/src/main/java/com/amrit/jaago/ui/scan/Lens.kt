package com.amrit.jaago.ui.scan

import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.ui.Perms
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Page
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.LocalStill

internal val LAMP = 68.dp

/** The room the words at the very bottom need. */
internal val FOOT = 62.dp

/** The camera on a page: whether it may be used, whether it opened, and its lamp. */
@Stable
class Lens(val leave: CameraLeave) {
    val torch = Torch()
    var broken by mutableStateOf(false)
    internal var asked by mutableStateOf(false)
    val sees: Boolean get() = leave.granted && !broken
}

@Composable
internal fun rememberLens(leave: CameraLeave): Lens {
    val lens = remember(leave) { Lens(leave) }
    LaunchedEffect(lens) {
        if (!leave.granted) {
            lens.asked = true
            leave.request()
        }
    }
    return lens
}

/** What to say and do instead of a picture. [why] ends "Arise needs the camera …". */
@Composable
internal fun LensTrouble(lens: Lens, why: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            if (lens.broken) "The camera would not open. Another app may be using it."
            else "Arise needs the camera $why. Choose “While using the app”. Nothing it sees leaves your phone.",
            style = Type.of(16.0, 520, 1.4, align = TextAlign.Center), color = Hue.Snow
        )
        Spacer(Modifier.height(18.dp))
        BigButton(if (lens.broken) "Try again" else "Allow the camera") {
            if (lens.broken) lens.broken = false else lens.leave.request()
        }
        if (!lens.broken && lens.asked) {
            Spacer(Modifier.height(10.dp))
            BigButton("Open the app’s settings", tint = Tint.QUIET) { Perms.openAppDetails(context) }
        }
    }
}

@Composable
internal fun Lamp(torch: Torch, modifier: Modifier = Modifier, size: Dp = LAMP) {
    val back by animateColorAsState(if (torch.on) Hue.Sun else Color(0xB30A1820), label = "torch")
    Box(
        modifier.size(size).tap(if (torch.on) "Torch off" else "Torch on", dip = .92f) { torch.toggle() }
            .background(back, CircleShape),
        contentAlignment = Alignment.Center
    ) { Sym(R.drawable.ic_flashlight_on_fill, size * .44f, if (torch.on) Hue.OnSun else Hue.Snow, "Torch") }
}

/** What is drawn on the square window. */
internal sealed interface Aim {
    /** Its frame fills with light, all the way round at 1. */
    class Fill(val share: Float) : Aim

    /** A box around what was seen, all four sides as parts of the window; or nothing yet. */
    class Mark(val box: Rect?) : Aim
}

/** How large the window can be, in units, so that [under] still fits between it and the words at the foot. */
internal fun windowSide(page: Page, top: Dp, under: Dp): Dp = minOf(312.dp, page.height - page.bottom - FOOT - under - top - 30.dp)

/**
 * A page with the camera in a large square window. The window shows all the camera
 * sees from side to side, and exactly what is shown is what [eye] gets to see.
 */
@Composable
internal fun SquareLens(
    title: String,
    sub: String,
    mood: ScanMood,
    aim: Aim,
    why: String,
    eye: (Context) -> Eye,
    onFailure: () -> Unit,
    leave: CameraLeave = rememberCameraLeave(),
    alert: Boolean = false,
    /** What stands below the window, next to the lamp, and how much room it takes. */
    under: Dp = LAMP,
    beside: (@Composable () -> Unit)? = null,
    foot: @Composable BoxScope.() -> Unit
) {
    val page = LocalPage.current
    val lens = rememberLens(leave)
    val top = page.top * .7f + page.height * .266f
    val side = windowSide(page, top, under)
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxWidth().padding(top = page.top * .8f + page.height * .14f, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val ink by animateColorAsState(if (alert) Hue.Rose else Hue.Snow70, label = "sub")
            // A short phone has room for two lines below it only if it is smaller.
            val size = if (title.length > 20) 24.0 else if (page.height < 700.dp) 26.0 else 30.0
            Text(title, style = Type.of(size, 660, 1.12, -.03, align = TextAlign.Center), color = Hue.Snow, maxLines = 2)
            Spacer(Modifier.height(if (page.height < 700.dp) 3.dp else 6.dp))
            Text(sub, style = Type.of(15.0, 500, 1.35, align = TextAlign.Center), color = ink)
        }
        if (lens.sees) {
            Box(Modifier.align(Alignment.TopCenter).padding(top = top).size(side)) {
                LiveCamera(
                    lens.torch, Modifier.fillMaxSize().clip(RoundedCornerShape(30.dp)).background(Color(0xFF0A1014)),
                    onFailure = { lens.broken = true; onFailure() }, eye = eye
                )
                WindowFrame(mood, aim, Modifier.fillMaxSize())
            }
            Row(
                Modifier.align(Alignment.TopCenter).padding(top = top + side + 18.dp).width(312.dp).height(under),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) { beside?.invoke() }
                if (lens.torch.exists) Lamp(lens.torch, Modifier.padding(start = 12.dp), if (beside == null) LAMP else 60.dp)
                // Without anything beside it the lamp stands in the middle.
                if (beside == null) Spacer(Modifier.weight(1f))
            }
        } else LensTrouble(lens, why, Modifier.align(Alignment.Center).padding(horizontal = 24.dp))
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = page.bottom + 12.dp),
            contentAlignment = Alignment.Center
        ) { foot() }
    }
}

@Composable
private fun WindowFrame(mood: ScanMood, aim: Aim, modifier: Modifier) {
    val still = LocalStill.current
    val share by animateFloatAsState(
        if (aim is Aim.Fill) (if (mood == ScanMood.FOUND) 1f else aim.share) else 0f, if (still) snap() else spring(.8f, 90f), label = "share"
    )
    val frame by animateColorAsState(
        when (mood) {
            ScanMood.LOOKING -> Color(0xFFFFF6E2)
            ScanMood.WRONG -> Hue.Rose
            ScanMood.FOUND -> Hue.Leaf
        }, label = "frame"
    )
    Canvas(modifier) {
        val u = 1.dp.toPx()
        val w = Rect(0f, 0f, size.width, size.height)
        when (aim) {
            is Aim.Fill -> {
                val all = PathMeasure().apply { setPath(round(w, 30 * u), false) }
                drawPath(round(w, 30 * u), Hue.Snow.copy(alpha = .38f), style = Stroke(3 * u))
                if (share > .005f) {
                    val lit = Path()
                    all.getSegment(0f, all.length * share.coerceIn(0f, 1f), lit, true)
                    drawPath(lit, if (mood == ScanMood.FOUND) Hue.Leaf else Hue.Sun, style = Stroke(8 * u, cap = StrokeCap.Round))
                }
            }
            is Aim.Mark -> {
                corners(w, 30 * u, u, frame)
                aim.box?.let { b ->
                    val box = Rect(
                        w.width * b.left.coerceIn(.02f, .98f), w.height * b.top.coerceIn(.02f, .98f),
                        w.width * b.right.coerceIn(.02f, .98f), w.height * b.bottom.coerceIn(.02f, .98f)
                    )
                    val colour = if (mood == ScanMood.FOUND) Hue.Leaf else Hue.Sun
                    val r = CornerRadius(minOf(18 * u, box.width / 3, box.height / 3))
                    drawRoundRect(colour.copy(alpha = .16f), box.topLeft, box.size, r)
                    drawRoundRect(colour, box.topLeft, box.size, r, Stroke(4 * u))
                }
            }
        }
    }
}

/** The frame as one line that starts at the top in the middle and goes round with the clock. */
private fun round(w: Rect, r: Float): Path = Path().apply {
    moveTo(w.center.x, w.top)
    lineTo(w.right - r, w.top)
    arcTo(Rect(w.right - 2 * r, w.top, w.right, w.top + 2 * r), 270f, 90f, false)
    lineTo(w.right, w.bottom - r)
    arcTo(Rect(w.right - 2 * r, w.bottom - 2 * r, w.right, w.bottom), 0f, 90f, false)
    lineTo(w.left + r, w.bottom)
    arcTo(Rect(w.left, w.bottom - 2 * r, w.left + 2 * r, w.bottom), 90f, 90f, false)
    lineTo(w.left, w.top + r)
    arcTo(Rect(w.left, w.top, w.left + 2 * r, w.top + 2 * r), 180f, 90f, false)
    close()
}

/** The four corners of a window, [r] round, for things that have to be held inside it. */
internal fun DrawScope.corners(w: Rect, r: Float, u: Float, color: Color) {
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
