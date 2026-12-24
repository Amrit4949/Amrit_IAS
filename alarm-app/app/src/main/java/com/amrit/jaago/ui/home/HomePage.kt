package com.amrit.jaago.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.alarm.AlarmService
import com.amrit.jaago.check.ReadyCheck
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.SoundProfile
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.SunPhrase
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.QuickAlarms
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.BottomFade
import com.amrit.jaago.ui.kit.Choice
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.NavPill
import com.amrit.jaago.ui.kit.OptionRow
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sheet
import com.amrit.jaago.ui.kit.SunSwitch
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Tab
import com.amrit.jaago.ui.kit.TopFade
import com.amrit.jaago.ui.kit.Trail
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.rememberIs24
import com.amrit.jaago.ui.kit.rememberNow
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Show
import com.amrit.jaago.ui.scene.Stage
import com.amrit.jaago.ui.scene.inkColour
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** The sky as it is now, and the next alarm standing in it. */
fun homeStage(now: Long, is24: Boolean): Stage {
    val next = AlarmScheduler.nextUp(now)
    val sun = SunTimes.at(now, AlarmStore.place.value)
    return Stage(
        light = Light.at(Say.minuteOf(now), sun),
        digits = Say.clock(next?.second ?: now, is24),
        look = Look.Home,
        photo = next?.first?.photo
    )
}

@Composable
fun HomePage(app: AppState, scene: SceneState, active: Boolean) {
    val context = LocalContext.current
    val page = LocalPage.current
    val notices = LocalNotices.current
    val is24 = rememberIs24()
    val now by rememberNow()
    val alarms by AlarmStore.alarms.collectAsState()
    val changes by AlarmStore.changes.collectAsState()
    val place by AlarmStore.place.collectAsState()
    val targets by AlarmStore.targets.collectAsState()
    val next = remember(alarms, changes, now) { AlarmScheduler.nextUp(now) }
    val stage = remember(alarms, changes, now, place) { homeStage(now, is24) }
    val scroll = rememberScrollState()
    scene.Show(stage, active, scroll)

    var menu by remember { mutableStateOf<Alarm?>(null) }
    var adding by remember { mutableStateOf(false) }
    var ticking by remember { mutableStateOf(false) }
    val ink by animateColorAsState(scene.inkColour(), label = "ink")

    fun turn(alarm: Alarm, on: Boolean) {
        val changed = alarm.copy(enabled = on)
        AlarmStore.upsert(changed)
        val at = AlarmScheduler.schedule(context, changed)
        notices.show(if (on) AlarmScheduler.ringsInText(at) else "${alarm.clockFull(is24)} is off", if (on) R.drawable.ic_alarm_on_fill else null)
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Box(Modifier.fillMaxWidth().height(416.dp)) {
                // The numerals are the alarm: tap to change it, hold for more.
                if (next != null) Box(
                    Modifier.padding(top = 142.dp).fillMaxWidth().height(206.dp).semantics {
                        contentDescription = "Next alarm, ${next.first.clockFull(is24)}"
                    }.combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClickLabel = "Change the ${next.first.clockFull(is24)} alarm",
                        onLongClickLabel = "Test, copy or delete",
                        onLongClick = { menu = next.first },
                        onClick = { app.edit(next.first, false) }
                    )
                )
            }
            if (next != null) NextAlarm(app, next.first, next.second, now, is24, onOff = { turn(next.first, false) })
            else NothingSet(alarms.isNotEmpty()) { app.newAlarm() }

            Spacer(Modifier.height(18.dp))
            val day = targets?.takeIf { it.isFresh(now) }
            if (day != null) {
                val left = day.list.firstOrNull { !it.done }
                OptionRow(
                    R.drawable.ic_checklist, left?.text ?: "Everything is done",
                    if (left == null) "Today’s ${Say.many(day.list.size, "target")}" else "Today, ${day.list.size - day.left} of ${day.list.size} done",
                    Modifier.padding(start = 24.dp, end = 20.dp), tint = if (left == null) Hue.Leaf else Hue.Sun, onClick = { ticking = true }
                )
                Spacer(Modifier.height(4.dp))
            }
            alarms.filter { it.id != next?.first?.id }.forEach { alarm ->
                AlarmRow(
                    alarm, is24, now,
                    onOpen = { app.edit(alarm, false) },
                    onMenu = { menu = alarm },
                    onSwitch = { turn(alarm, it) }
                )
            }
            if (next != null) SleepBy(next.second, now, is24)
            Spacer(Modifier.height(112.dp + page.bottom))
        }

        TopFade({ scene.ground }, scroll)
        // The header stays, and steps back once the list needs the room.
        Row(
            Modifier.fillMaxWidth().padding(top = 44.dp + page.top, start = 24.dp, end = 14.dp)
                .graphicsLayer { alpha = 1f - (scroll.value / 180.dp.toPx()).coerceIn(0f, 1f) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (next != null) Say.whenIsIt(next.second, now) else Say.greeting(Say.minuteOf(now), AlarmStore.userName),
                    style = Type.Header, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(Say.date(next?.second ?: now), style = Type.Note, color = ink.copy(alpha = .74f))
            }
            IconButton(R.drawable.ic_tune, "Settings", ink) { if (scroll.value < 400) app.open(Screen.SETTINGS) }
        }

        BottomFade({ scene.ground })
        Row(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = page.bottom),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MainTabs(app)
            Box(
                Modifier.size(60.dp).tap("New alarm", dip = .92f) { adding = true }
                    .background(Hue.Sun, RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) { Sym(R.drawable.ic_add, 30.dp, Hue.OnSun, "New alarm") }
        }

        AlarmMenu(menu, app, is24) { menu = null }
        NewSheet(adding, app, is24) { adding = false }
        Sheet(
            if (ticking) targets else null,
            title = { if (it.left == 0) "All done" else "Today" },
            sub = { if (it.left == 0) "A good day." else "Tick off what is finished." },
            onClose = { ticking = false }
        ) { TargetList(it, height = 54.dp) }
    }
}

