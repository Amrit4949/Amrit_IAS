package com.amrit.jaago.ui.edit

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.GentleSound
import com.amrit.jaago.model.SoundProfile
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.SoundPreview
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Choices
import com.amrit.jaago.ui.kit.Field
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.NumberPad
import com.amrit.jaago.ui.kit.OptionRow
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sheet
import com.amrit.jaago.ui.kit.SunSlider
import com.amrit.jaago.ui.kit.SunSwitch
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.Photos
import com.amrit.jaago.ui.scene.Thumb
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
internal fun BoxScope.EditSheets(
    panel: Panel?,
    app: AppState,
    alarm: Alarm,
    light: Float,
    is24: Boolean,
    onChange: (Alarm) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit
) {
    Sheet(
        panel,
        title = {
            when (it) {
                Panel.TIME -> null
                Panel.SOUND -> "What wakes you"
                Panel.SNOOZE -> "Snooze"
                Panel.VIEW -> "What you wake up to"
                Panel.NAME -> "Name"
                Panel.GIVE_UP -> "If nobody solves it"
                Panel.LEAVE -> "Keep your changes?"
            }
        },
        sub = {
            when (it) {
                Panel.SNOOZE -> "Every snooze adds one more question."
                Panel.GIVE_UP -> "It stops by itself after this long and is written down as missed."
                Panel.LEAVE -> if (app.isNew) "This alarm is not saved yet." else "They are not saved yet."
                else -> null
            }
        },
        onClose = { SoundPreview.stop(); onClose() }
    ) {
        when (it) {
            Panel.TIME -> TypeTime(alarm.minuteOfDay, is24) { m ->
                onChange(alarm.copy(hour = m / 60, minute = m % 60))
                onClose()
            }
            Panel.SOUND -> Sounds(alarm, onChange)
            Panel.SNOOZE -> Snoozes(alarm, onChange)
            Panel.VIEW -> Views(alarm, light, onChange)
            Panel.NAME -> Name(alarm, onChange, onClose)
            Panel.GIVE_UP -> {
                Choices(listOf(1, 5, 10, 15, 30, 60).map { m -> m to "$m" }, alarm.autoSilenceMinutes, height = 50.dp) { m ->
                    onChange(alarm.copy(autoSilenceMinutes = m))
                }
                Spacer(Modifier.height(8.dp))
                Text("minutes", style = Type.Small, color = Hue.Snow50)
                Done(onClose)
            }
            Panel.LEAVE -> {
                BigButton("Save", onClick = onSave)
                Spacer(Modifier.height(10.dp))
                BigButton(if (app.isNew) "Leave without saving" else "Throw the changes away", tint = Tint.SOFT) {
                    onClose()
                    app.back()
                }
            }
        }
    }
}

@Composable
private fun Done(onClose: () -> Unit) {
    Spacer(Modifier.height(20.dp))
    BigButton("Done", onClick = onClose)
}

// ------------------------------------------------------------------ typing the time

/** Reads "530" as 5:30, "1745" as 17:45, "7" as 7:00. Null while it is no time yet. */
internal fun readTime(typed: String, is24: Boolean, pm: Boolean): Int? {
    if (typed.isEmpty()) return null
    val h: Int
    val m: Int
    when (typed.length) {
        1 -> { h = typed.toInt(); m = 0 }
        2 -> { h = typed.toInt(); m = 0; if (h > (if (is24) 23 else 12)) return null }
        3 -> { h = typed.take(1).toInt(); m = typed.drop(1).toInt() }
        else -> { h = typed.take(2).toInt(); m = typed.substring(2, 4).toInt() }
    }
    if (m > 59 || h > 23) return null
    // 17:45 can only mean one thing, whichever clock is used.
    if (is24 || h > 12 || h == 0) return h * 60 + m
    return (h % 12 + if (pm) 12 else 0) * 60 + m
}

