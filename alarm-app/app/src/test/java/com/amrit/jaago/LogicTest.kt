package com.amrit.jaago

import com.amrit.jaago.challenge.MathChallenge
import com.amrit.jaago.challenge.TypingChallenge
import com.amrit.jaago.check.ReadyCheck
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmJson
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.TypingDifficulty
import com.amrit.jaago.model.WakeEvent
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.Places
import com.amrit.jaago.sky.SunPhrase
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.WakeStats
import com.amrit.jaago.ui.edit.readTime
import com.amrit.jaago.ui.edit.typedParts
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.ring.Thing
import com.amrit.jaago.ui.ring.sameCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.random.Random

/** Everything that is only arithmetic and words. */
@RunWith(RobolectricTestRunner::class)
class LogicTest {

    @get:Rule val phone = Phone()

    private fun near(expected: String, actual: Int) {
        val (h, m) = expected.split(":").map { it.toInt() }
        assertTrue("expected about $expected but was ${Say.clock(actual, true)}", abs(h * 60 + m - actual) <= 2)
    }

    @Test fun `sunrise matches another way of working it out`() {
        fun place(name: String) = Places.all.first { it.name == name }
        // Worked out separately with the astral library.
        SunTimes.at(at(5, 19, 12, 0), place("Delhi")).let { near("5:28", it.sunrise); near("19:07", it.sunset) }
        SunTimes.at(at(12, 21, 12, 0), place("Delhi")).let { near("7:09", it.sunrise); near("17:28", it.sunset) }
        SunTimes.at(at(6, 21, 12, 0), place("Mumbai")).let { near("6:02", it.sunrise); near("19:18", it.sunset) }
        SunTimes.at(at(3, 20, 12, 0), place("Kolkata")).let { near("5:41", it.sunrise); near("17:47", it.sunset) }
        SunTimes.at(at(5, 19, 12, 0), place("Guwahati")).let { near("4:35", it.sunrise); near("18:04", it.sunset) }
    }

    @Test fun `the light goes through the day in order and dark ink only shows on a bright sky`() {
        val sun = SunTimes(5 * 60 + 28, 19 * 60 + 7)
        assertEquals(Light.NIGHT, Light.at(3 * 60, sun))
        assertEquals(Light.SUNRISE, Light.at(sun.sunrise, sun))
        assertEquals(Light.DAY, Light.at(12 * 60, sun))
        assertEquals(Light.NIGHT, Light.at(23 * 60, sun))
        var last = 0f
        for (m in 3 * 60..19 * 60 + 25) {
            val now = Light.at(m, sun)
            assertTrue("light goes backwards at $m", now >= last - .0001f)
            assertTrue("light jumps at $m", now - last < .2f)
            last = now
        }
        assertFalse(Light.wantsDarkInk(Light.at(4 * 60, sun)))
        assertTrue(Light.wantsDarkInk(Light.at(9 * 60, sun)))
        assertFalse(Light.wantsDarkInk(Light.at(21 * 60, sun)))
    }

    @Test fun `times are told by the sun`() {
        val sun = SunTimes(5 * 60 + 28, 19 * 60 + 7)
        assertEquals("28 minutes before sunrise", SunPhrase.of(5 * 60, sun))
        assertEquals("Exactly at sunrise", SunPhrase.of(5 * 60 + 28, sun))
        assertEquals("1 h 2 min after sunrise", SunPhrase.of(6 * 60 + 30, sun))
        assertEquals("Late in the evening", SunPhrase.of(23 * 60, sun))
    }

    @Test fun `every sum can be typed on the keypad and is right`() {
        val luck = Random(1)
        for (level in MathDifficulty.values()) repeat(20_000) {
            val q = MathChallenge.generate(level, luck)
            assertTrue("${q.prompt} = ${q.answer}", q.answer in 0..99_999_999 && " -" !in q.prompt.replace(" - ", ""))
            // Work the plain sums out again, independently.
            if (q.prompt.all { it in "0123456789 +-x/()" }) assertEquals(q.prompt, work(q.prompt), q.answer)
        }
    }

    private fun work(sum: String): Int {
        val flat = Regex("""\((\d+) \+ (\d+)\)""").replace(sum) { (it.groupValues[1].toInt() + it.groupValues[2].toInt()).toString() }
        val parts = flat.split(" ")
        val terms = ArrayList<Int>()
        var sign = 1
        var now = parts[0].toInt()
        var i = 1
        while (i < parts.size) {
            val n = parts[i + 1].toInt()
            when (parts[i]) {
                "x" -> now *= n
                "/" -> { assertEquals(0, now % n); now /= n }
                else -> { terms += sign * now; sign = if (parts[i] == "-") -1 else 1; now = n }
            }
            i += 2
        }
        return terms.sum() + sign * now
    }

    @Test fun `own notes become something a phone keyboard can type`() {
        assertEquals(
            "\"Rule of law\" - Dicey's idea... Rs 500 fine",
            TypingChallenge.tidy("\u201CRule of law\u201D \u2014 Dicey\u2019s  idea\u2026\n\u20B9500 fine")
        )
        assertEquals("- first > second", TypingChallenge.tidy("\u2022 first \u2192 second \uD83D\uDE00"))
        // Hindi stays Hindi, joiners included.
        val hindi = "\u0909\u0924\u094D\u0924\u093F\u0937\u094D\u0920\u0924 \u091C\u093E\u0917\u094D\u0930\u0924"
        assertEquals(hindi, TypingChallenge.tidy(hindi))
        // Keyboards that print curly quotes by themselves are fine too.
        assertTrue(TypingChallenge.isComplete("dicey\u2019s idea", "Dicey's idea", strictCase = false))
        assertFalse(TypingChallenge.isComplete("dicey's idea", "Dicey's idea", strictCase = true))
        assertEquals(7, TypingChallenge.correctPrefixLength("dicey\u2019sX", "Dicey's idea", false))
    }

