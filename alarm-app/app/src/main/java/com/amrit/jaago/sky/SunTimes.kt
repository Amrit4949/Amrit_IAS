package com.amrit.jaago.sky

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

/** Sunrise and sunset as minutes after midnight, on the phone's clock. */
data class SunTimes(val sunrise: Int, val sunset: Int) {

    companion object {

        /**
         * The standard sunrise equation (NOAA). Good to about a minute for India,
         * worked out on the phone: no internet and no location permission.
         */
        fun on(day: Calendar, place: Place): SunTimes {
            val noon = day.clone() as Calendar
            noon.set(Calendar.HOUR_OF_DAY, 12)
            noon.set(Calendar.MINUTE, 0)
            noon.set(Calendar.SECOND, 0)
            noon.set(Calendar.MILLISECOND, 0)
            val offsetMinutes = noon.timeZone.getOffset(noon.timeInMillis) / 60_000.0
            val leap = noon.getActualMaximum(Calendar.DAY_OF_YEAR)
            val g = 2 * Math.PI / leap * (noon.get(Calendar.DAY_OF_YEAR) - 1)

            val equationOfTime = 229.18 * (0.000075 + 0.001868 * cos(g) - 0.032077 * sin(g) -
                0.014615 * cos(2 * g) - 0.040849 * sin(2 * g))
            val declination = 0.006918 - 0.399912 * cos(g) + 0.070257 * sin(g) -
                0.006758 * cos(2 * g) + 0.000907 * sin(2 * g) -
                0.002697 * cos(3 * g) + 0.00148 * sin(3 * g)

            val lat = Math.toRadians(place.latitude)
            // 90.833 degrees: the edge of the sun, bent upwards by the air.
            val cosHour = (cos(Math.toRadians(90.833)) / (cos(lat) * cos(declination)) -
                tan(lat) * tan(declination)).coerceIn(-1.0, 1.0)
            val hourAngle = Math.toDegrees(acos(cosHour))
            val solarNoon = 720 - 4 * place.longitude - equationOfTime + offsetMinutes
            return SunTimes(
                wrap((solarNoon - 4 * hourAngle).roundToInt()),
                wrap((solarNoon + 4 * hourAngle).roundToInt())
            )
        }

        fun at(millis: Long, place: Place, zone: TimeZone = TimeZone.getDefault()): SunTimes =
            on(Calendar.getInstance(zone).apply { timeInMillis = millis }, place)

        private fun wrap(minutes: Int): Int = minutes - 1440 * floor(minutes / 1440.0).toInt()
    }
}

/** "28 minutes before sunrise": where a clock time sits in the day. */
object SunPhrase {

    fun of(minute: Int, sun: SunTimes): String {
        val fromRise = signed(minute - sun.sunrise)
        val fromSet = signed(minute - sun.sunset)
        return when {
            fromRise in -NEAR..NEAR -> relative(fromRise, "sunrise")
            fromSet in -NEAR..NEAR -> relative(fromSet, "sunset")
            minute in sun.sunrise..719 -> "In the morning"
            minute in 720..779 -> "Around noon"
            minute in 780..sun.sunset -> "In the afternoon"
            minute < sun.sunrise -> "Deep in the night"
            else -> "Late in the evening"
        }
    }

    private fun relative(diff: Int, what: String): String {
        if (diff == 0) return "Exactly at $what"
        val m = kotlin.math.abs(diff)
        val length = when {
            m == 1 -> "1 minute"
            m < 60 -> "$m minutes"
            m % 60 == 0 -> "${m / 60} h"
            else -> "${m / 60} h ${m % 60} min"
        }
        return "$length ${if (diff < 0) "before" else "after"} $what"
    }

    /** Shortest way round the clock, so 23:50 is close to 0:10. */
    private fun signed(d: Int): Int {
        var x = d % 1440
        if (x > 720) x -= 1440
        if (x < -720) x += 1440
        return x
    }

    private const val NEAR = 150
}