/** What has been typed, with the colon where it belongs, and what is still missing. */
internal fun typedParts(typed: String, is24: Boolean): Pair<String, String> = when (typed.length) {
    0 -> "" to ""
    1 -> typed to ":00"
    2 -> if (typed.toInt() <= (if (is24) 23 else 12)) typed to ":00" else "${typed[0]}:${typed[1]}" to "0"
    3 -> "${typed[0]}:${typed.drop(1)}" to ""
    else -> "${typed.take(2)}:${typed.drop(2)}" to ""
}

@Composable
private fun TypeTime(minute: Int, is24: Boolean, onDone: (Int) -> Unit) {
    var typed by remember { mutableStateOf("") }
    var pm by remember { mutableStateOf(minute >= 720) }
    val value = readTime(typed, is24, pm)
    val wrong = typed.length >= 3 && value == null
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        val (have, missing) = typedParts(typed, is24)
        Text(
            buildAnnotatedString {
                if (typed.isEmpty()) withStyle(SpanStyle(Hue.Snow30)) { append(Say.clock(minute, is24)) }
                else {
                    withStyle(SpanStyle(if (wrong) Hue.Rose else Hue.Snow)) { append(have) }
                    withStyle(SpanStyle(Hue.Snow30)) { append(missing) }
                }
            },
            Modifier.weight(1f), style = Type.of(66.0, 640, 1.1, -.05), maxLines = 1
        )
        if (!is24) Choices(listOf(false to "am", true to "pm"), pm, Modifier.width(128.dp), 50.dp) { pm = it }
    }
    Spacer(Modifier.height(16.dp))
    NumberPad(
        canFinish = value != null,
        onDigit = { if (typed.length < 4) typed += it },
        onBack = { typed = typed.dropLast(1) },
        onClear = { typed = "" },
        onDone = { value?.let(onDone) }
    )
}

// ------------------------------------------------------------------------- sound

