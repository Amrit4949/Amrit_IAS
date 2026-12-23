package com.amrit.jaago.quiz

import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.Subject
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

/** One question's past. Days are numbers, see Now.day(). */
class Memo(
    /** The day it was last asked. */
    val asked: Int,
    /** The day it comes back because it was answered wrong, or 0. */
    val due: Int = 0,
    /** How many days it was put off for: 1 after a wrong answer, 3 after the first right one. */
    val gap: Int = 0
)

/**
 * What the quiz remembers. A question that went wrong comes back the next morning,
 * and once more three days after it went right. Then it rests with the others.
 */
class QuizLog(start: Map<Int, Memo> = emptyMap()) {

    private val memos = HashMap(start)
    val all: Map<Int, Memo> get() = memos

    private fun isDue(id: Int, today: Int): Boolean = memos[id]?.let { it.due in 1..today } == true

    /** Questions that wait to be asked again, today or later. */
    val waiting: Int get() = memos.values.count { it.due > 0 }

    /** What comes back first, then what was never asked, then what was asked longest ago. */
    fun draw(bank: List<Question>, subjects: Set<Subject>, count: Int, today: Int, luck: Random, except: Set<Int> = emptySet()): List<Question> {
        val pool = bank.filter { it.subject in subjects && it.id !in except }.shuffled(luck)
        val (back, rest) = pool.partition { isDue(it.id, today) }
        val (known, fresh) = rest.partition { it.id in memos }
        return (back.sortedBy { memos.getValue(it.id).due } + fresh + known.sortedBy { memos.getValue(it.id).asked }).take(count)
    }

    fun answer(id: Int, right: Boolean, today: Int) {
        val gap = memos[id]?.gap ?: 0
        memos[id] = when {
            !right -> Memo(today, today + 1, 1)
            gap == 1 -> Memo(today, today + 3, 3)
            else -> Memo(today)
        }
    }

    fun save() {
        val o = JSONObject()
        memos.forEach { (id, m) -> o.put(id.toString(), JSONArray(listOf(m.asked, m.due, m.gap))) }
        AlarmStore.quizMemory = o.toString()
    }

    companion object {
        fun load(): QuizLog = QuizLog(read(AlarmStore.quizMemory))

        fun read(raw: String): Map<Int, Memo> = runCatching {
            val o = JSONObject(raw)
            o.keys().asSequence().mapNotNull { key ->
                val a = o.optJSONArray(key) ?: return@mapNotNull null
                key.toIntOrNull()?.let { it to Memo(a.optInt(0), a.optInt(1), a.optInt(2)) }
            }.toMap()
        }.getOrDefault(emptyMap())
    }
}
