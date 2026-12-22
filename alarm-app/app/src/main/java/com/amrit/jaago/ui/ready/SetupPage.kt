package com.amrit.jaago.ui.ready

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.PermState
import com.amrit.jaago.ui.Perms
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.BottomFade
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.OptionRow
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sheet
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.TopFade
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.rememberNow
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.rememberPermState
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Show
import com.amrit.jaago.ui.scene.Stage

/** One thing the phone has to allow. */
private class Need(
    val icon: Int,
    val title: String,
    val why: String,
    val done: Boolean,
    /** What the big button says when this is next. */
    val button: String,
    val act: () -> Unit
)

/**
 * Android hides alarms of apps until it is told not to. One button walks through
 * everything that is missing; each step ticks itself off when you come back.
 */
@Composable
fun SetupPage(app: AppState, scene: SceneState, active: Boolean, pretend: PermState? = null) {
    val context = LocalContext.current
    val page = LocalPage.current
    val real = rememberPermState()
    val state = pretend ?: real
    val now by rememberNow()
    val place by AlarmStore.place.collectAsState()
    val scroll = rememberScrollState()
    scene.Show(Stage(Light.at(Say.minuteOf(now), SunTimes.at(now, place)), scene.digits, Look.Ready), active, scroll)

    var denied by remember { mutableStateOf(false) }
    var maker by remember { mutableStateOf(false) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) Perms.openNotificationSettings(context)
    }
    val oem = Perms.oem()

    val needs = listOfNotNull(
        Need(R.drawable.ic_notifications_active_fill, "Notifications", "Without them Android hides the alarm.", state.notifications, "Allow notifications") {
            if (Build.VERSION.SDK_INT >= 33) ask.launch(Manifest.permission.POST_NOTIFICATIONS) else Perms.openNotificationSettings(context)
        },
        Need(R.drawable.ic_mobile_fill, "Full screen", "Opens by itself when the phone is locked.", state.fullScreen, "Allow full screen") {
            Perms.openFullScreen(context)
        },
        Need(R.drawable.ic_alarm_on_fill, "Exact alarms", "Rings on the minute, even in deep sleep.", state.exact, "Allow exact alarms") {
            Perms.openExact(context)
        },
        Need(R.drawable.ic_bolt_fill, "Show over other apps", "Jumps in front of whatever is open.", state.overlay, "Allow showing over apps") {
            Perms.openOverlay(context)
        },
        Need(R.drawable.ic_battery_charging_full_fill, "Unrestricted battery", "Battery saving cannot stop it.", state.battery, "Allow full battery use") {
            Perms.openBattery(context)
        },
        oem?.let {
            Need(R.drawable.ic_restart_alt, "Auto-start", "${it.label} phones have a switch of their own.", state.oemConfirmed, "Open the switch") {
                maker = true
            }
        }
    )
    val next = needs.firstOrNull { !it.done }

    fun leave() {
        AlarmStore.welcomed = true
        app.back()
    }
    BackHandler(enabled = active) { leave() }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(112.dp + page.top))
            Text(
                if (next == null) "Nothing can hide it now" else "Let the alarm reach you",
                style = Type.of(33.0, 660, 1.1, -.03), color = Hue.Snow
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (next == null) "Your phone lets Arise ring, open and stay awake."
                else "Phones quiet down apps to save battery. An alarm must not be one of them. This takes a minute, once.",
                style = Type.Note, color = Hue.Snow70
            )
            Spacer(Modifier.height(20.dp))
            needs.forEach { need ->
                NeedRow(need, isNext = need === next)
                if (need.title == "Show over other apps" && !need.done && Build.VERSION.SDK_INT >= 33) Text(
                    "Does the phone say “App was denied access”?",
                    Modifier.tap("Show how to allow it") { denied = true }.padding(start = 50.dp, top = 2.dp, bottom = 12.dp),
                    style = Type.of(14.0, 600, 1.3), color = Hue.Sun
                )
            }
            Spacer(Modifier.height(112.dp + page.bottom))
        }
        TopFade({ scene.ground }, scroll)
        Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 20.dp, top = 40.dp + page.top), verticalAlignment = Alignment.CenterVertically) {
            IconButton(R.drawable.ic_arrow_back, "Back", Hue.Snow) { leave() }
        }
        BottomFade({ scene.ground })
        BigButton(
            next?.button ?: "Done",
            Modifier.align(Alignment.BottomCenter).padding(start = 20.dp, end = 20.dp, bottom = page.bottom)
        ) { if (next == null) leave() else next.act() }

        Sheet(
            if (denied) Unit else null, title = { "Allow it once" },
            sub = { "Android blocks this switch for apps that do not come from the Play Store, until you say it is fine." },
            onClose = { denied = false }
        ) {
            listOf(
                "Tap the button below.",
                "Tap the three dots in the top corner.",
                "Choose “Allow restricted settings” and enter your PIN.",
                "Come back and allow showing over other apps."
            ).forEachIndexed { i, step ->
                Row(Modifier.padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(30.dp).background(Hue.High, CircleShape), contentAlignment = Alignment.Center) {
                        Text("${i + 1}", style = Type.of(15.0, 680, 1.0), color = Hue.Snow)
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(step, Modifier.weight(1f), style = Type.Body, color = Hue.Snow)
                }
            }
            Spacer(Modifier.height(16.dp))
            BigButton("Open the app's page") { denied = false; Perms.openAppDetails(context) }
        }
        Sheet(
            if (maker) Unit else null, title = { "Your phone's own switches" },
            sub = {
                "Turn on auto-start" + (if (Perms.hasOemPopupScreen()) ", showing on the lock screen and pop-ups in the background" else "") +
                    " for Arise. Android cannot tell us whether they are on, so tick it yourself."
            },
            onClose = { maker = false }
        ) {
            OptionRow(R.drawable.ic_restart_alt, "Open auto-start", onClick = { Perms.openOemAutostart(context) })
            if (Perms.hasOemPopupScreen()) OptionRow(R.drawable.ic_lock_fill, "Open lock screen and pop-ups", onClick = { Perms.openOemPopupPermissions(context) })
            Spacer(Modifier.height(16.dp))
            BigButton("I have turned them on") { AlarmStore.oemStepConfirmed = true; maker = false }
            Spacer(Modifier.height(10.dp))
            BigButton("Not yet", tint = Tint.SOFT) { maker = false }
        }
    }
}

@Composable
private fun NeedRow(need: Need, isNext: Boolean) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 62.dp)
            .then(if (!need.done) Modifier.tap(need.button, dip = .985f, onClick = need.act) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val c = if (need.done) Hue.Leaf else if (isNext) Hue.Sun else Hue.Snow70
        Box(Modifier.size(36.dp).background(c.copy(alpha = .16f), CircleShape), contentAlignment = Alignment.Center) {
            Sym(need.icon, 20.dp, c)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
            Text(need.title, style = Type.of(16.5, 600, 1.22, -.01), color = Hue.Snow)
            Text(need.why, style = Type.of(14.0, 480, 1.25), color = Hue.Snow50)
        }
        Spacer(Modifier.width(10.dp))
        if (need.done) Sym(R.drawable.ic_check, 22.dp, Hue.Leaf, "Allowed")
        else Box(
            Modifier.height(36.dp).background(if (isNext) Hue.Sun else Hue.Raised, RoundedCornerShape(18.dp)).padding(horizontal = 15.dp),
            contentAlignment = Alignment.Center
        ) { Text("Allow", style = Type.of(14.5, 680, 1.2), color = if (isNext) Hue.OnSun else Hue.Snow70) }
    }
}
