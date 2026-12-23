package com.amrit.jaago

import com.amrit.jaago.alarm.AlarmService
import com.amrit.jaago.alarm.Ringing
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.TypingDifficulty
import com.amrit.jaago.model.WakeEvent
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.ring.Phase
import com.amrit.jaago.ui.ring.RingFlow
import com.amrit.jaago.ui.ring.RingSession
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.ParameterizedRobolectricTestRunner.Parameters
import org.robolectric.annotation.Config

typealias Shot = Studio.() -> Unit

private fun shot(name: String, work: Shot): Pair<String, Shot> = name to work

private fun Studio.home(hour: Int, minute: Int) {
    phone.allow()
    time(hour, minute)
    alarms()
    app(Screen.HOME)
}

/** The Set page for a 5:00 alarm that is already there. */
private fun Studio.edit(hour: Int = 5, minute: Int = 0, change: (Alarm) -> Alarm = { it }) {
    phone.allow()
    time(22, 48)
    val a = add(change(alarms().copy(hour = hour, minute = minute)))
    app(Screen.HOME) { edit(a, false) }
}

private fun Studio.missions(vararg list: ChallengeSpec) {
    phone.allow()
    time(22, 49)
    val a = add(alarm(5, 0).copy(challenges = list.toList()))
    app(Screen.HOME) { edit(a, false); open(Screen.MISSIONS) }
}

val PAGES: Map<String, Shot> = linkedMapOf(
    shot("home_night") { home(22, 48) },
    shot("home_dawn") { home(4, 52) },
    shot("home_sunrise") { home(5, 31) },
    shot("home_noon") { home(12, 30) },
    shot("home_dusk") { home(19, 12) },
    shot("home_buttons") { buttons = true; home(22, 48) },
    shot("home_photo") {
        phone.allow()
        time(21, 5)
        add(alarm(5, 0, "Polity").copy(challenges = listOf(MATHS), wallpaper = photo()))
        app(Screen.HOME)
    },
    shot("home_empty") { phone.allow(); time(18, 40); app(Screen.HOME) },
    shot("home_off") {
        AlarmStore.userName = "Asha"
        time(8, 40)
        add(alarm(5, 0, "Polity").copy(enabled = false))
        add(alarm(6, 0).copy(enabled = false, challenges = listOf(MATHS, TYPING)))
        app(Screen.HOME)
    },
    shot("home_many") {
        phone.allow()
        time(22, 48)
        alarms()
        add(alarm(4, 15, "Current affairs, The Hindu and Yojana").copy(days = setOf(java.util.Calendar.SATURDAY), challenges = listOf(MATHS)))
        add(alarm(8, 0).copy(challenges = listOf(MATHS, TYPING)))
        add(alarm(12, 5).copy(days = Alarm.DAY_ORDER.toSet(), challenges = listOf(MATHS, TYPING, CODE)))
        // Monday, Wednesday, Friday; then four days; then all but two
        add(alarm(16, 45, "Answer writing").copy(days = setOf(2, 4, 6)))
        add(alarm(19, 0).copy(days = setOf(2, 3, 5, 6), challenges = listOf(CODE)))
        add(alarm(21, 30, "Revision").copy(days = setOf(2, 4, 5, 6, 7)))
        app(Screen.HOME)
        shoot()
        scrollDown()
        shoot("low")
    },
    shot("home_new") { home(22, 48); pressIcon("New alarm") },
    shot("home_menu") { home(22, 48); hold("Sunday revision") },
    shot("home_nap") { home(14, 10); pressIcon("New alarm"); press("25 min") },

    shot("edit") { edit() },
    shot("edit_low") { edit(); scrollDown() },
    shot("edit_day") { edit(12, 30) { it.copy(days = emptySet(), challenges = listOf(MATHS), snoozeMinutes = 0) } },
    shot("edit_night") { edit(23, 15) { it.copy(challenges = emptyList(), label = "Revision") } },
    shot("edit_photo") { val p = photo(); edit { it.copy(wallpaper = p) } },
    shot("edit_time") {
        edit()
        pressIcon("5:00 am")
        shoot()
        key("6"); key("4"); key("5")
        shoot("typed")
    },
    shot("edit_sound") { edit(); press("Full volume") },
    shot("edit_snooze") { edit(); press("Each one costs") },
    shot("edit_view") { edit(); press("What you wake up to") },
    shot("edit_name") { edit(); press("Add a name") },
    shot("edit_give_up") { edit(); press("Gives up after") },
    shot("edit_leave") { edit(); key("pm"); pressIcon("Close") },

    shot("missions") { missions(MATHS, TYPING, CODE) },
    shot("missions_none") { missions() },
    shot("missions_five") { missions(MATHS, TYPING, CODE, ChallengeSpec.Maths(MathDifficulty.EASY, 5), ChallengeSpec.Typing(TypingDifficulty.VERY_HARD, 2)); scrollDown() },
    shot("missions_maths") { missions(MATHS, TYPING); press("3 hard questions") },
    shot("missions_type") { missions(MATHS, TYPING); press("1 hard paragraph") },
    shot("missions_code") { missions(MATHS, CODE); press("Toothpaste, bathroom shelf") },
    shot("scan") { missions(MATHS); press("Barcode") },

    shot("ready") { phone.allow(); time(22, 48); alarms(); app(Screen.HOME, Screen.READY) },
    shot("ready_not") {
        time(22, 48)
        alarms().let { add(it.copy(volumePercent = 30)) }
        phone.battery(9)
        app(Screen.HOME, Screen.READY)
    },
    shot("ready_none") { phone.allow(); time(22, 48); app(Screen.HOME, Screen.READY) },
    shot("setup") {
        time(20, 10)
        app(Screen.HOME, Screen.SETUP)
        shoot()
        // On a short phone the line starts out under the big button.
        scrollDown()
        press("App was denied access")
        shoot("denied")
    },
    shot("setup_done") { phone.allow(); time(20, 10); app(Screen.HOME, Screen.SETUP) },

    shot("settings") {
        phone.allow(); time(22, 48); alarms()
        AlarmStore.userName = "Asha"
        app(Screen.HOME, Screen.SETTINGS)
        shoot()
        scrollDown()
        shoot("low")
    },
    shot("settings_city") { phone.allow(); time(7, 10); app(Screen.HOME, Screen.SETTINGS); press("Sunrise") },
    shot("settings_name") { phone.allow(); time(7, 10); app(Screen.HOME, Screen.SETTINGS); press("Your name") },
    shot("passages") {
        AlarmStore.addPassage("The Constitution is not a mere lawyers' document, it is a vehicle of life, and its spirit is always the spirit of the age.")
        AlarmStore.addPassage("Article 32 is the heart and soul of the Constitution.")
        time(20, 0)
        app(Screen.HOME, Screen.PASSAGES)
    },
    shot("passages_none") { time(20, 0); app(Screen.HOME, Screen.PASSAGES) },
    shot("licences") { time(20, 0); app(Screen.HOME, Screen.LICENCES) },

    shot("mornings") {
        phone.allow(); time(9, 20); alarms(); mornings()
        app(Screen.MORNINGS)
        shoot()
        pressIcon("14 May")
        shoot("day")
    },
    shot("mornings_none") { phone.allow(); time(9, 20); app(Screen.MORNINGS) }
)

