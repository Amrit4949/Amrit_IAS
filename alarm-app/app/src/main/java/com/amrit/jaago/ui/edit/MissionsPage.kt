package com.amrit.jaago.ui.edit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.times
import androidx.compose.ui.zIndex
import com.amrit.jaago.R
import com.amrit.jaago.body.rememberSenses
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.TypingDifficulty
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Dot
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Page
import com.amrit.jaago.ui.kit.Pill
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.TopFade
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Choose what has to be done before it goes quiet, and in which order. */
@Composable
fun MissionsPage(app: AppState) {
    val alarm = app.draft ?: return
    val page = LocalPage.current
    val notices = LocalNotices.current
    val senses = rememberSenses()
    val scope = rememberCoroutineScope()
    val missions = alarm.challenges
    val scroll = rememberScrollState()
    var orderTop by remember { mutableIntStateOf(0) }

    fun change(list: List<ChallengeSpec>) { app.draft = (app.draft ?: alarm).copy(challenges = list) }

    fun add(kind: Kind) {
        if (missions.size >= Alarm.MAX_MISSIONS) {
            notices.show("Five is the most. Take one away.", R.drawable.ic_info)
            return
        }
        when {
            kind == Kind.LIGHT && !senses.hasLight -> notices.show("This phone has no light sensor.", R.drawable.ic_info)
            fresh(kind)?.usesMotion == true && !senses.hasMotion -> notices.show("This phone does not feel how it moves.", R.drawable.ic_info)
            // These two begin with the camera.
            kind == Kind.BARCODE -> { app.scanSlot = null; app.open(Screen.SCAN) }
            kind == Kind.SPOT -> { app.scanSlot = null; app.open(Screen.SPOT) }
            else -> app.setup = fresh(kind)?.let { Setup(it, null) }
        }
    }

    val tile = tileHeight(page, LocalDensity.current.fontScale)
    Box(Modifier.fillMaxSize().background(Hue.Ground)) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Text("How will you wake?", Modifier.padding(start = 24.dp, top = 92.dp + page.top), style = Type.Title, color = Hue.Snow)
            Spacer(Modifier.height(18.dp))
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Kind.values().toList().chunked(3).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { kind ->
                            val places = missions.indices.filter { Kind.of(missions[it]) == kind }
                            MissionTile(kind, places.map { it + 1 }, Modifier.weight(1f), tile) {
                                val first = places.firstOrNull()
                                if (first == null) add(kind) else app.setup = Setup(missions[first], first)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
            Text(
                if (missions.isEmpty()) "Nothing to solve yet" else "In this order",
                Modifier.padding(horizontal = 24.dp).onPlaced { orderTop = it.positionInParent().y.toInt() }, style = Type.Section, color = Hue.Snow
            )
            if (missions.isEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Without a mission it stops with one pull. Tap a card above to make it harder.",
                    Modifier.padding(horizontal = 24.dp), style = Type.Note, color = Hue.Snow70
                )
            }
            Spacer(Modifier.height(14.dp))
            Order(missions, onOrder = { change(it) }) { i -> app.setup = Setup(missions[i], i) }
            Spacer(Modifier.height(150.dp + page.bottom))
        }

        TopFade({ Hue.Ground }, scroll, buttons = true, after = 4.dp)
        Box(Modifier.padding(start = 14.dp, top = 40.dp + page.top)) {
            IconButton(R.drawable.ic_arrow_back, "Back", Hue.Snow) { app.back() }
        }
        val ceiling = with(LocalDensity.current) { (96.dp + page.top).roundToPx() }
        Tray(missions, Modifier.align(Alignment.BottomCenter), onList = { scope.launch { scroll.animateScrollTo(orderTop - ceiling) } }) { app.back() }

        SetupSheet(app, alarm) { add(it) }
    }
}

/**
 * As low as it takes for the heading below the tiles to stand clear above the tray:
 * it says that there is more to see. On a short phone the page scrolls anyway.
 */
private fun tileHeight(page: Page, text: Float): Dp {
    val rest = 92.dp + page.top + 32.4f.dp * text + 18.dp + 3 * 14.dp + 28.dp + 22.8f.dp * text + 14.dp
    val tray = 74.dp + page.bottom
    val tile = (page.height - rest - tray) / 4 - 7.dp - 16.2f.dp * text
    return if (tile < 78.dp) 92.dp else minOf(tile, 100.dp)
}

/** A mission as it is offered first. The two that begin with the camera have none. */
private fun fresh(kind: Kind): ChallengeSpec? = when (kind) {
    Kind.LIGHT -> ChallengeSpec.Light(80)
    Kind.BARCODE, Kind.SPOT -> null
    Kind.MATHS -> ChallengeSpec.Maths(MathDifficulty.MEDIUM, 3)
    Kind.TYPE -> ChallengeSpec.Typing(TypingDifficulty.HARD, 1)
    Kind.QUIZ -> ChallengeSpec.Quiz()
    Kind.MEMORY -> ChallengeSpec.Memory()
    Kind.TARGETS -> ChallengeSpec.Targets()
    Kind.STEPS -> ChallengeSpec.Steps()
    Kind.SHAKE -> ChallengeSpec.Shake()
    Kind.SQUATS -> ChallengeSpec.Squats()
    Kind.FIND -> ChallengeSpec.FindIt()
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
                    if (held < 0 || lifted) 0f else with(LocalDensity.current) {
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
private fun Tray(missions: List<ChallengeSpec>, modifier: Modifier, onList: () -> Unit, onDone: () -> Unit) {
    val page = LocalPage.current
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)).background(Hue.Sheet)
            .padding(start = 24.dp, end = 20.dp, top = 18.dp, bottom = page.bottom + 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).tap("Show the order", dip = .985f, onClick = onList)) {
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
