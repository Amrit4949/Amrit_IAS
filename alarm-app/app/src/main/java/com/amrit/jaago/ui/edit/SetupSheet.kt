package com.amrit.jaago.ui.edit

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.body.rememberSenses
import com.amrit.jaago.challenge.MathChallenge
import com.amrit.jaago.challenge.TypingChallenge
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.Item
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.MemoryLevel
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.Subject
import com.amrit.jaago.model.TypingDifficulty
import com.amrit.jaago.quiz.QuizBank
import com.amrit.jaago.quiz.QuizLog
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Choices
import com.amrit.jaago.ui.kit.Field
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.OptionRow
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sheet
import com.amrit.jaago.ui.kit.Stepper
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Tick
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.ring.LocalLuck
import com.amrit.jaago.ui.ring.pretty
import com.amrit.jaago.ui.scan.Spots
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/** The mission being set up. [slot] is where it stands in the list, or null for a new one. */
class Setup(spec: ChallengeSpec, val slot: Int?) {
    var spec by mutableStateOf(spec)

    /** The goal of "Light on" follows the lamp in the room until somebody sets it by hand. */
    internal var follows by mutableStateOf(slot == null)

    /** The least light felt since this sheet opened. */
    internal var darkest by mutableFloatStateOf(Float.MAX_VALUE)
}

/**
 * How bright the room has to become when the lamp gives [lamp] lux: well below that,
 * because in the morning the phone is held another way.
 */
internal fun luxGoal(lamp: Float): Int = ((lamp * .6f / 10).roundToInt() * 10).coerceIn(ChallengeSpec.Light.RANGE.first, 120)

