package com.amrit.jaago

import android.Manifest
import com.amrit.jaago.alarm.AlarmService
import com.amrit.jaago.alarm.Ringing
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.DayTargets
import com.amrit.jaago.model.Item
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.MemoryLevel
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.Subject
import com.amrit.jaago.model.Target
import com.amrit.jaago.model.TypingDifficulty
import com.amrit.jaago.model.WakeEvent
import com.amrit.jaago.quiz.Memo
import com.amrit.jaago.quiz.Question
import com.amrit.jaago.quiz.QuizBank
import com.amrit.jaago.quiz.QuizLog
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.edit.Setup
import com.amrit.jaago.ui.edit.SpotPage
import com.amrit.jaago.ui.ring.Phase
import com.amrit.jaago.ui.ring.Pretend
import com.amrit.jaago.ui.ring.Recall
import com.amrit.jaago.ui.ring.RingFlow
import com.amrit.jaago.ui.ring.RingSession
import com.amrit.jaago.vision.Sight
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

private fun Studio.missions(vararg list: ChallengeSpec, prepare: AppState.() -> Unit = {}) {
    phone.allow()
    time(22, 49)
    val a = add(alarm(5, 0).copy(challenges = list.toList()))
    app(Screen.HOME) { edit(a, false); open(Screen.MISSIONS); prepare() }
}

/** The missions page with [spec] being set up, as a new one or as the one in place [slot]. */
private fun Studio.setup(spec: ChallengeSpec, slot: Int? = null, vararg list: ChallengeSpec = arrayOf(MATHS)) =
    missions(*list) { setup = Setup(spec, slot) }

/** One mission being tried out in the evening. */
private fun Studio.rehearse(spec: ChallengeSpec) = missions(MATHS) { trial = spec; open(Screen.TRY) }

private fun targets(vararg text: String, done: Int = 0) =
    AlarmStore.setTargets(DayTargets(Now.millis(), text.mapIndexed { i, t -> Target(t, i < done) }))

private val DAY = arrayOf("Polity, chapter 7", "One answer on federalism", "Newspaper, one hour")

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
    shot("home_targets") {
        time(5, 9)
        targets(*DAY, done = 1)
        home(9, 40)
        shoot()
        // On a short phone the row lies below the bar.
        scrollDown()
        press("One answer on federalism")
        shoot("open")
        // One tap ticks it off, a last one and the day is done.
        press("Newspaper, one hour")
        key("One answer on federalism")
        shoot("done")
    },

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
    shot("edit_sound") { edit(); press("Full volume"); shoot(); scrollDown(); shoot("low") },
    shot("edit_snooze") { edit(); press("Each one costs") },
    shot("edit_view") { edit(); press("What you wake up to") },
    shot("edit_name") { edit(); press("Add a name") },
    shot("edit_give_up") { edit(); press("Gives up after") },
    shot("edit_leave") { edit(); key("pm"); pressIcon("Close") },

    shot("missions") { missions(MATHS, ChallengeSpec.Quiz(), CODE); shoot(); scrollDown(2); shoot("low") },
    shot("missions_none") { missions(); shoot(); scrollDown(2); shoot("low") },
    shot("missions_five") {
        missions(MATHS, ChallengeSpec.Squats(), ChallengeSpec.Quiz(), spot(), ChallengeSpec.Targets())
        shoot()
        scrollDown(2)
        shoot("low")
        // There is room for five.
        scrollDown(-2)
        press("Steps")
        shoot("full")
    },
    shot("missions_blind") { feel.hasLight = false; missions(MATHS); press("Light on") },
    shot("scan") { missions(MATHS); press("Barcode") },

    shot("set_light") { feel.room.value = 212f; missions(MATHS); press("Light on"); shoot(); feel.room.value = 6f; shoot("dark") },
    shot("set_light_day") { missions(MATHS); time(14, 10); feel.room.value = 640f; press("Light on") },
    shot("set_light_less") { feel.room.value = 74f; setup(ChallengeSpec.Light(120), 1, MATHS, ChallengeSpec.Light(120)) },
    shot("set_code") { missions(MATHS, CODE); press("Barcode") },
    shot("set_spot") { missions(MATHS, spot()); press("Photo spot") },
    shot("set_spot_gone") { missions(MATHS, ChallengeSpec.PhotoSpot("gone.jpg", "Washbasin, bathroom")); press("Photo spot") },
    shot("set_maths") { missions(MATHS, TYPING); press("Maths") },
    shot("set_type") { missions(MATHS, TYPING); press("Type it out") },
    shot("set_quiz") {
        // Two went wrong this morning.
        val bank = QuizBank.all(context)
        QuizLog().apply { listOf(3, 80).forEach { answer(bank[it].id, false, Now.day()) } }.save()
        missions(MATHS)
        press("Quiz")
        shoot()
        press("Geography")
        press("Economy")
        shoot("two")
    },
    shot("set_memory") { missions(MATHS); press("Memory"); shoot(); press("Hard"); shoot("hard") },
    shot("set_targets") { missions(MATHS); press("Targets") },
    shot("set_steps") { missions(MATHS); press("Steps"); pressIcon("More"); pressIcon("More") },
    shot("set_shake") { missions(MATHS); press("Shake") },
    shot("set_squats") { missions(MATHS, ChallengeSpec.Squats(20)); press("Squats") },
    shot("set_find") { missions(MATHS); press("Find it"); shoot(); press("Book"); press("Potted plant"); pressIcon("More"); shoot("more") },

    shot("spot") { view = Views.basin(); missions(MATHS); press("Photo spot") },
    shot("spot_taken") {
        phone.allow()
        time(22, 49)
        view = Views.basin()
        val a = add(alarm(5, 0).copy(challenges = listOf(MATHS)))
        val app = AppState(Screen.HOME).apply { edit(a, false) }
        show { SpotPage(app, Views.basin()) }
    },
    shot("spot_refused") { blind = true; missions(MATHS); phone.forbid(Manifest.permission.CAMERA); press("Photo spot") },

    shot("try_maths") { rehearse(MATHS) },
    shot("try_light") { feel.room.value = 212f; rehearse(ChallengeSpec.Light(120)) },
    shot("try_squats") { rehearse(ChallengeSpec.Squats(15)) },
    shot("try_quiz") { rehearse(ChallengeSpec.Quiz()) },
    shot("try_targets") { rehearse(ChallengeSpec.Targets(2)) },
    shot("try_find") { view = Views.table(); rehearse(ChallengeSpec.FindIt()) },

    shot("ready") { phone.allow(); time(22, 48); alarms(); app(Screen.HOME, Screen.READY) },
    shot("ready_not") {
        time(22, 48)
        alarms().let { add(it.copy(volumePercent = 30)) }
        phone.battery(9)
        app(Screen.HOME, Screen.READY)
    },
    shot("ready_spot") {
        time(22, 48)
        phone.allow()
        add(alarm(5, 0).copy(challenges = listOf(ChallengeSpec.PhotoSpot("gone.jpg", "Washbasin"), ChallengeSpec.FindIt())))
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
    return RingSession.of(context, ringing, feel).apply(prepare)
}

