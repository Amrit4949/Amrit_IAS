package com.amrit.jaago.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AmbientPlayer
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.AmbientSound
import com.amrit.jaago.model.Now
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.SunSlider
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.scene.SceneState
import kotlinx.coroutines.delay

@Composable
fun SleepPage(app: AppState, scene: SceneState, active: Boolean) {
    val page = LocalPage.current
    val alarms by AlarmStore.alarms.collectAsState()
    val next = remember(alarms) { alarms.filter { it.enabled }.minByOrNull { it.minuteOfDay } }
    val now = Now.millis()
    val goal = AlarmStore.sleepGoalMinutes
    val mix = remember { mutableStateMapOf<AmbientSound, Float>() }
    var playing by remember { mutableStateOf(AmbientPlayer.isPlaying) }
    var windingDown by remember { mutableStateOf(false) }

    DisposableEffect(Unit) { onDispose { } }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 52.dp + page.top, bottom = page.bottom + 90.dp)
    ) {
        Text("Lights out", style = Type.Title, color = Hue.Snow)
        Spacer(Modifier.height(4.dp))
        if (next != null) {
            val alarmMinutes = next.minuteOfDay
            val nowMinutes = ((now % 86_400_000L) / 60_000L).toInt()
            val untilAlarm = ((alarmMinutes - nowMinutes + 1440) % 1440)
            val sleepBy = untilAlarm - goal
            val is24 = android.text.format.DateFormat.is24HourFormat(androidx.compose.ui.platform.LocalContext.current)
            Text(
                "${Say.hours(goal)} before ${Say.clock(next.minuteOfDay, is24)}",
                style = Type.of(16.0, 560, 1.3), color = Hue.Snow70
            )
            Spacer(Modifier.height(2.dp))
            if (sleepBy > 0) {
                Text("${Say.hours(sleepBy)} from now", style = Type.of(14.0, 500, 1.3), color = Hue.Snow50)
            } else {
                Text("You should be asleep already", style = Type.of(14.0, 500, 1.3), color = Hue.Rose)
            }
            val weekMinutes = remember(now / 3_600_000L) { AlarmStore.sleepThisWeek(now) }
            if (weekMinutes > 0) {
                val weekGoal = goal * 7
                val diff = weekGoal - weekMinutes
                Spacer(Modifier.height(4.dp))
                Text(
                    if (diff > 0) "You are ${Say.hours(diff)} short this week" else "On track this week",
                    style = Type.Small, color = if (diff > 0) Hue.Snow50 else Hue.Leaf
                )
            }
        } else {
            Text("Set an alarm to see your sleep plan.", style = Type.of(16.0, 560, 1.3), color = Hue.Snow50)
        }

        Spacer(Modifier.height(32.dp))
        Text("Mix sounds", style = Type.Section, color = Hue.Snow)
        Spacer(Modifier.height(14.dp))
        AmbientSound.values().forEach { sound ->
            val vol = mix[sound] ?: 0f
            Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
                Sym(iconFor(sound), 22.dp, if (vol > 0) Hue.Sun else Hue.Snow50)
                Spacer(Modifier.width(12.dp))
                Text(sound.title, Modifier.width(80.dp), style = Type.Row, color = Hue.Snow)
                SunSlider(vol, sound.title, 10, Modifier.weight(1f)) { v ->
                    if (v > 0.01f) mix[sound] = v else mix.remove(sound)
                    if (playing) AmbientPlayer.play(mix.toMap())
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        if (!windingDown) {
            BigButton(
                if (mix.isNotEmpty()) "Wind down for 30 minutes" else "Pick some sounds first",
                tint = if (mix.isNotEmpty()) Tint.SUN else Tint.SOFT
            ) {
                if (mix.isNotEmpty()) {
                    AmbientPlayer.play(mix.toMap())
                    playing = true
                    windingDown = true
                    AlarmStore.bedtime = Now.millis()
                }
            }
        } else {
            BigButton("Stop sounds", tint = Tint.SOFT) {
                AmbientPlayer.stop()
                playing = false
                windingDown = false
            }
            Spacer(Modifier.height(8.dp))
            Text("Sound fades out in 30 minutes.", Modifier.fillMaxWidth(), style = Type.Small, color = Hue.Snow50, textAlign = TextAlign.Center)
        }

        if (windingDown) {
            LaunchedEffect(Unit) {
                delay(30 * 60_000L)
                AmbientPlayer.fadeOut(60_000L)
                delay(61_000L)
                playing = false
                windingDown = false
            }
        }

        Spacer(Modifier.height(32.dp))
        BigButton("Bedside clock", tint = Tint.QUIET) { app.open(Screen.BEDSIDE) }
        Spacer(Modifier.height(4.dp))
        Text("A dim clock while you sleep.", Modifier.fillMaxWidth(), style = Type.Small, color = Hue.Snow50, textAlign = TextAlign.Center)
    }

    MainTabs(app)
}

private fun iconFor(sound: AmbientSound): Int = when (sound) {
    AmbientSound.RAIN -> R.drawable.ic_wb_twilight
    AmbientSound.RIVER -> R.drawable.ic_landscape_fill
    AmbientSound.TANPURA -> R.drawable.ic_tune
    AmbientSound.FOREST -> R.drawable.ic_landscape_fill
    AmbientSound.FAN -> R.drawable.ic_refresh
}