    @Test fun `all built-in paragraphs can be typed`() {
        val luck = Random(3)
        for (level in TypingDifficulty.values()) repeat(300) {
            val p = TypingChallenge.pick(level, luck)
            assertTrue(p, p.all { it.code in 32..126 })
        }
        assertEquals(3, TypingChallenge.draw(TypingDifficulty.HARD, 3, luck).toSet().size)
    }

    @Test fun `the keypad reads times the way people write them`() {
        assertEquals(5 * 60 + 30, readTime("530", is24 = false, pm = false))
        assertEquals(17 * 60 + 30, readTime("530", is24 = false, pm = true))
        assertEquals(0, readTime("1200", is24 = false, pm = false))
        assertEquals(12 * 60, readTime("12", is24 = false, pm = true))
        assertEquals(17 * 60 + 45, readTime("1745", is24 = false, pm = false))
        assertEquals(6 * 60, readTime("6", is24 = true, pm = false))
        assertNull(readTime("575", is24 = false, pm = false))
        assertNull(readTime("", is24 = false, pm = false))
        for (typed in listOf("", "5", "12", "45", "530", "1130")) assertNotNull(typedParts(typed, false))
    }

    @Test fun `snoozing costs a question each time`() {
        val a = Alarm(1, 5, 0, challenges = listOf(TYPING, MATHS), snoozeMinutes = 5)
        assertEquals(a.challenges, a.missionsAfter(0))
        assertEquals(5, (a.missionsAfter(2)[1] as ChallengeSpec.Maths).count)
        val typingOnly = a.copy(challenges = listOf(TYPING))
        assertEquals(2, typingOnly.missionsAfter(1).size)
        assertTrue(typingOnly.missionsAfter(1).first() is ChallengeSpec.Maths)
    }

    @Test fun `an alarm survives being written down`() {
        val a = Alarm(
            7, 4, 45, "Polity", days = Alarm.WEEKDAYS, challenges = listOf(MATHS, TYPING, CODE), snoozeMinutes = 5,
            maxSnoozes = 1, strictTyping = true, wallpaper = "photo:abc.jpg", rampSeconds = 60, volumePercent = 80
        )
        assertEquals(a, AlarmJson.alarmFromJson(AlarmJson.alarmToJson(a)))
        assertEquals("photo:abc.jpg", a.photo)
        assertNull(a.copy(wallpaper = "aurora").photo)
    }

    @Test fun `streaks and rhythm`() {
        val h = listOf(16, 17, 18, 19).map { woke(at(5, it, 5, 0), 360) } + woke(at(5, 14, 5, 0), 300)
        assertEquals(4, WakeStats.streak(h, at(5, 19, 9, 0)))
        // Before today's alarm the streak of yesterday still stands.
        assertEquals(4, WakeStats.streak(h, at(5, 20, 3, 0)))
        assertEquals(0, WakeStats.streak(h, at(5, 21, 9, 0)))
        assertEquals(4, WakeStats.bestStreak(h))
        val missed = h + WakeEvent(at(5, 18, 15, 0), "Nap", "Missed, silenced automatically", 600)
        assertEquals(1, WakeStats.streak(missed, at(5, 19, 9, 0)))
        val r = WakeStats.rhythm(h)!!
        assertEquals(5 * 60, r.usual)
        assertEquals(6, r.within)
        assertNull(WakeStats.rhythm(h.take(2)))
        val month = WakeStats.month(h, 2027, 4)
        assertEquals(setOf(14, 16, 17, 18, 19), month.keys)
        assertEquals(5 * 60 + 6, month.getValue(19).up)
        assertTrue(WakeStats.month(h, 2027, 5).isEmpty())
    }

    @Test fun `words for time`() {
        assertEquals("48 s", Say.took(48))
        assertEquals("6 min", Say.took(6 * 60 + 12))
        assertEquals("1 h", Say.took(3600))
        assertEquals("1 h 10 min", Say.took(4210))
        assertEquals("5:05", Say.clock(305, false))
        assertEquals("05:05", Say.clock(305, true))
        assertEquals("12:00 am", Say.full(0, false))
        assertEquals("Today", Say.day(at(5, 19, 23, 0), at(5, 19, 1, 0)))
        assertEquals("Tomorrow", Say.day(at(5, 20, 0, 5), at(5, 19, 23, 50)))
        assertEquals("Friday", Say.day(at(5, 21, 5, 0), at(5, 19, 23, 50)))
        assertEquals("Good morning, Asha", Say.greeting(5 * 60, "Asha"))
    }

    @Test fun `what to scan is said like a person would`() {
        assertEquals("the toothpaste", Thing.of("Toothpaste, bathroom shelf")!!.name)
        assertEquals("Bathroom shelf", Thing.of("Toothpaste, bathroom shelf")!!.place)
        assertEquals("my bottle", Thing.of("My bottle")!!.name)
        assertEquals("the NCERT book", Thing.of("NCERT book")!!.name)
        assertNull(Thing.of("  "))
        assertTrue(sameCode("0012345678905", "012345678905"))
        assertFalse(sameCode("012345678905", "012345678912"))
        assertFalse(sameCode("0123", "123"))
    }

    @Test fun `a night needs a sensible amount of battery`() {
        assertEquals(17, ReadyCheck.batteryNeeded(8.0))
        assertEquals(60, ReadyCheck.batteryNeeded(200.0))
    }
}
