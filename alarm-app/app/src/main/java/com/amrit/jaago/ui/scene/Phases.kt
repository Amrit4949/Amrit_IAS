package com.amrit.jaago.ui.scene

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import com.amrit.jaago.R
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

internal val PHASES = listOf(
    Phase(R.drawable.him_sky_night, R.drawable.him_land_night, Color(0xFF07131A), Color(0xFFFFF7E4), Color(0xFFF3E5C8), Color(0xFF8F9EAB)),
    Phase(R.drawable.him_sky_first, R.drawable.him_land_first, Color(0xFF07131F), Color(0xFFFFF9EA), Color(0xFFFFE9C6), Color(0xFFF39A62)),
    Phase(R.drawable.him_sky_civil, R.drawable.him_land_civil, Color(0xFF0A1820), Color(0xFFFFFDF5), Color(0xFFFFF1DA), Color(0xFFFFC9A0)),
    Phase(R.drawable.him_sky_sunrise, R.drawable.him_land_sunrise, Color(0xFF0D1C23), Color(0xFF17324A), Color(0xFF2B3F56), Color(0xFF8B6B60)),
    Phase(R.drawable.him_sky_morning, R.drawable.him_land_morning, Color(0xFF0E2026), Color(0xFF0F3A55), Color(0xFF1B4C68), Color(0xFF7FA0AC)),
    Phase(R.drawable.him_sky_day, R.drawable.him_land_day, Color(0xFF0F2228), Color(0xFF0F3C5C), Color(0xFF1C5070), Color(0xFF86A9B6)),
    Phase(R.drawable.him_sky_dusk, R.drawable.him_land_dusk, Color(0xFF12131F), Color(0xFFFFF2E2), Color(0xFFFFD9C4), Color(0xFFC9828C))
)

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
