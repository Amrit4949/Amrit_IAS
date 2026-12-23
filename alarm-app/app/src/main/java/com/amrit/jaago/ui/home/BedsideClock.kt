package com.amrit.jaago.ui.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.Now
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import kotlinx.coroutines.delay

@Composable
fun BedsideClock(app: AppState) {
    val context = LocalContext.current
    val alarms by AlarmStore.alarms.collectAsState()
    val next = remember(alarms) { alarms.filter { it.enabled }.minByOrNull { it.minuteOfDay } }
    val is24 = android.text.format.DateFormat.is24HourFormat(context)
    var now by remember { mutableLongStateOf(Now.millis()) }
    var battery by remember { mutableIntStateOf(-1) }

    LaunchedEffect(Unit) {
        while (true) { delay(30_000); now = Now.millis() }
    }

    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
                battery = if (scale > 0) level * 100 / scale else -1
            }
        }
        context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        (context as? ComponentActivity)?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
            (context as? ComponentActivity)?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val nowMinutes = ((now % 86_400_000L) / 60_000L).toInt()
    val dim = Hue.Snow.copy(alpha = .4f)
    val faint = Hue.Snow.copy(alpha = .22f)

    Box(
        Modifier.fillMaxSize().background(Color.Black)
            .tap("Leave bedside clock") { app.tab(Screen.SLEEP) },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Text(
                Say.clock(nowMinutes, is24),
                style = Type.of(72.0, 300, 1.1, -.04, align = TextAlign.Center), color = dim
            )
            Spacer(Modifier.height(16.dp))
            if (next != null) {
                val until = ((next.minuteOfDay - nowMinutes + 1440) % 1440)
                Text("Rings at ${Say.clock(next.minuteOfDay, is24)}", style = Type.of(18.0, 500, 1.3, align = TextAlign.Center), color = faint)
                Spacer(Modifier.height(6.dp))
                Text("${Say.hours(until)} of sleep left", style = Type.of(16.0, 500, 1.3, align = TextAlign.Center), color = faint)
            }
            if (battery >= 0) {
                Spacer(Modifier.height(10.dp))
                Text("$battery%", style = Type.of(16.0, 500, 1.3, align = TextAlign.Center), color = faint)
            }
        }
    }
}
