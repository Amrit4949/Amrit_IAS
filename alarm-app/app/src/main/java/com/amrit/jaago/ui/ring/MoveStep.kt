package com.amrit.jaago.ui.ring

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import com.amrit.jaago.R
import com.amrit.jaago.body.Counter
import com.amrit.jaago.body.ShakeCounter
import com.amrit.jaago.body.SquatCounter
import com.amrit.jaago.body.StepCounter
import com.amrit.jaago.body.rememberSenses
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.delay

/** Seconds without anything to count before another mission is offered. */
private const val NOTHING_FELT = 25

/** Steps, shakes or squats. The phone counts each one by the push it feels. */
@Composable
internal fun MoveStep(spec: ChallengeSpec, s: RingSession, loud: Boolean, onTouch: () -> Unit, onSolved: () -> Unit) {
    val view = LocalView.current
    val still = LocalStill.current
    val senses = rememberSenses()
    val doing = remember { s.doing }
    val goal = when (spec) {
        is ChallengeSpec.Steps -> spec.count
        is ChallengeSpec.Shake -> spec.count
        is ChallengeSpec.Squats -> spec.count
        else -> 1
    }
    val counter: Counter = remember {
        when (spec) {
            is ChallengeSpec.Steps -> StepCounter()
            is ChallengeSpec.Shake -> ShakeCounter()
            else -> SquatCounter()
        }
    }
    var waited by remember { mutableIntStateOf(0) }
    val done = doing.counted >= goal

    LaunchedEffect(Unit) {
        senses.motion().collect {
            val more = counter.feel(it)
            if (more > 0 && doing.counted < goal) {
                doing.counted = minOf(goal, doing.counted + more)
                doing.progress = doing.counted / goal.toFloat()
                waited = 0
                onTouch()
                // A knock for every squat and step, so nobody has to look at the screen.
                if (spec !is ChallengeSpec.Shake) Buzz.tick(view)
            }
        }
    }
    LaunchedEffect(Unit) { while (!still) { delay(1000); waited++ } }
    LaunchedEffect(done) { if (done && !still) { Buzz.yes(view); delay(1100); onSolved() } }

    GaugePage(
        share = doing.counted / goal.toFloat(),
        big = doing.counted.toString(),
        small = "of $goal " + when (spec) {
            is ChallengeSpec.Steps -> "steps"
            is ChallengeSpec.Shake -> "shakes"
            else -> "squats"
        },
        done = done,
        title = when {
            done -> "You are up"
            spec is ChallengeSpec.Steps -> "Walk $goal steps"
            spec is ChallengeSpec.Shake -> "Shake the phone"
            else -> "Do $goal squats"
        },
        sub = when {
            done -> "That is what this was for."
            loud -> "Loud again. Go on and it gets quieter."
            spec is ChallengeSpec.Steps -> "Take the phone with you.\nIt begins to count at the fourth step."
            spec is ChallengeSpec.Shake -> "Hard, there and back.\nHold on tight."
            else -> "Hold the phone in front of you with both hands.\nGo down, then push yourself up."
        },
        alert = loud && !done
    ) {
        if (!done && waited >= NOTHING_FELT) FootBar(R.drawable.ic_calculate, "It does not count? Solve maths") {
            onTouch()
            s.swap(ChallengeSpec.Maths(MathDifficulty.HARD, 5))
        }
    }
}
