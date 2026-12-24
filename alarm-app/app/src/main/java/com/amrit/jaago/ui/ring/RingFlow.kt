package com.amrit.jaago.ui.ring

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AlarmService
import com.amrit.jaago.body.rememberSenses
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.DayTargets
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.SystemBars
import com.amrit.jaago.ui.WakeStats
import com.amrit.jaago.ui.home.TargetList
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.OneLine
import com.amrit.jaago.ui.kit.Page
import com.amrit.jaago.ui.kit.ProgressTrail
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Step
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.TrailNode
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.rememberIs24
import com.amrit.jaago.ui.kit.rememberNow
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.Scene
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Stage
import com.amrit.jaago.ui.scene.activeDawn
import com.amrit.jaago.ui.scene.inkColour
import kotlinx.coroutines.delay

/** How long a mission may lie untouched before the full noise is back. */
private const val THINKING_MS = 25_000L

/** The same while you are up: walking to the washbasin, or counting squats. */
private const val WALKING_MS = 75_000L

private const val STILL_UP_SECONDS = 100
private const val STILL_UP_DELAY_MS = 5 * 60_000L

/** What is on screen: the phase, and in the missions also which one. */
private data class Spot(val phase: Phase, val step: Int, val mission: ChallengeSpec?)

/**
 * From the first noise to the quiet morning. It starts in the dark; every mission
 * done brings more light, and when it goes quiet the sun is up.
 */
