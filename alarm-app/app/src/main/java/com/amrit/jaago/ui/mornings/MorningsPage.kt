package com.amrit.jaago.ui.mornings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.Place
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.Morning
import com.amrit.jaago.ui.Rhythm
import com.amrit.jaago.ui.WakeStats
import com.amrit.jaago.ui.home.MainTabs
import com.amrit.jaago.ui.kit.BottomFade
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.OptionRow
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sheet
import com.amrit.jaago.ui.kit.TopFade
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.rememberIs24
import com.amrit.jaago.ui.kit.rememberNow
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Show
import com.amrit.jaago.ui.scene.Stage
import com.amrit.jaago.ui.scene.inkColour
import java.util.Calendar

/** The colours of the sky around sunrise: minutes from sunrise, top, bottom. */
private class Tone(val at: Int, val top: Color, val foot: Color)

private val TONES = listOf(
    Tone(-48, Color(0xFF0D2036), Color(0xFF2A4A62)),
    Tone(-34, Color(0xFF16324E), Color(0xFFB4604A)),
    Tone(-26, Color(0xFF2C5F80), Color(0xFFF29468)),
    Tone(-10, Color(0xFF4F86A3), Color(0xFFFFB06E)),
    Tone(0, Color(0xFF7FB0C8), Color(0xFFFFD08C)),
    Tone(17, Color(0xFF93C4DD), Color(0xFFFBE6C2)),
    Tone(47, Color(0xFF7FB9DC), Color(0xFFCFE6F0))
)

/** The sky somebody saw who got up [minutes] after (or before, below 0) sunrise. */
internal fun skyOf(minutes: Int): Pair<Color, Color> {
    if (minutes <= TONES.first().at) return TONES.first().let { it.top to it.foot }
    if (minutes >= TONES.last().at) return TONES.last().let { it.top to it.foot }
    val i = TONES.indexOfLast { it.at <= minutes }
    val a = TONES[i]
    val b = TONES[i + 1]
    val t = (minutes - a.at) / (b.at - a.at).toFloat()
    return lerp(a.top, b.top, t) to lerp(a.foot, b.foot, t)
}

