package com.amrit.jaago.ui.edit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.amrit.jaago.R
import com.amrit.jaago.challenge.MathChallenge
import com.amrit.jaago.challenge.TypingChallenge
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.TypingDifficulty
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Choices
import com.amrit.jaago.ui.kit.Dot
import com.amrit.jaago.ui.kit.Field
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.OptionRow
import com.amrit.jaago.ui.kit.Pill
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sheet
import com.amrit.jaago.ui.kit.Stepper
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.TopFade
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.ring.pretty
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** The mission being set up. [slot] is where it stands in the list, or null for a new one. */
class Setup(val spec: ChallengeSpec, val slot: Int?)

/** Choose what has to be done before it goes quiet, and in which order. */
@Composable
fun MissionsPage(app: AppState, openWith: Setup? = null) {
    val alarm = app.draft ?: return
    val page = LocalPage.current
    val notices = LocalNotices.current
    val missions = alarm.challenges
    var setup by remember { mutableStateOf(openWith) }
    val scroll = rememberScrollState()

    fun change(list: List<ChallengeSpec>) { app.draft = (app.draft ?: alarm).copy(challenges = list) }

    fun add(kind: Kind) {
        if (missions.size >= Alarm.MAX_MISSIONS) {
            notices.show("Five is the most. Take one away first.", R.drawable.ic_info)
            return
        }
        when (kind) {
            Kind.MATHS -> setup = Setup(ChallengeSpec.Maths(MathDifficulty.MEDIUM, 3), null)
            Kind.TYPE -> setup = Setup(ChallengeSpec.Typing(TypingDifficulty.HARD, 1), null)
            Kind.BARCODE -> { app.scanSlot = null; app.open(Screen.SCAN) }
        }
    }

    Box(Modifier.fillMaxSize().background(Hue.Ground)) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Text("How will you wake?", Modifier.padding(start = 24.dp, top = 92.dp + page.top), style = Type.Title, color = Hue.Snow)
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Kind.values().forEach { kind ->
                    val places = missions.indices.filter { kindOf(missions[it]) == kind }.map { it + 1 }
                    MissionTile(kind, places, Modifier.weight(1f)) { add(kind) }
                }
            }
            Spacer(Modifier.height(34.dp))
            Text(
                if (missions.isEmpty()) "Nothing to solve yet" else "In this order",
                Modifier.padding(horizontal = 24.dp), style = Type.Section, color = Hue.Snow
            )
            if (missions.isEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Without a mission it stops with one pull. Tap a card above to make it harder.",
                    Modifier.padding(horizontal = 24.dp), style = Type.Note, color = Hue.Snow70
                )
            }
            Spacer(Modifier.height(14.dp))
            Order(missions, onOrder = { change(it) }) { i ->
                val spec = missions[i]
                setup = Setup(spec, i)
            }
            Spacer(Modifier.height(150.dp + page.bottom))
        }

        TopFade({ Hue.Ground }, scroll, buttons = true, after = 4.dp)
        Box(Modifier.padding(start = 14.dp, top = 40.dp + page.top)) {
            IconButton(R.drawable.ic_arrow_back, "Back", Hue.Snow) { app.back() }
        }
        Tray(missions, Modifier.align(Alignment.BottomCenter)) { app.back() }

        SetupSheet(setup, app, alarm, onChange = { app.draft = it }, onClose = { setup = null })
    }
}

private fun kindOf(c: ChallengeSpec): Kind = when (c) {
    is ChallengeSpec.Maths -> Kind.MATHS
    is ChallengeSpec.Typing -> Kind.TYPE
    is ChallengeSpec.Barcode -> Kind.BARCODE
}

