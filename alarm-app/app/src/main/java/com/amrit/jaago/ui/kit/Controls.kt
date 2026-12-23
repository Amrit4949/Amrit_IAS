package com.amrit.jaago.ui.kit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import kotlin.math.roundToInt

// --------------------------------------------------------------------- icons

@Composable
fun Sym(icon: Int, size: Dp = 24.dp, tint: Color = LocalContentColor.current, desc: String? = null, modifier: Modifier = Modifier) {
    Icon(painterResource(icon), desc, modifier.size(size), tint)
}

@Composable
fun IconButton(icon: Int, desc: String, tint: Color = LocalContentColor.current, size: Dp = 24.dp, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.size(44.dp).tap(desc, dip = .88f, onClick = onClick), contentAlignment = Alignment.Center) {
        Sym(icon, size, tint, desc)
    }
}

/** An icon in a round, dark dot. */
@Composable
fun Dot(icon: Int, size: Dp = 46.dp, background: Color = Hue.Circle, tint: Color = Hue.Snow, iconSize: Dp = size / 2, modifier: Modifier = Modifier) {
    Box(modifier.size(size).background(background, CircleShape), contentAlignment = Alignment.Center) {
        Sym(icon, iconSize, tint)
    }
}

// ------------------------------------------------------------------- buttons

enum class Tint(val back: Color, val ink: Color) {
    SUN(Hue.Sun, Hue.OnSun),
    QUIET(Hue.Bar, Hue.Snow),
    SOFT(Hue.Raised, Hue.Snow),
    LEAF(Hue.Leaf, Hue.OnLeaf),
    ROSE(Color(0xFF3A2523), Hue.Rose)
}

@Composable
fun BigButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: Int? = null,
    tint: Tint = Tint.SUN,
    enabled: Boolean = true,
    height: Dp = 60.dp,
    onClick: () -> Unit
) {
    Row(
        modifier.fillMaxWidth().height(height).tap(text, enabled = enabled, onClick = onClick)
            .background(tint.back, RoundedCornerShape(height / 2)).padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Sym(icon, 24.dp, tint.ink)
            Spacer(Modifier.width(9.dp))
        }
        Text(
            text, style = if (height < 56.dp) Type.of(16.5, 660, 1.2, -.01) else Type.Button,
            color = tint.ink, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun Pill(text: String, modifier: Modifier = Modifier, icon: Int? = null, tint: Tint = Tint.SUN, height: Dp = 42.dp, enabled: Boolean = true, onClick: () -> Unit) {
    Row(
        modifier.height(height).tap(text, enabled = enabled, onClick = onClick)
            .background(tint.back, RoundedCornerShape(height / 2)).padding(horizontal = height * .47f),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Sym(icon, 21.dp, tint.ink)
            Spacer(Modifier.width(7.dp))
        }
        Text(text, style = Type.of(if (height > 48.dp) 17.0 else 15.5, 660, 1.2), color = tint.ink, maxLines = 1)
    }
}

// ------------------------------------------------------------------- switches

/** On is a sun in a dawn sky, off is a crescent moon at night. */
@Composable
fun SunSwitch(on: Boolean, desc: String, modifier: Modifier = Modifier, onChange: (Boolean) -> Unit) {
    val p by animateFloatAsState(if (on) 1f else 0f, spring(.72f, 420f), label = "sun")
    val view = LocalView.current
    Box(
        modifier.height(44.dp).width(56.dp)
            .toggleable(
                value = on,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch,
                onValueChange = { Buzz.yes(view); onChange(it) }
            )
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(56.dp, 32.dp)) {
            val u = 1.dp.toPx()
            val q = p.coerceIn(0f, 1f)
            drawRoundRect(Hue.Track, cornerRadius = CornerRadius(16 * u))
            drawRoundRect(Brush.horizontalGradient(listOf(Hue.Dawn, Hue.Sun)), cornerRadius = CornerRadius(16 * u), alpha = q)
            val c = Offset((16 + 24 * p) * u, 16 * u)
            if (q > 0f) drawCircle(
                Brush.radialGradient(listOf(Color(0xFFFFF0C8).copy(alpha = .7f * q), Color.Transparent), c, 20 * u), 20 * u, c
            )
            // The shadow that makes the moon a crescent slides away as it becomes a sun.
            val away = 1f + q * 3.4f
            val bite = Path().apply { addOval(Rect(Offset(c.x + 6 * u * away, c.y - 3 * u * away), 12 * u)) }
            clipPath(bite, ClipOp.Difference) {
                drawCircle(lerp(Color(0xFF8FA6AE), Color(0xFFFFF6DF), q), 12 * u, c)
            }
        }
    }
}

