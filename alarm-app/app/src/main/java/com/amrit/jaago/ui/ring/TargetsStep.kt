package com.amrit.jaago.ui.ring

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.DayTargets
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.Target
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.delay

private val HINTS = listOf("Polity, chapter 7", "Write one answer", "Newspaper, one hour")

/** "Polity" is a target. "a", "aaaa" and the same thing twice are not. */
internal fun isTarget(text: String, others: List<String>): Boolean {
    val t = text.trim()
    return t.length >= 4 && t.lowercase().toSet().size >= 3 && others.none { it.trim().equals(t, ignoreCase = true) }
}

/** Write down what has to be done today. Without [keep] it is only practice. */
@Composable
internal fun TargetsStep(
    spec: ChallengeSpec.Targets,
    loud: Boolean,
    keep: Boolean,
    onTouch: () -> Unit,
    onNoKeyboard: () -> Unit,
    onSolved: () -> Unit
) {
    val page = LocalPage.current
    val view = LocalView.current
    val still = LocalStill.current
    val keyboard = LocalSoftwareKeyboardController.current
    val pretend = LocalPretend.current.targets
    val texts = remember { mutableStateListOf<String>().apply { repeat(spec.count) { add(pretend.getOrElse(it) { "" }) } } }
    val focus = remember { List(spec.count) { FocusRequester() } }
    var stuck by remember { mutableStateOf(false) }
    val good = texts.mapIndexed { i, t -> isTarget(t, texts.take(i)) }
    val left = good.count { !it }

    fun open(i: Int) {
        runCatching { focus[i].requestFocus() }
        keyboard?.show()
    }
    fun finish() {
        val open = good.indexOf(false)
        if (open >= 0) return open(open)
        if (keep) AlarmStore.setTargets(DayTargets(Now.millis(), texts.map { Target(it.trim()) }))
        Buzz.yes(view)
        onSolved()
    }
    LaunchedEffect(Unit) {
        delay(if (still) 0 else 260)
        open(good.indexOf(false).coerceAtLeast(0))
        // On some phones the keyboard misses the first call above the lock screen.
        repeat(3) { delay(900); if (keyboardClosed(view) && texts.all { it.isEmpty() }) open(0) }
        delay(7000)
        if (keyboardClosed(view) && left > 0) stuck = true
    }

    // On a short phone the keyboard leaves room for the lines and little else.
    val short = page.height < 700.dp
    Column(Modifier.fillMaxSize().imePadding()) {
        Column(
            Modifier.weight(1f).fillMaxWidth().padding(top = (if (short) 90.dp else 98.dp) + page.top, bottom = 8.dp)
                .verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = if (short) 2.dp else 18.dp)
        ) {
            val again = "Loud again. Go on and it gets quieter"
            val sub by animateColorAsState(if (loud) Hue.Rose else Hue.Snow70, label = "sub")
            Text(
                if (short && loud) again
                else if (spec.count == 1) "What is today’s target?"
                else "Today’s ${if (spec.count == 2) "two" else "three"} targets",
                Modifier.padding(horizontal = 4.dp), style = if (short) Type.of(19.0, 660, 1.15, -.02) else Type.of(25.0, 660, 1.15, -.028),
                color = if (short && loud) Hue.Rose else Hue.Snow, maxLines = if (short) 1 else 2
            )
            if (short) Spacer(Modifier.height(7.dp)) else {
                Spacer(Modifier.height(5.dp))
                Text(
                    if (loud) again else if (spec.count == 1) "You see it again all day." else "You see them again all day.",
                    Modifier.padding(horizontal = 4.dp).semantics { if (loud) liveRegion = LiveRegionMode.Assertive },
                    style = Type.of(15.0, 540, 1.3), color = sub
                )
                Spacer(Modifier.height(14.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(if (short) 6.dp else 8.dp)) {
                texts.forEachIndexed { i, text ->
                    Line(
                        i, text, good[i], if (short) 44.dp else 56.dp, Modifier.focusRequester(focus[i]),
                        last = i == texts.lastIndex, onNext = { if (i == texts.lastIndex) finish() else open(i + 1) }
                    ) { onTouch(); texts[i] = it.take(60) }
                }
            }
            if (stuck) Text(
                "No keyboard? Solve maths instead",
                Modifier.padding(horizontal = 4.dp, vertical = 16.dp).tap("Solve maths instead", onClick = onNoKeyboard),
                style = Type.of(16.0, 620, 1.3), color = Hue.Sun
            )
        }
        // Straight above the keyboard, or at the foot of the screen without one.
        val closed = WindowInsets.ime.getBottom(LocalDensity.current) == 0
        BigButton(
            if (left == 0) "That’s my day" else if (left < spec.count) "Write $left more" else "Write $left ${Say.many(left, "target")}",
            Modifier.padding(start = 20.dp, end = 20.dp, bottom = if (closed) page.bottom + 6.dp else if (short) 8.dp else 10.dp),
            enabled = left == 0, height = if (closed) 60.dp else if (short) 48.dp else 54.dp
        ) { finish() }
    }
}

@Composable
private fun Line(
    index: Int, text: String, good: Boolean, tall: Dp, modifier: Modifier, last: Boolean, onNext: () -> Unit, onChange: (String) -> Unit
) {
    val back by animateColorAsState(if (good) Hue.Leaf else Hue.High, label = "number")
    BasicTextField(
        value = text, onValueChange = onChange,
        modifier = modifier.fillMaxWidth().semantics { contentDescription = "Target ${index + 1}" },
        textStyle = Type.of(17.0, 580, 1.3).copy(color = Hue.Snow), singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences, imeAction = if (last) ImeAction.Done else ImeAction.Next
        ),
        keyboardActions = KeyboardActions(onNext = { onNext() }, onDone = { onNext() }),
        cursorBrush = SolidColor(Hue.Sun),
        decorationBox = { inner ->
            Row(
                Modifier.fillMaxWidth().height(tall).background(Hue.Raised, RoundedCornerShape(if (tall < 50.dp) 17.dp else 20.dp))
                    .padding(start = if (tall < 50.dp) 9.dp else 13.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(30.dp).background(back, CircleShape), contentAlignment = Alignment.Center) {
                    if (good) Sym(R.drawable.ic_check, 21.dp, Hue.OnLeaf)
                    else Text("${index + 1}", style = Type.of(15.0, 680, 1.0), color = Hue.Snow)
                }
                Spacer(Modifier.width(13.dp))
                Box(Modifier.weight(1f)) {
                    if (text.isEmpty()) Text(HINTS[index], style = Type.of(17.0, 540, 1.3), color = Hue.Snow50, maxLines = 1)
                    inner()
                }
            }
        }
    )
}
