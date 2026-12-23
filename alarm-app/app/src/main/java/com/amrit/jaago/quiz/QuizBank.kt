package com.amrit.jaago.quiz

import android.content.Context
import com.amrit.jaago.R
import com.amrit.jaago.model.Subject

/** One question with four answers, the right one first, and a line that says why. */
class Question(val subject: Subject, val text: String, val answers: List<String>, val why: String) {
    /** Stays the same from version to version, as long as the words do. */
    val id: Int = text.hashCode()
    val right: String get() = answers[0]
}

/** The questions that come with the app, in res/raw/questions.txt. */
object QuizBank {

    @Volatile
    private var read: List<Question>? = null

    fun all(context: Context): List<Question> = read
        ?: context.resources.openRawResource(R.raw.questions).bufferedReader().useLines { parse(it) }.also { read = it }

    /** "[polity]" opens a subject; then one line each: question | right | wrong | wrong | wrong | why. */
    fun parse(lines: Sequence<String>): List<Question> {
        val out = ArrayList<Question>()
        var subject: Subject? = null
        for (raw in lines) {
            val line = raw.trim()
            when {
                line.isEmpty() || line.startsWith("#") -> Unit
                line.startsWith("[") -> subject = Subject.from(line.trim('[', ']'))
                else -> {
                    val parts = line.split(" | ").map { it.trim() }
                    val now = subject
                    if (now != null && parts.size == 6) out += Question(now, parts[0], parts.subList(1, 5), parts[5])
                }
            }
        }
        return out
    }
}
