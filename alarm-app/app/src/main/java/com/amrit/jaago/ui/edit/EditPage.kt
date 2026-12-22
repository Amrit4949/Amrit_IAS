package com.amrit.jaago.ui.edit

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.SunPhrase
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.SoundPreview
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.OptionRow
import com.amrit.jaago.ui.kit.Pill
import com.amrit.jaago.ui.kit.Ruler
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Step
import com.amrit.jaago.ui.kit.TopFade
import com.amrit.jaago.ui.kit.Trail
import com.amrit.jaago.ui.kit.TrailNode
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.rememberIs24
import com.amrit.jaago.ui.kit.rememberNow
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Show
import com.amrit.jaago.ui.scene.Stage
import com.amrit.jaago.ui.scene.Thumb
import com.amrit.jaago.ui.scene.inkColour
import kotlin.math.abs

/** The panels that open over the Set page. */
enum class Panel { TIME, SOUND, SNOOZE, VIEW, NAME, GIVE_UP, LEAVE }

/** Set an alarm: the sky above shows what the world looks like at that time. */
@Composable
fun EditPage(app: AppState, scene: SceneState, active: Boolean, openWith: Panel? = null) {
    val alarm = app.draft ?: return
    val context = LocalContext.current
    val page = LocalPage.current
    val notices = LocalNotices.current
    val is24 = rememberIs24()
    val now by rememberNow()
    val place by AlarmStore.place.collectAsState()
    var held by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(openWith) }
    val scroll = rememberScrollState()

    val at = remember(alarm.hour, alarm.minute, alarm.days, now) { AlarmScheduler.nextTrigger(alarm, now) }
    val sun = remember(at / 86_400_000L, place) { SunTimes.at(at, place) }
    val light = Light.at(alarm.minuteOfDay, sun)
    scene.Show(
        Stage(light, Say.clock(alarm.minuteOfDay, is24), Look.Set, quick = held, photo = alarm.photo), active, scroll
    )
    val ink by animateColorAsState(scene.inkColour(), label = "ink")
    // Once the numerals have scrolled away, the bar on top says the time instead.
    val density = LocalDensity.current
    val away by remember { derivedStateOf { scroll.value > with(density) { 84.dp.toPx() } } }
    val covered by remember { derivedStateOf { scroll.value > with(density) { 260.dp.toPx() } } }
    val swap by animateFloatAsState(if (away) 1f else 0f, tween(240), label = "swap")
    val quiet by animateFloatAsState(if (held) 0f else 1f, tween(170), label = "quiet")

    fun change(to: Alarm) { app.draft = to }
    fun setMinute(m: Int) = change((app.draft ?: alarm).copy(hour = m / 60, minute = m % 60))

    fun save() {
        SoundPreview.stop()
        val saved = (app.draft ?: alarm).copy(enabled = true, isQuick = false)
        AlarmStore.upsert(saved)
        AlarmStore.saveTemplate(saved)
        val rings = AlarmScheduler.schedule(context, saved)
        notices.show(AlarmScheduler.ringsInText(rings), R.drawable.ic_alarm_on_fill)
        app.back()
    }

    fun leave() {
        SoundPreview.stop()
        if (app.draft != app.original) panel = Panel.LEAVE else app.back()
    }
    BackHandler(enabled = active) { leave() }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Box(Modifier.fillMaxWidth().height(398.dp)) {
                Box(
                    Modifier.padding(top = 106.dp).fillMaxWidth().height(200.dp).clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClickLabel = "Type the time"
                    ) { panel = Panel.TIME }
                        .semantics { contentDescription = Say.full(alarm.minuteOfDay, is24) }
                )
            }
            Ruler(alarm.minuteOfDay, sun, is24, onHold = { held = it }, onMinute = { setMinute(it) })
            Spacer(Modifier.height(12.dp))
            Box {
                if (quiet < 1f) Column(
                    Modifier.fillMaxWidth().graphicsLayer { alpha = 1f - quiet },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(SunPhrase.of(alarm.minuteOfDay, sun), style = Type.of(18.0, 620, 1.25), color = Hue.Snow)
                    Text(AlarmScheduler.ringsInText(at, now), style = Type.Note, color = Hue.Snow70)
                }
                Column(Modifier.fillMaxWidth().graphicsLayer { alpha = quiet }) {
                    Days(alarm.days) { change(alarm.copy(days = it)) }
                    Spacer(Modifier.height(18.dp))
                    val missions = alarm.challenges
                    Trail(
                        (if (missions.isEmpty()) listOf(TrailNode(R.drawable.ic_notifications_active_fill, "It rings"))
                        else missions.map { TrailNode(Say.icon(it), Say.shortName(it)) }) +
                            if (missions.size < Alarm.MAX_MISSIONS) TrailNode(R.drawable.ic_add, "Mission", Step.ADD)
                            else TrailNode(R.drawable.ic_light_mode_fill, "Awake", Step.SUN),
                        Modifier.padding(horizontal = 24.dp)
                    ) { app.open(Screen.MISSIONS) }
                    Spacer(Modifier.height(16.dp))
                    Settings(app, alarm, light, is24) { panel = it }
                    Spacer(Modifier.height(24.dp + page.bottom))
                }
            }
        }

        TopFade({ scene.ground }, scroll, buttons = true, after = 230.dp)
        Row(
            Modifier.fillMaxWidth().padding(top = 44.dp + page.top, start = 14.dp, end = 20.dp).height(44.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val bar = if (covered) Hue.Snow else ink
            Box(Modifier.weight(1f)) { IconButton(R.drawable.ic_close, "Close", bar) { leave() } }
            Box(Modifier.graphicsLayer { alpha = abs(swap - .5f) * 2f }, contentAlignment = Alignment.Center) {
                if (swap > .5f) Box(
                    Modifier.height(44.dp).tap("Type the time", dip = .94f) { panel = Panel.TIME }.padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) { Text(Say.full(alarm.minuteOfDay, is24), style = Type.of(19.0, 660, 1.2), color = bar) }
                else if (!is24) HalfDay(alarm.hour >= 12, bar) { pm ->
                    setMinute((alarm.minuteOfDay + if (pm) 720 else -720).mod(1440))
                }
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) { Pill("Save") { save() } }
        }

        EditSheets(
            panel, app, alarm, light, is24,
            onChange = { change(it) }, onSave = { panel = null; save() }, onClose = { panel = null }
        )
    }
}

