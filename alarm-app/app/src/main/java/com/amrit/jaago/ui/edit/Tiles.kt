package com.amrit.jaago.ui.edit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.Numerals

/** The kinds of missions, in the order they stand on the page. */
enum class Kind(val label: String, val card: Color) {
    LIGHT("Light on", Color(0xFFF2A33A)),
    BARCODE("Barcode", Color(0xFFF4ECDD)),
    SPOT("Photo spot", Color(0xFF2C6E7F)),
    MATHS("Maths", Color(0xFF253A73)),
    TYPE("Type it out", Color(0xFFF9F3E6)),
    QUIZ("Quiz", Color(0xFF5E8F6B)),
    MEMORY("Memory", Color(0xFF152B4C)),
    TARGETS("Targets", Color(0xFFE98567)),
    STEPS("Steps", Color(0xFF8CB49A)),
    SHAKE("Shake", Color(0xFF6C5A9B)),
    SQUATS("Squats", Color(0xFFE3B987)),
    FIND("Find it", Color(0xFFD9D3F0));

    companion object {
        fun of(c: ChallengeSpec): Kind = when (c) {
            is ChallengeSpec.Light -> LIGHT
            is ChallengeSpec.Barcode -> BARCODE
            is ChallengeSpec.PhotoSpot -> SPOT
            is ChallengeSpec.Maths -> MATHS
            is ChallengeSpec.Typing -> TYPE
            is ChallengeSpec.Quiz -> QUIZ
            is ChallengeSpec.Memory -> MEMORY
            is ChallengeSpec.Targets -> TARGETS
            is ChallengeSpec.Steps -> STEPS
            is ChallengeSpec.Shake -> SHAKE
            is ChallengeSpec.Squats -> SQUATS
            is ChallengeSpec.FindIt -> FIND
        }
    }
}

