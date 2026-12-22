package com.amrit.jaago.ui.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.calculateTargetValue
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.amrit.jaago.sky.SunTimes
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.math.sign

private const val PER_MINUTE = 2.05f
private const val DAY = 1440

/** Where the ruler stands: which minute is under the middle, and how far the sun was pulled from there. */
private class RulerPlace(minute: Int) {
    var centre by mutableFloatStateOf(minute.toFloat())
    var pull by mutableFloatStateOf(0f)
    var sunHeld by mutableStateOf(false)
    var busy by mutableStateOf(false)
    val time: Float get() = centre + pull / PER_MINUTE
    val snapped: Int get() = Math.floorMod((time / 5f).roundToInt() * 5, DAY)
}

/**
 * The whole day on a ruler. Slide the ruler, pull the sun along it, or tap a spot.
 * It moves in steps of five minutes; the numerals above take an exact minute.
 */
@Composable
fun Ruler(
    minute: Int,
    sun: SunTimes,
    is24: Boolean,
    modifier: Modifier = Modifier,
    onHold: (Boolean) -> Unit,
    onMinute: (Int) -> Unit
) {
    val place = remember { RulerPlace(minute) }
    val hold by rememberUpdatedState(onHold)
    val emit by rememberUpdatedState(onMinute)
    val nowMinute by rememberUpdatedState(minute)
    val view = LocalView.current
    val measurer = rememberTextMeasurer(cacheSize = 24)

    // Somebody else changed the time: am/pm, or the number pad.
    LaunchedEffect(minute) {
        if (place.busy) return@LaunchedEffect
        val current = Math.floorMod(place.centre.roundToInt(), DAY)
        if (current != minute) {
            var way = Math.floorMod(minute - current, DAY)
            if (way > DAY / 2 || (way == DAY / 2 && minute < DAY / 2)) way -= DAY
            Animatable(place.centre).animateTo(place.centre + way, spring(.95f, 70f)) {
                // A finger on the ruler wins.
                if (!place.busy) place.centre = value
            }
        }
        if (!place.busy) place.centre = minute.toFloat()
    }

    // Holding the sun near an edge pulls the ruler along under it.
    LaunchedEffect(place.sunHeld) {
        if (!place.sunHeld) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val t = withFrameNanos { it }
            val dt = (t - last) / 1e9f
            last = t
            val over = (abs(place.pull) - 112f).coerceAtLeast(0f) / 40f
            if (over > 0f) {
                place.centre += sign(place.pull) * over.coerceAtMost(1.4f) * 150f * dt
                report(place, nowMinute, view, emit)
            }
        }
    }

    Canvas(
        modifier.fillMaxWidth().height(84.dp)
            .semantics {
                contentDescription = "Alarm time"
                stateDescription = Say.full(minute, is24)
                progressBarRangeInfo = ProgressBarRangeInfo(minute.toFloat(), 0f..1435f, 286)
                setProgress { emit(((it / 5f).roundToInt() * 5).coerceIn(0, 1435)); true }
            }
            .pointerInput(Unit) {
                coroutineScope {
                    var settling: Job? = null
                    val tracker = VelocityTracker()
                    fun settle(target: Float, speed: Float) {
                        settling = launch {
                            place.pull = 0f
                            Animatable(place.centre).animateTo(target, spring(1f, 90f), speed) {
                                place.centre = value
                                report(place, nowMinute, view, emit)
                            }
                            place.centre = Math.floorMod(place.centre.roundToInt(), DAY).toFloat()
                            place.busy = false
                            hold(false)
                        }
                    }
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val u = size.width / 360f
                        val moving = settling?.isActive == true
                        settling?.cancel()
                        val atSun = abs(down.position.x - size.width / 2f - place.pull * u) < 34 * u
                        val start = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                        if (start == null) {
                            // Not a drag. If the finger went up again, it was a tap on a spot.
                            val up = currentEvent.changes.firstOrNull { it.id == down.id }
                            if (moving) {
                                // It only stopped the ruler while that was still running.
                                settle((place.time / 5f).roundToInt() * 5f, 0f)
                            } else if (up != null && !up.pressed && !up.isConsumed && !atSun) {
                                up.consume()
                                val there = place.centre + (up.position.x - size.width / 2f) / u / PER_MINUTE
                                place.busy = true
                                hold(true)
                                settle((there / 5f).roundToInt() * 5f, 0f)
                            }
                            return@awaitEachGesture
                        }
                        place.busy = true
                        hold(true)
                        tracker.resetTracking()
                        if (atSun) {
                            place.sunHeld = true
                            horizontalDrag(start.id) { change ->
                                val dx = change.position.x - change.previousPosition.x
                                change.consume()
                                place.pull = (place.pull + dx / u).coerceIn(-152f, 152f)
                                report(place, nowMinute, view, emit)
                            }
                            place.sunHeld = false
                            // The sun glides back to the middle and takes the ruler with it.
                            val time = (place.time / 5f).roundToInt() * 5f
                            settling = launch {
                                val from = place.time
                                val pull = place.pull
                                Animatable(1f).animateTo(0f, spring(1f, 170f)) {
                                    place.pull = pull * value
                                    place.centre = time + (from - time) * value - place.pull / PER_MINUTE
                                }
                                place.pull = 0f
                                place.centre = Math.floorMod(time.roundToInt(), DAY).toFloat()
                                place.busy = false
                                hold(false)
                            }
                        } else {
                            horizontalDrag(start.id) { change ->
                                val dx = change.position.x - change.previousPosition.x
                                tracker.addPosition(change.uptimeMillis, change.position)
                                change.consume()
                                place.centre -= dx / u / PER_MINUTE
                                report(place, nowMinute, view, emit)
                            }
                            val speed = -tracker.calculateVelocity().x / u / PER_MINUTE
                            val far = exponentialDecay<Float>(frictionMultiplier = 1.15f).calculateTargetValue(0f, speed)
                            settle(((place.centre + far) / 5f).roundToInt() * 5f, speed)
                        }
                    }
                }
            }
    ) {
        val u = size.width / 360f
        val cx = size.width / 2f
        val sunX = cx + place.pull * u
        val centre = place.centre

        // Ticks, every five minutes
        var m = ceil((centre - 92f) / 5f).toInt() * 5
        while (m <= centre + 92f) {
            val x = cx + (m - centre) * PER_MINUTE * u
            val fade = 1f - (abs(m - centre) / 96f).coerceAtMost(1f) * .75f
            val hour = Math.floorMod(m, 60) == 0
            val h = if (hour) 22f else if (Math.floorMod(m, 15) == 0) 12f else 6f
            drawRoundRect(
                Hue.Snow, Offset(x - u, (33f - h / 2) * u), Size(2 * u, h * u), CornerRadius(u),
                alpha = (if (hour) 1f else .62f) * fade
            )
            m += 5
        }

        val rise = near(sun.sunrise, centre, cx, u)
        val set = near(sun.sunset, centre, cx, u)
        for ((x, at) in listOf(rise to sun.sunrise, set to sun.sunset)) {
            if (x == null || abs(x - cx) > 190 * u) continue
            horizon(x, u, if (at == sun.sunrise) Hue.Sun else Hue.Dawn)
            if (abs(x - sunX) > 34 * u) label(measurer, Say.clock(at, is24), x, u, if (at == sun.sunrise) Hue.SunSoft else Hue.Dawn, 1f)
        }

        // Hour names, where they do not run into the sun or a sunrise
        m = ceil((centre - 100f) / 60f).toInt() * 60
        while (m <= centre + 100f) {
            val x = cx + (m - centre) * PER_MINUTE * u
            val free = abs(x - sunX) > 40 * u &&
                (rise == null || abs(x - rise) > 40 * u) && (set == null || abs(x - set) > 40 * u)
            if (free) {
                val h = Math.floorMod(m, DAY) / 60
                val text = if (is24) h.toString().padStart(2, '0') + ":00" else "${if (h % 12 == 0) 12 else h % 12} ${if (h < 12) "am" else "pm"}"
                label(measurer, text, x, u, Hue.Snow, .72f)
            }
            m += 60
        }

        // The sun you hold
        val c = Offset(sunX, 33 * u)
        drawCircle(Hue.Sun, 27 * u, c, alpha = if (place.busy) .3f else .2f)
        drawCircle(Hue.Sun, 19 * u, c)
        val arrow = Stroke(2.4f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        for (side in intArrayOf(-1, 1)) {
            drawPath(Path().apply {
                moveTo(c.x + side * 4.6f * u, c.y - 5 * u)
                lineTo(c.x + side * 9.6f * u, c.y)
                lineTo(c.x + side * 4.6f * u, c.y + 5 * u)
            }, Hue.OnSun, style = arrow)
        }
    }
}

