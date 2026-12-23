package com.amrit.jaago.ui.ring

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.challenge.MathChallenge
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.NumberPad
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.ui.scene.Numerals
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private enum class Mood { ASKING, RIGHT, WRONG }

/** "47 x 8 - 129" with the signs a printed sum has. */
fun pretty(sum: String): String = sum.replace(" x ", " × ").replace(" - ", " − ").replace(" / ", " ÷ ")

private fun another(spec: ChallengeSpec.Maths, last: MathChallenge.Question?, luck: Random): MathChallenge.Question {
    repeat(8) { MathChallenge.generate(spec.difficulty, luck).let { if (it != last) return it } }
    return MathChallenge.generate(spec.difficulty, luck)
}

/**
 * One sum after another. A wrong answer costs three seconds and brings a new sum,
 * so that thinking is faster than guessing. [onTop] tells where the text begins,
 * in units, so that the mountains can make room.
 */
@Composable
internal fun MathsStep(
    spec: ChallengeSpec.Maths,
    loud: Boolean,
    onTouch: () -> Unit,
    onTop: (Float) -> Unit,
    onSolved: () -> Unit
) {
    val page = LocalPage.current
    val view = LocalView.current
    val luck = LocalLuck.current
    val unit = LocalDensity.current.density
    var number by remember { mutableIntStateOf(1) }
    var question by remember { mutableStateOf(another(spec, null, luck)) }
    val pretend = LocalPretend.current.typed.orEmpty()
    var typed by remember { mutableStateOf(pretend) }
    var mood by remember { mutableStateOf(Mood.ASKING) }
    var wait by remember { mutableIntStateOf(0) }
    val shake = remember { Animatable(1f) }

    LaunchedEffect(mood) {
        when (mood) {
            Mood.ASKING -> Unit
            Mood.RIGHT -> {
                Buzz.yes(view)
                delay(460)
                if (number >= spec.count) onSolved() else {
                    number++
                    question = another(spec, question, luck)
                    typed = ""
                    mood = Mood.ASKING
                }
            }
            Mood.WRONG -> {
                Buzz.no(view)
                shake.snapTo(0f)
                wait = 3
                shake.animateTo(1f, tween(420, easing = LinearEasing))
                delay(580)
                wait = 2
                delay(1000)
                wait = 1
                delay(1000)
                question = another(spec, question, luck)
                typed = ""
                mood = Mood.ASKING
            }
        }
    }

    val pad = if (page.height < 700.dp) 208.dp else 248.dp
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(bottom = page.bottom + 2.dp + pad)
                .onSizeChanged { onTop(page.height.value - (page.bottom.value + 2f + pad.value) - it.height / unit) }
        ) {
            StepHead(
                left = when {
                    mood == Mood.WRONG -> "Not right. A new one in $wait"
                    loud -> "Loud again. Go on and it gets quieter"
                    spec.count == 1 -> "One question"
                    else -> "Question $number of ${spec.count}"
                },
                right = spec.difficulty.title,
                alert = mood == Mood.WRONG || loud
            )
            Spacer(Modifier.height(12.dp))
            Box(Modifier.graphicsLayer {
                translationX = sin(shake.value * PI.toFloat() * 6) * (1f - shake.value) * 11.dp.toPx()
            }) { Sum(question.prompt) }
            Spacer(Modifier.height(8.dp))
            Answer(typed, mood)
            Spacer(Modifier.height(14.dp))
        }
        NumberPad(
            Modifier.align(Alignment.BottomCenter).padding(start = 20.dp, end = 20.dp, bottom = page.bottom + 2.dp),
            height = pad, enabled = mood == Mood.ASKING, canFinish = typed.isNotEmpty(),
            onDigit = { onTouch(); if (typed.length < 8) typed += it },
            onBack = { onTouch(); typed = typed.dropLast(1) },
            onClear = { onTouch(); typed = "" },
            onDone = {
                onTouch()
                if (mood == Mood.ASKING) mood = if (typed.toLongOrNull() == question.answer.toLong()) Mood.RIGHT else Mood.WRONG
            }
        )
    }
}

/** The line above a mission: how far you are, and how hard it is. */
@Composable
internal fun StepHead(left: String, right: String, alert: Boolean, modifier: Modifier = Modifier) {
    val ink by animateColorAsState(if (alert) Hue.Rose else Hue.Snow70, label = "head")
    Row(modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            left, Modifier.semantics { if (alert) liveRegion = LiveRegionMode.Assertive },
            style = Type.of(15.0, 560, 1.25), color = ink, maxLines = 1
        )
        Text(right, style = Type.of(15.0, 560, 1.25), color = Hue.Snow70, maxLines = 1)
    }
}

/** The question. A plain sum is set in the big numerals and fills the line. */
@Composable
private fun Sum(prompt: String) {
    val context = LocalContext.current
    val numerals = remember { Numerals(context.applicationContext) }
    val nice = pretty(prompt)
    val sum = nice.replace(" ", "")
    val ink = Hue.Snow
    if (sum.all { it in "0123456789+−×÷()" }) {
        Canvas(Modifier.padding(horizontal = 24.dp).fillMaxWidth().height(60.dp).semantics { contentDescription = nice }) {
            val u = 1.dp.toPx()
            // As wide as the line allows, and no wider than the letters like to be.
            val target = minOf(size.width - 14 * u, sum.length * 40 * u)
            drawIntoCanvas {
                numerals.draw(it.nativeCanvas, sum, 0f, 52 * u, 62 * u, target, 640, null, color = ink.toArgb())
            }
        }
    } else {
        val style = when {
            nice.length <= 13 -> Type.of(42.0, 660, 1.2, -.03)
            nice.length <= 24 -> Type.of(28.0, 650, 1.25)
            nice.length <= 44 -> Type.of(25.0, 640, 1.26)
            else -> Type.of(22.0, 630, 1.3)
        }
        Text(nice, Modifier.padding(horizontal = 24.dp), style = style, color = ink)
    }
}

@Composable
private fun Answer(typed: String, mood: Mood) {
    val still = LocalStill.current
    val ink by animateColorAsState(
        when (mood) { Mood.RIGHT -> Hue.Leaf; Mood.WRONG -> Hue.Rose; Mood.ASKING -> Hue.Sun }, label = "answer"
    )
    var blink by remember { mutableStateOf(true) }
    LaunchedEffect(typed) {
        blink = true
        while (!still) { delay(520); blink = !blink }
    }
    Row(
        Modifier.fillMaxWidth().height(50.dp).padding(horizontal = 24.dp)
            .semantics { contentDescription = if (typed.isEmpty()) "No answer yet" else "Your answer: $typed" },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(typed, style = Type.of(40.0, 640, 1.2, -.02), color = ink, maxLines = 1)
        if (mood == Mood.RIGHT) {
            val pop = remember { Animatable(if (still) 1f else .3f) }
            LaunchedEffect(Unit) { pop.animateTo(1f, spring(.45f, 700f)) }
            Spacer(Modifier.width(12.dp))
            Box(Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value }) { Sym(R.drawable.ic_check_circle_fill, 36.dp, Hue.Leaf, "Right") }
        } else {
            Spacer(Modifier.width(4.dp))
            Box(Modifier.size(3.dp, 36.dp).background(if (blink && mood == Mood.ASKING) Hue.Sun else Color.Transparent, RoundedCornerShape(2.dp)))
        }
    }
}