private fun Studio.flow(pull: Float = 0f, typed: String? = null, passage: String? = null, keyboard: Boolean = false) {
    if (pull != 0f || typed != null || passage != null) pretend = Pretend(pull = pull, typed = typed, passage = passage)
    show(keyboard) { RingFlow({}) }
}

/** A ring that has come to [spec], the second of three missions. */
private fun Studio.during(spec: ChallengeSpec, with: Pretend = Pretend(), keyboard: Boolean = false, prepare: RingSession.() -> Unit = {}) {
    ring(only(MATHS, spec, TYPING)) { at(1); prepare() }
    pretend = with
    flow(keyboard = keyboard)
}

private fun RingSession.at(step: Int) {
    phase = Phase.MISSIONS
    repeat(step) { next() }
}

/** Makes the quiz begin with the question that has the most of something. */
private fun longest(of: (Question) -> Int) {
    val q = QuizBank.all(context).maxBy(of)
    QuizLog(mapOf(q.id to Memo(1, 1, 1))).save()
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
    shot("look_for_long") { ring { at(2); doing.searched = 200 }; flow() },

    shot("light") { feel.room.value = 38f; during(ChallengeSpec.Light(90)) { seeLight(2f) } },
    shot("light_weak") { feel.room.value = 62f; during(ChallengeSpec.Light(90)) { seeLight(2f) }; pass(2600) },
    shot("light_dark") { feel.room.value = 0f; ring(only(ChallengeSpec.Light(90), MATHS)) { at(0) }; flow() },
    shot("light_on") { feel.room.value = 140f; during(ChallengeSpec.Light(90)) { seeLight(2f) }; pass(1500) },
    shot("light_bright") { feel.room.value = 300f; during(ChallengeSpec.Light(90)) },
    shot("spot_go") { view = Views.table(); during(spot(), Pretend(near = .24f)) },
    shot("spot_near") { view = Views.basin(); during(spot(), Pretend(near = .8f)) },
    shot("spot_there") { view = Views.basin(); during(spot(), Pretend(near = 1f)) },
    shot("quiz") { during(ChallengeSpec.Quiz(count = 3)) },
    shot("quiz_wrong") { during(ChallengeSpec.Quiz(count = 3), Pretend(pick = 2)) },
    shot("quiz_right") { seed = 23; during(ChallengeSpec.Quiz(setOf(Subject.GEOGRAPHY), 1), Pretend(pick = 0)) },
    // The longest question, reason and answers there are.
    shot("quiz_long") { longest { it.text.length }; during(ChallengeSpec.Quiz(count = 3)) },
    shot("quiz_long_answers") { longest { q -> q.answers.sumOf { it.length } }; during(ChallengeSpec.Quiz(count = 3)) },
    shot("quiz_long_why") { longest { it.why.length }; during(ChallengeSpec.Quiz(count = 3), Pretend(pick = 1)) },
    shot("memory") { during(ChallengeSpec.Memory(MemoryLevel.MEDIUM, 3)) },
    shot("memory_repeat") { during(ChallengeSpec.Memory(MemoryLevel.MEDIUM, 3), Pretend(recall = Recall.REPEAT)) },
    shot("memory_wrong") { during(ChallengeSpec.Memory(MemoryLevel.HARD, 3), Pretend(recall = Recall.WRONG)) },
    shot("memory_easy") { during(ChallengeSpec.Memory(MemoryLevel.EASY, 1), Pretend(recall = Recall.RIGHT)) },
    shot("targets") { during(ChallengeSpec.Targets(3), keyboard = true) },
    shot("targets_two") { during(ChallengeSpec.Targets(3), Pretend(targets = DAY.take(2)), keyboard = true) },
    shot("targets_done") { during(ChallengeSpec.Targets(3), Pretend(targets = DAY.toList()), keyboard = true) },
    shot("targets_closed") { during(ChallengeSpec.Targets(1)) },
    shot("steps") { during(ChallengeSpec.Steps(30)) { doing.counted = 11; doing.progress = 11 / 30f } },
    shot("steps_start") { ring(only(ChallengeSpec.Steps(30))) { at(0) }; flow() },
    shot("shake") { during(ChallengeSpec.Shake(40)) { doing.counted = 27; doing.progress = 27 / 40f } },
    shot("squats") { during(ChallengeSpec.Squats(15)) { doing.counted = 9; doing.progress = .6f } },
    shot("squats_done") { ring(only(MATHS, ChallengeSpec.Squats(15))) { at(1); doing.counted = 15; doing.progress = 1f }; flow() },
    shot("find") { view = Views.table(); during(ChallengeSpec.FindIt(setOf(Item.CUP), 1)) },
    shot("find_seen") {
        view = Views.table()
        during(ChallengeSpec.FindIt(setOf(Item.CUP), 1), Pretend(sight = Sight(Item.CUP, .6f, .33f, .37f, .70f, .78f)))
    },
    shot("find_found") {
        view = Views.table()
        during(ChallengeSpec.FindIt(setOf(Item.CUP), 1), Pretend(sight = Sight(Item.CUP, .8f, .33f, .37f, .70f, .78f), found = true))
    },
    shot("find_long") { during(ChallengeSpec.FindIt(setOf(Item.MOTORBIKE, Item.FRUIT), 2)) },
    shot("five") {
        ring(only(MATHS, ChallengeSpec.Squats(), ChallengeSpec.Quiz(), ChallengeSpec.Targets(), CODE)) { at(2) }
        flow()
    },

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
    shot("morning_targets") {
        AlarmStore.userName = "Asha"
        mornings()
        AlarmStore.logEvent(woke(at(5, 19, 5, 0), 380))
        ring(minute = 6, wake = 380) { phase = Phase.MORNING }
        targets(*DAY, done = 1)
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

/** Every screen that holds a mission, on phones of every shape. */
private val MISSIONS = listOf(
    "light", "spot_go", "quiz", "quiz_long", "quiz_long_why", "memory_repeat", "targets_two", "steps", "squats_done", "find_seen", "find_long"
)

private val SHORT = listOf(
    "home_night", "home_targets", "edit", "edit_time", "missions", "ready", "setup", "mornings", "scan",
    "set_light", "set_quiz", "set_memory", "set_find", "set_spot", "set_type", "spot", "spot_taken", "try_squats",
    "ring", "ring_half", "maths", "maths_words", "type", "look_for", "morning", "morning_targets", "snoozed"
) + MISSIONS

private val TALL = listOf(
    "home_night", "edit", "edit_time", "missions", "ready", "setup", "mornings", "scan", "settings",
    "set_find", "spot", "try_light",
    "ring", "ring_half", "maths", "maths_words", "type", "look_for", "morning", "morning_targets", "snoozed", "tested"
) + MISSIONS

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