// -------------------------------------------------------------------- ringing

/** Every ring in the tests is another one. */
private var rings = 0

private fun Studio.ring(
    alarm: Alarm = alarm(5, 0, "Polity, chapter 7").copy(challenges = listOf(MATHS, TYPING, CODE), snoozeMinutes = 5),
    hour: Int = 5, minute: Int = 0, used: Int = 0, wake: Int? = null, prepare: RingSession.() -> Unit = {}
): RingSession {
    phone.allow()
    time(hour, minute, 19)
    val since = at(5, 19, 5, 0) + ++rings
    val ringing = Ringing(alarm, since, alarm.missionsAfter(used), used)
    AlarmService.pretend(ringing, wake?.let { WakeEvent(since, "Polity", "Woke up", it, since) })
    return RingSession.of(context, ringing).apply(prepare)
}

private fun Studio.flow(pull: Float = 0f, typed: String? = null, passage: String? = null, keyboard: Boolean = false) =
    show(keyboard) { RingFlow({}, pull, typed, passage) }

private fun RingSession.at(step: Int) {
    phase = Phase.MISSIONS
    repeat(step) { next() }
}

private const val ARTICLE = "Article 21 says that no person shall be deprived of his life or personal liberty except according to procedure " +
    "established by law, and the Supreme Court has read into these few words the right to privacy, to health and to a clean environment."

private fun only(vararg missions: ChallengeSpec) = alarm(5, 0).copy(challenges = missions.toList())

