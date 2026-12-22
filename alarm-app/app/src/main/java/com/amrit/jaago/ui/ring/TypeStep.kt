package com.amrit.jaago.ui.ring

import android.icu.text.BreakIterator
import android.view.View
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.amrit.jaago.challenge.TypingChallenge
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.delay
import java.text.Normalizer

/** Takes the copy and paste menu away. */
private object NoMenu : TextToolbar {
    override val status = TextToolbarStatus.Hidden
    override fun hide() = Unit
    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?
    ) = Unit
}

/** Letters typed past a mistake before the keyboard stops taking more. */
private const val SLACK = 6

/** More than a long word at once can only be a paste. */
private const val PASTE = 24

/** Where the text begins on a page of a given height, in units. */
internal fun typingTop(height: Float): Float = 300f - (800f - height).coerceIn(0f, 160f) * .9f

/**
 * A paragraph to type. The paragraph itself is the text field: what is typed
 * turns bright, what is wrong turns red and has to be taken back.
 */
@Composable
internal fun TypeStep(
    spec: ChallengeSpec.Typing,
    strict: Boolean,
    loud: Boolean,
    onTouch: () -> Unit,
    onNoKeyboard: () -> Unit,
    onSolved: () -> Unit,
    pretendTyped: String? = null,
    pretendPassage: String? = null
) {
    val page = LocalPage.current
    val view = LocalView.current
    val luck = LocalLuck.current
    val still = LocalStill.current
    val keyboard = LocalSoftwareKeyboardController.current
    val density = LocalDensity.current
    val passages = remember { pretendPassage?.let { listOf(it) } ?: TypingChallenge.draw(spec.difficulty, spec.count, luck) }
    var number by remember { mutableIntStateOf(0) }
    var field by remember { mutableStateOf(TextFieldValue(pretendTyped.orEmpty())) }
    var stuck by remember { mutableStateOf(false) }
    val passage = passages[number]
    val typed = remember(field.text) { Normalizer.normalize(field.text, Normalizer.Form.NFC) }
    val good = TypingChallenge.correctPrefixLength(typed, passage, strict)
    val done = TypingChallenge.isComplete(typed, passage, strict)
    val focus = remember { FocusRequester() }

    fun open() {
        runCatching { focus.requestFocus() }
        keyboard?.show()
    }
    LaunchedEffect(Unit) {
        delay(if (still) 0 else 260)
        open()
        // On some phones the keyboard misses the first call above the lock screen.
        repeat(3) { delay(900); if (keyboardClosed(view)) open() }
        delay(7000)
        if (keyboardClosed(view) && field.text.isEmpty()) stuck = true
    }
    LaunchedEffect(done, number) {
        if (!done) return@LaunchedEffect
        Buzz.yes(view)
        delay(380)
        if (number >= passages.lastIndex) onSolved() else {
            number++
            field = TextFieldValue("")
        }
    }

    val scroll = rememberScrollState()
    var laid by remember { mutableStateOf<TextLayoutResult?>(null) }
    val caret = minOf(typed.length, passage.length)
    // Keep the line being typed in sight, with the one before it. The room counts too:
    // the keyboard takes its part of the screen only after the text has been laid out.
    LaunchedEffect(caret, laid, scroll.maxValue) {
        val l = laid ?: return@LaunchedEffect
        if (caret > l.layoutInput.text.length) return@LaunchedEffect
        val to = l.getLineTop((l.getLineForOffset(caret) - 1).coerceAtLeast(0)).toInt()
        if (still) scroll.scrollTo(to) else scroll.animateScrollTo(to)
    }

    Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { open() } }) {
        // The real text field, out of sight. It sits outside the scrolling text,
        // so that the system does not scroll to it.
        CompositionLocalProvider(LocalTextToolbar provides NoMenu) {
            BasicTextField(
                value = field,
                onValueChange = { new ->
                    val before = field.text
                    onTouch()
                    val text = Normalizer.normalize(new.text, Normalizer.Form.NFC)
                    val tooFar = text.length > before.length &&
                        text.length > TypingChallenge.correctPrefixLength(text, passage, strict) + SLACK
                    when {
                        done -> Unit
                        new.text.length - before.length > PASTE -> Buzz.no(view)
                        tooFar -> Buzz.no(view)
                        // The caret always stays at the end, wherever the keyboard wants it.
                        else -> field = new.copy(selection = TextRange(new.text.length))
                    }
                },
                modifier = Modifier.size(2.dp).graphicsLayer { alpha = 0f }.focusRequester(focus)
                    .semantics { contentDescription = "Type this: $passage" },
                keyboardOptions = KeyboardOptions(KeyboardCapitalization.None, false, KeyboardType.Text, ImeAction.None)
            )
        }
        Column(Modifier.fillMaxSize().imePadding().padding(top = typingTop(page.height.value).dp)) {
            StepHead(
                left = when {
                    good < typed.length -> "Delete back to the red letter"
                    loud -> "Loud again. Go on and it gets quieter"
                    passages.size > 1 -> "Paragraph ${number + 1} of ${passages.size}"
                    else -> "Type it out"
                },
                right = spec.difficulty.title,
                alert = good < typed.length || loud
            )
            Spacer(Modifier.height(9.dp))
            Box(Modifier.weight(1f).fillMaxWidth().softEdges(scroll).padding(horizontal = 21.dp).verticalScroll(scroll)) {
                val bright = edge(passage, good)
                val wrong = edge(passage, caret).coerceAtLeast(bright)
                Text(
                    buildAnnotatedString {
                        append(passage)
                        addStyle(SpanStyle(color = Hue.Snow), 0, bright)
                        addStyle(SpanStyle(color = Hue.Rose, background = Hue.Rose.copy(alpha = .2f)), bright, wrong)
                        addStyle(SpanStyle(color = Hue.Snow.copy(alpha = .42f)), wrong, passage.length)
                    },
                    // Three units inside what scrolls, or the caret at the start of a line is cut in half.
                    Modifier.fillMaxWidth().padding(start = 3.dp, end = 3.dp, bottom = 12.dp).drawBehind {
                        val l = laid ?: return@drawBehind
                        if (caret > l.layoutInput.text.length || done) return@drawBehind
                        val c = l.getCursorRect(caret)
                        val u = 1.dp.toPx()
                        val middle = (c.top + c.bottom) / 2
                        drawRoundRect(Hue.Sun, Offset(c.left - 1.9f * u, middle - 13 * u), Size(2.6f * u, 26 * u), CornerRadius(1.3f * u))
                    },
                    style = Type.of(20.5, 600, 1.36, -.012).copy(lineBreak = LineBreak.Simple), onTextLayout = { laid = it }
                )
            }
            if (stuck) Text(
                "No keyboard? Solve maths instead",
                Modifier.padding(horizontal = 24.dp, vertical = 14.dp).tap("Solve maths instead", onClick = onNoKeyboard),
                style = Type.of(16.0, 620, 1.3), color = Hue.Sun
            )
            val share by animateFloatAsState(good / passage.length.toFloat(), label = "typed")
            Canvas(Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 16.dp).fillMaxWidth().height(6.dp)) {
                val r = CornerRadius(size.height / 2)
                drawRoundRect(Hue.Raised, cornerRadius = r)
                if (share > 0f) drawRoundRect(
                    Brush.horizontalGradient(listOf(Hue.Dawn, Hue.Sun)), size = Size(maxOf(size.height, size.width * share), size.height), cornerRadius = r
                )
            }
            // Without the keyboard the line must not lie on the edge of the screen.
            if (WindowInsets.ime.getBottom(density) == 0) Spacer(Modifier.height(page.bottom))
        }
    }
}