/** The missions on their road to the sun. Drag one by its handle to move it. */
@Composable
private fun Order(missions: List<ChallengeSpec>, onOrder: (List<ChallengeSpec>) -> Unit, onOpen: (Int) -> Unit) {
    val rowHeight = 66.dp
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    var held by remember { mutableIntStateOf(-1) }
    var moved by remember { mutableFloatStateOf(0f) }
    val list by rememberUpdatedState(missions)

    fun target(rowPx: Float): Int =
        if (held < 0) -1 else (held + (moved / rowPx).roundToInt()).coerceIn(0, list.lastIndex.coerceAtLeast(0))

    fun swap(from: Int, to: Int) {
        if (from == to || from !in list.indices || to !in list.indices) return
        onOrder(list.toMutableList().apply { add(to, removeAt(from)) })
    }

    Box(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().drawBehind {
                // The dotted road behind the icons, down to the sun
                val u = 1.dp.toPx()
                var y = 33 * u
                val end = missions.size * rowHeight.toPx() + 33 * u
                while (y < end) {
                    drawCircle(Hue.Snow30, 1.25f * u, Offset(47 * u, y))
                    y += 5 * u
                }
            }
        ) {
            missions.forEachIndexed { i, spec ->
                val lifted = held == i
                val shift by animateFloatAsState(
                    if (held < 0 || lifted) 0f else with(androidx.compose.ui.platform.LocalDensity.current) {
                        val h = rowHeight.toPx()
                        val t = target(h)
                        if (i in (held + 1)..t) -h else if (i in t until held) h else 0f
                    }, spring(.8f, 500f), label = "shift"
                )
                Row(
                    Modifier.fillMaxWidth().height(rowHeight).zIndex(if (lifted) 1f else 0f)
                        .graphicsLayer {
                            translationY = if (lifted) moved else if (held >= 0) shift else 0f
                            val s = if (lifted) 1.02f else 1f
                            scaleX = s
                            scaleY = s
                        }
                        .padding(horizontal = 16.dp, vertical = 3.dp)
                        .then(if (lifted) Modifier.background(Hue.Raised, RoundedCornerShape(24.dp)) else Modifier)
                        .semantics {
                            customActions = listOf(
                                CustomAccessibilityAction("Move up") { swap(i, i - 1); true },
                                CustomAccessibilityAction("Move down") { swap(i, i + 1); true }
                            )
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        Modifier.weight(1f).height(60.dp).tap("Change", dip = .985f) { onOpen(i) }.padding(start = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Dot(Say.icon(spec))
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(Say.name(spec), style = Type.Row, color = Hue.Snow, maxLines = 1)
                            Text(Say.detail(spec), style = Type.Small, color = Hue.Snow50, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (missions.size > 1) Handle(
                        Modifier.pointerInput(i, missions.size) {
                            val h = rowHeight.toPx()
                            detectVerticalDragGestures(
                                onDragStart = { held = i; moved = 0f; Buzz.long(view) },
                                onDragEnd = {
                                    val from = held
                                    val to = target(h)
                                    scope.launch {
                                        Animatable(moved).animateTo((to - from) * h, spring(.9f, 700f)) { moved = value }
                                        swap(from, to)
                                        held = -1
                                        moved = 0f
                                    }
                                },
                                onDragCancel = { held = -1; moved = 0f }
                            ) { change, dy ->
                                change.consume()
                                val before = target(h)
                                moved = (moved + dy).coerceIn(-i * h - h * .3f, (list.lastIndex - i) * h + h * .3f)
                                if (target(h) != before) Buzz.tick(view)
                            }
                        }
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth().height(rowHeight).padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Dot(R.drawable.ic_light_mode_fill, background = Hue.Sun, tint = Hue.OnSun)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Awake", style = Type.Row, color = Hue.Snow)
                    Text("Only now it goes quiet", style = Type.Small, color = Hue.Snow50)
                }
            }
        }
    }
}

@Composable
private fun Handle(modifier: Modifier) {
    Box(modifier.size(48.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(18.dp, 14.dp)) {
            val h = 2.4f.dp.toPx()
            for (y in listOf(0f, (size.height - h) / 2, size.height - h)) {
                drawRoundRect(Hue.Snow50, Offset(0f, y), Size(size.width, h), CornerRadius(h / 2))
            }
        }
    }
}

@Composable
private fun Tray(missions: List<ChallengeSpec>, modifier: Modifier, onDone: () -> Unit) {
    val page = LocalPage.current
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)).background(Hue.Sheet)
            .padding(start = 24.dp, end = 20.dp, top = 18.dp, bottom = page.bottom + 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(Say.effort(missions), style = Type.of(16.5, 620, 1.25), color = Hue.Snow, maxLines = 1)
            Spacer(Modifier.height(7.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (missions.isEmpty()) Text("One pull and it stops", style = Type.Small, color = Hue.Snow70)
                // Five of them have to stand closer together.
                val gap = if (missions.size > 4) 2.dp else 6.dp
                missions.forEachIndexed { i, c ->
                    if (i > 0) Sym(R.drawable.ic_arrow_forward, 15.dp, Hue.Snow50, modifier = Modifier.padding(horizontal = gap).size(15.dp))
                    Sym(Say.icon(c, filled = true), 22.dp, Hue.Sun)
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Pill("Done", height = 52.dp, onClick = onDone)
    }
}

// ------------------------------------------------------------- setting one up

@Composable
private fun BoxScope.SetupSheet(setup: Setup?, app: AppState, alarm: Alarm, onChange: (Alarm) -> Unit, onClose: () -> Unit) {
    Sheet(
        setup,
        title = { Say.name(it.spec) },
        sub = {
            when (it.spec) {
                is ChallengeSpec.Maths -> "A wrong answer costs three seconds and brings a new question."
                is ChallengeSpec.Typing -> "Letter by letter. Pasting does not work."
                is ChallengeSpec.Barcode -> "You get up, find it and scan it again."
            }
        },
        onClose = onClose
    ) { s ->
        var spec by remember(s) { mutableStateOf(s.spec) }
        fun keep() {
            val list = alarm.challenges.toMutableList()
            if (s.slot != null && s.slot in list.indices) list[s.slot] = spec
            else if (list.size < Alarm.MAX_MISSIONS) list.add(spec)
            onChange((app.draft ?: alarm).copy(challenges = list))
            onClose()
        }
        when (val now = spec) {
            is ChallengeSpec.Maths -> {
                Choices(MathDifficulty.values().map { it to it.title }, now.difficulty, height = 50.dp) { spec = now.copy(difficulty = it) }
                Spacer(Modifier.height(12.dp))
                Example(remember(now.difficulty) { pretty(MathChallenge.generate(now.difficulty).prompt) })
                Spacer(Modifier.height(12.dp))
                Stepper(now.count, 1..10, "${now.count} question" + if (now.count == 1) "" else "s") { spec = now.copy(count = it) }
            }
            is ChallengeSpec.Typing -> {
                Choices(TypingDifficulty.values().map { it to it.title }, now.difficulty, height = 50.dp) { spec = now.copy(difficulty = it) }
                Spacer(Modifier.height(12.dp))
                Example(remember(now.difficulty) { TypingChallenge.pick(now.difficulty).take(84).substringBeforeLast(' ') + " …" })
                Spacer(Modifier.height(12.dp))
                Stepper(now.count, 1..5, "${now.count} paragraph" + if (now.count == 1) "" else "s") { spec = now.copy(count = it) }
                Spacer(Modifier.height(6.dp))
                val draft = app.draft ?: alarm
                SwitchRow(R.drawable.ic_keyboard_fill, "Capital letters must match", null, draft.strictTyping) {
                    onChange(draft.copy(strictTyping = it))
                }
                // What was chosen here is kept, so nothing is lost on the way back.
                OptionRow(R.drawable.ic_menu_book, "My own paragraphs", "Type your notes instead", onClick = {
                    keep()
                    app.open(Screen.PASSAGES)
                })
            }
            is ChallengeSpec.Barcode -> {
                Text("What is it, and where?", style = Type.Row, color = Hue.Snow)
                Spacer(Modifier.height(9.dp))
                Field(
                    now.label, "Toothpaste, bathroom shelf",
                    keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                    actions = KeyboardActions(onDone = { keep() })
                ) { spec = now.copy(label = it.take(40)) }
                Spacer(Modifier.height(8.dp))
                OptionRow(R.drawable.ic_barcode_scanner, "Scan another code", "Now: ${now.format} ${mask(now.value)}", onClick = {
                    app.scanSlot = s.slot
                    onClose()
                    app.open(Screen.SCAN)
                })
            }
        }
        Spacer(Modifier.height(18.dp))
        BigButton(if (s.slot == null) "Add it" else "Done") { keep() }
        if (s.slot != null) {
            Spacer(Modifier.height(10.dp))
            BigButton("Take it away", tint = Tint.ROSE) {
                onChange(alarm.copy(challenges = alarm.challenges.filterIndexed { i, _ -> i != s.slot }))
                onClose()
            }
        }
    }
}

/** What it can look like at five in the morning. */
@Composable
private fun Example(text: String) {
    Column(Modifier.fillMaxWidth().background(Hue.Low, RoundedCornerShape(22.dp)).padding(horizontal = 18.dp, vertical = 14.dp)) {
        Text("For example", style = Type.Label, color = Hue.Snow50)
        Spacer(Modifier.height(3.dp))
        Text(
            text,
            style = if (text.length < 22) Type.of(24.0, 640, 1.2) else Type.of(16.0, 540, 1.35),
            color = Hue.Snow, maxLines = 3, overflow = TextOverflow.Ellipsis
        )
    }
}