private var lastTick = 0L

private fun report(place: RulerPlace, before: Int, view: android.view.View, emit: (Int) -> Unit) {
    val m = place.snapped
    if (m == before) return
    val now = android.os.SystemClock.uptimeMillis()
    if (now - lastTick > 34) {
        lastTick = now
        Buzz.tick(view)
    }
    emit(m)
}

/** Where a minute of the day is on the ruler, if it is anywhere near. */
private fun near(minute: Int, centre: Float, cx: Float, u: Float): Float? {
    var d = minute - centre % DAY
    if (d > DAY / 2) d -= DAY
    if (d < -DAY / 2) d += DAY
    return if (abs(d) < 110f) cx + d * PER_MINUTE * u else null
}

/** Half a sun standing on a short horizon. */
private fun DrawScope.horizon(x: Float, u: Float, color: Color) {
    drawArc(color, 180f, 180f, true, Offset(x - 8 * u, 9 * u), Size(16 * u, 16 * u))
    drawLine(color, Offset(x - 13 * u, 20 * u), Offset(x + 13 * u, 20 * u), 2 * u, StrokeCap.Round)
}

private fun DrawScope.label(measurer: TextMeasurer, text: String, x: Float, u: Float, color: Color, alpha: Float) {
    val laid = measurer.measure(text, Type.of(14.0, 560, 1.2))
    // They fade before the edge of the screen can cut them.
    val room = (minOf(x, size.width - x) - laid.size.width / 2f) / u
    val here = alpha * ((room - 2f) / 16f).coerceIn(0f, 1f)
    if (here > 0f) drawText(laid, color, Offset(x - laid.size.width / 2f, 53 * u), here)
}