@Composable
fun RingFlow(onFinished: () -> Unit) {
    val context = LocalContext.current
    val senses = rememberSenses()
    val pretendPull = LocalPretend.current.pull
    val page = LocalPage.current
    val still = LocalStill.current
    val focus = LocalFocusManager.current
    val is24 = rememberIs24()
    val now by rememberNow()
    val leave by rememberUpdatedState(onFinished)
    val ringing by AlarmService.ringing.collectAsState()
    var session by remember { mutableStateOf(ringing?.let { RingSession.of(context, it, senses) }) }

    LaunchedEffect(ringing) {
        val r = ringing
        val s = session
        when {
            r != null -> session = RingSession.of(context, r, senses)
            s == null -> { delay(4000); leave() }
            s.phase == Phase.LANDING || s.phase == Phase.MISSIONS ->
                // It went quiet by itself: a test that ran out, or nobody got up.
                if (s.ringing.isTest) s.phase = Phase.TESTED else leave()
        }
    }

    val s = session
    val clock = Say.clock(now, is24)
    var pull by remember(s) { mutableFloatStateOf(pretendPull) }
    var top by remember { mutableFloatStateOf(362f) }
    val written by AlarmStore.targets.collectAsState()
    val today = written?.takeIf { it.isFresh(now) }
    val stage = stageOf(s, page, clock, pull, top, is24, now, today)
    activeDawn = s?.alarm?.dawn ?: AlarmStore.dawn.value
    val scene = remember { SceneState(stage, still) }
    LaunchedEffect(stage) { scene.moveTo(stage) }

    val mission = if (s?.phase == Phase.MISSIONS) s.mission else null
    val scanning = mission.fillsScreen
    SystemBars(dark = scene.darkInk && !scanning)
    BackHandler { if (s == null || s.phase == Phase.MORNING || s.phase == Phase.STILL_UP || s.phase == Phase.TESTED) leave() }
    LaunchedEffect(s?.phase) {
        val ses = s ?: return@LaunchedEffect
        if (ses.phase == Phase.MORNING && ses.alarm.stillUpCheck && !still) {
            delay(STILL_UP_DELAY_MS)
            if (ses.phase == Phase.MORNING) ses.phase = Phase.STILL_UP
        }
    }

    // Quieter while somebody works on it, at full noise again when they stop.
    var touched by remember(s) { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var loud by remember(s) { mutableStateOf(true) }
    val touch: () -> Unit = {
        touched = SystemClock.elapsedRealtime()
        if (loud && s?.phase == Phase.MISSIONS) { loud = false; AlarmService.setDucked(context, true) }
    }
    LaunchedEffect(s, mission) {
        if (mission == null) return@LaunchedEffect
        touch()
        while (!still) {
            delay(500)
            val idle = SystemClock.elapsedRealtime() - touched
            if (!loud && idle > (if (mission.needsWalking) WALKING_MS else THINKING_MS)) {
                loud = true
                AlarmService.setDucked(context, false)
            }
        }
    }
    WatchLight(s, senses)
    // The phone's own buzzing would be counted as steps.
    val counting = mission?.usesMotion == true
    LaunchedEffect(s, counting) { if (s != null && s.phase == Phase.MISSIONS) AlarmService.setStill(context, counting) }

    fun quiet() {
        focus.clearFocus()
        AlarmService.dismiss(context)
        s?.phase = if (s?.ringing?.isTest == true) Phase.TESTED else Phase.MORNING
    }

    Box(Modifier.fillMaxSize()) {
        Scene(scene)
        if (s == null) return@Box

        val side = with(LocalDensity.current) { 46.dp.roundToPx() }
        AnimatedContent(
            targetState = Spot(s.phase, if (s.phase == Phase.MISSIONS) s.step else 0, mission),
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                when {
                    still -> EnterTransition.None togetherWith ExitTransition.None
                    // The next mission comes from the right, like the next stop on the road.
                    initialState.phase == Phase.MISSIONS && targetState.phase == Phase.MISSIONS ->
                        (fadeIn(tween(300, 90)) + slideInHorizontally(tween(420, easing = SceneState.Glide)) { side }) togetherWith
                            (fadeOut(tween(150)) + slideOutHorizontally(tween(220)) { -side / 2 })
                    else -> (fadeIn(tween(420, 160)) + slideInVertically(tween(620, easing = SceneState.Glide)) { side }) togetherWith fadeOut(tween(170))
                }
            },
            label = "ring"
        ) { spot ->
            Box(Modifier.fillMaxSize()) {
                when (spot.phase) {
                    Phase.LANDING -> Landing(s, pull, now, page) {
                        AlarmService.snooze(context)
                        s.phase = Phase.SNOOZED
                    }
                    Phase.MISSIONS -> spot.mission?.let {
                        MissionStep(it, s, loud, real = true, touch, onTop = { y -> top = y }) { if (s.next()) quiet() }
                    }
                    Phase.MORNING -> GoodMorning(s, scene, now, is24, page, today) { leave() }
                    Phase.STILL_UP -> StillUp(s, page,
                        onYes = { leave() },
                        onTimeout = { AlarmService.reRaise(context, s.alarm); leave() }
                    )
                    Phase.SNOOZED -> Snoozed(s, now, is24, page) { leave() }
                    Phase.TESTED -> Tested(scene, page, "This is how it will wake you.") { leave() }
                }
            }
        }

        AnimatedVisibility(
            s.phase == Phase.MISSIONS,
            enter = EnterTransition.None, exit = if (still) ExitTransition.None else fadeOut(tween(170)), label = "trail"
        ) {
            // A bright sky behind it turns the road dark; over the camera it stays light.
            val road by animateColorAsState(if (scanning) Hue.Snow else scene.inkColour(), label = "road")
            ProgressTrail(
                s.missions.mapIndexed { i, m ->
                    TrailNode(Say.icon(m), Say.name(m), if (i < s.step) Step.DONE else if (i == s.step) Step.NOW else Step.AHEAD)
                } + TrailNode(R.drawable.ic_light_mode_fill, "Awake", Step.SUN),
                Modifier.padding(start = 24.dp, end = 24.dp, top = 52.dp + page.top), road
            )
        }

        var sun by remember(s) { mutableStateOf(s.phase == Phase.LANDING) }
        if (sun) {
            val rest = sunRest(s, page)
            SunPull(
                rest = rest, reach = page.height.value * .4125f,
                // On to the end of the road, or straight into the sky.
                goal = if (s.missions.isEmpty()) Offset(188f, 292f) else Offset(319f, 69f + page.top.value),
                goalSize = if (s.missions.isEmpty()) 34f else 17f,
                fades = s.missions.isEmpty(),
                words = if (s.missions.isEmpty()) "Pull the sun up to stop the alarm" else "Pull the sun up to start your missions",
                onPull = { pull = it },
                onUp = { if (s.missions.isEmpty()) quiet() else s.phase = Phase.MISSIONS },
                onGone = { sun = false }
            )
        }
        // Somebody pressed snooze in the notification, or it ended while the sun was in the hand.
        LaunchedEffect(s.phase) {
            if (s.phase == Phase.SNOOZED) sun = false
            if (s.phase == Phase.TESTED) { delay(700); sun = false }
        }
    }
}

