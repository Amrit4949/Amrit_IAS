package com.amrit.jaago.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.GentleSound
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.SoundProfile
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.edit.EditPage
import com.amrit.jaago.ui.edit.MissionsPage
import com.amrit.jaago.ui.edit.ScanPage
import com.amrit.jaago.ui.edit.Setup
import com.amrit.jaago.ui.edit.SpotPage
import com.amrit.jaago.ui.edit.TryPage
import com.amrit.jaago.ui.home.BedsideClock
import com.amrit.jaago.ui.home.HomePage
import com.amrit.jaago.ui.home.SleepPage
import com.amrit.jaago.ui.home.homeStage
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.NoticeHost
import com.amrit.jaago.ui.kit.Notices
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.rememberIs24
import com.amrit.jaago.ui.mornings.DawnsPage
import com.amrit.jaago.ui.mornings.MorningsPage
import com.amrit.jaago.ui.ready.ReadyPage
import com.amrit.jaago.ui.ready.SetupPage
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.Scene
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Stage
import com.amrit.jaago.ui.scene.activeDawn
import com.amrit.jaago.ui.settings.LicencesPage
import com.amrit.jaago.ui.settings.PassagesPage
import com.amrit.jaago.ui.settings.SettingsPage

enum class Screen { SETUP, HOME, MORNINGS, SLEEP, BEDSIDE, EDIT, MISSIONS, SCAN, SPOT, TRY, READY, SETTINGS, PASSAGES, LICENCES, DAWNS }

/** Where the user is, and the alarm being worked on. */
@Stable
class AppState(vararg start: Screen) {

    private val stack = mutableStateListOf(*start)

    val screen: Screen get() = stack.last()
    val canGoBack: Boolean get() = stack.size > 1
    val notices = Notices()

    /** The alarm on the Set page. It lives here so that a trip to the scanner keeps it. */
    var draft by mutableStateOf<Alarm?>(null)
    var original: Alarm? = null
        private set
    var isNew by mutableStateOf(false)
        private set

    /** The mission whose sheet is open. It is still open after a rehearsal. */
    var setup by mutableStateOf<Setup?>(null)

    /** The mission that is being tried out. */
    var trial: ChallengeSpec? = null

    /** Which mission a scan or a new picture replaces; null adds a new one. */
    var scanSlot: Int? = null

    fun open(screen: Screen) {
        if (stack.last() != screen) stack.add(screen)
    }

    fun back() {
        if (stack.size > 1) stack.removeAt(stack.lastIndex)
    }

    fun tab(screen: Screen) {
        if (stack.size == 1 && stack[0] == screen) return
        stack.clear()
        stack.add(screen)
    }

    fun edit(alarm: Alarm, isNew: Boolean) {
        draft = alarm
        original = alarm
        this.isNew = isNew
        setup = null
        open(Screen.EDIT)
    }

    /** A new alarm starts out like the last one that was saved. */
    fun newAlarm() {
        val t = AlarmStore.template()
        edit(
            Alarm(
                id = AlarmStore.newId(),
                hour = 5,
                minute = 30,
                days = t?.days ?: Alarm.WEEKDAYS,
                sound = t?.sound ?: SoundProfile.SCREECH,
                vibrate = t?.vibrate ?: true,
                volumePercent = t?.volumePercent ?: 100,
                extraLoud = t?.extraLoud ?: true,
                snoozeMinutes = t?.snoozeMinutes ?: 0,
                maxSnoozes = t?.maxSnoozes ?: 1,
                autoSilenceMinutes = t?.autoSilenceMinutes ?: 15,
                strictTyping = t?.strictTyping ?: false,
                rampSeconds = t?.rampSeconds ?: 0,
                wallpaper = t?.wallpaper ?: "auto",
                challenges = t?.challenges ?: listOf(ChallengeSpec.Maths(MathDifficulty.MEDIUM, 3)),
                gentleFirst = t?.gentleFirst ?: false,
                gentleSound = t?.gentleSound ?: GentleSound.BELLS,
                speakTime = t?.speakTime ?: false,
                flashTorch = t?.flashTorch ?: false,
                speakerOnly = t?.speakerOnly ?: true,
                stillUpCheck = t?.stillUpCheck ?: false
            ),
            isNew = true
        )
    }
}

/** The app: one landscape that never leaves, and the pages that come and go above it. */
@Composable
fun App(app: AppState) {
    val context = LocalContext.current
    val page = LocalPage.current
    val still = LocalStill.current
    val is24 = rememberIs24()
    activeDawn = AlarmStore.dawn.value
    val scene = remember { SceneState(firstStage(app.screen, is24), still) }
    SystemBars(dark = scene.darkInk && app.screen in SKY_PAGES)
    BackHandler(enabled = app.canGoBack) { app.back() }

    CompositionLocalProvider(LocalNotices provides app.notices) {
        Box(Modifier.fillMaxSize()) {
            Scene(scene)
            val rise = with(LocalDensity.current) { 26.dp.roundToPx() }
            AnimatedContent(
                targetState = app.screen,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    if (still) EnterTransition.None togetherWith ExitTransition.None
                    else (fadeIn(tween(260, 60)) + slideInVertically(tween(440, easing = SceneState.Glide)) { rise }) togetherWith
                        fadeOut(tween(130))
                },
                label = "page"
            ) { screen ->
                val active = screen == app.screen
                Box(Modifier.fillMaxSize()) {
                    when (screen) {
                        Screen.SETUP -> SetupPage(app, scene, active)
                        Screen.HOME -> HomePage(app, scene, active)
                        Screen.MORNINGS -> MorningsPage(app, scene, active)
                        Screen.SLEEP -> SleepPage(app, scene, active)
                        Screen.BEDSIDE -> BedsideClock(app)
                        Screen.EDIT -> EditPage(app, scene, active)
                        Screen.MISSIONS -> MissionsPage(app)
                        Screen.SCAN -> ScanPage(app)
                        Screen.SPOT -> SpotPage(app)
                        Screen.TRY -> TryPage(app, scene, active)
                        Screen.READY -> ReadyPage(app, scene, active)
                        Screen.SETTINGS -> SettingsPage(app, scene, active)
                        Screen.PASSAGES -> PassagesPage(app)
                        Screen.LICENCES -> LicencesPage(app)
                        Screen.DAWNS -> DawnsPage(app, scene, active)
                    }
                }
            }
            NoticeHost(app.notices, page.bottom + 78.dp)
        }
    }
    LaunchedEffect(Unit) { AlarmStore.init(context) }
}

/** Pages whose top is open sky, where the status bar has to follow the light. */
private val SKY_PAGES = setOf(Screen.HOME, Screen.EDIT, Screen.MORNINGS, Screen.SLEEP, Screen.TRY)

private fun firstStage(screen: Screen, is24: Boolean): Stage {
    val now = Now.millis()
    return when (screen) {
        Screen.READY, Screen.SETTINGS, Screen.SETUP -> Stage(
            Light.at(Say.minuteOf(now), SunTimes.at(now, AlarmStore.place.value)), Say.clock(now, is24), Look.Ready
        )
        else -> homeStage(now, is24)
    }
}
