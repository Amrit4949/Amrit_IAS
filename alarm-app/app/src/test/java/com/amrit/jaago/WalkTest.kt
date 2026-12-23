package com.amrit.jaago

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.amrit.jaago.alarm.AlarmService
import com.amrit.jaago.alarm.Ringing
import com.amrit.jaago.body.Push
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.MemoryLevel
import com.amrit.jaago.quiz.Question
import com.amrit.jaago.quiz.QuizBank
import com.amrit.jaago.quiz.QuizLog
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.edit.Setup
import com.amrit.jaago.ui.ring.Phase
import com.amrit.jaago.ui.ring.RingFlow
import com.amrit.jaago.ui.ring.RingSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Somebody does the missions, from the first tap to the quiet morning. */
@RunWith(RobolectricTestRunner::class)
class WalkTest : Studio("walk") {

    private lateinit var s: RingSession

    /** An alarm with these missions rings, and the sun has been pulled up. */
    private fun begin(vararg missions: ChallengeSpec) {
        phone.allow()
        time(5, 0, 19)
        val a = alarm(5, 0).copy(challenges = missions.toList())
        val ringing = Ringing(a, at(5, 19, 5, 0) + missions.contentHashCode(), a.challenges, 0)
        AlarmService.pretend(ringing)
        s = RingSession.of(context, ringing, feel)
        s.phase = Phase.MISSIONS
        still = false
        show { RingFlow({}) }
        pass(600)
    }

