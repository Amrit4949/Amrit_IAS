package com.amrit.jaago.ui.scene

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import com.amrit.jaago.sky.Light

/** The seven lights the landscape was painted in, in the order the day goes. */
internal class Phase(
    val sky: Int,
    val land: Int,
    /** The colour the land sinks into, under lists and buttons. */
    val ground: Color,
    /** Numerals: top, middle, foot. */
    val top: Color,
    val middle: Color,
    val foot: Color
)

internal val PHASES: List<Phase> get() = activeDawn.phases

/** The dawn whose landscape is on screen right now. */
internal var activeDawn: Dawn = Dawn.HIMALAYA

/** Two neighbouring lights and how far we are between them. */
internal class Blend(light: Float) {
    private val wrapped = ((light % 7f) + 7f) % 7f
    val from: Int = wrapped.toInt().coerceIn(0, 6)
    val to: Int = (from + 1) % 7
    val t: Float = (wrapped - from).coerceIn(0f, 1f)

    val ground: Color get() = lerp(PHASES[from].ground, PHASES[to].ground, t)

    /**
     * Numeral colours. Where the ink turns from cream to dark or back, it turns
     * at once: half way would be a grey that vanishes against the sky.
     */
    fun numerals(): IntArray {
        val a = PHASES[from]
        val b = PHASES[to]
        val flips = from == 2 || from == 5
        val k = if (!flips) t else if (Light.wantsDarkInk(wrapped) == (from == 2)) 1f else 0f
        return intArrayOf(
            lerp(a.top, b.top, k).toArgb(), lerp(a.middle, b.middle, k).toArgb(), lerp(a.foot, b.foot, k).toArgb()
        )
    }
}

internal val NUMERAL_STOPS = floatArrayOf(0f, .5f, 1f)