/** Lines come and go softly at the edges of a scrolling text instead of being cut in half. */
private fun Modifier.softEdges(scroll: ScrollState): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithContent {
        drawContent()
        val foot = 30.dp.toPx()
        val below = ((scroll.maxValue - scroll.value) / foot).coerceIn(0f, 1f)
        if (below > 0f) drawRect(
            Brush.verticalGradient(listOf(Color.Black, Color.Black.copy(alpha = 1f - below)), size.height - foot, size.height),
            Offset(0f, size.height - foot), Size(size.width, foot), blendMode = BlendMode.DstIn
        )
        val head = 9.dp.toPx()
        val above = (scroll.value / head).coerceIn(0f, 1f)
        if (above > 0f) drawRect(
            Brush.verticalGradient(listOf(Color.Black.copy(alpha = 1f - above), Color.Black), 0f, head),
            Offset.Zero, Size(size.width, head), blendMode = BlendMode.DstIn
        )
    }

private fun keyboardClosed(view: View): Boolean =
    ViewCompat.getRootWindowInsets(view)?.isVisible(WindowInsetsCompat.Type.ime()) == false

/** [at], or the end of the letter it falls into: Indian scripts build one letter from several characters. */
private fun edge(text: String, at: Int): Int {
    if (at <= 0 || at >= text.length) return at.coerceIn(0, text.length)
    if (text[at].code < 0x300 && text[at - 1].code < 0x300) return at
    val letters = BreakIterator.getCharacterInstance().apply { setText(text) }
    return if (letters.isBoundary(at)) at else letters.following(at).coerceIn(0, text.length)
}