@Composable
fun MainTabs(app: AppState) {
    NavPill(
        listOf(
            Tab("Wake", R.drawable.ic_alarm, R.drawable.ic_alarm_fill, 100.dp),
            Tab("Mornings", R.drawable.ic_wb_twilight, R.drawable.ic_wb_twilight_fill, 120.dp),
            Tab("Sleep", R.drawable.ic_bedtime_fill, R.drawable.ic_bedtime_fill, 100.dp)
        ),
        selected = when (app.screen) { Screen.MORNINGS -> 1; Screen.SLEEP -> 2; else -> 0 }
    ) { app.tab(when (it) { 1 -> Screen.MORNINGS; 2 -> Screen.SLEEP; else -> Screen.HOME }) }
}

/** What comes next, in words: how long, how it stands to the sun, and what it will take. */
@Composable
private fun NextAlarm(app: AppState, alarm: Alarm, at: Long, now: Long, is24: Boolean, onOff: () -> Unit) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var wrong by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(alarm, at) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                wrong = withContext(Dispatchers.Default) {
                    runCatching { ReadyCheck.run(context, alarm, at, Now.millis()).count { !it.ok } }.getOrNull()
                }
                delay(6000)
            }
        }
    }
    val once = AlarmStore.overrideAt(alarm.id) == at
    val sub = when {
        once -> "Snoozed or a test"
        alarm.label.isNotBlank() -> alarm.label
        else -> SunPhrase.of(Say.minuteOf(at), SunTimes.at(at, AlarmStore.place.value))
    }
    Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 20.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            AlarmScheduler.ringsInText(at, now), Modifier.weight(1f),
            style = Type.Big, color = Hue.Snow, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        SunSwitch(true, "${alarm.clockFull(is24)} alarm") { onOff() }
    }
    Row(
        Modifier.fillMaxWidth().height(24.dp).padding(start = 24.dp, end = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(sub, Modifier.weight(1f), style = Type.Note, color = Hue.Snow70, maxLines = 1, overflow = TextOverflow.Ellipsis)
        val n = wrong
        if (n != null) Row(
            Modifier.tap(if (n == 0) "Ready" else "See what to fix", dip = .94f) { app.open(Screen.READY) }.height(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val c = if (n == 0) Hue.Leaf else Hue.Rose
            Sym(if (n == 0) R.drawable.ic_check_circle_fill else R.drawable.ic_error_fill, 18.dp, c)
            Spacer(Modifier.width(6.dp))
            Text(if (n == 0) "Ready" else if (n == 1) "1 thing to fix" else "$n things to fix", style = Type.of(14.0, 600, 1.2), color = c)
        }
    }
    Spacer(Modifier.height(10.dp))
    Trail(
        Say.trail(alarm.challenges), Modifier.padding(horizontal = 24.dp)
    ) { app.edit(alarm, false) }
}

@Composable
private fun NothingSet(haveSome: Boolean, onNew: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        Text(if (haveSome) "Every alarm is off" else "No alarm yet", style = Type.Big, color = Hue.Snow)
        Spacer(Modifier.height(4.dp))
        Text(
            if (haveSome) "Switch one on, or set a new one." else "Pick a time, and what it takes to make it stop.",
            style = Type.Note, color = Hue.Snow70
        )
        Spacer(Modifier.height(22.dp))
        BigButton("Wake me at 5:30", icon = R.drawable.ic_wb_twilight_fill, onClick = onNew)
    }
}