val RINGS: Map<String, Shot> = linkedMapOf(
    shot("ring") { ring(); flow() },
    shot("ring_quarter") { ring(); flow(.25f) },
    shot("ring_half") { ring(); flow(.5f) },
    shot("ring_most") { ring(); flow(.9f) },
    shot("ring_last") { ring(used = 1); flow() },
    shot("ring_plain") { ring(only()); flow() },
    shot("ring_plain_half") { ring(only()); flow(.5f) },
    shot("ring_photo") { ring(only(MATHS).copy(wallpaper = photo(), snoozeMinutes = 5)); flow() },
    shot("ring_test") { ring(only().copy(id = Alarm.TEST_ID)); flow() },

    shot("maths") { ring { at(0) }; flow(typed = "24") },
    shot("maths_easy") { ring(only(ChallengeSpec.Maths(MathDifficulty.EASY, 3))) { at(0) }; seed = 3; flow() },
    shot("maths_words") { ring(only(ChallengeSpec.Maths(MathDifficulty.MEDIUM, 3))) { at(0) }; seed = 21; flow(typed = "7") },
    shot("maths_long") { ring(only(ChallengeSpec.Maths(MathDifficulty.HARD, 3))) { at(0) }; seed = 9; flow(typed = "118") },
    shot("maths_wrong") {
        ring { at(0) }
        flow(typed = "1")
        rule.mainClock.autoAdvance = false
        pressIcon("Done")
        pass(600)
    },
    shot("maths_second") { ring(only(MATHS, CODE)) { at(0) }; seed = 14; flow(typed = "340") },

    shot("type") { ring { at(1) }; flow(typed = ARTICLE.take(61), passage = ARTICLE, keyboard = true) },
    shot("type_start") { ring { at(1) }; flow(passage = ARTICLE, keyboard = true) },
    shot("type_wrong") { ring { at(1) }; flow(typed = ARTICLE.take(140) + "xq", passage = ARTICLE, keyboard = true) },
    shot("type_hindi") {
        ring { at(1) }
        val p = "संविधान की प्रस्तावना में भारत को संप्रभु, समाजवादी, पंथनिरपेक्ष, लोकतांत्रिक गणराज्य घोषित किया गया है।"
        flow(typed = p.take(30), passage = p, keyboard = true)
    },

    shot("look_for") { ring { at(2) }; flow() },
    shot("look_for_long") { ring { at(2); searched = 200 }; flow() },

    shot("morning") {
        AlarmStore.userName = "Asha"
        mornings()
        AlarmStore.logEvent(woke(at(5, 19, 5, 0), 380))
        ring(minute = 6, wake = 380) { phase = Phase.MORNING }
        flow()
    },
    shot("morning_first") {
        AlarmStore.logEvent(woke(at(5, 19, 5, 0), 48))
        ring(hour = 7, minute = 1, wake = 48) { phase = Phase.MORNING }
        flow()
    },
    // A long name on a phone with a tall status bar still leaves the time its room.
    shot("morning_long") {
        head = 52
        AlarmStore.userName = "Chandrasekhar"
        AlarmStore.logEvent(woke(at(5, 19, 13, 0), 380))
        ring(hour = 13, minute = 6, wake = 380) { phase = Phase.MORNING }
        flow()
    },
    shot("snoozed") { ring { phase = Phase.SNOOZED }; flow() },
    shot("tested") { ring(only().copy(id = Alarm.TEST_ID)) { phase = Phase.TESTED }; flow() }
)

private val SHORT = listOf(
    "home_night", "edit", "edit_time", "missions", "ready", "setup", "mornings", "scan",
    "ring", "ring_half", "maths", "maths_words", "type", "look_for", "morning", "snoozed"
)

private val TALL = listOf(
    "home_night", "edit", "edit_time", "missions", "ready", "setup", "mornings", "scan", "settings",
    "ring", "ring_half", "maths", "maths_words", "type", "look_for", "morning", "snoozed", "tested"
)

private fun names(shots: Collection<String>) = shots.map { arrayOf<Any>(it) }

@RunWith(ParameterizedRobolectricTestRunner::class)
class PagePictures(private val name: String) : Studio(name) {
    @Test fun picture() = run(PAGES.getValue(name))

    companion object {
        @JvmStatic @Parameters(name = "{0}") fun all() = names(PAGES.keys)
    }
}

@RunWith(ParameterizedRobolectricTestRunner::class)
class RingPictures(private val name: String) : Studio(name) {
    @Test fun picture() = run(RINGS.getValue(name))

    companion object {
        @JvmStatic @Parameters(name = "{0}") fun all() = names(RINGS.keys)
    }
}

/** The same on a short old phone, 360 by 640. */
@Config(qualifiers = "en-rIN-w360dp-h640dp-xhdpi")
@RunWith(ParameterizedRobolectricTestRunner::class)
class ShortPictures(private val name: String) : Studio("short_$name") {
    @Test fun picture() {
        run(PAGES[name] ?: RINGS.getValue(name))
    }

    companion object {
        @JvmStatic @Parameters(name = "{0}") fun all() = names(SHORT)
    }
}

/** The same below a tall status bar, on a phone with a large camera hole. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class TallBarPictures(private val name: String) : Studio("tall_$name") {
    @Test fun picture() {
        head = 52
        run(PAGES[name] ?: RINGS.getValue(name))
    }

    companion object {
        @JvmStatic @Parameters(name = "{0}") fun all() = names(TALL)
    }
}