@Composable
internal fun BoxScope.SetupSheet(app: AppState, alarm: Alarm, onAnother: (Kind) -> Unit) {
    fun keep(s: Setup) {
        val now = app.draft ?: alarm
        val list = now.challenges.toMutableList()
        if (s.slot != null && s.slot in list.indices) list[s.slot] = s.spec
        else if (list.size < Alarm.MAX_MISSIONS) list.add(s.spec)
        app.draft = now.copy(challenges = list)
        app.setup = null
    }
    Sheet(
        app.setup,
        title = { Say.name(it.spec) },
        sub = {
            when (it.spec) {
                is ChallengeSpec.Light -> "The phone feels the room get brighter. You have to leave the bed to do it."
                is ChallengeSpec.Barcode -> "You get up, find it and scan it again."
                is ChallengeSpec.PhotoSpot -> "You go there and show the camera the same view."
                is ChallengeSpec.Maths -> "A wrong answer costs three seconds and brings a new question."
                is ChallengeSpec.Typing -> "Letter by letter. Pasting does not work."
                is ChallengeSpec.Quiz -> "Questions for the Prelims. Wrong ones return another morning."
                is ChallengeSpec.Memory -> "Some tiles light up. Tap the same ones when they are dark again."
                is ChallengeSpec.Targets -> "Write down what you will finish. You see it again all day."
                is ChallengeSpec.Steps -> "Take the phone with you and walk. It feels every step."
                is ChallengeSpec.Shake -> "Hard, there and back. The sun fills with every shake."
                is ChallengeSpec.Squats -> "Hold the phone in front of you with both hands. It counts each one."
                is ChallengeSpec.FindIt -> "It names a thing. You find it and point the camera at it."
            }
        },
        onClose = { app.setup = null },
        foot = { s ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigButton("Try it", Modifier.weight(1f), R.drawable.ic_play_arrow_fill, Tint.QUIET) {
                    // The sheet is still open, and as it was left, on the way back.
                    app.trial = s.spec
                    app.open(Screen.TRY)
                }
                BigButton(if (s.slot == null) "Add it" else "Done", Modifier.weight(1.25f)) { keep(s) }
            }
            // While somebody types there is room for one row.
            if (s.slot != null && WindowInsets.ime.getBottom(LocalDensity.current) == 0) {
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BigButton("Take it away", Modifier.weight(1f), tint = Tint.ROSE, height = 50.dp) {
                        val draft = app.draft ?: alarm
                        app.draft = draft.copy(challenges = draft.challenges.filterIndexed { i, _ -> i != s.slot })
                        app.setup = null
                    }
                    if (alarm.challenges.size < Alarm.MAX_MISSIONS) BigButton("Add another", Modifier.weight(1f), tint = Tint.SOFT, height = 50.dp) {
                        keep(s)
                        onAnother(Kind.of(s.spec))
                    }
                }
            }
        }
    ) { s ->
        when (val now = s.spec) {
            is ChallengeSpec.Light -> LightSetup(now, s)
            is ChallengeSpec.Barcode -> {
                Label(now.label, "Toothpaste, bathroom shelf", onDone = { keep(s) }) { s.spec = now.copy(label = it) }
                Spacer(Modifier.height(8.dp))
                OptionRow(R.drawable.ic_barcode_scanner, "Scan another code", "Now: ${now.format} ${mask(now.value)}", onClick = {
                    app.setup = null
                    app.scanSlot = s.slot
                    app.open(Screen.SCAN)
                })
            }
            is ChallengeSpec.PhotoSpot -> {
                val picture = rememberSpot(now.picture)
                if (picture != null) {
                    Image(
                        picture, "Your picture", Modifier.fillMaxWidth().height(172.dp).clip(RoundedCornerShape(24.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(16.dp))
                }
                Label(now.label, "Washbasin, bathroom", onDone = { keep(s) }) { s.spec = now.copy(label = it) }
                Spacer(Modifier.height(8.dp))
                OptionRow(
                    R.drawable.ic_photo_camera, "Take another picture",
                    if (picture == null) "The old one is gone" else null,
                    onClick = {
                        app.setup = null
                        app.scanSlot = s.slot
                        app.open(Screen.SPOT)
                    }
                )
            }
            is ChallengeSpec.Maths -> {
                Choices(MathDifficulty.values().map { it to it.title }, now.difficulty, height = 50.dp) { s.spec = now.copy(difficulty = it) }
                Spacer(Modifier.height(12.dp))
                Example(remember(now.difficulty) { pretty(MathChallenge.generate(now.difficulty).prompt) })
                Spacer(Modifier.height(12.dp))
                Stepper(now.count, 1..10, "${now.count} ${Say.many(now.count, "question")}") { s.spec = now.copy(count = it) }
            }
            is ChallengeSpec.Typing -> {
                Choices(TypingDifficulty.values().map { it to it.title }, now.difficulty, height = 50.dp) { s.spec = now.copy(difficulty = it) }
                Spacer(Modifier.height(12.dp))
                Example(remember(now.difficulty) { TypingChallenge.pick(now.difficulty).take(84).substringBeforeLast(' ') + " …" })
                Spacer(Modifier.height(12.dp))
                Stepper(now.count, 1..5, "${now.count} ${Say.many(now.count, "paragraph")}") { s.spec = now.copy(count = it) }
                Spacer(Modifier.height(6.dp))
                val draft = app.draft ?: alarm
                SwitchRow(R.drawable.ic_keyboard_fill, "Capital letters must match", null, draft.strictTyping) {
                    app.draft = draft.copy(strictTyping = it)
                }
                // What was chosen here is kept, so nothing is lost on the way back.
                OptionRow(R.drawable.ic_menu_book, "My own paragraphs", "Type your notes instead", onClick = {
                    keep(s)
                    app.open(Screen.PASSAGES)
                })
            }
            is ChallengeSpec.Quiz -> QuizSetup(now) { s.spec = it }
            is ChallengeSpec.Memory -> MemorySetup(now) { s.spec = it }
            is ChallengeSpec.Targets ->
                Stepper(now.count, ChallengeSpec.Targets.RANGE, "${now.count} ${Say.many(now.count, "target")}") { s.spec = now.copy(count = it) }
            is ChallengeSpec.Steps -> {
                Stepper(now.count, ChallengeSpec.Steps.RANGE, "${now.count} steps", step = 10) { s.spec = now.copy(count = it) }
                Hint("About ${(now.count * .65f / 5).roundToInt() * 5} metres, there and back.")
            }
            is ChallengeSpec.Shake -> {
                Stepper(now.count, ChallengeSpec.Shake.RANGE, "${now.count} shakes", step = 10) { s.spec = now.copy(count = it) }
                Hint("About ${(now.count / 3f / 5).roundToInt().coerceAtLeast(1) * 5} seconds if you do not stop.")
            }
            is ChallengeSpec.Squats -> {
                Stepper(now.count, ChallengeSpec.Squats.RANGE, "${now.count} squats", step = 5) { s.spec = now.copy(count = it) }
                Hint("If your knees hurt, take steps instead.")
            }
            is ChallengeSpec.FindIt -> FindSetup(now) { s.spec = it }
        }
    }
}

/** A picture of a place, read once. */
@Composable
internal fun rememberSpot(name: String): ImageBitmap? {
    val context = LocalContext.current
    val picture by produceState<ImageBitmap?>(null, name) {
        value = withContext(Dispatchers.IO) { Spots.load(context, name)?.asImageBitmap() }
    }
    return picture
}

/** "Toothpaste, bathroom shelf": what it is, a comma, and where. */
@Composable
internal fun Label(text: String, hint: String, onDone: () -> Unit, onChange: (String) -> Unit) {
    Text("What is it, and where?", style = Type.Row, color = Hue.Snow)
    Spacer(Modifier.height(9.dp))
    Field(
        text, hint,
        keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
        actions = KeyboardActions(onDone = { onDone() })
    ) { onChange(it.take(40)) }
}

@Composable
private fun Hint(text: String, color: Color = Hue.Snow50) {
    Text(text, Modifier.padding(start = 4.dp, end = 4.dp, top = 11.dp), style = Type.Small, color = color)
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

@Composable
private fun LightSetup(spec: ChallengeSpec.Light, s: Setup) {
    val senses = rememberSenses()
    val lux by produceState<Float?>(null, senses) { senses.light().collect { s.darkest = minOf(s.darkest, it); value = it } }
    val now = lux ?: 0f
    val lit = now >= 40f
    // The sun is brighter than any lamp, and a goal taken from it could not be reached at five.
    // A room that was dark for a moment has curtains, so there it was the lamp.
    val day = remember { isDay(Now.millis()) }
    val sunny = day && s.darkest > 20f
    LaunchedEffect(now) { if (s.follows && lit && !sunny) s.spec = ChallengeSpec.Light(luxGoal(now)) }

    val lamp by animateColorAsState(if (now >= spec.lux) Hue.Sun else Hue.Snow30, label = "lamp")
    Row(
        Modifier.fillMaxWidth().background(Hue.Low, RoundedCornerShape(22.dp)).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Your room now", style = Type.Label, color = Hue.Snow50)
            Spacer(Modifier.height(3.dp))
            Text(if (lux == null) "…" else "${now.roundToInt()} lux", style = Type.of(26.0, 650, 1.2, -.02), color = Hue.Snow)
        }
        Sym(R.drawable.ic_lightbulb_fill, 40.dp, lamp)
    }
    Spacer(Modifier.height(12.dp))
    Stepper(spec.lux, ChallengeSpec.Light.RANGE, "At least ${spec.lux} lux", step = if (spec.lux < 200) 10 else 50) {
        s.follows = false
        s.spec = ChallengeSpec.Light(it)
    }
    when {
        !lit -> Hint("Switch your room light on now, and Arise sets this for you.")
        sunny -> Hint("This is daylight. Look again in the evening, with only your lamp on.", Hue.Sun)
        now >= spec.lux -> Hint("This light is enough. If the room is bright already, you do squats instead.", Hue.Leaf)
        else -> Hint("This light would not be enough. Choose less.", Hue.Rose)
    }
}

/** Between dawn and dusk where the user lives. */
private fun isDay(at: Long): Boolean {
    val sun = SunTimes.at(at, AlarmStore.place.value)
    return Say.minuteOf(at) in sun.sunrise - 15..sun.sunset + 15
}

private fun picture(s: Subject): Int = when (s) {
    Subject.POLITY -> R.drawable.ic_account_balance_fill
    Subject.HISTORY -> R.drawable.ic_history_edu_fill
    Subject.GEOGRAPHY -> R.drawable.ic_public_fill
    Subject.ECONOMY -> R.drawable.ic_payments_fill
}

@Composable
private fun QuizSetup(spec: ChallengeSpec.Quiz, onChange: (ChallengeSpec.Quiz) -> Unit) {
    val context = LocalContext.current
    val luck = LocalLuck.current
    val waiting = remember { QuizLog.load().waiting }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Subject.values().toList().chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { subject ->
                    Tick(subject.title, subject in spec.subjects, Modifier.weight(1f), picture(subject), 50.dp) { on ->
                        // One subject has to stay.
                        val now = if (on) spec.subjects + subject else spec.subjects - subject
                        if (now.isNotEmpty()) onChange(spec.copy(subjects = now))
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Example(remember(spec.subjects) { QuizBank.all(context).filter { it.subject in spec.subjects }.random(luck).text })
    Spacer(Modifier.height(12.dp))
    Stepper(spec.count, ChallengeSpec.Quiz.RANGE, "${spec.count} right ${Say.many(spec.count, "answer")}") { onChange(spec.copy(count = it)) }
    if (waiting > 0) Hint(if (waiting == 1) "One question waits for its second try." else "$waiting questions wait for their second try.", Hue.Sun)
}

@Composable
private fun MemorySetup(spec: ChallengeSpec.Memory, onChange: (ChallengeSpec.Memory) -> Unit) {
    Choices(MemoryLevel.values().map { it to it.title }, spec.level, height = 50.dp) { onChange(spec.copy(level = it)) }
    Spacer(Modifier.height(12.dp))
    val side = spec.level.side
    val luck = LocalLuck.current
    val lit = remember(spec.level) { (0 until side * side).shuffled(luck).take(spec.level.tiles).toSet() }
    Row(
        Modifier.fillMaxWidth().background(Hue.Low, RoundedCornerShape(22.dp)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(Modifier.size(92.dp)) {
            val gap = size.width / (side * 7f - 1)
            val tile = gap * 6
            for (i in 0 until side * side) drawRoundRect(
                if (i in lit) Hue.Sun else Color(0xFF24424F),
                Offset(i % side * (tile + gap), i / side * (tile + gap)), Size(tile, tile), CornerRadius(tile * .28f)
            )
        }
        Spacer(Modifier.width(18.dp))
        Column {
            Text("${spec.level.tiles} tiles at first", style = Type.of(18.0, 640, 1.25), color = Hue.Snow)
            Spacer(Modifier.height(3.dp))
            Text("One more in each of\nthe next two rounds", style = Type.Small, color = Hue.Snow70)
        }
    }
    Spacer(Modifier.height(12.dp))
    Stepper(spec.count, ChallengeSpec.Memory.RANGE, "${spec.count} ${Say.many(spec.count, "round")}") { onChange(spec.copy(count = it)) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FindSetup(spec: ChallengeSpec.FindIt, onChange: (ChallengeSpec.FindIt) -> Unit) {
    Text("What is outside your bedroom?", style = Type.Row, color = Hue.Snow)
    Spacer(Modifier.height(11.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Item.values().forEach { item ->
            Tick(item.title, item in spec.items, height = 42.dp) { on ->
                val now = if (on) spec.items + item else spec.items - item
                if (now.isNotEmpty()) onChange(spec.copy(items = now, count = spec.count.coerceAtMost(now.size)))
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    val most = minOf(ChallengeSpec.FindIt.RANGE.last, spec.items.size)
    Stepper(spec.count, 1..most, "Find ${spec.count} of ${spec.items.size}") { onChange(spec.copy(count = it)) }
    Hint("Tick more, and you cannot plan ahead.")
}
