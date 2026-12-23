package com.amrit.jaago.ui.ready

import android.Manifest
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.check.Check
import com.amrit.jaago.check.Fix
import com.amrit.jaago.check.ReadyCheck
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.Now
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Perms
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.BottomFade
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.TopFade
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.rememberIs24
import com.amrit.jaago.ui.kit.rememberNow
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Show
import com.amrit.jaago.ui.scene.Stage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Will it ring tomorrow? Everything that could stop it, looked at one by one. */
@Composable
fun ReadyPage(app: AppState, scene: SceneState, active: Boolean) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val page = LocalPage.current
    val notices = LocalNotices.current
    val is24 = rememberIs24()
    val now by rememberNow()
    val alarms by AlarmStore.alarms.collectAsState()
    val place by AlarmStore.place.collectAsState()
    val next = remember(alarms, now) { AlarmScheduler.nextUp(now) }
    val scroll = rememberScrollState()
    scene.Show(Stage(Light.at(Say.minuteOf(now), SunTimes.at(now, place)), scene.digits, Look.Ready), active, scroll)

    var checks by remember {
        mutableStateOf(next?.let { (a, at) -> runCatching { ReadyCheck.run(context, a, at, Now.millis()) }.getOrNull() }.orEmpty())
    }
    LaunchedEffect(next) {
        val (alarm, at) = next ?: return@LaunchedEffect
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                checks = withContext(Dispatchers.Default) {
                    runCatching { ReadyCheck.run(context, alarm, at, Now.millis()) }.getOrNull()
                } ?: checks
                delay(2000)
            }
        }
    }
    val wrong = checks.count { !it.ok }
    // Refused twice, Android does not ask again. Its settings are the only way then.
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) Perms.openAppDetails(context)
    }

    fun fix(check: Check) {
        when (check.fix) {
            Fix.LOCK_SCREEN, Fix.AUTO_START -> app.open(Screen.SETUP)
            Fix.EXACT -> Perms.openExact(context)
            Fix.VOLUME, Fix.PICTURE -> next?.first?.let { app.edit(it, false) }
            Fix.CAMERA -> camera.launch(Manifest.permission.CAMERA)
            Fix.DO_NOT_DISTURB -> openDoNotDisturb(context)
            Fix.NONE -> Unit
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(92.dp + page.top))
            val good = wrong == 0 && next != null
            Box(
                Modifier.size(58.dp).background(if (next == null) Hue.Raised else if (good) Hue.Leaf else Hue.Rose, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Sym(
                    if (next == null) R.drawable.ic_bedtime_fill else if (good) R.drawable.ic_check else R.drawable.ic_error_fill,
                    34.dp, if (next == null) Hue.Snow else if (good) Hue.OnLeaf else Hue.OnRose
                )
            }
            Spacer(Modifier.height(15.dp))
            val time = next?.let { Say.clock(it.second, is24) }
            Text(
                when {
                    time == null -> "No alarm is on"
                    good -> "Ready for $time"
                    else -> "Not ready for $time"
                },
                style = Type.of(33.0, 660, 1.1, -.03), color = Hue.Snow
            )
            Spacer(Modifier.height(4.dp))
            Text(
                when {
                    next == null -> "Switch one on, and it is checked every night."
                    !good -> if (wrong == 1) "One thing to fix. Tap it." else "$wrong things to fix. Tap them."
                    AlarmStore.nightCheck -> "Checked every night when you plug in"
                    else -> "The night check is switched off in Settings"
                },
                style = Type.Note, color = Hue.Snow70
            )
            Spacer(Modifier.height(22.dp))
            checks.forEach { CheckRow(it) { fix(it) } }
            Spacer(Modifier.height(112.dp + page.bottom))
        }
        TopFade({ scene.ground }, scroll, buttons = true, after = 4.dp)
        Box(Modifier.padding(start = 14.dp, top = 40.dp + page.top)) {
            IconButton(R.drawable.ic_arrow_back, "Back", Hue.Snow) { app.back() }
        }
        BottomFade({ scene.ground })
        BigButton(
            "Ring a 10-second test",
            Modifier.align(Alignment.BottomCenter).padding(start = 20.dp, end = 20.dp, bottom = page.bottom),
            R.drawable.ic_play_arrow_fill, Tint.QUIET
        ) { shortTest(context, next?.first); notices.show("Lock your phone now. It rings in 6 seconds.", R.drawable.ic_lock_fill) }
    }
}

fun shortTest(context: Context, like: Alarm?) {
    AlarmScheduler.scheduleShortTest(context, like ?: AlarmStore.template(), delayMs = 6_000L)
}

private fun openDoNotDisturb(context: Context) {
    for (action in listOf("android.settings.ZEN_MODE_SETTINGS", Settings.ACTION_SOUND_SETTINGS, Settings.ACTION_SETTINGS)) {
        val opened = runCatching { context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess
        if (opened) return
    }
}

@Composable
private fun CheckRow(check: Check, onFix: () -> Unit) {
    val canFix = !check.ok && check.fix != Fix.NONE
    Row(
        Modifier.fillMaxWidth().heightIn(min = 57.dp)
            .then(if (canFix) Modifier.tap("Fix ${check.title}", dip = .985f, onClick = onFix) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val c = if (check.ok) Hue.Leaf else Hue.Rose
        Box(Modifier.size(36.dp).background(c.copy(alpha = .16f), CircleShape), contentAlignment = Alignment.Center) {
            Sym(check.icon, 20.dp, c)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f).padding(vertical = 5.dp)) {
            Text(check.title, style = Type.of(16.5, 600, 1.22, -.01), color = Hue.Snow)
            Text(check.detail, style = Type.of(14.0, 480, 1.25), color = if (check.ok) Hue.Snow50 else Hue.Rose)
        }
        Spacer(Modifier.width(10.dp))
        when {
            check.ok -> Sym(R.drawable.ic_check, 22.dp, Hue.Leaf, "Good")
            canFix -> Box(
                Modifier.height(36.dp).background(Hue.Rose, RoundedCornerShape(18.dp)).padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) { Text("Fix", style = Type.of(14.5, 680, 1.2), color = Hue.OnRose) }
            else -> Sym(R.drawable.ic_error_fill, 22.dp, Hue.Rose, "Needs you")
        }
    }
}