/** Every morning you beat leaves the colour of its sky. */
@Composable
fun MorningsPage(app: AppState, scene: SceneState, active: Boolean) {
    val page = LocalPage.current
    val is24 = rememberIs24()
    val now by rememberNow()
    val history by AlarmStore.history.collectAsState()
    val place by AlarmStore.place.collectAsState()
    val streak = remember(history, now) { WakeStats.streak(history, now) }
    val best = remember(history) { WakeStats.bestStreak(history) }
    val rhythm = remember(history) { WakeStats.rhythm(history) }
    val scroll = rememberScrollState()
    val photo = remember(now) { AlarmScheduler.nextUp(now)?.first?.photo }
    // One digit stretched over the whole space would read as a letter.
    val wide = if (streak < 10) 104f else if (streak < 100) 150f else 182f
    scene.Show(
        Stage(Light.at(Say.minuteOf(now), SunTimes.at(now, place)), "$streak", Look.Mornings.copy(width = wide), kind = "streak", photo = photo),
        active, scroll
    )
    val ink by animateColorAsState(scene.inkColour(), label = "ink")
    var back by remember { mutableIntStateOf(0) }
    var chosen by remember { mutableStateOf<Pair<Long, Morning>?>(null) }

    val month = Say.calendar(now).let { it.get(Calendar.YEAR) * 12 + it.get(Calendar.MONTH) }
    val shown = remember(back, month) {
        Say.calendar(now).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 12)
            add(Calendar.MONTH, -back)
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 24.dp)) {
            Box(Modifier.fillMaxWidth().height(306.dp)) {
                Column(Modifier.padding(start = (wide + 8f).dp, top = 104.dp).graphicsLayer {
                    alpha = 1f - (scroll.value / 90.dp.toPx()).coerceIn(0f, 1f)
                }) {
                    Text(
                        if (streak == 1) "morning\nin a row" else "mornings\nin a row",
                        style = Type.of(22.0, 660, 1.16, -.03), color = ink
                    )
                    if (best > streak) {
                        Spacer(Modifier.height(5.dp))
                        Text("Your best: $best", style = Type.Note, color = ink.copy(alpha = .74f))
                    }
                }
            }
            MonthHead(shown.timeInMillis, now, place, is24, onBack = { back++ }, onForward = if (back > 0) ({ back-- }) else null)
            Spacer(Modifier.height(4.dp))
            Month(shown, now, place, WakeStats.month(history, shown.get(Calendar.YEAR), shown.get(Calendar.MONTH))) { at, m -> chosen = at to m }
            Spacer(Modifier.height(20.dp))
            if (rhythm != null) {
                Text(
                    "You get up within ${rhythm.within} ${if (rhythm.within == 1) "minute" else "minutes"} of ${Say.clock(rhythm.usual, is24)}",
                    style = Type.of(15.5, 600, 1.25), color = Hue.Snow
                )
                Spacer(Modifier.height(12.dp))
                Dots(rhythm, SunTimes.at(now, place).sunrise, is24)
            } else {
                Text(
                    if (history.isEmpty()) "Beat an alarm, and its day takes the colour of the sky you got up to."
                    else "After three mornings you will see your rhythm here.",
                    style = Type.Note, color = Hue.Snow70
                )
            }
            Spacer(Modifier.height(24.dp))
            Row(
                Modifier.fillMaxWidth().tap { app.open(Screen.DAWNS) }.padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Dawns of India", style = Type.of(16.0, 620, 1.2, -.02), color = Hue.Sun)
                Text("  \u203A", style = Type.of(18.0, 500, 1.0), color = Hue.Sun)
            }
            Spacer(Modifier.height(100.dp + page.bottom))
        }
        TopFade({ scene.ground }, scroll)
        BottomFade({ scene.ground })
        Box(Modifier.align(Alignment.BottomStart).padding(start = 20.dp, bottom = page.bottom)) { MainTabs(app) }

        Sheet(chosen, title = { Say.date(it.first) }, onClose = { chosen = null }) { (_, morning) ->
            morning.events.forEach { e ->
                val took = Say.took(e.secondsToGetUp)
                OptionRow(
                    if (e.woke) R.drawable.ic_light_mode_fill else if (e.missed) R.drawable.ic_close else R.drawable.ic_snooze,
                    if (e.woke) "Up at ${Say.full(e.upMillis, is24)}" else e.outcome,
                    listOfNotNull(
                        e.label.takeIf { it.isNotBlank() },
                        "rang at ${Say.full(e.firstRingMillis, is24)}",
                        if (e.woke) "$took to get up" else null
                    ).joinToString(", "),
                    tint = if (e.woke) Hue.Sun else if (e.missed) Hue.Rose else Hue.Snow70
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun MonthHead(month: Long, now: Long, place: Place, is24: Boolean, onBack: () -> Unit, onForward: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            Say.month(month) + if (Say.year(month) != Say.year(now)) " " + Say.year(month) else "",
            style = Type.Section, color = Hue.Snow
        )
        IconButton(R.drawable.ic_chevron_right, "Earlier month", Hue.Snow70, 24.dp, Modifier.rotate(180f), onBack)
        if (onForward != null) IconButton(R.drawable.ic_chevron_right, "Later month", Hue.Snow70, 24.dp, onClick = onForward)
        Spacer(Modifier.weight(1f))
        // What the colours mean, with real times for this city
        val rise = remember(month, place) { SunTimes.at(month + 14 * 86_400_000L, place).sunrise }
        Text(Say.clock(rise - 48, is24), style = Type.Label, color = Hue.Snow70)
        Canvas(Modifier.padding(horizontal = 7.dp).size(74.dp, 10.dp)) {
            val stops = TONES.map { ((it.at + 48) / 95f) to it.foot }.toTypedArray()
            drawRoundRect(Brush.horizontalGradient(*stops), cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2))
        }
        Text(Say.clock(rise + 47, is24), style = Type.Label, color = Hue.Snow70)
    }
}

@Composable
private fun Month(first: Calendar, now: Long, place: Place, mornings: Map<Int, Morning>, onDay: (Long, Morning) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Alarm.DISPLAY_ORDER.forEach {
            Text(
                Alarm.letterDayName(it), Modifier.weight(1f).clearAndSetSemantics { },
                style = Type.of(13.0, 560, 1.4, align = TextAlign.Center), color = Hue.Snow50
            )
        }
    }
    Spacer(Modifier.height(5.dp))
    val lead = first.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
    val length = first.getActualMaximum(Calendar.DAY_OF_MONTH)
    val today = Say.calendar(now).let {
        if (it.get(Calendar.YEAR) == first.get(Calendar.YEAR) && it.get(Calendar.MONTH) == first.get(Calendar.MONTH)) it.get(Calendar.DAY_OF_MONTH) else 0
    }
    val weeks = (lead + length + 6) / 7
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        for (week in 0 until weeks) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            for (column in 0 until 7) {
                val day = week * 7 + column - lead + 1
                if (day !in 1..length) Spacer(Modifier.weight(1f)) else {
                    val at = first.timeInMillis + (day - 1) * 86_400_000L
                    Day(day, day == today, mornings[day], at, place, Modifier.weight(1f)) { mornings[day]?.let { onDay(at, it) } }
                }
            }
        }
    }
}