/** Where the sun waits: above its words and the snooze button, a little lower without one. */
private fun sunRest(s: RingSession, page: Page): Float =
    page.height.value - (page.bottom.value - 24f) - if (s.ringing.canSnooze || s.ringing.isTest) 202f else 168f

private fun stageOf(
    s: RingSession?, page: Page, clock: String, pull: Float, top: Float, is24: Boolean, now: Long, today: DayTargets?
): Stage {
    val h = page.height.value
    val short = (800f - h).coerceIn(0f, 180f)
    val ring = Look.Ring.raised(short * .55f)
    val photo = s?.photo
    return when (s?.phase) {
        null, Phase.LANDING -> Stage(Light.FIRST + pull, clock, ring, quick = true, photo = photo)
        Phase.MISSIONS -> missionStage(s, page, clock, top)
        Phase.MORNING -> Stage(Light.MORNING, clock, morningLook(page).lifted((today?.list?.size ?: 0) * 27f), photo = photo)
        Phase.STILL_UP -> Stage(Light.MORNING * .7f, clock, morningLook(page), photo = photo)
        Phase.SNOOZED -> Stage(.45f, Say.clock(now + s.alarm.snoozeMinutes * 60_000L, is24), ring, kind = "next", photo = photo)
        Phase.TESTED -> testedStage(s, page, clock)
    }
}

/** Below a tall status bar the greeting stands lower, and so does the time under it. */
private fun morningLook(page: Page): Look =
    Look.Morning.lifted(800f - page.height.value).let { it.copy(top = it.top + page.top.value, landShift = page.top.value) }

internal fun testedStage(s: RingSession, page: Page, clock: String): Stage = Stage(3.4f, clock, morningLook(page), photo = s.photo)

// -------------------------------------------------------------------- landing

