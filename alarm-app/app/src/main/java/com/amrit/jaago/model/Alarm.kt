package com.amrit.jaago.model

import com.amrit.jaago.ui.scene.Dawn
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

/** The noise that gets made. All of them except SYSTEM are generated on the fly. */
enum class SoundProfile(
    val id: String,
    val title: String,
    val blurb: String
) {
    SCREECH("screech", "Dissonant screech", "Two clashing tones. The worst."),
    SIREN("siren", "Rising siren", "Up and down, like an air raid."),
    STAB("stab", "Pulse stab", "Hard pulses, right in the ear."),
    KLAXON("klaxon", "Klaxon", "A two-note factory horn."),
    AIRHORN("airhorn", "Air horn", "A fat blast, like at a stadium."),
    DEEP("deep", "Deep 520 Hz siren", "A low tone tuned for deep sleep."),
    SYSTEM("system", "The phone’s own tone", "Your usual ringtone. Merciful.");

    companion object {
        fun from(id: String?): SoundProfile = values().firstOrNull { it.id == id } ?: SCREECH
    }
}

/** The gentle sound that plays for the first minute before the siren. */
enum class GentleSound(val id: String, val title: String, val blurb: String) {
    BELLS("bells", "Temple bells", "A slow bell at dawn, with the echo of a stone temple."),
    TANPURA("tanpura", "Tanpura drone", "The drone of a tanpura: calm, steady, and rising."),
    RAGA("raga", "Raga Bhairav", "Flute and tanpura. The raga of daybreak.");

    companion object {
        fun from(id: String?): GentleSound = values().firstOrNull { it.id == id } ?: BELLS
    }
}

/** Ambient sounds for wind-down. Each is a loopable procedural texture. */
enum class AmbientSound(val id: String, val title: String) {
    RAIN("rain", "Rain"),
    RIVER("river", "River"),
    TANPURA("tanpura", "Tanpura"),
    FOREST("forest", "Forest"),
    FAN("fan", "Fan");

    companion object {
        fun from(id: String?): AmbientSound? = values().firstOrNull { it.id == id }
    }
}