@Composable
private fun Sounds(alarm: Alarm, onChange: (Alarm) -> Unit) {
    val context = LocalContext.current
    var playing by remember { mutableStateOf<SoundProfile?>(null) }
    LaunchedEffect(playing) {
        if (playing != null) {
            delay(7000)
            playing = null
        }
    }
    DisposableEffect(Unit) { onDispose { SoundPreview.stop() } }
    fun toggle(s: SoundProfile) {
        if (playing == s) {
            SoundPreview.stop()
            playing = null
        } else {
            SoundPreview.play(context, s, alarm.extraLoud)
            playing = s
        }
    }
    SoundProfile.values().forEach { s ->
        val chosen = s == alarm.sound
        Row(
            Modifier.fillMaxWidth().heightIn(min = 62.dp).tap(s.title, Role.RadioButton, dip = .985f) {
                onChange(alarm.copy(sound = s))
                if (playing != null) toggle(s)
            },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Mark(chosen)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f).padding(vertical = 7.dp)) {
                Text(s.title, style = Type.Row, color = Hue.Snow)
                Text(s.blurb, style = Type.Small, color = Hue.Snow50)
            }
            Spacer(Modifier.width(10.dp))
            val on = playing == s
            Box(
                Modifier.size(44.dp).tap(if (on) "Stop" else "Listen", dip = .9f) { toggle(s) }
                    .background(if (on) Hue.Sun else Hue.High, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Sym(
                    if (on) R.drawable.ic_stop_fill else R.drawable.ic_play_arrow_fill, 24.dp,
                    if (on) Hue.OnSun else Hue.Snow, if (on) "Stop ${s.title}" else "Listen to ${s.title}"
                )
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth()) {
        Text("Volume", Modifier.weight(1f), style = Type.Row, color = Hue.Snow)
        Text("${alarm.volumePercent}%", style = Type.Row, color = Hue.Snow70)
    }
    SunSlider((alarm.volumePercent - 10) / 90f, "Volume", 9) { v ->
        onChange(alarm.copy(volumePercent = 10 + (v * 9).roundToInt() * 10))
    }
    Text("Set while it rings, then put back.", style = Type.Small, color = Hue.Snow50)
    Spacer(Modifier.height(18.dp))
    Text("Gets loud slowly", style = Type.Row, color = Hue.Snow)
    Spacer(Modifier.height(9.dp))
    Choices(
        listOf(0 to "Off", 30 to "30 s", 60 to "1 min", 120 to "2 min", 300 to "5 min"), alarm.rampSeconds
    ) { onChange(alarm.copy(rampSeconds = it)) }
    Spacer(Modifier.height(10.dp))
    SwitchRow(R.drawable.ic_volume_up_fill, "Extra loud", "Pushes the tone until it bites", alarm.extraLoud) {
        onChange(alarm.copy(extraLoud = it))
    }
    SwitchRow(R.drawable.ic_mobile_vibrate, "Buzz too", null, alarm.vibrate) { onChange(alarm.copy(vibrate = it)) }
    Spacer(Modifier.height(24.dp))
    Text("Gentle, then serious", style = Type.of(16.0, 640, 1.3), color = Hue.Sun)
    Spacer(Modifier.height(4.dp))
    Text("One minute of soft melody, then the siren.", style = Type.Small, color = Hue.Snow50)
    Spacer(Modifier.height(10.dp))
    SwitchRow(R.drawable.ic_bedtime_fill, "Start gentle", "Melody first, siren after one minute", alarm.gentleFirst) {
        onChange(alarm.copy(gentleFirst = it))
    }
    if (alarm.gentleFirst) {
        Spacer(Modifier.height(10.dp))
        Text("First minute sound", style = Type.Row, color = Hue.Snow)
        Spacer(Modifier.height(9.dp))
        Choices(GentleSound.values().map { it to it.title }, alarm.gentleSound) {
            onChange(alarm.copy(gentleSound = it))
        }
        Spacer(Modifier.height(4.dp))
        Text(alarm.gentleSound.blurb, style = Type.Small, color = Hue.Snow50)
    }
    Spacer(Modifier.height(18.dp))
    Text("While it rings", style = Type.of(16.0, 640, 1.3), color = Hue.Sun)
    Spacer(Modifier.height(10.dp))
    SwitchRow(R.drawable.ic_chat_fill, "Speak the time", "Reads the time and your targets aloud", alarm.speakTime) {
        onChange(alarm.copy(speakTime = it))
    }
    SwitchRow(R.drawable.ic_flashlight_on_fill, "Flash the torch", "Blinks the camera flash", alarm.flashTorch) {
        onChange(alarm.copy(flashTorch = it))
    }
    SwitchRow(R.drawable.ic_speaker_fill, "Speaker, not earphones", "Plays through the speaker even if headphones are in", alarm.speakerOnly) {
        onChange(alarm.copy(speakerOnly = it))
    }
    Spacer(Modifier.height(18.dp))
    Text("Still up?", style = Type.of(16.0, 640, 1.3), color = Hue.Sun)
    Spacer(Modifier.height(4.dp))
    Text("Five minutes after you get up, checks you are still awake.", style = Type.Small, color = Hue.Snow50)
    Spacer(Modifier.height(10.dp))
    SwitchRow(R.drawable.ic_timer, "Still up? check", "100-second countdown \u2014 no tap means you fell back asleep", alarm.stillUpCheck) {
        onChange(alarm.copy(stillUpCheck = it))
    }
}

@Composable
internal fun SwitchRow(icon: Int, title: String, sub: String?, on: Boolean, modifier: Modifier = Modifier, onChange: (Boolean) -> Unit) {
    OptionRow(icon, title, sub, modifier, trailing = { SunSwitch(on, title, onChange = onChange) })
}

/** A small sun for the chosen one, an empty ring for the others. */
@Composable
internal fun Mark(on: Boolean) {
    Box(
        Modifier.size(24.dp).then(
            if (on) Modifier.background(Hue.Sun, CircleShape) else Modifier.border(2.dp, Hue.Snow30, CircleShape)
        ),
        contentAlignment = Alignment.Center
    ) { if (on) Sym(R.drawable.ic_check, 17.dp, Hue.OnSun) }
}

// ------------------------------------------------------------------------ snooze

@Composable
private fun Snoozes(alarm: Alarm, onChange: (Alarm) -> Unit) {
    val minutes = if (alarm.snoozeEnabled) alarm.snoozeMinutes else 0
    Choices(listOf(0 to "None", 3 to "3", 5 to "5", 10 to "10", 15 to "15"), minutes, height = 50.dp) {
        onChange(alarm.copy(snoozeMinutes = it, maxSnoozes = alarm.maxSnoozes.coerceAtLeast(1)))
    }
    Spacer(Modifier.height(8.dp))
    Text(if (minutes == 0) "It rings until you are up." else "minutes each time", style = Type.Small, color = Hue.Snow50)
    if (minutes > 0) {
        Spacer(Modifier.height(20.dp))
        Text("How many times", style = Type.Row, color = Hue.Snow)
        Spacer(Modifier.height(9.dp))
        Choices(listOf(1 to "1", 2 to "2", 3 to "3", 5 to "5"), alarm.maxSnoozes, height = 50.dp) {
            onChange(alarm.copy(maxSnoozes = it))
        }
    }
    Spacer(Modifier.height(4.dp))
}

// --------------------------------------------------------------------- landscape

@Composable
private fun Views(alarm: Alarm, light: Float, onChange: (Alarm) -> Unit) {
    val context = LocalContext.current
    val notices = LocalNotices.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var last by remember { mutableStateOf(alarm.photo) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            val id = Photos.import(context, uri)
            busy = false
            if (id == null) notices.show("That picture could not be opened", R.drawable.ic_error_fill)
            else {
                last = id
                onChange(alarm.copy(wallpaper = id))
            }
        }
    }
    fun pick() = picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ViewCard("Himalaya", alarm.photo == null, Modifier.weight(1f), onClick = { onChange(alarm.copy(wallpaper = "auto")) }) {
            Thumb(light, null, it)
        }
        val own = last
        ViewCard(if (busy) "One moment" else "My photo", alarm.photo != null, Modifier.weight(1f), onClick = {
            if (own != null && alarm.photo == null) onChange(alarm.copy(wallpaper = own)) else pick()
        }) {
            if (own != null) Thumb(light, own, it)
            else Box(it.background(Hue.Raised), contentAlignment = Alignment.Center) { Sym(R.drawable.ic_image_fill, 34.dp, Hue.Snow50) }
        }
    }
    Spacer(Modifier.height(14.dp))
    Text(
        "The Himalaya follows the real light of your city, from night to day. A photo stays as it is.",
        style = Type.Small, color = Hue.Snow50
    )
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun ViewCard(name: String, on: Boolean, modifier: Modifier, onClick: () -> Unit, picture: @Composable (Modifier) -> Unit) {
    Column(modifier.tap(name, Role.RadioButton, onClick = onClick)) {
        Box(
            Modifier.fillMaxWidth().height(128.dp)
                .border(3.dp, if (on) Hue.Sun else Color.Transparent, RoundedCornerShape(26.dp)).padding(5.dp)
        ) { picture(Modifier.fillMaxWidth().height(118.dp).clip(RoundedCornerShape(21.dp))) }
        Spacer(Modifier.height(7.dp))
        Text(name, Modifier.fillMaxWidth(), style = Type.of(15.0, 600, 1.2, align = TextAlign.Center), color = if (on) Hue.Snow else Hue.Snow70)
    }
}

// -------------------------------------------------------------------------- name

@Composable
private fun Name(alarm: Alarm, onChange: (Alarm) -> Unit, onClose: () -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(260)
        runCatching { focus.requestFocus() }
    }
    Field(
        alarm.label, "Polity revision", Modifier.focusRequester(focus),
        keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
        actions = KeyboardActions(onDone = { onClose() }),
        leading = R.drawable.ic_label
    ) { onChange(alarm.copy(label = it.take(40))) }
    Done(onClose)
}