/** A mission as a small poster. [places] are its turns in the morning, first is 1. */
@Composable
fun MissionTile(kind: Kind, places: List<Int>, modifier: Modifier = Modifier, height: Dp = 92.dp, onClick: () -> Unit) {
    val context = LocalContext.current
    val measurer = rememberTextMeasurer()
    val numerals = remember { Numerals(context.applicationContext) }
    Column(modifier.tap(if (places.isEmpty()) "Add ${kind.label}" else "Change ${kind.label}", onClick = onClick)) {
        Box(Modifier.fillMaxWidth().height(height)) {
            Canvas(Modifier.fillMaxSize().clip(RoundedCornerShape(22.dp))) {
                // The art is drawn on a card of 104 by 92 and stands whole in the middle of the tile.
                val k = minOf(size.width / 104f, size.height / 92f)
                val x0 = (size.width - 104 * k) / 2
                val y0 = (size.height - 92 * k) / 2
                drawRect(kind.card)
                withTransform({ translate(x0, y0); scale(k, k, Offset.Zero) }) { shapes(kind) }
                if (kind == Kind.MATHS) drawIntoCanvas {
                    numerals.draw(it.nativeCanvas, "7×8", x0 + 9 * k, y0 + 62 * k, 45 * k, 86 * k, 700, null, color = 0xFFFFD79A.toInt())
                }
                letters(kind, measurer, x0, y0, k)
            }
            if (places.isNotEmpty()) Box(
                Modifier.align(Alignment.TopEnd).padding(6.dp).height(25.dp).widthIn(min = 25.dp)
                    .background(Hue.Ground, RoundedCornerShape(12.5.dp)).border(2.dp, Hue.Snow, RoundedCornerShape(12.5.dp))
                    .padding(horizontal = 7.dp).semantics { contentDescription = "Mission " + places.joinToString(" and ") },
                contentAlignment = Alignment.Center
            ) {
                Text(places.joinToString(", "), style = Type.of(13.5, 700, 1.0, align = TextAlign.Center), color = Hue.Snow, maxLines = 1)
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(kind.label, Modifier.padding(start = 1.dp), style = Type.of(13.5, 600, 1.2), color = Hue.Snow, maxLines = 1)
    }
}

// ------------------------------------------------------------ what is drawn on them

private fun path(d: String): Path = PathParser().parsePathString(d).toPath()

/** Outlines that are the same in every picture, read once. */
private object Art {
    val bulb by lazy {
        path(
            "M52 27c-10 0-17 7-17 16.5 0 6 3.2 9.4 6 12.3 1.7 1.9 2.7 3.7 2.7 6.2h16.6c0-2.5 1-4.3 2.7-6.2 " +
                "2.8-2.9 6-6.3 6-12.3C69 34 62 27 52 27z"
        )
    }
    val socket by lazy { path("M44.5 66.5h15M46.5 71.5h11") }
    val wire by lazy { path("M46 45l6 5 6-5M52 50v11") }
    val finder by lazy {
        path(
            "M20 34V24a6 6 0 0 1 6-6h10M84 34V24a6 6 0 0 0-6-6H68M20 60v10a6 6 0 0 0 6 6h10M84 60v10a6 6 0 0 1-6 6H68"
        )
    }
    val faucet by lazy { path("M36 38h22a9 9 0 0 1 9 9v5h-9v-4H36z") }
    val drop by lazy { path("M62.5 57c3 4 4.2 6 4.2 8a4.2 4.2 0 0 1-8.4 0c0-2 1.2-4 4.2-8z") }
    val leftFoot by lazy { path("M31 64c-6-1-9-7-8-15 .8-7 4-12 9-12s8 5 8 11c0 5-2 7-2 11 0 3.5-3 5.5-7 5z") }
    val rightFoot by lazy { path("M31 64c-5 1-8-1-8-5 0-4-2-6-2-11 0-6 3-11 8-11s8.5 5 9 12c1 8-1.5 14-7 15z") }
    val standing by lazy { path("M30 34v20M30 54v24M30 38l14 3") }
    val squatting by lazy { path("M66 45l-5 17 17 2-2 15M65 49l18-3") }
    val down by lazy { path("M50 26v26m-5-6l5 6 5-6") }
    val cup by lazy { path("M27 34h30v22a10 10 0 0 1-10 10H37a10 10 0 0 1-10-10z") }
    val handle by lazy { path("M57 39h4a7 7 0 0 1 0 14h-4") }
    val steam by lazy { path("M36 28c-2-3 2-5 0-9M46 28c-2-3 2-5 0-9") }
}

private fun DrawScope.line(p: Path, color: Color, width: Float, alpha: Float = 1f) =
    drawPath(p, color, alpha, Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))

private fun DrawScope.block(color: Color, x: Float, y: Float, w: Float, h: Float, r: Float = 0f, alpha: Float = 1f) =
    drawRoundRect(color, Offset(x, y), Size(w, h), CornerRadius(r), alpha = alpha)

private fun check(x: Float, y: Float, s: Float): Path = Path().apply {
    moveTo(x, y)
    relativeLineTo(2.7f * s, 2.8f * s)
    relativeLineTo(5f * s, -5.4f * s)
}

private val BARS = floatArrayOf(3f, 1.5f, 1.5f, 4f, 2f, 1.5f, 3f, 1.5f, 2f, 4.5f, 1.5f, 3f, 2f, 1.5f, 4f, 1.5f, 3f)

private fun DrawScope.shapes(kind: Kind) {
    val snow = Color(0xFFF7F1E6)
    when (kind) {
        Kind.LIGHT -> {
            drawCircle(Color(0xFFFFC062), 40f, Offset(52f, 50f))
            drawCircle(Color(0xFFFFE2A6), 27f, Offset(52f, 50f))
            drawPath(Art.bulb, Color(0xFFFFFDF4))
            line(Art.socket, Color(0xFF7A4A0C), 3f)
            line(Art.wire, Color(0xFFF2A33A), 2.6f)
        }
        Kind.BARCODE -> {
            val ink = Color(0xFF14252E)
            var x = 16f
            BARS.forEachIndexed { i, w ->
                block(ink, x, 20f, w, if (i % 5 == 0) 51f else 45f)
                x += w + if (i % 3 != 0) 1.7f else 2.6f
            }
            block(Color(0xFFF0523D), 6f, 34f, 92f, 20f, alpha = .13f)
            block(Color(0xFFF0523D), 6f, 42f, 92f, 3.2f, 1.6f)
        }
        Kind.SPOT -> {
            line(Art.finder, snow, 4f)
            drawPath(Art.faucet, snow)
            block(snow, 42f, 30f, 7f, 9f)
            block(snow, 37f, 27f, 17f, 5f, 2.5f)
            drawPath(Art.drop, Color(0xFF8FD3E6))
        }
        Kind.MATHS -> Unit
        Kind.TYPE -> block(Color(0xFFEF7B5B), 49.5f, 50f, 2.4f, 14f, 1.2f)
        Kind.QUIZ -> {
            for (i in 0..3) {
                val on = i == 2
                block(if (on) Color(0xFFFFF8E8) else snow, 14f, 14f + 17 * i, 76f, 13f, 6.5f, if (on) 1f else .28f)
            }
            line(check(75f, 54.5f, 1.1f), Color(0xFF2F6B41), 2.6f)
        }
        Kind.MEMORY -> for (i in 0..8) {
            val on = i == 1 || i == 3 || i == 8
            block(if (on) Color(0xFFFFC062) else Color(0xFF2B4670), 21f + i % 3 * 22, 13f + i / 3 * 22, 19f, 19f, 6f)
        }
        Kind.TARGETS -> {
            val cream = Color(0xFFFFF3E4)
            for (i in 0..2) {
                val y = 22f + 20 * i
                val c = Offset(24f, y + 3)
                if (i < 2) drawCircle(cream, 8.7f, c) else drawCircle(cream, 7.5f, c, style = Stroke(2.4f))
                if (i < 2) line(check(20.5f, y + 3, .92f), Color(0xFFC4573A), 2.4f)
                block(cream, 40f, y, floatArrayOf(46f, 36f, 26f)[i], 6.5f, 3.25f, if (i < 2) 1f else .55f)
            }
        }
        Kind.STEPS -> {
            val ink = Color(0xFF153528)
            drawPath(Art.leftFoot, ink)
            drawOval(ink, Offset(26.5f, 68f), Size(11f, 10f))
            translate(34f, -18f) {
                drawPath(Art.rightFoot, ink)
                drawOval(ink, Offset(24.5f, 68f), Size(11f, 10f))
            }
        }
        Kind.SHAKE -> for (r in listOf(-16f, 16f, 0f)) rotate(r, Offset(52f, 74f)) {
            val on = r == 0f
            block(Color(0xFFF1EAFB), 36f, 16f, 32f, 58f, 8f, if (on) 1f else .34f)
            block(kind.card, 40f, 22f, 24f, 42f, 3f, if (on) .55f else .10f)
        }
        Kind.SQUATS -> {
            val ink = Color(0xFF4A2C12)
            line(Art.standing, ink, 6.5f, .34f)
            drawCircle(ink, 7f, Offset(30f, 22f), .34f)
            line(Art.squatting, ink, 6.5f)
            drawCircle(ink, 7.5f, Offset(68f, 33f))
            line(Art.down, ink, 3f, .6f)
        }
        Kind.FIND -> {
            val violet = Color(0xFF5B4B9A)
            val dark = Color(0xFF2C2154)
            drawPath(Art.cup, violet)
            line(Art.handle, violet, 4.5f)
            line(Art.steam, violet, 3f)
            drawCircle(Color.White, 17f, Offset(66f, 55f), .55f)
            drawCircle(dark, 17f, Offset(66f, 55f), style = Stroke(5f))
            drawLine(dark, Offset(78f, 68f), Offset(88f, 79f), 7f, StrokeCap.Round)
        }
    }
}

private fun DrawScope.letters(kind: Kind, m: TextMeasurer, x0: Float, y0: Float, k: Float) {
    /** Text in units of the card, whatever the tile's real size and the phone's text size are. */
    fun words(text: String, x: Float, baseline: Float, size: Double, weight: Int, color: Color, anchor: Float = 0f) {
        val laid = m.measure(text, Type.of(size * k / density / fontScale, weight, 1.2, 0.0))
        drawText(laid, color, Offset(x0 + x * k - laid.size.width * anchor, y0 + baseline * k - laid.firstBaseline))
    }
    val ink = Color(0xFF14252E)
    when (kind) {
        Kind.BARCODE -> words("8 901030 865275", 50f, 82f, 9.5, 560, ink, .5f)
        Kind.TYPE -> {
            val faint = Color(0xFFB9AF9B)
            words("WE, THE", 13f, 29f, 11.5, 700, ink)
            words("PEOPLE OF", 13f, 45f, 11.5, 700, ink)
            words("INDIA,", 13f, 61f, 11.5, 700, ink)
            words("having", 54f, 61f, 11.5, 560, faint)
            words("solemnly re", 13f, 77f, 11.5, 560, faint)
        }
        Kind.QUIZ -> {
            words("A", 21f, 24.2f, 9.0, 700, Color.White, .5f)
            words("B", 21f, 41.2f, 9.0, 700, Color.White, .5f)
            words("Art. 32", 24f, 58.2f, 9.5, 700, Color(0xFF234A30))
            words("D", 21f, 75.2f, 9.0, 700, Color.White, .5f)
        }
        Kind.STEPS -> words("30", 86f, 82f, 19.0, 720, Color(0xFF153528), .5f)
        else -> Unit
    }
}