data class Alarm(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val enabled: Boolean = true,
    /** java.util.Calendar day-of-week values (1 = Sunday .. 7 = Saturday). Empty means one-shot. */
    val days: Set<Int> = emptySet(),
    val sound: SoundProfile = SoundProfile.SCREECH,
    val vibrate: Boolean = true,
    /** Alarm stream volume while ringing, as a percentage of the phone's maximum. */
    val volumePercent: Int = 100,
    /** Drives the synthesised tone harder into clipping, which sounds louder. */
    val extraLoud: Boolean = true,
    /** Created from the Quick alarm sheet; deleted once it has rung. */
    val isQuick: Boolean = false,
    val snoozeMinutes: Int = 0,
    val maxSnoozes: Int = 2,
    val challenges: List<ChallengeSpec> = emptyList(),
    val autoSilenceMinutes: Int = 15,
    val strictTyping: Boolean = false,
    /** "auto" for the painted landscape, or "photo:<file>" for the user's own picture. */
    val wallpaper: String = "auto",
    /** Seconds over which the sound climbs from quiet to full. 0 means straight in. */
    val rampSeconds: Int = 0,
    /** One minute of gentle sound before the siren. */
    val gentleFirst: Boolean = false,
    val gentleSound: GentleSound = GentleSound.BELLS,
    /** TTS speaks the time and targets when the alarm rings. */
    val speakTime: Boolean = false,
    /** Camera torch flashes while the alarm rings. */
    val flashTorch: Boolean = false,
    /** Force sound through the speaker, never earphones. */
    val speakerOnly: Boolean = true,
    /** Check five minutes after waking; re-ring if no answer. */
    val stillUpCheck: Boolean = false,
    val dawn: Dawn = Dawn.HIMALAYA
) {
    val snoozeEnabled: Boolean get() = snoozeMinutes > 0 && maxSnoozes > 0

    val minuteOfDay: Int get() = hour * 60 + minute

    /** The user's own picture, or null when the painted landscape is used. */
    val photo: String? get() = wallpaper.takeIf { it.startsWith(PHOTO_PREFIX) }

    /**
     * What has to be solved this time. Every snooze already used costs one more
     * question: added to the maths or the quiz if there is one, otherwise a
     * short maths mission of its own at the start.
     */
    fun missionsAfter(snoozesUsed: Int): List<ChallengeSpec> {
        if (snoozesUsed <= 0) return challenges
        val index = challenges.indexOfFirst { it is ChallengeSpec.Maths }.takeIf { it >= 0 }
            ?: challenges.indexOfFirst { it is ChallengeSpec.Quiz }
        if (index < 0) return listOf(ChallengeSpec.Maths(MathDifficulty.MEDIUM, snoozesUsed)) + challenges
        return challenges.mapIndexed { i, c ->
            when {
                i != index -> c
                c is ChallengeSpec.Maths -> c.copy(count = c.count + snoozesUsed)
                c is ChallengeSpec.Quiz -> c.copy(count = c.count + snoozesUsed)
                else -> c
            }
        }
    }

    /** "5:30" in 12 hour mode, "05:30" in 24 hour mode. */
    fun clockMain(is24: Boolean): String =
        if (is24) String.format(Locale.ENGLISH, "%02d:%02d", hour, minute)
        else String.format(Locale.ENGLISH, "%d:%02d", if (hour % 12 == 0) 12 else hour % 12, minute)

    /** "am" / "pm", or empty in 24 hour mode. */
    fun clockSuffix(is24: Boolean): String = if (is24) "" else if (hour < 12) "am" else "pm"

    fun clockFull(is24: Boolean): String =
        clockMain(is24) + clockSuffix(is24).let { if (it.isEmpty()) "" else " $it" }

    /** "Mon to Fri", "Every Sunday", "Mon, Wed, Fri": short enough for one line of a list. */
    fun daysText(): String {
        val on = DAY_ORDER.filter { it in days }
        val names = on.map { shortDayName(it) }
        // The first day of an unbroken run, also one that goes round the weekend.
        val start = on.singleOrNull { DAY_ORDER[(DAY_ORDER.indexOf(it) + 6) % 7] !in days }
        return when {
            on.isEmpty() -> "Once"
            on.size == 7 -> "Every day"
            on.size == 1 -> "Every " + longDayName(on[0])
            on.size == 2 -> names.joinToString(" and ")
            on.size == 6 && start != Calendar.MONDAY && start != Calendar.TUESDAY ->
                "Every day but " + shortDayName(DAY_ORDER.first { it !in days })
            start != null -> shortDayName(start) + " to " + shortDayName(DAY_ORDER[(DAY_ORDER.indexOf(start) + on.size - 1) % 7])
            on.size == 3 -> names.joinToString(", ")
            on.size == 4 -> names.joinToString(" ")
            else -> "All but " + DAY_ORDER.filter { it !in days }.joinToString(" and ") { shortDayName(it) }
        }
    }

    companion object {
        const val MAX_MISSIONS = 5
        const val PHOTO_PREFIX = "photo:"

        /** The ten-second test ring. Never stored in the list of alarms. */
        const val TEST_ID = 0

        /** Sunday first, the way the week is laid out on screen. */
        val DISPLAY_ORDER = listOf(
            Calendar.SUNDAY, Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY,
            Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY
        )

        val DAY_ORDER = listOf(
            Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY,
            Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY
        )
        val WEEKDAYS = setOf(
            Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY
        )
        val WEEKEND = setOf(Calendar.SATURDAY, Calendar.SUNDAY)

        fun letterDayName(day: Int): String = when (day) {
            Calendar.MONDAY -> "M"
            Calendar.TUESDAY -> "T"
            Calendar.WEDNESDAY -> "W"
            Calendar.THURSDAY -> "T"
            Calendar.FRIDAY -> "F"
            Calendar.SATURDAY -> "S"
            else -> "S"
        }

        fun shortDayName(day: Int): String = when (day) {
            Calendar.MONDAY -> "Mon"
            Calendar.TUESDAY -> "Tue"
            Calendar.WEDNESDAY -> "Wed"
            Calendar.THURSDAY -> "Thu"
            Calendar.FRIDAY -> "Fri"
            Calendar.SATURDAY -> "Sat"
            else -> "Sun"
        }

        fun longDayName(day: Int): String = when (day) {
            Calendar.MONDAY -> "Monday"
            Calendar.TUESDAY -> "Tuesday"
            Calendar.WEDNESDAY -> "Wednesday"
            Calendar.THURSDAY -> "Thursday"
            Calendar.FRIDAY -> "Friday"
            Calendar.SATURDAY -> "Saturday"
            else -> "Sunday"
        }
    }
}

/** A line in the wake-up log, so you can see how long it actually takes you to get up. */
data class WakeEvent(
    /** When this ring started. */
    val atMillis: Long,
    val label: String,
    val outcome: String,
    val secondsTaken: Int,
    /** When the alarm first rang that morning, before any snooze. */
    val firstRingMillis: Long = atMillis
) {
    val woke: Boolean get() = outcome.startsWith("Woke")
    val missed: Boolean get() = outcome.startsWith("Missed")

    /** The moment the noise was beaten. */
    val upMillis: Long get() = atMillis + secondsTaken * 1000L

    /** From the first ring to standing up, snoozes included. */
    val secondsToGetUp: Int get() = ((upMillis - firstRingMillis) / 1000L).toInt().coerceAtLeast(0)
}