// ------------------------------------------------------------- choosing things

/** A row of choices of equal width; the chosen one is cream. */
@Composable
fun <T> Choices(options: List<Pair<T, String>>, selected: T, modifier: Modifier = Modifier, height: Dp = 44.dp, onSelect: (T) -> Unit) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        options.forEach { (value, label) -> Choice(label, value == selected, Modifier.weight(1f), height) { onSelect(value) } }
    }
}

@Composable
fun Choice(label: String, on: Boolean, modifier: Modifier = Modifier, height: Dp = 44.dp, onClick: () -> Unit) {
    val back by animateColorAsState(if (on) Hue.Snow else Hue.Raised, label = "choice")
    val ink by animateColorAsState(if (on) Hue.Ink else Hue.Snow70, label = "choiceInk")
    Box(
        modifier.height(height).semantics { this.stateDescription = if (on) "Chosen" else "Not chosen" }
            .tap(label, Role.RadioButton, onClick = onClick)
            .background(back, RoundedCornerShape(height / 2)).padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) { Text(label, style = Type.of(15.0, 620, 1.2), color = ink, maxLines = 1) }
}

/** A card that can be ticked, alone or together with others. */
@Composable
fun Tick(label: String, on: Boolean, modifier: Modifier = Modifier, icon: Int? = null, height: Dp = 46.dp, onChange: (Boolean) -> Unit) {
    val back by animateColorAsState(if (on) Hue.Snow else Hue.Raised, label = "tick")
    val ink by animateColorAsState(if (on) Hue.Ink else Hue.Snow70, label = "tickInk")
    Row(
        modifier.height(height).semantics { this.stateDescription = if (on) "Chosen" else "Not chosen" }
            .tap(label, Role.Checkbox) { onChange(!on) }
            .background(back, RoundedCornerShape(height / 2)).padding(horizontal = 15.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        // The tick takes the place of the picture, so nothing moves when it is tapped.
        if (icon != null) {
            Sym(if (on) R.drawable.ic_check else icon, 21.dp, ink)
            Spacer(Modifier.width(8.dp))
        }
        Text(label, style = Type.of(15.0, 620, 1.2), color = ink, maxLines = 1)
    }
}

@Composable
fun Stepper(value: Int, range: IntRange, text: String, modifier: Modifier = Modifier, step: Int = 1, onChange: (Int) -> Unit) {
    // From 47 up in tens is 50, not 57.
    fun next(up: Boolean) = (if (up) value / step * step + step else (value - 1) / step * step).coerceIn(range)
    Row(
        modifier.fillMaxWidth().height(56.dp).background(Hue.Raised, RoundedCornerShape(28.dp)).padding(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepperEnd("−", "Fewer", value > range.first) { onChange(next(false)) }
        Text(text, Modifier.weight(1f), style = Type.of(17.0, 640, 1.2, align = TextAlign.Center), color = Hue.Snow, maxLines = 1)
        StepperEnd("+", "More", value < range.last) { onChange(next(true)) }
    }
}

@Composable
private fun StepperEnd(sign: String, desc: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(44.dp).tap(desc, enabled = enabled, dip = .9f, onClick = onClick)
            .background(Hue.High, CircleShape).semantics { contentDescription = desc },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(18.dp)) {
            val w = 2.6.dp.toPx()
            val r = CornerRadius(w / 2)
            drawRoundRect(Hue.Snow, Offset(1.dp.toPx(), (size.height - w) / 2), Size(size.width - 2.dp.toPx(), w), r)
            if (sign == "+") drawRoundRect(Hue.Snow, Offset((size.width - w) / 2, 1.dp.toPx()), Size(w, size.height - 2.dp.toPx()), r)
        }
    }
}

