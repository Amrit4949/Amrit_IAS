package com.amrit.jaago

import com.amrit.jaago.model.Subject
import com.amrit.jaago.quiz.Memo
import com.amrit.jaago.quiz.Question
import com.amrit.jaago.quiz.QuizBank
import com.amrit.jaago.quiz.QuizLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import kotlin.random.Random

/** The questions themselves, and which of them comes when. */
@RunWith(RobolectricTestRunner::class)
class QuizTest {

    private val lines = File("src/main/res/raw/questions.txt").readLines()
    private val bank = QuizBank.parse(lines.asSequence())

    @Test fun `every question can be asked`() {
        val written = lines.filter { it.isNotBlank() && !it.startsWith("#") && !it.startsWith("[") }
        assertEquals("a line was not understood", written.size, bank.size)
        for (q in bank) {
            assertEquals(q.text, 4, q.answers.map { it.lowercase() }.toSet().size)
            assertTrue(q.text, q.answers.all { it.length in 1..46 } && q.text.length in 12..95 && q.why.length in 8..108)
            assertTrue(q.text, q.text.last() in "?…" && q.why.last() == '.')
            // Nothing that the app's letters cannot draw.
            assertTrue(q.text, (q.text + q.answers + q.why).none { it in "\t|\"'" })
        }
        assertEquals("two questions are the same", bank.size, bank.map { it.id }.toSet().size)
        for (s in Subject.values()) assertTrue("too few for $s", bank.count { it.subject == s } >= 60)
    }

    @Test fun `the longest answer is not always the right one`() {
        val longest = bank.count { q -> q.answers.drop(1).all { it.length < q.right.length } }
        assertTrue("$longest of ${bank.size}", longest < bank.size * .4)
    }

    private fun QuizLog.next(today: Int, n: Int = 1) = draw(few, Subject.values().toSet(), n, today, Random(today))
    private val few = (1..6).map { Question(Subject.POLITY, "Question $it?", listOf("a", "b", "c", "d"), "Because.") }

    @Test fun `a wrong one comes back tomorrow, then once more, then it rests`() {
        val log = QuizLog()
        val q = few[2].id
        log.answer(q, right = false, today = 100)
        assertEquals(1, log.waiting)
        // Not again on the same morning, for there are others,
        assertFalse(q in log.next(100, 5).map { it.id })
        // but first thing on the next.
        assertEquals(q, log.next(101).single().id)
        log.answer(q, right = true, today = 101)
        assertFalse(q in log.next(103, 5).map { it.id })
        assertEquals(q, log.next(104).single().id)
        log.answer(q, right = true, today = 104)
        assertEquals(0, log.waiting)
        assertEquals("now it is the last of all", q, log.next(150, 6).last().id)
        // Wrong again after all: it starts from the beginning.
        log.answer(q, right = false, today = 150)
        assertEquals(q, log.next(151).single().id)
    }

    @Test fun `a week without the alarm loses nothing`() {
        val log = QuizLog(mapOf(few[0].id to Memo(100, 101, 1), few[1].id to Memo(99, 100, 1)))
        assertEquals(listOf(few[1].id, few[0].id), log.next(110, 2).map { it.id })
    }

    @Test fun `new ones first, then those that were asked longest ago`() {
        val log = QuizLog()
        few.take(4).forEachIndexed { i, q -> log.answer(q.id, right = true, today = 100 + i) }
        val order = log.next(120, 6).map { it.id }
        assertEquals(few.drop(4).map { it.id }.toSet(), order.take(2).toSet())
        assertEquals(few.take(4).map { it.id }, order.drop(2))
        // Only the subjects that were chosen, and none twice in one morning
        assertTrue(log.draw(few, setOf(Subject.HISTORY), 1, 120, Random(1)).isEmpty())
        assertEquals(5, log.draw(few, setOf(Subject.POLITY), 9, 120, Random(1), setOf(few[5].id)).size)
    }

    @Test fun `what it remembers survives being written down, and a torn note is no crash`() {
        assertEquals(emptyMap<Int, Memo>(), QuizLog.read(""))
        assertEquals(emptyMap<Int, Memo>(), QuizLog.read("{\"12\":[1,"))
        val read = QuizLog.read("{\"-77\":[100,101,1],\"x\":[1,2,3],\"5\":[99,0,0]}")
        assertEquals(setOf(-77, 5), read.keys)
        assertEquals(listOf(100, 101, 1), read.getValue(-77).let { listOf(it.asked, it.due, it.gap) })
    }
}