// ---------------------------------------------------------------------------
// JSON (hand written on purpose: no annotation processor, nothing to go stale)
// ---------------------------------------------------------------------------

object AlarmJson {

    fun alarmToJson(a: Alarm): JSONObject {
        val o = JSONObject()
        o.put("id", a.id)
        o.put("hour", a.hour)
        o.put("minute", a.minute)
        o.put("label", a.label)
        o.put("enabled", a.enabled)
        o.put("days", JSONArray().also { arr -> a.days.sorted().forEach { arr.put(it) } })
        o.put("sound", a.sound.id)
        o.put("vibrate", a.vibrate)
        o.put("volumePercent", a.volumePercent)
        o.put("extraLoud", a.extraLoud)
        o.put("isQuick", a.isQuick)
        o.put("snoozeMinutes", a.snoozeMinutes)
        o.put("maxSnoozes", a.maxSnoozes)
        o.put("autoSilenceMinutes", a.autoSilenceMinutes)
        o.put("strictTyping", a.strictTyping)
        o.put("wallpaper", a.wallpaper)
        o.put("rampSeconds", a.rampSeconds)
        o.put("gentleFirst", a.gentleFirst)
        o.put("gentleSound", a.gentleSound.id)
        o.put("speakTime", a.speakTime)
        o.put("flashTorch", a.flashTorch)
        o.put("speakerOnly", a.speakerOnly)
        o.put("stillUpCheck", a.stillUpCheck)
        o.put("dawn", a.dawn.name)
        val ch = JSONArray()
        a.challenges.forEach { ch.put(MissionJson.write(it)) }
        o.put("challenges", ch)
        return o
    }

    fun alarmFromJson(o: JSONObject): Alarm {
        val days = mutableSetOf<Int>()
        o.optJSONArray("days")?.let { arr ->
            for (i in 0 until arr.length()) days.add(arr.optInt(i))
        }
        val challenges = mutableListOf<ChallengeSpec>()
        o.optJSONArray("challenges")?.let { arr ->
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { c -> MissionJson.read(c)?.let { challenges.add(it) } }
            }
        }
        return Alarm(
            id = o.optInt("id"),
            hour = o.optInt("hour").coerceIn(0, 23),
            minute = o.optInt("minute").coerceIn(0, 59),
            label = o.optString("label", ""),
            enabled = o.optBoolean("enabled", true),
            days = days,
            sound = SoundProfile.from(o.optString("sound")),
            vibrate = o.optBoolean("vibrate", true),
            volumePercent = o.optInt("volumePercent", 100).coerceIn(10, 100),
            extraLoud = o.optBoolean("extraLoud", true),
            isQuick = o.optBoolean("isQuick", false),
            snoozeMinutes = o.optInt("snoozeMinutes", 0),
            maxSnoozes = o.optInt("maxSnoozes", 2),
            challenges = challenges,
            autoSilenceMinutes = o.optInt("autoSilenceMinutes", 15),
            strictTyping = o.optBoolean("strictTyping", false),
            wallpaper = o.optString("wallpaper", "auto").ifBlank { "auto" },
            rampSeconds = o.optInt("rampSeconds", 0).coerceIn(0, 300),
            gentleFirst = o.optBoolean("gentleFirst", false),
            gentleSound = GentleSound.from(o.optString("gentleSound")),
            speakTime = o.optBoolean("speakTime", false),
            flashTorch = o.optBoolean("flashTorch", false),
            speakerOnly = o.optBoolean("speakerOnly", true),
            stillUpCheck = o.optBoolean("stillUpCheck", false),
            dawn = Dawn.byName(o.optString("dawn", null))
        )
    }

    fun eventToJson(e: WakeEvent): JSONObject = JSONObject()
        .put("at", e.atMillis)
        .put("label", e.label)
        .put("outcome", e.outcome)
        .put("seconds", e.secondsTaken)
        .put("first", e.firstRingMillis)

    fun eventFromJson(o: JSONObject): WakeEvent = WakeEvent(
        atMillis = o.optLong("at"),
        label = o.optString("label", ""),
        outcome = o.optString("outcome", ""),
        secondsTaken = o.optInt("seconds", 0),
        firstRingMillis = o.optLong("first", o.optLong("at"))
    )
}