/** A dawn-coloured line with a small sun to drag. [value] runs from 0 to 1. */
@Composable
fun SunSlider(value: Float, desc: String, steps: Int, modifier: Modifier = Modifier, onChange: (Float) -> Unit) {
    val change by rememberUpdatedState(onChange)
    val now by rememberUpdatedState(value)
    val view = LocalView.current
    Canvas(
        modifier.fillMaxWidth().height(44.dp)
            .semantics {
                contentDescription = desc
                progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..1f, steps)
                setProgress { change(it); true }
            }
            .pointerInput(steps) {
                fun at(x: Float) {
                    val pad = 13.dp.toPx()
                    val raw = ((x - pad) / (size.width - 2 * pad)).coerceIn(0f, 1f)
                    val snapped = (raw * steps).roundToInt() / steps.toFloat()
                    if (snapped != now) {
                        Buzz.tick(view)
                        change(snapped)
                    }
                }
                // Wait until the finger clearly moves sideways, so that scrolling a
                // sheet past a slider never changes it.
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                    if (drag != null) {
                        at(drag.position.x)
                        horizontalDrag(drag.id) { it.consume(); at(it.position.x) }
                    } else {
                        val up = currentEvent.changes.firstOrNull { it.id == down.id }
                        if (up != null && !up.pressed && !up.isConsumed) at(up.position.x)
                    }
                }
            }
    ) {
        val u = 1.dp.toPx()
        val pad = 13 * u
        val y = size.height / 2
        val x = pad + (size.width - 2 * pad) * value
        drawRoundRect(Hue.Raised, Offset(0f, y - 3 * u), Size(size.width, 6 * u), CornerRadius(3 * u))
        drawRoundRect(Brush.horizontalGradient(listOf(Hue.Dawn, Hue.Sun), 0f, x), Offset(0f, y - 3 * u), Size(x, 6 * u), CornerRadius(3 * u))
        drawCircle(Hue.Sun.copy(alpha = .22f), 19 * u, Offset(x, y))
        drawCircle(Hue.Sun, 13 * u, Offset(x, y))
    }
}

// ---------------------------------------------------------------------- rows

/** An icon, what it is, how it is set, and somewhere to go. */
@Composable
fun OptionRow(
    icon: Int,
    title: String,
    sub: String? = null,
    modifier: Modifier = Modifier,
    tint: Color = Hue.Sun,
    ink: Color = Hue.Snow,
    onClick: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = { if (onClick != null) Sym(R.drawable.ic_chevron_right, 22.dp, Hue.Snow50) }
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 54.dp)
            .then(if (onClick != null) Modifier.tap(title, dip = .985f, onClick = onClick) else Modifier)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(26.dp), contentAlignment = Alignment.CenterStart) { Sym(icon, 25.dp, tint) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = Type.Row, color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (sub != null) Text(sub, style = Type.Small, color = Hue.Snow50, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(10.dp))
        trailing()
    }
}

// --------------------------------------------------------------------- trails

enum class Step { AHEAD, NOW, DONE, SUN, ADD }

class TrailNode(val icon: Int, val label: String, val step: Step = Step.AHEAD)