@Composable
private fun BoxScope.Landing(s: RingSession, pull: Float, now: Long, page: Page, onSnooze: () -> Unit) {
    val calm by animateFloatAsState((1f - pull * 2.4f).coerceIn(0f, 1f), label = "calm")
    val rest = sunRest(s, page)
    Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 45.dp + page.top)) {
        Text("उत्तिष्ठत जाग्रत", style = Type.Sanskrit, color = Hue.Snow, maxLines = 1)
        val named = s.alarm.label.isNotBlank() && !s.ringing.isTest
        // The numerals of a short phone leave room for one line only.
        val short = page.height < 700.dp
        if (!named || !short) Text("Arise, awake. It’s ${Say.weekday(now)}.", style = Type.of(16.0, 520, 1.3), color = Hue.Snow70)
        if (named) {
            if (!short) Spacer(Modifier.height(4.dp))
            Text(s.alarm.label, style = Type.of(16.0, 640, 1.3), color = Hue.Snow, maxLines = if (short) 1 else 2, overflow = TextOverflow.Ellipsis)
        }
    }
    Text(
        "Pull the sun up",
        Modifier.fillMaxWidth().offset(y = (rest + 54f).dp).graphicsLayer { alpha = calm },
        style = Type.of(22.0, 640, 1.2, -.02, align = TextAlign.Center), color = Hue.Snow
    )
    val bottom = page.bottom + 12.dp
    if (s.ringing.isTest) Text(
        "This is a test. It stops by itself.",
        Modifier.align(Alignment.BottomCenter).padding(bottom = bottom + 18.dp).graphicsLayer { alpha = calm },
        style = Type.of(16.0, 560, 1.3), color = Hue.Snow70
    ) else if (s.ringing.canSnooze) Row(
        Modifier.align(Alignment.BottomCenter).padding(start = 20.dp, end = 20.dp, bottom = bottom).fillMaxWidth().height(58.dp)
            .graphicsLayer { alpha = calm }
            .tap("Snooze", enabled = pull < .3f, onClick = onSnooze)
            .background(Hue.Bar.copy(alpha = .86f), RoundedCornerShape(29.dp)),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Sym(R.drawable.ic_snooze, 24.dp, Hue.Snow)
        Spacer(Modifier.width(9.dp))
        Text("Snooze ${s.alarm.snoozeMinutes} min", style = Type.of(16.5, 600, 1.2), color = Hue.Snow)
        Spacer(Modifier.width(9.dp))
        Text("+1 question", style = Type.of(16.5, 500, 1.2), color = Hue.Snow50)
    }
}

// --------------------------------------------------------------- good morning

@Composable
private fun BoxScope.GoodMorning(
    s: RingSession, scene: SceneState, now: Long, is24: Boolean, page: Page, today: DayTargets?, onDone: () -> Unit
) {
    val still = LocalStill.current
    val history by AlarmStore.history.collectAsState()
    val place by AlarmStore.place.collectAsState()
    val wake by AlarmService.lastWake.collectAsState()
    val done by rememberUpdatedState(onDone)
    LaunchedEffect(Unit) { if (!still) { delay(60_000); done() } }

    val minute = Say.minuteOf(now)
    val sun = remember(now / 3_600_000L, place) { SunTimes.at(now, place) }
    val ink by animateColorAsState(scene.inkColour(), label = "ink")
    val before = sun.sunrise - minute
    val bedtime = AlarmStore.bedtime
    val sleptMinutes = if (bedtime > 0) ((now - bedtime) / 60_000).toInt().coerceIn(0, 720) else 0
    Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 52.dp + page.top)) {
        OneLine(Say.greeting(minute, AlarmStore.userName), Type.Title, ink)
        Spacer(Modifier.height(3.dp))
        Text(
            if (before in 1..180) "Up ${Say.minutes(before)} before the sun" else Say.date(now),
            style = Type.of(16.0, 560, 1.3), color = ink.copy(alpha = .78f)
        )
    }
    Column(Modifier.align(Alignment.BottomCenter).padding(start = 20.dp, end = 20.dp, bottom = page.bottom + 6.dp)) {
        val streak = remember(history) { WakeStats.streak(history, now) }
        val seconds = wake?.takeIf { it.atMillis == s.ringing.since }?.secondsToGetUp
        if (today == null || page.height >= 700.dp) Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (sleptMinutes > 0) Stat(Say.hours(sleptMinutes), "slept")
            else if (seconds != null) Stat(Say.took(seconds), "to get up")
            if (streak > 0) Stat("$streak", if (streak == 1) "morning in a row" else "mornings in a row")
            Stat(Say.clock(sun.sunrise, is24), "sunrise")
        }
        if (sleptMinutes > 0) {
            LaunchedEffect(sleptMinutes) { AlarmStore.logSleep(now, sleptMinutes) }
        }
        Spacer(Modifier.height(26.dp))
        if (today != null) {
            Text("Today, as you planned last night", Modifier.padding(horizontal = 4.dp), style = Type.Section, color = Hue.Snow)
            Spacer(Modifier.height(3.dp))
            TargetList(today, Modifier.padding(horizontal = 4.dp))
            if (today.totalMinutes > 0) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "${Say.hours(today.totalMinutes)} of work planned",
                    Modifier.padding(horizontal = 4.dp), style = Type.Small, color = Hue.Snow50
                )
            }
            Spacer(Modifier.height(14.dp))
        }
        BigButton("Start first session", onClick = onDone)
    }
}

