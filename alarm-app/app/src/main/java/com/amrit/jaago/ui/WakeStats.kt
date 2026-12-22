package com.amrit.jaago.ui

import com.amrit.jaago.model.Now
import com.amrit.jaago.model.WakeEvent
import kotlin.math.abs
import java.util.Calendar

/** What the wake-up log says about one day. */
class Morning(
    /** Minutes after midnight when the alarm was beaten, or null when it was not. */
    val up: Int?,
    val missed: Boolean,
    val events: List<WakeEvent>
)

/** How somebody usually gets up. Minutes after midnight. */
class Rhythm(val usual: Int, val within: Int, val recent: List<Int>)

/** Numbers derived from the wake-up log. */
object WakeStats {

    /** Rings this many minutes apart still belong to the same habit. */
    private const val SAME_ALARM = 40

    private fun minuteOf(millis: Long): Int =
        Calendar.getInstance().apply { timeInMillis = millis }.let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) }

    /**
     * The days of one month (month 0 is January), by day of the month. A day takes
     * the colour of its first beaten alarm, so an afternoon nap never repaints it.
     */
    fun month(history: List<WakeEvent>, year: Int, month: Int): Map<Int, Morning> {
        val c = Calendar.getInstance()
        val days = HashMap<Int, MutableList<WakeEvent>>()
        for (e in history) {
            c.timeInMillis = e.atMillis
            if (c.get(Calendar.YEAR) == year && c.get(Calendar.MONTH) == month) {
                days.getOrPut(c.get(Calendar.DAY_OF_MONTH)) { mutableListOf() }.add(e)
            }
        }
        return days.mapValues { (_, list) ->
            val events = list.sortedBy { it.atMillis }
            Morning(events.firstOrNull { it.woke }?.let { minuteOf(it.upMillis) }, events.any { it.missed }, events)
        }
    }

    /**
     * The usual time of the first ring, and how close to it the last mornings
     * were. Null until there are three. Naps in the afternoon do not count, and
     * neither does the day with an alarm of its own, like a late one on Sunday.
     */
    fun rhythm(history: List<WakeEvent>, take: Int = 12): Rhythm? {
        val mornings = history.filter { it.woke }.groupBy { dayKey(it.atMillis) }.values
            .map { day -> day.minByOrNull { it.atMillis }!! }
            .filter { minuteOf(it.firstRingMillis) in 120..719 }
            .sortedByDescending { it.atMillis }
        if (mornings.size < 3) return null
        val rings = mornings.take(take).map { minuteOf(it.firstRingMillis) }.sorted()
        val usual = rings[rings.size / 2]
        val ups = mornings.filter { abs(minuteOf(it.firstRingMillis) - usual) <= SAME_ALARM }
            .take(take).reversed().map { minuteOf(it.upMillis) }
        if (ups.size < 3) return null
        val off = ups.map { abs(it - usual) }.sorted()
        return Rhythm(usual, off[((off.size - 1) * .8).toInt()].coerceAtLeast(1), ups)
    }

    private fun dayKey(millis: Long): Int {
        val c = Calendar.getInstance().apply { timeInMillis = millis }
        return c.get(Calendar.YEAR) * 1000 + c.get(Calendar.DAY_OF_YEAR)
    }

    private fun previousDay(key: Int): Int {
        val c = Calendar.getInstance().apply {
            set(Calendar.YEAR, key / 1000)
            set(Calendar.DAY_OF_YEAR, key % 1000)
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return c.get(Calendar.YEAR) * 1000 + c.get(Calendar.DAY_OF_YEAR)
    }

    /**
     * Consecutive days, counting back from today or yesterday, on which at least
     * one alarm was beaten. A missed alarm on a day breaks it.
     */
    fun streak(history: List<WakeEvent>, now: Long = Now.millis()): Int {
        if (history.isEmpty()) return 0
        val byDay = HashMap<Int, MutableList<WakeEvent>>()
        for (e in history) byDay.getOrPut(dayKey(e.atMillis)) { mutableListOf() }.add(e)
        fun beaten(day: Int): Boolean {
            val events = byDay[day] ?: return false
            return events.any { it.outcome.startsWith("Woke") } && events.none { it.outcome.startsWith("Missed") }
        }
        var day = dayKey(now)
        // Today may not have had its alarm yet; start from yesterday in that case.
        if (!beaten(day)) day = previousDay(day)
        var count = 0
        while (beaten(day)) {
            count++
            day = previousDay(day)
        }
        return count
    }

    fun bestStreak(history: List<WakeEvent>): Int {
        if (history.isEmpty()) return 0
        val days = history
            .filter { it.outcome.startsWith("Woke") }
            .map { dayKey(it.atMillis) }
            .toSortedSet()
        val missed = history.filter { it.outcome.startsWith("Missed") }.map { dayKey(it.atMillis) }.toSet()
        var best = 0
        var run = 0
        var prev = -1
        for (d in days) {
            if (d in missed) {
                run = 0
                prev = -1
                continue
            }
            run = if (prev != -1 && previousDay(d) == prev) run + 1 else 1
            best = maxOf(best, run)
            prev = d
        }
        return best
    }

    /** "Sleep by 10:30 pm for 7 h" for an alarm at [alarmAt]. */
    fun sleepByMillis(alarmAt: Long, hours: Int = 7): Long = alarmAt - hours * 3_600_000L
}