@Composable
private fun Day(day: Int, today: Boolean, morning: Morning?, at: Long, place: Place, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    val up = morning?.up
    val after = if (up == null) null else up - remember(at, place) { SunTimes.at(at, place).sunrise }
    val sky = after?.let { skyOf(it) }
    val words = Say.date(at) + when {
        up != null -> ", up at ${Say.full(up, false)}"
        morning?.missed == true -> ", missed"
        else -> ""
    }
    Box(
        modifier.height(33.dp)
            .then(if (morning != null) Modifier.tap("Open", dip = .92f, onClick = onClick) else Modifier)
            .semantics { contentDescription = words }
            // Today wears a ring of sun, with a little ground between.
            .then(if (today) Modifier.border(2.5.dp, Hue.Sun, shape).padding(4.dp) else Modifier)
            .then(
                when {
                    sky != null -> Modifier.background(Brush.verticalGradient(listOf(sky.first, sky.second)), if (today) RoundedCornerShape(8.dp) else shape)
                    morning?.missed == true -> Modifier.border(1.5.dp, Hue.Snow30, shape)
                    today -> Modifier
                    else -> Modifier.background(Color(0xFF14262F), shape)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "$day", Modifier.clearAndSetSemantics { },
            style = Type.of(if (today) 13.0 else 14.0, 620, 1.0, align = TextAlign.Center),
            color = when {
                after != null -> if (after > 12) Color(0xFF143650) else Color(0xFFFFF8EA)
                morning?.missed == true -> Hue.Snow.copy(alpha = .62f)
                today -> Hue.Snow
                else -> Hue.Snow.copy(alpha = .40f)
            },
            maxLines = 1, softWrap = false
        )
    }
}

/** The last mornings as dots under the line of the usual alarm. Lower is later. */
@Composable
private fun Dots(rhythm: Rhythm, sunrise: Int, is24: Boolean) {
    val measurer = rememberTextMeasurer()
    val withSun = sunrise - rhythm.usual in 8..100
    val words = "Your last ${rhythm.recent.size} mornings: " + rhythm.recent.joinToString(", ") { Say.full(it, is24) }
    Canvas(Modifier.fillMaxWidth().height(74.dp).semantics { contentDescription = words }) {
        val u = 1.dp.toPx()
        val right = size.width - 58 * u
        val low = minOf(rhythm.usual, rhythm.recent.min())
        val high = maxOf(rhythm.recent.max(), if (withSun) sunrise else 0, low + 20)
        fun y(minute: Int) = 9 * u + (minute - low) / (high - low).toFloat() * (size.height - 24 * u)

        drawLine(Hue.Snow30, Offset(0f, y(rhythm.usual)), Offset(right, y(rhythm.usual)), 1.5f * u, StrokeCap.Round)
        side(measurer, Say.clock(rhythm.usual, is24), right + 8 * u, y(rhythm.usual), Hue.Snow70)
        if (withSun) {
            drawLine(
                Hue.SunSoft.copy(alpha = .6f), Offset(0f, y(sunrise)), Offset(right, y(sunrise)), 1.5f * u,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4 * u, 4 * u))
            )
            side(measurer, "Sun ${Say.clock(sunrise, is24)}", right + 8 * u, y(sunrise), Hue.SunSoft)
        }
        val n = rhythm.recent.size
        val step = (right - 12 * u) / (n - 1).coerceAtLeast(1)
        rhythm.recent.forEachIndexed { i, minute ->
            val c = Offset(6 * u + i * step, y(minute))
            drawCircle(Hue.Ground, 6 * u, c)
            drawCircle(Hue.Sun, 4.2f * u, c)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.side(m: TextMeasurer, text: String, x: Float, y: Float, color: Color) {
    val laid = m.measure(text, Type.of(12.5, 560, 1.2), maxLines = 1, softWrap = false)
    drawText(laid, color, Offset(x, y - laid.size.height / 2f))
}