@Composable
private fun AlarmRow(alarm: Alarm, is24: Boolean, now: Long, onOpen: () -> Unit, onMenu: () -> Unit, onSwitch: (Boolean) -> Unit) {
    val at = if (alarm.enabled) AlarmScheduler.effectiveNext(alarm, now) else null
    Row(
        Modifier.fillMaxWidth().height(62.dp).padding(end = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            Modifier.weight(1f).height(62.dp)
                .tap("Change", dip = .985f, onLongLabel = "Test, copy or delete", onLong = onMenu, onClick = onOpen)
                .padding(start = 24.dp).alpha(if (alarm.enabled) 1f else .5f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(Modifier.width(112.dp)) {
                Text(alarm.clockMain(is24), Modifier.alignByBaseline(), style = Type.of(33.0, 580, 1.1, -.035), color = Hue.Snow)
                if (!is24) {
                    Spacer(Modifier.width(3.dp))
                    Text(alarm.clockSuffix(false), Modifier.alignByBaseline(), style = Type.of(14.0, 540, 1.1), color = Hue.Snow70)
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    alarm.label.ifBlank { Say.missions(alarm.challenges) },
                    style = Type.of(15.0, 560, 1.25), color = Hue.Snow, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(Say.days(alarm, at, now), style = Type.Small, color = Hue.Snow50, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.width(8.dp))
        SunSwitch(alarm.enabled, "${alarm.clockFull(is24)} alarm", onChange = onSwitch)
    }
}

/** In the evening: when to lie down for seven hours. */
@Composable
private fun SleepBy(at: Long, now: Long, is24: Boolean) {
    val hour = Say.minuteOf(at) / 60
    val by = at - 7 * 3_600_000L
    if (hour !in 3..10 || at - now > 14 * 3_600_000L || now > by) return
    OptionRow(
        R.drawable.ic_bedtime_fill, "Sleep by ${Say.full(by, is24)}", "for seven hours before it rings",
        Modifier.padding(horizontal = 24.dp, vertical = 6.dp), tint = Hue.SunSoft
    )
}

/** Hold an alarm: try it, copy it, or take it away. */
@Composable
private fun BoxScope.AlarmMenu(target: Alarm?, app: AppState, is24: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val notices = LocalNotices.current
    var shifting by remember { mutableStateOf<Alarm?>(null) }
    Sheet(target, title = { it.clockFull(is24) }, sub = { it.label.ifBlank { Say.effort(it.challenges) } }, onClose = onClose) { alarm ->
        if (alarm.days.isNotEmpty() && alarm.enabled) {
            val at = AlarmScheduler.nextTrigger(alarm)
            val nextDay = at / 86_400_000L
            val skipped = AlarmStore.skipDay(alarm.id) == nextDay
            OptionRow(
                R.drawable.ic_close, if (skipped) "Unskip tomorrow" else "Skip tomorrow",
                if (skipped) "It will ring as usual" else "Only the next one, then back to normal",
                onClick = {
                    if (skipped) {
                        AlarmStore.clearSkipDay(alarm.id)
                        AlarmScheduler.schedule(context, alarm)
                        notices.show("${alarm.clockFull(is24)} back on", R.drawable.ic_alarm_on_fill)
                    } else {
                        AlarmStore.setSkipDay(alarm.id, nextDay)
                        AlarmScheduler.schedule(context, alarm)
                        notices.show("Skipping ${Say.day(at, Now.millis())}", R.drawable.ic_close)
                    }
                    onClose()
                }
            )
            OptionRow(R.drawable.ic_alarm, "Change time for one day", "Ring at a different time, just once", onClick = {
                shifting = alarm
                onClose()
            })
        }
        OptionRow(R.drawable.ic_play_arrow_fill, "Ring it now", "The real thing, with its missions", onClick = {
            onClose()
            AlarmService.ring(context, alarm.id)
        })
        OptionRow(R.drawable.ic_lock_fill, "Try it on the lock screen", "Rings in one minute. Lock it now.", onClick = {
            onClose()
            AlarmScheduler.scheduleTest(context, alarm)
            notices.show("Rings in one minute. Lock your phone now.", R.drawable.ic_lock_fill)
        })
        OptionRow(R.drawable.ic_content_copy, "Make a copy", onClick = {
            onClose()
            app.edit(alarm.copy(id = AlarmStore.newId(), isQuick = false), isNew = true)
        })
        OptionRow(R.drawable.ic_delete, "Delete", tint = Hue.Rose, ink = Hue.Rose, trailing = {}, onClick = {
            onClose()
            AlarmScheduler.remove(context, alarm.id)
            notices.show("${alarm.clockFull(is24)} deleted", R.drawable.ic_delete)
        })
    }
    OneOffSheet(shifting, is24) { shifting = null }
}

@Composable
private fun BoxScope.OneOffSheet(target: Alarm?, is24: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val notices = LocalNotices.current
    Sheet(target, title = { "Change time" }, sub = { "Pick a time for the next ring only" }, onClose = onClose) { alarm ->
        val at = AlarmScheduler.nextTrigger(alarm)
        val nextDay = at / 86_400_000L
        val offsets = listOf(-60, -30, 30, 60, 120)
        offsets.forEach { delta ->
            val m = (alarm.minuteOfDay + delta).mod(1440)
            val h = m / 60
            val min = m % 60
            val label = Alarm(0, h, min).clockFull(is24)
            val sign = if (delta > 0) "+" else ""
            val desc = if (kotlin.math.abs(delta) >= 60) "$sign${delta / 60} h" else "$sign$delta min"
            OptionRow(R.drawable.ic_alarm, label, desc, onClick = {
                AlarmStore.setOneOff(alarm.id, nextDay, h, min)
                AlarmScheduler.schedule(context, alarm)
                notices.show("Next ring at $label, then back to ${alarm.clockFull(is24)}", R.drawable.ic_alarm)
                onClose()
            })
        }
        val existingOneOff = AlarmStore.oneOff(alarm.id)
        if (existingOneOff != null) {
            val cur = Alarm(0, existingOneOff.second, existingOneOff.third).clockFull(is24)
            OptionRow(R.drawable.ic_close, "Remove one-off ($cur)", "Go back to ${alarm.clockFull(is24)}", tint = Hue.Rose, ink = Hue.Rose, onClick = {
                AlarmStore.clearOneOff(alarm.id)
                AlarmScheduler.schedule(context, alarm)
                notices.show("Back to ${alarm.clockFull(is24)}", R.drawable.ic_alarm_on_fill)
                onClose()
            })
        }
    }
}

@Composable
private fun BoxScope.NewSheet(open: Boolean, app: AppState, is24: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val notices = LocalNotices.current
    Sheet(if (open) Unit else null, onClose = onClose) {
        OptionRow(R.drawable.ic_alarm_fill, "New alarm", "Pick a time and missions", onClick = {
            onClose()
            app.newAlarm()
        })
        Spacer(Modifier.height(10.dp))
        OptionRow(R.drawable.ic_timer, "Nap", "Rings once, no missions", trailing = {})
        Spacer(Modifier.height(4.dp))
        listOf(listOf(10, 20, 25), listOf(45, 60, 90)).forEach { row ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { minutes ->
                    Choice("$minutes min", false, Modifier.weight(1f), 50.dp) {
                        onClose()
                        val t = AlarmStore.template()
                        val nap = QuickAlarms.create(
                            context, minutes, "Nap, $minutes min",
                            sound = t?.sound ?: SoundProfile.SCREECH,
                            volumePercent = t?.volumePercent ?: 100,
                            vibrate = t?.vibrate ?: true
                        )
                        notices.show("Nap until ${nap.clockFull(is24)}", R.drawable.ic_timer)
                    }
                }
            }
        }
    }
}
