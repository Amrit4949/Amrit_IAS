package com.amrit.jaago.ui.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.check.NightCheck
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.Places
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Perms
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.edit.Mark
import com.amrit.jaago.ui.edit.SwitchRow
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Field
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.OptionRow
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sheet
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.TopFade
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.rememberIs24
import com.amrit.jaago.ui.kit.rememberNow
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.ready.shortTest
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Show
import com.amrit.jaago.ui.scene.Stage
import kotlinx.coroutines.delay

enum class SettingsPanel { CITY, NAME, CLEAR }

@Composable
fun SettingsPage(app: AppState, scene: SceneState, active: Boolean, openWith: SettingsPanel? = null) {
    val context = LocalContext.current
    val page = LocalPage.current
    val notices = LocalNotices.current
    val is24 = rememberIs24()
    val now by rememberNow()
    val place by AlarmStore.place.collectAsState()
    val passages by AlarmStore.customPassages.collectAsState()
    val history by AlarmStore.history.collectAsState()
    val scroll = rememberScrollState()
    val sun = remember(now / 3_600_000L, place) { SunTimes.at(now, place) }
    scene.Show(Stage(Light.at(Say.minuteOf(now), sun), scene.digits, Look.Ready), active, scroll)

    var panel by remember { mutableStateOf(openWith) }
    var name by remember { mutableStateOf(AlarmStore.userName) }
    var nightCheck by remember { mutableStateOf(AlarmStore.nightCheck) }
    val missing = remember(now) {
        Perms.read(context).let { p ->
            listOf(p.notifications, p.fullScreen, p.exact, p.overlay, p.battery).count { !it } +
                if (Perms.oem() != null && !p.oemConfirmed) 1 else 0
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(start = 24.dp, end = 20.dp)) {
            Spacer(Modifier.height(104.dp + page.top))
            Text("Settings", style = Type.of(33.0, 660, 1.1, -.03), color = Hue.Snow)
            Spacer(Modifier.height(20.dp))
            OptionRow(
                R.drawable.ic_place_fill, "Sunrise in ${place.name}", "${Say.full(sun.sunrise, is24)} today. The sky in the app follows it",
                onClick = { panel = SettingsPanel.CITY }
            )
            OptionRow(
                R.drawable.ic_person, name.ifBlank { "Your name" }, "So it can say good morning to you",
                onClick = { panel = SettingsPanel.NAME }
            )
            SwitchRow(R.drawable.ic_bedtime_fill, "Night check", "Speaks up in the evening if something would stop your alarm", nightCheck) {
                nightCheck = it
                AlarmStore.nightCheck = it
                NightCheck.plan(context)
            }
            OptionRow(
                R.drawable.ic_mobile_fill, "Phone setup",
                if (missing == 0) "Everything is allowed" else if (missing == 1) "1 thing is not allowed yet" else "$missing things are not allowed yet",
                tint = if (missing == 0) Hue.Sun else Hue.Rose, onClick = { app.open(Screen.SETUP) }
            )
            OptionRow(R.drawable.ic_play_arrow_fill, "Ring a 10-second test", "The real screen and sound, a few seconds from now", onClick = {
                shortTest(context, AlarmScheduler.nextUp()?.first)
                notices.show("Lock your phone now. It rings in 6 seconds.", R.drawable.ic_lock_fill)
            })
            OptionRow(
                R.drawable.ic_menu_book, "My own paragraphs",
                when {
                    passages.isEmpty() -> "Turn your notes into the typing mission"
                    AlarmStore.useCustomPassages -> "${passages.size} saved, used for typing"
                    else -> "${passages.size} saved, not used now"
                },
                onClick = { app.open(Screen.PASSAGES) }
            )
            if (history.isNotEmpty()) OptionRow(
                R.drawable.ic_history, "Clear my mornings", "Your calendar and your streak",
                onClick = { panel = SettingsPanel.CLEAR }
            )
            OptionRow(R.drawable.ic_gavel, "Licences", "Fonts, icons and parts made by others", onClick = { app.open(Screen.LICENCES) })
            Spacer(Modifier.height(22.dp))
            val version = remember {
                runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
            }
            Text("Arise $version", style = Type.of(14.0, 600, 1.3), color = Hue.Snow70)
            Spacer(Modifier.height(3.dp))
            Text(
                "Works without the internet. The app has no permission to go online, so your alarms, your photo and the codes you scan stay on this phone.",
                style = Type.Small, color = Hue.Snow50
            )
            Spacer(Modifier.height(30.dp + page.bottom))
        }
        TopFade({ scene.ground }, scroll)
        Box(Modifier.padding(start = 14.dp, top = 40.dp + page.top)) {
            IconButton(R.drawable.ic_arrow_back, "Back", Hue.Snow) { app.back() }
        }

        Sheet(
            panel,
            title = {
                when (it) {
                    SettingsPanel.CITY -> "Where do you wake up?"
                    SettingsPanel.NAME -> "What should it call you?"
                    SettingsPanel.CLEAR -> "Clear your mornings?"
                }
            },
            sub = {
                when (it) {
                    SettingsPanel.CITY -> "Only used to work out the sunrise. Arise never asks for your location."
                    SettingsPanel.NAME -> null
                    SettingsPanel.CLEAR -> "The calendar and the streak start again from nothing. Your alarms stay."
                }
            },
            onClose = { panel = null }
        ) {
            when (it) {
                SettingsPanel.CITY -> Cities { panel = null }
                SettingsPanel.NAME -> {
                    val focus = remember { FocusRequester() }
                    LaunchedEffect(Unit) { delay(260); runCatching { focus.requestFocus() } }
                    Field(
                        name, "Your first name", Modifier.focusRequester(focus),
                        keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                        actions = KeyboardActions(onDone = { panel = null })
                    ) { typed -> name = typed.take(24); AlarmStore.userName = name }
                    Spacer(Modifier.height(20.dp))
                    BigButton("Done") { panel = null }
                }
                SettingsPanel.CLEAR -> {
                    BigButton("Clear them", tint = Tint.ROSE) { AlarmStore.clearHistory(); panel = null }
                    Spacer(Modifier.height(10.dp))
                    BigButton("Keep them", tint = Tint.SOFT) { panel = null }
                }
            }
        }
    }
}

@Composable
private fun Cities(onChosen: () -> Unit) {
    val place by AlarmStore.place.collectAsState()
    var query by remember { mutableStateOf("") }
    Field(query, "Search a city", leading = R.drawable.ic_search, keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done)) { query = it.take(30) }
    Spacer(Modifier.height(8.dp))
    val found = remember(query, place) {
        val all = Places.search(query)
        if (query.isBlank()) listOf(place) + all.filter { it != place } else all
    }
    if (found.isEmpty()) Text(
        "Not in the list yet. The nearest big city gives the same sunrise within a few minutes.",
        Modifier.padding(vertical = 14.dp), style = Type.Body, color = Hue.Snow70
    )
    found.forEach { city ->
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).tap(city.name, Role.RadioButton, dip = .985f) {
                AlarmStore.setPlace(city)
                onChosen()
            },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Mark(city == place)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(city.name, style = Type.Row, color = Hue.Snow)
                Text(city.region, style = Type.Small, color = Hue.Snow50, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