@Composable
private fun Stat(big: String, small: String) {
    Column {
        Text(big, style = Type.of(30.0, 660, 1.1, -.03), color = Hue.Snow, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(small, style = Type.of(14.0, 500, 1.25), color = Hue.Snow70, maxLines = 1)
    }
}

// ------------------------------------------------------------ still up check

@Composable
private fun BoxScope.StillUp(s: RingSession, page: Page, onYes: () -> Unit, onTimeout: () -> Unit) {
    val still = LocalStill.current
    val yes by rememberUpdatedState(onYes)
    val timeout by rememberUpdatedState(onTimeout)
    var left by remember { mutableIntStateOf(STILL_UP_SECONDS) }
    LaunchedEffect(Unit) {
        if (still) return@LaunchedEffect
        while (left > 0) { delay(1000); left-- }
        timeout()
    }
    val sweep by animateFloatAsState(left.toFloat() / STILL_UP_SECONDS, tween(1000), label = "sweep")
    Column(
        Modifier.align(Alignment.Center).padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Still up?", style = Type.Title, color = Hue.Snow, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text("Tap to stay awake, or the alarm rings again.", style = Type.of(16.0, 500, 1.35, align = TextAlign.Center), color = Hue.Snow70)
        Spacer(Modifier.height(32.dp))
        Box(contentAlignment = Alignment.Center) {
            androidx.compose.foundation.Canvas(Modifier.size(140.dp)) {
                drawArc(Hue.High, -90f, 360f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(8.dp.toPx()))
                drawArc(Hue.Sun, -90f, sweep * 360f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(8.dp.toPx()))
            }
            Text("$left", style = Type.of(42.0, 660, 1.1), color = Hue.Snow)
        }
        Spacer(Modifier.height(32.dp))
        BigButton("I am up", onClick = yes)
    }
}

// ------------------------------------------------------------- the other ends

@Composable
private fun BoxScope.Snoozed(s: RingSession, now: Long, is24: Boolean, page: Page, onDone: () -> Unit) {
    val still = LocalStill.current
    val done by rememberUpdatedState(onDone)
    LaunchedEffect(Unit) { if (!still) { delay(3200); done() } }
    Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 52.dp + page.top)) {
        Text("Sleep till ${Say.clock(now + s.alarm.snoozeMinutes * 60_000L, is24)}", style = Type.Title, color = Hue.Snow)
    }
    Text(
        if (s.ringing.snoozesUsed + 1 >= s.alarm.maxSnoozes) "That was the last snooze.\nOne question more when it rings."
        else "One question more when it rings.",
        Modifier.align(Alignment.BottomCenter).padding(start = 24.dp, end = 24.dp, bottom = page.bottom + 58.dp).fillMaxWidth(),
        style = Type.of(18.0, 560, 1.35, align = TextAlign.Center), color = Hue.Snow70
    )
}

@Composable
internal fun BoxScope.Tested(scene: SceneState, page: Page, words: String, onDone: () -> Unit) {
    val still = LocalStill.current
    val done by rememberUpdatedState(onDone)
    LaunchedEffect(Unit) { if (!still) { delay(9000); done() } }
    val ink by animateColorAsState(scene.inkColour(), label = "ink")
    Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 52.dp + page.top)) {
        Text("It works", style = Type.Title, color = ink)
        Spacer(Modifier.height(3.dp))
        Text(words, style = Type.of(16.0, 560, 1.3), color = ink.copy(alpha = .78f))
    }
    BigButton("Good", Modifier.align(Alignment.BottomCenter).padding(start = 20.dp, end = 20.dp, bottom = page.bottom + 6.dp), onClick = onDone)
}
