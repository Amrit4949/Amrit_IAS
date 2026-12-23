package com.amrit.jaago.ui.ring

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.LocalStill
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val RAYS = 24
private val Cream = Color(0xFFFFE7BC)

/**
 * A sun that fills up as something gets done, drawn on 280 by 280. [share] runs from
 * 0 to 1: that much of the disc is filled, and that many of its rays are lit.
 */
@Composable
internal fun SunGauge(share: Float, big: String, small: String, done: Boolean, modifier: Modifier = Modifier) {
    val still = LocalStill.current
    val measurer = rememberTextMeasurer()
    val level by animateFloatAsState(share.coerceIn(0f, 1f), if (still) snap() else spring(.72f, 110f), label = "level")
    val sway = if (still) .1f else {
        val t by rememberInfiniteTransition(label = "sway").animateFloat(
            0f, 1f, infiniteRepeatable(tween(3400, easing = LinearEasing)), label = "sway"
        )
        t
    }
    val burst = remember { Animatable(if (done && still) 1f else 0f) }
    LaunchedEffect(done) { if (done) if (still) burst.snapTo(1f) else burst.animateTo(1f, spring(.5f, 260f)) }
    val number = remember(big) { measurer.measure(big, Type.of(78.0, 640, 1.0, -.04), maxLines = 1, softWrap = false) }
    val words = remember(small) { measurer.measure(small, Type.of(16.0, 600, 1.0), maxLines = 1, softWrap = false) }

    Canvas(
        modifier.size(280.dp).semantics {
            contentDescription = if (done) "Done" else "$big $small"
            progressBarRangeInfo = ProgressBarRangeInfo(share.coerceIn(0f, 1f), 0f..1f)
        }
    ) {
        val u = size.width / 280f
        val c = Offset(140 * u, 140 * u)
        val grown = burst.value.coerceIn(0f, 1.2f)

        // Its light on the sky around it
        val reach = (200 + 90 * level + 40 * grown) * u
        drawCircle(
            Brush.radialGradient(
                0f to Color(0xFFFFBA62).copy(alpha = .24f + .3f * level),
                .5f to Color(0xFFFFA050).copy(alpha = .10f + .1f * level),
                1f to Color(0x00FFA050), center = c, radius = reach
            ), reach, c
        )
        for (i in 0 until RAYS) {
            val lit = (level * RAYS - i).coerceIn(0f, 1f)
            val a = (i * 2 * PI / RAYS - PI / 2).toFloat()
            val way = Offset(cos(a), sin(a))
            drawLine(
                Hue.SunSoft.copy(alpha = .28f + .72f * lit),
                c + way * ((118 + 3 * grown) * u), c + way * ((127 + 6 * lit + 5 * grown) * u), 6 * u, StrokeCap.Round
            )
        }

        val disc = Path().apply { addOval(Rect(c, 104 * u)) }
        drawPath(disc, Color(0xFF0D2230), alpha = .78f)
        val foot = 151 * u
        val stands = 120 * u
        if (!done) {
            write(number, c.x, stands, Hue.Snow)
            write(words, c.x, foot, Hue.Snow)
        }
        // From just below the disc to just above it, so that empty is empty and full is full.
        val y = (252 - 224 * level) * u
        val front = wave(y, 6 * u, 172 * u, sway, u)
        clipPath(disc) {
            drawPath(wave(y + 3 * u, 7 * u, 138 * u, -sway + .35f, u), Color(0xFFFFE3AE), alpha = .35f)
            drawPath(front, Brush.verticalGradient(listOf(Color(0xFFFFD98C), Color(0xFFFF9A55)), minOf(y, 160 * u), 250 * u))
            // The same words again, dark where the light has risen behind them.
            if (!done) clipPath(front) {
                write(number, c.x, stands, Hue.OnSun)
                write(words, c.x, foot, Hue.OnSun)
            }
        }
        drawCircle(Cream, 104 * u, c, .9f, Stroke(3 * u))
        if (done) check(c, u, grown)
    }
}

private fun DrawScope.write(text: TextLayoutResult, x: Float, baseline: Float, color: Color) {
    drawText(text, color, Offset(x - text.size.width / 2f, baseline - text.firstBaseline))
}

/** The surface of the light inside the disc, from its left edge to its right, and all below. */
private fun wave(y: Float, high: Float, long: Float, sway: Float, u: Float): Path = Path().apply {
    val end = 250 * u
    var x = 30 * u
    moveTo(x, y + high * sin((x / long + sway) * 2 * PI).toFloat())
    while (x < end) {
        x += 5 * u
        lineTo(x, y + high * sin((x / long + sway) * 2 * PI).toFloat())
    }
    lineTo(end, 260 * u)
    lineTo(30 * u, 260 * u)
    close()
}

private fun DrawScope.check(c: Offset, u: Float, grown: Float) {
    val k = u * grown.coerceAtLeast(.01f)
    val p = Path().apply {
        moveTo(c.x - 38 * k, c.y + 2 * k)
        lineTo(c.x - 11 * k, c.y + 29 * k)
        lineTo(c.x + 39 * k, c.y - 27 * k)
    }
    drawPath(p, Hue.OnSun, style = Stroke(13 * k, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** The page of every mission that fills a sun: the gauge, what to do, and a way out below. */
@Composable
internal fun GaugePage(
    share: Float,
    big: String,
    small: String,
    done: Boolean,
    title: String,
    sub: String,
    alert: Boolean,
    foot: @Composable () -> Unit = {}
) {
    val page = LocalPage.current
    val short = (800f - page.height.value).coerceIn(0f, 180f)
    val ink by animateColorAsState(if (alert) Hue.Rose else Hue.Snow70, label = "sub")
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = (190f - short * .56f + page.top.value * .6f).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SunGauge(share, big, small, done)
            Spacer(Modifier.height((36f - short * .12f).dp))
            Text(title, style = Type.of(30.0, 660, 1.1, -.03, align = TextAlign.Center), color = Hue.Snow)
            Spacer(Modifier.height(8.dp))
            Text(
                sub, Modifier.semantics { if (alert) liveRegion = LiveRegionMode.Assertive },
                style = Type.of(15.0, 500, 1.38, align = TextAlign.Center), color = ink
            )
        }
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = page.bottom + 12.dp),
            contentAlignment = Alignment.BottomCenter
        ) { foot() }
    }
}

/** The way out at the foot of a mission, as quiet as the snooze button. */
@Composable
internal fun FootBar(icon: Int, text: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(58.dp).tap(text, onClick = onClick)
            .background(Hue.Bar.copy(alpha = .86f), RoundedCornerShape(29.dp)),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Sym(icon, 24.dp, Hue.Snow)
        Spacer(Modifier.width(9.dp))
        Text(text, style = Type.of(16.5, 600, 1.2), color = Hue.Snow, maxLines = 1)
    }
}
