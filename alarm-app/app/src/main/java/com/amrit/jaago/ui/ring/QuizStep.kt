package com.amrit.jaago.ui.ring

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.Now
import com.amrit.jaago.quiz.Question
import com.amrit.jaago.quiz.QuizBank
import com.amrit.jaago.quiz.QuizLog
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.delay
import kotlin.random.Random

/** Seconds to read why, before the next question comes. */
private const val READING = 5

private class Asked(val question: Question, luck: Random) {
    val answers = question.answers.shuffled(luck)
    val right = answers.indexOf(question.right)
}

/**
 * Four answers, one of them right. A wrong one shows why and brings another question,
 * and the same question comes back tomorrow. Without [learn] nothing is remembered.
 */
@Composable
internal fun QuizStep(
    spec: ChallengeSpec.Quiz,
    loud: Boolean,
    learn: Boolean,
    onTouch: () -> Unit,
    onTop: (Float) -> Unit,
    onSolved: () -> Unit
) {
    val context = LocalContext.current
    val page = LocalPage.current
    val view = LocalView.current
    val luck = LocalLuck.current
    val still = LocalStill.current
    val pretend = LocalPretend.current.pick
    val unit = LocalDensity.current.density
    val log = remember { QuizLog.load() }
    val seen = remember { HashSet<Int>() }
    fun draw(): Asked {
        fun one() = log.draw(QuizBank.all(context), spec.subjects, 1, Now.day(), luck, seen).firstOrNull()
        // After every question there is, the first ones come round again.
        val question = one() ?: run { seen.clear(); one()!! }
        seen += question.id
        return Asked(question, luck)
    }

    var asked by remember { mutableStateOf(draw()) }
    var score by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf(pretend?.let { asked.answers.indexOf(asked.question.answers[it]) }) }
    var wait by remember { mutableIntStateOf(READING) }
    val right = picked == asked.right
    val wrong = picked != null && !right

    LaunchedEffect(asked, picked) {
        if (still || picked == null) return@LaunchedEffect
        if (right) {
            Buzz.yes(view)
            delay(900)
            if (score + 1 >= spec.count) return@LaunchedEffect onSolved()
            score++
        } else {
            Buzz.no(view)
            for (left in READING downTo 1) { wait = left; delay(1000) }
        }
        picked = null
        asked = draw()
    }

    val tall = if (page.height < 700.dp) 54.dp else 62.dp
    val gap = if (page.height < 700.dp) 7.dp else 8.dp
    val board = tall * 4 + gap * 3
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(bottom = page.bottom + 6.dp + board)
                .onSizeChanged { onTop(page.height.value - (page.bottom.value + 6f + board.value) - it.height / unit) }
        ) {
            StepHead(
                left = when {
                    wrong && learn -> "Not right. It comes back tomorrow"
                    wrong -> "Not right"
                    loud -> "Loud again. Go on and it gets quieter"
                    spec.count == 1 -> asked.question.subject.title
                    else -> "${asked.question.subject.title}, ${score + 1} of ${spec.count}"
                },
                right = if (wrong) "$wait" else "", alert = wrong || loud
            )
            Spacer(Modifier.height(9.dp))
            Text(
                if (wrong) asked.question.why else asked.question.text,
                Modifier.padding(horizontal = 24.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = if (wrong) Type.of(20.0, 560, 1.34) else Type.of(21.0, 620, 1.27), color = Hue.Snow
            )
            Spacer(Modifier.height(20.dp))
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = page.bottom + 6.dp),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            val long = asked.answers.maxOf { it.length } > 25
            asked.answers.forEachIndexed { i, answer ->
                Answer(
                    "ABCD"[i], answer, tall, long,
                    look = when {
                        picked == null -> Mark.OPEN
                        i == asked.right -> Mark.RIGHT
                        i == picked -> Mark.WRONG
                        else -> Mark.PALE
                    }
                ) {
                    if (picked == null) {
                        onTouch()
                        picked = i
                        if (learn) {
                            log.answer(asked.question.id, i == asked.right, Now.day())
                            log.save()
                        }
                    }
                }
            }
        }
    }
}

private enum class Mark { OPEN, RIGHT, WRONG, PALE }

@Composable
private fun Answer(letter: Char, text: String, tall: Dp, long: Boolean, look: Mark, onClick: () -> Unit) {
    val back by animateColorAsState(
        when (look) { Mark.RIGHT -> Hue.Leaf; Mark.WRONG -> Hue.Rose; else -> Hue.Key }, label = "answer"
    )
    val ink by animateColorAsState(
        when (look) { Mark.RIGHT -> Hue.OnLeaf; Mark.WRONG -> Hue.OnRose; Mark.PALE -> Hue.Snow50; Mark.OPEN -> Hue.Snow }, label = "ink"
    )
    val marked = look == Mark.RIGHT || look == Mark.WRONG
    Row(
        Modifier.fillMaxWidth().height(tall)
            .semantics { stateDescription = when (look) { Mark.RIGHT -> "Right"; Mark.WRONG -> "Not right"; else -> "" } }
            .then(if (look == Mark.OPEN) Modifier.tap("Answer", dip = .975f, onClick = onClick) else Modifier)
            .background(back, RoundedCornerShape(20.dp)).padding(start = 14.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(32.dp).background(if (marked) ink else Color(0xFF26424E), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            when (look) {
                Mark.RIGHT -> Sym(R.drawable.ic_check, 22.dp, Hue.Leaf)
                Mark.WRONG -> Sym(R.drawable.ic_close, 21.dp, Hue.Rose)
                else -> Text(letter.toString(), style = Type.of(15.0, 680, 1.0), color = ink)
            }
        }
        Spacer(Modifier.width(13.dp))
        Text(
            text, Modifier.weight(1f), style = if (long) Type.of(16.0, 600, 1.2) else Type.of(18.0, 600, 1.2),
            color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis
        )
    }
}