/** The road from asleep to awake: one dot for each mission, and the sun at its end. */
@Composable
fun Trail(nodes: List<TrailNode>, modifier: Modifier = Modifier, onNode: ((Int) -> Unit)? = null) {
    val n = nodes.size
    Layout(
        modifier = modifier.fillMaxWidth().drawBehind {
            if (n < 2) return@drawBehind
            val u = 1.dp.toPx()
            dots(Hue.Snow.copy(alpha = .34f), 24 * u, size.width - 24 * u, 23 * u, u)
        },
        content = {
            nodes.forEachIndexed { i, node ->
                Column(
                    if (onNode != null) Modifier.tap(node.label, dip = .93f) { onNode(i) } else Modifier,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TrailDot(node, 46.dp)
                    Spacer(Modifier.height(5.dp))
                    Text(
                        node.label, style = if (n > 5) Type.of(12.0, 540, 1.2) else Type.Label,
                        color = Hue.Snow70, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    ) { items, constraints ->
        // The outer dots stand under the edges of the text above, however many there are.
        val edge = 24.dp.roundToPx()
        val gap = if (n > 1) (constraints.maxWidth - 2 * edge) / (n - 1) else constraints.maxWidth
        val cell = Constraints(maxWidth = minOf(gap, 86.dp.roundToPx()))
        val placed = items.map { it.measure(cell) }
        layout(constraints.maxWidth, placed.maxOfOrNull { it.height } ?: 0) {
            placed.forEachIndexed { i, item -> item.placeRelative(edge + gap * i - item.width / 2, 0) }
        }
    }
}

private fun DrawScope.dots(color: Color, from: Float, to: Float, y: Float, u: Float) {
    var x = from
    while (x <= to) {
        drawCircle(color, 1.25f * u, Offset(x, y))
        x += 5f * u
    }
}

@Composable
fun TrailDot(node: TrailNode, size: Dp) {
    val back: Color
    val ink: Color
    when (node.step) {
        Step.AHEAD -> { back = Hue.Circle; ink = Hue.Snow }
        Step.NOW -> { back = Hue.Snow; ink = Hue.Ink }
        Step.DONE -> { back = Hue.Leaf; ink = Hue.OnLeaf }
        Step.SUN -> { back = Hue.Sun; ink = Hue.OnSun }
        Step.ADD -> { back = Color(0xFF0C1B24); ink = Hue.Snow }
    }
    Box(
        Modifier.size(size).background(back, CircleShape).drawBehind {
            if (node.step == Step.ADD) drawCircle(
                Hue.Snow.copy(alpha = .42f), (this.size.minDimension - 2.dp.toPx()) / 2,
                style = Stroke(2.dp.toPx())
            )
        },
        contentAlignment = Alignment.Center
    ) { Sym(node.icon, size / 2, ink) }
}

/** The same road while you are on it, across the top of the ringing screen. */
@Composable
fun ProgressTrail(nodes: List<TrailNode>, modifier: Modifier = Modifier, road: Color = Hue.Snow) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        nodes.forEachIndexed { i, node ->
            if (i > 0) Canvas(Modifier.weight(1f).height(34.dp).padding(horizontal = 8.dp)) {
                dots(road.copy(alpha = .5f), 1.dp.toPx(), size.width - 1.dp.toPx(), size.height / 2, 1.dp.toPx())
            }
            val back by animateColorAsState(
                when (node.step) {
                    Step.DONE -> Hue.Leaf
                    Step.NOW -> Hue.Snow
                    Step.SUN -> Hue.Sun.copy(alpha = .28f)
                    else -> Color(0x8C08141C)
                }, label = "progress"
            )
            val ink = when (node.step) {
                Step.DONE -> Hue.OnLeaf
                Step.NOW -> Hue.Ink
                Step.SUN -> Hue.Sun
                else -> Hue.Snow
            }
            Box(
                Modifier.size(34.dp).background(back, CircleShape).semantics {
                    contentDescription = node.label + when (node.step) { Step.DONE -> ", done"; Step.NOW -> ", now"; else -> "" }
                },
                contentAlignment = Alignment.Center
            ) { Sym(if (node.step == Step.DONE) R.drawable.ic_check else node.icon, 19.dp, ink) }
        }
    }
}

// ----------------------------------------------------------------- navigation

class Tab(val label: String, val icon: Int, val iconOn: Int, val wide: Dp)

@Composable
fun NavPill(tabs: List<Tab>, selected: Int, modifier: Modifier = Modifier, onSelect: (Int) -> Unit) {
    Row(
        modifier.height(60.dp).background(Hue.Bar, RoundedCornerShape(30.dp)).padding(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { i, tab ->
            val on = i == selected
            val w by animateDpAsState(if (on) tab.wide else 62.dp, spring(.78f, 420f), label = "tab")
            val back by animateColorAsState(if (on) Hue.Snow else Hue.Snow.copy(alpha = 0f), label = "tabBack")
            Row(
                Modifier.width(w).height(48.dp)
                    .selectable(
                        selected = on,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Tab,
                        onClick = { onSelect(i) }
                    )
                    .clip(RoundedCornerShape(24.dp)).background(back)
                    .semantics { contentDescription = tab.label },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Sym(if (on) tab.iconOn else tab.icon, 24.dp, if (on) Hue.Ink else Hue.Snow70)
                if (on) {
                    Spacer(Modifier.width(7.dp))
                    Text(tab.label, style = Type.of(15.0, 620, 1.2), color = Hue.Ink, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

// ----------------------------------------------------------------- text fields

@Composable
fun Field(
    value: String,
    hint: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minHeight: Dp = 56.dp,
    keyboard: KeyboardOptions = KeyboardOptions.Default,
    actions: KeyboardActions = KeyboardActions.Default,
    leading: Int? = null,
    style: TextStyle = Type.of(17.0, 560, 1.3),
    onChange: (String) -> Unit
) {
    BasicTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth(),
        textStyle = style.copy(color = Hue.Snow),
        singleLine = singleLine,
        keyboardOptions = keyboard,
        keyboardActions = actions,
        cursorBrush = SolidColor(Hue.Sun),
        decorationBox = { inner ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = minHeight).background(Hue.Raised, RoundedCornerShape(22.dp))
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
            ) {
                if (leading != null) {
                    Sym(leading, 22.dp, Hue.Snow50)
                    Spacer(Modifier.width(12.dp))
                }
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text(hint, style = style, color = Hue.Snow50)
                    inner()
                }
            }
        }
    )
}