    private fun sees(words: String) = rule.onAllNodesWithText(words, substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** The sensor's clock only ever runs forward, whatever the hand does next. */
    private var clock = 0.0

    private fun move(pushes: Sequence<Push>) {
        val from = clock
        var first = Double.NaN
        for (p in pushes) {
            if (first.isNaN()) first = p.at
            clock = from + p.at - first + .02
            assertTrue(feel.hand.tryEmit(Push(clock, p.x, p.y, p.z)))
        }
        pass(100)
    }

    private fun question(): Question = QuizBank.all(context).single { sees(it.text) }

    @Test fun `right answers end the quiz, a wrong one costs time and comes back`() {
        begin(ChallengeSpec.Quiz(count = 2))
        val first = question()
        key(first.answers[2])
        pass(300)
        assertTrue("it says why", sees(first.why))
        assertEquals(1, QuizLog.load().waiting)
        assertEquals("no hurry", 0, s.step)
        pass(5200)
        val second = question()
        assertTrue(second.id != first.id)
        key(second.right)
        pass(1300)
        val third = question()
        assertTrue(third.id !in setOf(first.id, second.id))
        assertEquals(Phase.MISSIONS, s.phase)
        key(third.right)
        pass(1300)
        assertEquals(Phase.MORNING, s.phase)
        assertEquals("only the wrong one waits", 1, QuizLog.load().waiting)
    }

    private fun lit(): List<String> = (1..25).map { "Tile $it" }.filter { name ->
        rule.onAllNodesWithContentDescription(name).fetchSemanticsNodes().singleOrNull { it.config.getOrNull(SemanticsProperties.ContentDescription) == listOf(name) }
            ?.config?.getOrNull(SemanticsProperties.Selected) == true
    }

    @Test fun `the lit tiles are tapped again, round after round`() {
        begin(ChallengeSpec.Memory(MemoryLevel.MEDIUM, 3))
        var tiles = 0
        for (round in 1..3) {
            pass(400)
            val lit = lit()
            assertEquals("round $round", if (round == 1) lit.size else tiles + 1, lit.size)
            tiles = lit.size
            pass(700L + 1500 + 280 * tiles)
            assertEquals("they are dark again", emptyList<String>(), lit())
            lit.forEach { rule.onNodeWithContentDescription(it).performClick() }
            pass(300)
            assertTrue(sees("Right"))
            pass(900)
        }
        assertEquals(Phase.MORNING, s.phase)
    }

    @Test fun `a wrong tile shows them once more`() {
        begin(ChallengeSpec.Memory(MemoryLevel.EASY, 1))
        val lit = lit()
        pass(5000)
        val wrong = (1..9).map { "Tile $it" }.first { it !in lit }
        rule.onNodeWithContentDescription(wrong).performClick()
        pass(300)
        assertTrue(sees("Not that one"))
        pass(2200)
        assertTrue("other tiles now", sees("Look closely"))
        assertEquals(Phase.MISSIONS, s.phase)
    }

    @Test fun `the targets of the day are written down and kept`() {
        begin(ChallengeSpec.Targets(2))
        rule.onNodeWithContentDescription("Target 1").performTextInput("Polity, chapter 7")
        pass(200)
        assertTrue(sees("Write 1 more"))
        // The same again is no second target.
        rule.onNodeWithContentDescription("Target 2").performTextInput("Polity, chapter 7")
        pass(200)
        key("Write 1 more")
        assertEquals(Phase.MISSIONS, s.phase)
        rule.onNodeWithContentDescription("Target 2").performTextInput(" and 8")
        pass(200)
        key("That’s my day")
        pass(900)
        assertEquals(Phase.MORNING, s.phase)
        assertEquals(listOf("Polity, chapter 7", "Polity, chapter 7 and 8"), AlarmStore.targets.value!!.list.map { it.text })
        assertTrue("they stand on the morning's page", sees("Polity, chapter 7 and 8"))
        key("Polity, chapter 7")
        assertEquals(1, AlarmStore.targets.value!!.left)
    }

    @Test fun `the light has to come on and stay`() {
        feel.room.value = 2f
        begin(ChallengeSpec.Light(90), MATHS)
        feel.room.value = 60f
        pass(1500)
        assertEquals("not enough", 0, s.step)
        feel.room.value = 200f
        pass(300)
        feel.room.value = 5f
        pass(2500)
        assertEquals("only a car passing by", 0, s.step)
        feel.room.value = 70f
        pass(2600)
        assertTrue(sees("closer to the lamp"))
        assertEquals("nearly is not enough", 0, s.step)
        feel.room.value = 140f
        pass(3000)
        assertEquals(1, s.step)
        assertTrue(s.mission is ChallengeSpec.Maths)
    }

    @Test fun `in a bright room there is no switch to reach`() {
        feel.room.value = 400f
        begin(ChallengeSpec.Light(90))
        assertTrue(sees("It is bright already"))
        pass(4000)
        assertTrue(s.mission is ChallengeSpec.Squats)
        assertEquals(Phase.MISSIONS, s.phase)
    }

    @Test fun `steps, shakes and squats are counted by the phone`() {
        begin(ChallengeSpec.Squats(5), ChallengeSpec.Steps(20), ChallengeSpec.Shake(20))
        move(Moves.squats(3))
        assertEquals(3, s.doing.counted)
        assertTrue(sees("Do 5 squats"))
        move(Moves.squats(3, 30.0))
        pass(2000)
        assertEquals(1, s.step)
        assertEquals("a new mission begins at nothing", 0, s.doing.counted)
        move(Moves.walk(26, 1.8))
        pass(2000)
        assertEquals(2, s.step)
        move(Moves.shake(24, 3.0))
        pass(2000)
        assertEquals(Phase.MORNING, s.phase)
    }

    @Test fun `when it does not count there is another way out`() {
        begin(ChallengeSpec.Squats(5))
        assertFalse(sees("It does not count"))
        pass(26_000)
        key("It does not count? Solve maths")
        pass(600)
        assertEquals(ChallengeSpec.Maths(MathDifficulty.HARD, 5), s.mission)
    }

    @Test fun `a rehearsal writes nothing down and comes back to the sheet`() {
        phone.allow()
        time(22, 49)
        still = false
        val a = add(alarm(5, 0).copy(challenges = listOf(MATHS)))
        val spec = ChallengeSpec.Quiz(count = 1)
        val app = app(Screen.HOME) { edit(a, false); open(Screen.MISSIONS); setup = Setup(spec, null) }
        pass(900)
        key("Try it")
        pass(900)
        assertEquals(Screen.TRY, app.screen)
        assertTrue(sees("Just trying, no noise"))
        val q = question()
        key(q.answers[1])
        pass(6000)
        key(question().right)
        pass(1800)
        assertTrue(sees("It works"))
        assertTrue("the quiz has learnt nothing", QuizLog.load().all.isEmpty())
        key("Good")
        pass(900)
        assertEquals(Screen.MISSIONS, app.screen)
        assertEquals("and the sheet is still open", spec, app.setup?.spec)
        key("Add it")
        pass(900)
        assertEquals(listOf(MATHS, spec), app.draft!!.challenges)
        assertNull(app.setup)
    }

    @Test fun `the light goal follows the lamp until a hand sets it`() {
        phone.allow()
        time(22, 49)
        still = false
        feel.room.value = 5f
        val a = add(alarm(5, 0).copy(challenges = emptyList()))
        val app = app(Screen.HOME) { edit(a, false); open(Screen.MISSIONS); setup = Setup(ChallengeSpec.Light(), null) }
        pass(900)
        assertEquals("a dark room says nothing about the lamp", ChallengeSpec.Light(120), app.setup?.spec)
        feel.room.value = 100f
        pass(300)
        assertEquals(ChallengeSpec.Light(60), app.setup?.spec)
        rule.onNodeWithContentDescription("More").performClick()
        pass(300)
        assertEquals(ChallengeSpec.Light(70), app.setup?.spec)
        key("Try it")
        pass(900)
        assertEquals(Screen.TRY, app.screen)
        rule.onNodeWithContentDescription("Stop trying").performClick()
        pass(900)
        feel.room.value = 300f
        pass(300)
        assertEquals("what a hand has set stays", ChallengeSpec.Light(70), app.setup?.spec)
        key("Add it")
        pass(900)
        assertEquals(listOf(ChallengeSpec.Light(70)), app.draft!!.challenges)
    }

    @Test fun `the sun does not set the light goal`() {
        phone.allow()
        time(14, 10)
        still = false
        feel.room.value = 640f
        val a = add(alarm(5, 0).copy(challenges = emptyList()))
        val app = app(Screen.HOME) { edit(a, false); open(Screen.MISSIONS); setup = Setup(ChallengeSpec.Light(80), null) }
        pass(900)
        assertEquals(ChallengeSpec.Light(80), app.setup?.spec)
        assertTrue(sees("This is daylight"))
        // Curtains closed, lamp on
        feel.room.value = 8f
        pass(300)
        feel.room.value = 150f
        pass(300)
        assertEquals(ChallengeSpec.Light(90), app.setup?.spec)
        assertFalse(sees("This is daylight"))
        key("Try it")
        pass(900)
        rule.onNodeWithContentDescription("Stop trying").performClick()
        pass(900)
        assertFalse("the curtains are still closed", sees("This is daylight"))
    }
}
