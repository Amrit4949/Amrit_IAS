package com.amrit.jaago.ui.ring

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.ui.scene.SceneState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.exp

/** The noise has a pulse; so has the sun. Runs from 0 to 1, over and over. */
@Composable
private fun rememberBeat(): State<Float> {
    if (LocalStill.current) return remember { mutableFloatStateOf(1f) }
    return rememberInfiniteTransition(label = "beat").animateFloat(
        0f, 1f, infiniteRepeatable(tween(950, easing = LinearEasing), RepeatMode.Restart), label = "beat"
    )
}

/**
 * The sun that has to be pulled up. A finger may start anywhere around it. Once it
 * is up it flies on to [goal] (x and y in units; its size there is [goalSize]).
 *
 * @param rest where it waits, counted from the top of the screen in units
 * @param reach how high it has to go
 */
@Composable
fun SunPull(
    rest: Float,
    reach: Float,
    goal: Offset,
    goalSize: Float,
    fades: Boolean,
    words: String,
    onPull: (Float) -> Unit,
    onUp: () -> Unit,
    onGone: () -> Unit
) {
    val view = LocalView.current
    val still = LocalStill.current
    val scope = rememberCoroutineScope()
    val unit = LocalDensity.current.density
    val pretend = LocalPretend.current.pull
    val pull = remember { Animatable(pretend) }
    val flight = remember { Animatable(0f) }
    var up by remember { mutableStateOf(false) }
    val beat by rememberBeat()
    val tell by rememberUpdatedState(onPull)

    LaunchedEffect(Unit) { snapshotFlow { pull.value }.collect { tell(it.coerceIn(0f, 1f)) } }
    // Small steps under the finger on the way up
    LaunchedEffect(Unit) {
        var last = 0
        snapshotFlow { (pull.value * 9).toInt() }.distinctUntilChanged().collect {
            if (it > last && !up) Buzz.tick(view)
            last = it
        }
    }

    fun finish() {
        if (up) return
        up = true
        Buzz.yes(view)
        onUp()
        scope.launch {
            if (still) flight.snapTo(1f) else flight.animateTo(1f, tween(620, easing = SceneState.Glide))
            onGone()
        }
    }

    Canvas(Modifier.fillMaxSize()) {
        val u = size.width / 360f
        val p = pull.value
        val f = flight.value
        val c0 = Offset(180 * u, (rest + (reach - rest) * p) * u)
        val c = Offset(c0.x + (goal.x * u - c0.x) * f, c0.y + (goal.y * u - c0.y) * f)
        val knock = exp(-beat * 5f)
        val r = (46f * (1 + .05f * knock) * (1 - f) + goalSize * f) * u
        val shown = if (fades) 1f - f else 1f - ((f - .8f) / .2f).coerceIn(0f, 1f)

        val g = (104f + 116f * p) * (1 + .05f * knock) * (1 - .6f * f) * u
        drawCircle(
            Brush.radialGradient(
                0f to Color(0xFFFFC46B).copy(alpha = .60f), .45f to Color(0xFFFF9E55).copy(alpha = .22f),
                1f to Color(0xFFFF9E55).copy(alpha = 0f), center = c, radius = g
            ), g, c, alpha = (1f - f) * (.86f + .14f * knock)
        )
        // Three arrows that run ahead of it
        val arrows = (1f - p * 3.4f).coerceIn(0f, 1f) * (1f - f)
        if (arrows > 0f) for (i in 0..2) {
            val y = (rest - 63f - i * 19f - p * 90f) * u
            val wave = if (still) ARROWS[i] else .30f + .70f * exp(-((beat * 4.2f - .5f - i).let { it * it }) * 1.2f)
            val arrow = Path().apply {
                moveTo(c0.x - 13 * u, y)
                lineTo(c0.x, y - 12 * u)
                lineTo(c0.x + 13 * u, y)
            }
            drawPath(arrow, Hue.SunSoft, wave * arrows, Stroke(4 * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        drawCircle(Hue.Sun, r, c, alpha = shown)
        drawCircle(Color(0xFFFFE7BC), r, c, alpha = .85f * shown * (1f - f), style = Stroke(2.5f * u))
    }

    if (!up) Box(
        Modifier.offset(y = (rest - 150f).dp).fillMaxWidth().height(232.dp)
            .draggable(
                state = rememberDraggableState { dy ->
                    scope.launch {
                        val next = (pull.value - dy / unit / (rest - reach)).coerceIn(-.04f, 1.03f)
                        pull.snapTo(next)
                        if (next >= .98f) finish()
                    }
                },
                orientation = Orientation.Vertical,
                onDragStopped = { speed ->
                    if (pull.value > .58f || (speed / unit < -800f && pull.value > .18f)) finish()
                    else pull.animateTo(0f, spring(.55f, 240f))
                }
            )
            // Somebody who taps it sees which way it wants to go.
            .pointerInput(Unit) {
                detectTapGestures {
                    Buzz.tap(view)
                    scope.launch {
                        pull.animateTo(.16f, spring(.7f, 500f))
                        pull.animateTo(0f, spring(.45f, 260f))
                    }
                }
            }
            .semantics {
                contentDescription = words
                role = Role.Button
                onClick(words) { finish(); true }
            }
    )
}

private val ARROWS = floatArrayOf(1f, .62f, .35f)
