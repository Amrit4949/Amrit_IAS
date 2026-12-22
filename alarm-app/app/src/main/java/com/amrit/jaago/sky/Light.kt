package com.amrit.jaago.sky

/**
 * The colour of the sky as one number, so it can be slid and animated:
 * 0 night, 1 first light, 2 before sunrise, 3 sunrise, 4 morning, 5 day, 6 dusk,
 * and 7 is night again.
 */
object Light {

    const val NIGHT = 0f
    const val FIRST = 1f
    const val CIVIL = 2f
    const val SUNRISE = 3f
    const val MORNING = 4f
    const val DAY = 5f
    const val DUSK = 6f

    fun at(minute: Int, sun: SunTimes): Float {
        val r = sun.sunrise
        val s = sun.sunset
        val m = minute.toFloat()
        return when {
            m < r - 66 -> NIGHT
            m < r - 46 -> ramp(m, r - 66, r - 46, NIGHT)
            m < r - 28 -> ramp(m, r - 46, r - 28, FIRST)
            m < r -> ramp(m, r - 28, r, CIVIL)
            m < r + 24 -> ramp(m, r, r + 24, SUNRISE)
            m < r + 100 -> ramp(m, r + 24, r + 100, MORNING)
            m < s - 64 -> DAY
            m < s + 4 -> ramp(m, s - 64, s + 4, DAY)
            m < s + 22 -> DUSK
            m < s + 60 -> ramp(m, s + 22, s + 60, DUSK)
            else -> NIGHT
        }
    }

    private fun ramp(m: Float, from: Int, to: Int, base: Float): Float =
        (base + (m - from) / (to - from)).let { if (it >= 7f) 0f else it }

    /** Dark ink on a bright sky, cream on a dark one. Nothing in between. */
    fun wantsDarkInk(light: Float): Boolean = light > 2.49f && light < 5.5f

    fun stars(light: Float): Float = when {
        light <= 0.7f -> 1f
        light < 1.9f -> 1f - (light - 0.7f) / 1.2f
        light < 6.3f -> 0f
        else -> ((light - 6.3f) / 0.7f).coerceIn(0f, 1f)
    }
}