@Composable
private fun HalfDay(pm: Boolean, ink: Color, onChange: (Boolean) -> Unit) {
    Row {
        listOf("am" to false, "pm" to true).forEach { (word, value) ->
            Box(
                Modifier.height(44.dp).tap(if (value) "After noon" else "Before noon", Role.RadioButton, dip = .9f) {
                    if (pm != value) onChange(value)
                }.padding(horizontal = 9.dp),
                contentAlignment = Alignment.Center
            ) { Text(word, style = Type.of(16.0, 640, 1.2), color = if (pm == value) ink else ink.copy(alpha = .55f)) }
        }
    }
}

/** Seven days. None chosen means it rings once. */
@Composable
private fun Days(days: Set<Int>, onChange: (Set<Int>) -> Unit) {
    val view = LocalView.current
    Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Alarm.DISPLAY_ORDER.forEach { day ->
            val on = day in days
            val back by animateColorAsState(if (on) Hue.Snow else Hue.DayOff, label = "day")
            Box(
                Modifier.size(44.dp).toggleable(
                    value = on,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Checkbox,
                    onValueChange = { Buzz.tap(view); onChange(if (on) days - day else days + day) }
                ).semantics { contentDescription = Alarm.shortDayName(day) },
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(40.dp).background(back, CircleShape), contentAlignment = Alignment.Center) {
                    Text(
                        Alarm.letterDayName(day),
                        style = Type.of(15.0, 680, 1.2, align = TextAlign.Center), color = if (on) Hue.Ink else Hue.Snow70
                    )
                }
            }
        }
    }
}

@Composable
private fun Settings(app: AppState, alarm: Alarm, light: Float, is24: Boolean, onOpen: (Panel) -> Unit) {
    val context = LocalContext.current
    val notices = LocalNotices.current
    Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 20.dp)) {
        OptionRow(R.drawable.ic_notifications_active_fill, alarm.sound.title, Say.sound(alarm), onClick = { onOpen(Panel.SOUND) })
        OptionRow(
            R.drawable.ic_snooze, Say.snooze(alarm),
            if (alarm.snoozeEnabled) "Each one costs an extra question" else "It rings until you are up",
            onClick = { onOpen(Panel.SNOOZE) }
        )
        OptionRow(
            R.drawable.ic_landscape_fill, if (alarm.photo == null) "Himalaya" else "My photo", "What you wake up to",
            onClick = { onOpen(Panel.VIEW) }
        ) { Thumb(light, alarm.photo, Modifier.size(64.dp, 38.dp).clip(RoundedCornerShape(12.dp))) }
        OptionRow(
            R.drawable.ic_label_fill, alarm.label.ifBlank { "Add a name" }, "Shown when it rings",
            onClick = { onOpen(Panel.NAME) }
        )
        OptionRow(
            R.drawable.ic_timer,
            if (alarm.autoSilenceMinutes <= 0) "Never gives up" else "Gives up after ${alarm.autoSilenceMinutes} minute" + (if (alarm.autoSilenceMinutes == 1) "" else "s"),
            "If nobody solves it", onClick = { onOpen(Panel.GIVE_UP) }
        )
        if (!app.isNew) {
            OptionRow(
                R.drawable.ic_delete, "Delete this alarm", tint = Hue.Rose, ink = Hue.Rose, trailing = {},
                onClick = {
                    SoundPreview.stop()
                    AlarmScheduler.remove(context, alarm.id)
                    notices.show("${alarm.clockFull(is24)} deleted", R.drawable.ic_delete)
                    app.back()
                }
            )
        }
    }
}
