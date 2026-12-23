package com.amrit.jaago.ui.ring

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import com.amrit.jaago.R
import com.amrit.jaago.body.rememberSenses
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** A car passing the window is not a lamp: it has to stay bright for this long. */
private const val STEADY_MS = 800L

/** Reach the switch. The phone feels the room get brighter and fills a sun with it. */
@Composable
internal fun LightStep(
    spec: ChallengeSpec.Light, s: RingSession, loud: Boolean, real: Boolean, onTouch: () -> Unit, onSolved: () -> Unit
) {
    val view = LocalView.current
    val still = LocalStill.current
    val senses = rememberSenses()
    val doing = remember { s.doing }
    val lux = s.lux ?: 0f
    var done by remember { mutableStateOf(false) }
    // It has not been dark for a moment since the alarm began, so there is no switch to reach.
    val bright = !done && s.lux != null && s.darkest >= spec.lux
    val enough = !bright && lux >= spec.lux
    val share = if (done) 1f else if (bright) 0f else (lux / spec.lux).coerceIn(0f, 1f)

    LaunchedEffect(share) { doing.progress = share }
    LaunchedEffect(enough) { if (enough) { delay(STEADY_MS); done = true } }
    LaunchedEffect(done) { if (done) { onTouch(); Buzz.yes(view); if (!still) { delay(1100); onSolved() } } }
    LaunchedEffect(bright) { if (bright && real && !still) { delay(3200); s.swap(s.moveInstead(senses)) } }

    // The lamp is on, but too weak from here.
    val weak = !done && !bright && !enough && lux >= spec.lux * .5f
    var nearer by remember { mutableStateOf(false) }
    LaunchedEffect(weak) { if (weak) delay(2000); nearer = weak }

    val instead = s.moveInstead(senses) is ChallengeSpec.Squats
    GaugePage(
        share = share,
        big = minOf(lux.roundToInt(), if (bright) 999 else spec.lux).toString(),
        small = if (bright) "lux" else "of ${spec.lux} lux",
        done = done,
        title = if (done) "The light is on" else if (bright) "It is bright already" else "Switch on the light",
        sub = when {
            done -> "Good. You are out of bed."
            bright && !real -> "To try it, switch the light off\nand then on again."
            bright -> if (instead) "Then get up another way: 20 squats." else "Then solve something instead."
            nearer -> "Nearly. Hold the phone\ncloser to the lamp."
            loud -> "Loud again. It stops\nwhen the room is bright."
            else -> "Reach the switch and let the phone see it.\nThe sun fills as the room brightens."
        },
        alert = loud && !done && !bright
    ) {
        if (!done && !bright) FootBar(R.drawable.ic_bolt_fill, if (instead) "Power cut? Do 20 squats" else "Power cut? Solve maths") {
            onTouch()
            s.swap(s.moveInstead(senses))
        }
    }
}
