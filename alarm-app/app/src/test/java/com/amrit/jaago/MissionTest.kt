package com.amrit.jaago

import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.DayTargets
import com.amrit.jaago.model.Item
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.MemoryLevel
import com.amrit.jaago.model.MissionJson
import com.amrit.jaago.model.Subject
import com.amrit.jaago.model.Target
import com.amrit.jaago.ui.edit.Kind
import com.amrit.jaago.ui.edit.luxGoal
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.ring.Doing
import com.amrit.jaago.ui.ring.isTarget
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.random.Random

/** The twelve missions as they are stored, named and paid for. */
@RunWith(RobolectricTestRunner::class)
class MissionTest {

    private val all = listOf(
        ChallengeSpec.Light(90), CODE, ChallengeSpec.PhotoSpot("s1.jpg", "Washbasin, bathroom"), MATHS, TYPING,
        ChallengeSpec.Quiz(setOf(Subject.POLITY, Subject.ECONOMY), 4), ChallengeSpec.Memory(MemoryLevel.HARD, 2), ChallengeSpec.Targets(2),
        ChallengeSpec.Steps(60), ChallengeSpec.Shake(80), ChallengeSpec.Squats(25), ChallengeSpec.FindIt(setOf(Item.CUP, Item.BOOK, Item.SOFA), 2)
    )

    @Test fun `there are twelve, and each has its own tile`() =
        assertEquals(Kind.values().toList(), all.map { Kind.of(it) }.sorted())

    @Test fun `every mission survives being written down`() {
        for (m in all) assertEquals(m, MissionJson.read(JSONObject(MissionJson.write(m).toString())))
    }

    @Test fun `strange numbers are pulled back into sense`() {
        fun read(s: String) = MissionJson.read(JSONObject(s))
        assertEquals(ChallengeSpec.Light(600), read("{\"type\":\"light\",\"lux\":99999}"))
        assertEquals(ChallengeSpec.Steps(20), read("{\"type\":\"steps\",\"count\":-3}"))
        assertEquals(ChallengeSpec.Quiz(Subject.values().toSet(), 2), read("{\"type\":\"quiz\",\"subjects\":[\"alchemy\"]}"))
        assertEquals(ChallengeSpec.FindIt(setOf(Item.CUP), 1), read("{\"type\":\"find\",\"items\":[\"cup\"],\"count\":3}"))
        assertNull(read("{\"type\":\"spot\"}"))
        assertNull(read("{\"type\":\"from the future\"}"))
    }

    @Test fun `each has a name, a short one and a line that fits`() {
        for (m in all) {
            assertTrue(Say.name(m), Say.name(m).length in 4..16)
            assertTrue(Say.shortName(m), Say.shortName(m).length in 3..11)
            assertTrue(Say.detail(m), Say.detail(m).length in 5..46)
            assertTrue(m.describe().isNotBlank())
        }
        assertEquals("the names tell them apart", 12, all.map { Say.name(it) }.toSet().size)
        assertEquals("so do the pictures", 12, all.map { Say.icon(it) }.toSet().size)
    }

    @Test fun `snoozing costs a question, whatever the missions are`() {
        fun after(n: Int, vararg m: ChallengeSpec) = Alarm(1, 5, 0, challenges = m.toList()).missionsAfter(n)
        val quiz = ChallengeSpec.Quiz(count = 3)
        assertEquals(listOf(quiz.copy(count = 5), TYPING), after(2, quiz, TYPING))
        assertEquals("the sums pay first", listOf(quiz, MATHS.copy(count = 4)), after(1, quiz, MATHS))
        assertEquals(listOf(ChallengeSpec.Maths(MathDifficulty.MEDIUM, 1), ChallengeSpec.Squats(15)), after(1, ChallengeSpec.Squats(15)))
        assertEquals(listOf(quiz), after(0, quiz))
    }

    @Test fun `the light asks for less than the lamp gives`() {
        assertEquals(40, luxGoal(45f))
        assertEquals(60, luxGoal(100f))
        assertEquals(120, luxGoal(200f))
        assertEquals("a very bright lamp seen from below the blanket", 120, luxGoal(900f))
    }

    @Test fun `a target has to be one`() {
        assertTrue(isTarget("Polity, chapter 7", emptyList()))
        assertTrue(isTarget("राजव्यवस्था", emptyList()))
        for (t in listOf("", "   ", "abc", "aaaaaa", "a a a a")) assertFalse(t, isTarget(t, emptyList()))
        assertFalse("twice the same", isTarget(" polity ", listOf("Polity")))
    }

    @Test fun `the targets stay for the day and can be ticked off`() {
        val now = at(5, 19, 5, 6)
        val t = DayTargets(now, listOf(Target("Polity, chapter 7"), Target("Write \"one\" answer")))
        assertEquals(t, DayTargets.from(t.toJson()))
        assertTrue(t.isFresh(now) && t.isFresh(at(5, 20, 0, 40)))
        assertFalse(t.isFresh(at(5, 20, 5, 0)))
        // A clock that was put back does not bring them out again.
        assertFalse(t.isFresh(at(5, 18, 20, 0)))
        assertEquals(1, t.turn(0).left)
        assertEquals(t, t.turn(1).turn(1))
        assertNull(DayTargets.from(null))
        assertNull(DayTargets.from("{}"))
    }

    @Test fun `what is not at home is not asked for again`() {
        val spec = ChallengeSpec.FindIt(setOf(Item.CUP, Item.BOOK, Item.SOFA), 1)
        val doing = Doing()
        val seen = HashSet<Item>()
        doing.nameThings(spec, Random(1))
        seen += doing.things.single()
        while (doing.canNameAnother(spec)) {
            doing.nameAnother(spec, Random(1))
            assertTrue("asked twice", seen.add(doing.things.single()))
        }
        assertEquals(spec.items, seen)
        // Two at once are always two different ones.
        repeat(20) { i ->
            val two = Doing().apply { nameThings(spec.copy(count = 2), Random(i)) }
            assertEquals(2, two.things.toSet().size)
        }
    }
}
