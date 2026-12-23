package com.amrit.jaago.ui.ring

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalFocusManager
import com.amrit.jaago.body.Senses
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.sky.Light
import com.amrit.jaago.ui.kit.Page
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.Stage

/**
 * The screen of one mission, in a real morning or in a rehearsal. A rehearsal is not
 * [real]: it writes nothing down. [onTop] tells where the text of the mission begins,
 * so that the mountains can make room for it.
 */
@Composable
internal fun MissionStep(
    mission: ChallengeSpec,
    s: RingSession,
    loud: Boolean,
    real: Boolean,
    onTouch: () -> Unit,
    onTop: (Float) -> Unit,
    onSolved: () -> Unit
) {
    val focus = LocalFocusManager.current
    val typed = { focus.clearFocus(); onSolved() }
    val sums = { focus.clearFocus(); s.swap(ChallengeSpec.Maths(MathDifficulty.HARD, 4)) }
    when (mission) {
        is ChallengeSpec.Light -> LightStep(mission, s, loud, real, onTouch, onSolved)
        is ChallengeSpec.Barcode -> ScanStep(mission, s, loud, onTouch, onSolved)
        is ChallengeSpec.PhotoSpot -> SpotStep(mission, s, loud, onTouch, onSolved)
        is ChallengeSpec.Maths -> MathsStep(mission, loud, onTouch, onTop, onSolved)
        is ChallengeSpec.Typing -> TypeStep(mission, s.alarm.strictTyping, loud, onTouch, sums, typed)
        is ChallengeSpec.Quiz -> QuizStep(mission, loud, learn = real, onTouch, onTop, onSolved)
        is ChallengeSpec.Memory -> MemoryStep(mission, loud, onTouch, onTop, onSolved)
        is ChallengeSpec.Targets -> TargetsStep(mission, loud, keep = real, onTouch, sums, typed)
        is ChallengeSpec.Steps, is ChallengeSpec.Shake, is ChallengeSpec.Squats -> MoveStep(mission, s, loud, onTouch, onSolved)
        is ChallengeSpec.FindIt -> FindStep(mission, s, loud, onTouch, onSolved)
    }
}

/** The whole screen is the camera. */
internal val ChallengeSpec?.fillsScreen: Boolean get() = this is ChallengeSpec.Barcode

/** Somebody has to get up and walk for it, so it may take a while before anything happens. */
internal val ChallengeSpec?.needsWalking: Boolean
    get() = this != null && (usesCamera || usesMotion || this is ChallengeSpec.Light)

/** The room's light is read from the first ring on, so that the mission knows how dark it was. */
@Composable
internal fun WatchLight(s: RingSession?, senses: Senses) {
    val wanted = s != null && (s.phase == Phase.LANDING || s.phase == Phase.MISSIONS) && s.missions.any { it is ChallengeSpec.Light }
    LaunchedEffect(s, senses, wanted) { if (wanted) senses.light().collect { s?.seeLight(it) } }
}

/** The landscape behind the current mission. [top] is where its text begins, in units. */
internal fun missionStage(s: RingSession, page: Page, clock: String, top: Float): Stage {
    val h = page.height.value
    val size = s.missions.size.coerceAtLeast(1).toFloat()
    val light = Light.CIVIL + s.step / size
    // The trail stands lower below a tall status bar, and the time needs to follow it.
    fun Look.below(): Look = copy(this.top + page.top.value * .5f)
    return when (s.mission) {
        // Above the keyboard of a short phone there is no room left for the time.
        is ChallengeSpec.Typing ->
            Stage(light, clock, Look.Typing.lifted(300f - typingTop(h)).let { if (h < 700f) it.copy(risen = 0f) else it }.below(), photo = s.photo)
        // The sky grows brighter with everything that is felt.
        is ChallengeSpec.Light, is ChallengeSpec.Steps, is ChallengeSpec.Shake, is ChallengeSpec.Squats -> {
            val from = if (s.step == 0) Light.FIRST else light
            val to = Light.CIVIL + (s.step + 1) / size
            Stage(from + (to - from) * s.doing.progress, clock, Look.Sun.lifted((800f - h) * .6f), photo = s.photo)
        }
        is ChallengeSpec.PhotoSpot, is ChallengeSpec.FindIt, is ChallengeSpec.Targets -> Stage(light, clock, Look.Dim, photo = s.photo)
        else -> Stage(light, clock, Look.Mission.lifted((362f - top).coerceIn(-80f, 190f)).below(), photo = s.photo)
    }
}
