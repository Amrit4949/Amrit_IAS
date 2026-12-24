package com.amrit.jaago.ui.kit

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.amrit.jaago.R
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.MemoryLevel
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.Subject
import com.amrit.jaago.model.TypingDifficulty
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** The time now, fresh on every full minute and whenever the app comes back. */
@Composable
fun rememberNow(): State<Long> {
    val now = remember { mutableLongStateOf(Now.millis()) }
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                now.longValue = Now.millis()
                delay(60_000L - Now.millis() % 60_000L + 30L)
            }
        }
    }
    return now
}

@Composable
fun rememberIs24(): Boolean {
    val context = LocalContext.current
    return remember { DateFormat.is24HourFormat(context) }
}

/** Times, days and missions in the app's own words. */
object Say {

    private fun text(pattern: String, at: Long): String = SimpleDateFormat(pattern, Locale.ENGLISH).format(Date(at))

    fun calendar(at: Long): Calendar = Calendar.getInstance().apply { timeInMillis = at }

    fun minuteOf(at: Long): Int = calendar(at).let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) }

    /** "5:30", or "05:30" on a 24 hour clock. */
    fun clock(minute: Int, is24: Boolean): String {
        val h = minute / 60 % 24
        val m = (minute % 60).toString().padStart(2, '0')
        return if (is24) h.toString().padStart(2, '0') + ":" + m else "${if (h % 12 == 0) 12 else h % 12}:$m"
    }

    fun clock(at: Long, is24: Boolean): String = clock(minuteOf(at), is24)

    fun half(minute: Int, is24: Boolean): String = if (is24) "" else if (minute / 60 % 24 < 12) "am" else "pm"

    /** "5:30 am". */
    fun full(minute: Int, is24: Boolean): String = (clock(minute, is24) + " " + half(minute, is24)).trim()

    fun full(at: Long, is24: Boolean): String = full(minuteOf(at), is24)

    /** Whole days from today to [at]: 0 today, 1 tomorrow. */
    fun daysAway(at: Long, now: Long): Int {
        fun midnight(t: Long) = calendar(t).apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return Math.round((midnight(at) - midnight(now)) / 86_400_000.0).toInt()
    }

    /** "Today", "Tomorrow" or "Wednesday". */
    fun day(at: Long, now: Long): String = when (val d = daysAway(at, now)) {
        0 -> "Today"
        1 -> "Tomorrow"
        else -> if (d in 2..6) weekday(at) else text("d MMMM", at)
    }

    /**
     * "Tomorrow morning", "Tonight", "Thursday afternoon": when the next alarm is, the
     * way people say it. The hours after midnight belong to the night before.
     */
    fun whenIsIt(at: Long, now: Long): String {
        val hour = minuteOf(at) / 60
        val small = hour < 4
        val days = daysAway(at, now) - if (small) 1 else 0
        val part = when (hour) {
            in 4..11 -> "morning"
            in 12..16 -> "afternoon"
            in 17..20 -> "evening"
            else -> "night"
        }
        return when {
            days <= 0 -> if (part == "night") "Tonight" else "This $part"
            days == 1 -> "Tomorrow $part"
            days >= 7 -> "Next ${weekday(at)}"
            small -> "Early ${weekday(at)}"
            else -> "${weekday(at)} $part"
        }
    }

    fun weekday(at: Long): String = text("EEEE", at)

    /** "Wednesday, 19 May". */
    fun date(at: Long): String = text("EEEE, d MMMM", at)

    fun month(at: Long): String = text("MMMM", at)

    fun year(at: Long): String = text("yyyy", at)

    fun greeting(minute: Int, name: String): String {
        val part = when (minute / 60) {
            // Whoever gets up at three is up for the day.
            in 2..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
        return if (name.isBlank()) part else "$part, ${name.trim()}"
    }

    // ----- missions -----

    fun name(c: ChallengeSpec): String = when (c) {
        is ChallengeSpec.Light -> "Light on"
        is ChallengeSpec.Barcode -> "Barcode"
        is ChallengeSpec.PhotoSpot -> "Photo spot"
        is ChallengeSpec.Maths -> "Maths"
        is ChallengeSpec.Typing -> "Type it out"
        is ChallengeSpec.Quiz -> "Quiz"
        is ChallengeSpec.Memory -> "Memory"
        is ChallengeSpec.Targets -> "Targets"
        is ChallengeSpec.Steps -> "Steps"
        is ChallengeSpec.Shake -> "Shake"
        is ChallengeSpec.Squats -> "Squats"
        is ChallengeSpec.FindIt -> "Find it"
    }

    /** One word, for the small print under a dot. */
    fun shortName(c: ChallengeSpec): String = when (c) {
        is ChallengeSpec.Typing -> "Type"
        is ChallengeSpec.PhotoSpot -> "Photo"
        else -> name(c)
    }

    /** "3 hard questions". */
    fun detail(c: ChallengeSpec): String = when (c) {
        is ChallengeSpec.Light -> "Turn on the room light, ${c.lux} lux"
        is ChallengeSpec.Barcode -> c.label.ifBlank { "Scan the saved code" }
        is ChallengeSpec.PhotoSpot -> c.label.ifBlank { "The place in your picture" }
        is ChallengeSpec.Maths -> "${c.count} ${word(c.difficulty)} ${many(c.count, "question")}"
        is ChallengeSpec.Typing -> "${c.count} ${if (c.difficulty == TypingDifficulty.VERY_HARD) "very hard" else "hard"} ${many(c.count, "paragraph")}"
        is ChallengeSpec.Quiz -> "${c.count} ${many(c.count, "question")}, ${subjects(c.subjects)}"
        is ChallengeSpec.Memory -> "${c.count} ${c.level.title.lowercase(Locale.ENGLISH)} ${many(c.count, "round")}"
        is ChallengeSpec.Targets -> if (c.count == 1) "Write today’s target" else "Write ${c.count} targets for today"
        is ChallengeSpec.Steps -> "Walk ${c.count} steps"
        is ChallengeSpec.Shake -> "Shake the phone ${c.count} times"
        is ChallengeSpec.Squats -> "Do ${c.count} squats"
        is ChallengeSpec.FindIt -> when {
            c.items.size == 1 -> "Find ${c.items.first().ask}"
            c.count == 1 -> "One of ${c.items.size} things at home"
            else -> "${c.count} of ${c.items.size} things at home"
        }
    }

    /** "all subjects", "history and economy", "polity". */
    fun subjects(set: Set<Subject>): String {
        val names = set.sorted().map { it.title.lowercase(Locale.ENGLISH) }
        return when (names.size) {
            0, Subject.values().size -> "all subjects"
            1 -> names[0]
            2 -> names[0] + " and " + names[1]
            else -> "${names.size} subjects"
        }
    }

    /** "round" or "rounds". */
    fun many(n: Int, one: String): String = if (n == 1) one else one + "s"

    fun word(d: MathDifficulty): String = d.title.lowercase(Locale.ENGLISH)

    fun icon(c: ChallengeSpec, filled: Boolean = false): Int = when (c) {
        is ChallengeSpec.Light -> if (filled) R.drawable.ic_lightbulb_fill else R.drawable.ic_lightbulb
        is ChallengeSpec.Barcode -> R.drawable.ic_barcode_scanner
        is ChallengeSpec.PhotoSpot -> if (filled) R.drawable.ic_photo_camera_fill else R.drawable.ic_photo_camera
        is ChallengeSpec.Maths -> if (filled) R.drawable.ic_calculate_fill else R.drawable.ic_calculate
        is ChallengeSpec.Typing -> if (filled) R.drawable.ic_keyboard_fill else R.drawable.ic_keyboard
        is ChallengeSpec.Quiz -> if (filled) R.drawable.ic_quiz_fill else R.drawable.ic_quiz
        is ChallengeSpec.Memory -> if (filled) R.drawable.ic_grid_view_fill else R.drawable.ic_grid_view
        is ChallengeSpec.Targets -> R.drawable.ic_checklist
        is ChallengeSpec.Steps -> if (filled) R.drawable.ic_footprint_fill else R.drawable.ic_footprint
        is ChallengeSpec.Shake -> if (filled) R.drawable.ic_mobile_vibrate_fill else R.drawable.ic_mobile_vibrate
        is ChallengeSpec.Squats -> R.drawable.ic_squat
        is ChallengeSpec.FindIt -> if (filled) R.drawable.ic_image_search_fill else R.drawable.ic_image_search
    }

    /** An honest guess at how long it takes somebody who just woke up. */
    fun seconds(c: ChallengeSpec): Int = when (c) {
        is ChallengeSpec.Light -> 30
        is ChallengeSpec.PhotoSpot -> 45
        is ChallengeSpec.Quiz -> c.count * 20
        is ChallengeSpec.Memory -> c.count * when (c.level) {
            MemoryLevel.EASY -> 8
            MemoryLevel.MEDIUM -> 11
            MemoryLevel.HARD -> 15
        }
        is ChallengeSpec.Targets -> c.count * 25
        is ChallengeSpec.Steps -> 5 + c.count * 7 / 10
        is ChallengeSpec.Shake -> c.count * 4 / 10
        is ChallengeSpec.Squats -> c.count * 5 / 2
        is ChallengeSpec.FindIt -> c.count * 35
        is ChallengeSpec.Maths -> c.count * when (c.difficulty) {
            MathDifficulty.EASY -> 8
            MathDifficulty.MEDIUM -> 15
            MathDifficulty.HARD -> 30
        }
        is ChallengeSpec.Typing -> c.count * (if (c.difficulty == TypingDifficulty.VERY_HARD) 110 else 60)
        is ChallengeSpec.Barcode -> 45
    }

    /** What an alarm asks for, where there is little room: "Maths, barcode", "3 missions". */
    fun missions(list: List<ChallengeSpec>): String {
        val kinds = list.map { if (it is ChallengeSpec.Typing) "Typing" else name(it) }
        return when {
            kinds.isEmpty() -> "No missions"
            kinds.size == 1 -> kinds[0]
            kinds.size == 2 && kinds[0] != kinds[1] -> kinds[0] + ", " + kinds[1].lowercase(Locale.ENGLISH)
            else -> "${kinds.size} missions"
        }
    }

    /** "2 missions, about 3 min". */
    fun effort(list: List<ChallengeSpec>): String {
        if (list.isEmpty()) return "No missions"
        val total = list.sumOf { seconds(it) }
        val time = if (total < 50) "under a minute" else "about ${Math.round(total / 60.0).coerceAtLeast(1)} min"
        return (if (list.size == 1) "1 mission" else "${list.size} missions") + ", $time"
    }

    fun trail(list: List<ChallengeSpec>): List<TrailNode> =
        (if (list.isEmpty()) listOf(TrailNode(R.drawable.ic_notifications_active_fill, "It rings"))
        else list.map { TrailNode(icon(it), shortName(it)) }) +
            TrailNode(R.drawable.ic_light_mode_fill, "Awake", Step.SUN)

    /** "48 s", "6 min", "1 h 10 min": how long it took. */
    fun took(seconds: Int): String {
        val minutes = Math.round(seconds / 60.0).toInt()
        return when {
            seconds < 60 -> "$seconds s"
            minutes < 60 -> "$minutes min"
            minutes % 60 == 0 -> "${minutes / 60} h"
            else -> "${minutes / 60} h ${minutes % 60} min"
        }
    }

    /** The name of a day or two: "22 minutes", "1 minute". */
    fun minutes(n: Int): String = if (n == 1) "1 minute" else "$n minutes"

    /** "5 h 40 min", "7 h", "45 min": a duration in minutes. */
    fun hours(m: Int): String = when {
        m < 60 -> "$m min"
        m % 60 == 0 -> "${m / 60} h"
        else -> "${m / 60} h ${m % 60} min"
    }

    // ----- the other settings -----

    fun snooze(a: Alarm): String = when {
        !a.snoozeEnabled -> "No snooze"
        a.maxSnoozes == 1 -> "Snooze once, ${a.snoozeMinutes} minutes"
        else -> "Snooze up to ${a.maxSnoozes} times, ${a.snoozeMinutes} minutes"
    }

    fun sound(a: Alarm): String {
        val parts = ArrayList<String>()
        parts += if (a.volumePercent >= 100) "Full volume" else "${a.volumePercent}% volume"
        if (a.rampSeconds > 0) parts += "slowly over " + (if (a.rampSeconds < 60) "${a.rampSeconds} s" else "${a.rampSeconds / 60} min")
        if (a.extraLoud) parts += "extra loud"
        if (a.vibrate) parts += "buzzing"
        return parts.joinToString(", ")
    }

    fun days(a: Alarm, at: Long?, now: Long): String {
        val base = if (a.days.isNotEmpty()) a.daysText() else if (at != null) day(at, now) + ", once" else "Once"
        val skip = AlarmStore.skipDay(a.id)
        val oneOff = AlarmStore.oneOff(a.id)
        return when {
            skip > 0 && a.days.isNotEmpty() -> "$base (skipping next)"
            oneOff != null && a.days.isNotEmpty() -> "$base (next at ${Alarm(0, oneOff.second, oneOff.third).clockFull(false)})"
            else -> base
        }
    }
}
