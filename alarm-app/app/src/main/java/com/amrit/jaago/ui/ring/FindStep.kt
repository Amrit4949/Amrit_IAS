package com.amrit.jaago.ui.ring

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalView
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.scan.Aim
import com.amrit.jaago.ui.scan.ScanMood
import com.amrit.jaago.ui.scan.SquareLens
import com.amrit.jaago.ui.scan.rememberCameraLeave
import com.amrit.jaago.ui.scan.thingEye
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.vision.Doubt
import com.amrit.jaago.vision.Sight
import kotlinx.coroutines.delay

/** Seconds of looking before another thing may be named instead. */
private const val NOT_HERE = 20

/** The app names something, you find it, the camera has to agree. */
@Composable
internal fun FindStep(
    spec: ChallengeSpec.FindIt,
    s: RingSession,
    loud: Boolean,
    onTouch: () -> Unit,
    onSolved: () -> Unit
) {
    val view = LocalView.current
    val still = LocalStill.current
    val luck = LocalLuck.current
    val leave = rememberCameraLeave()
    val pretend = LocalPretend.current
    val doing = remember { s.doing.apply { nameThings(spec, luck) } }
    val item = doing.things.getOrNull(doing.counted)
    val wanted by rememberUpdatedState(item)
    var sight by remember(item) { mutableStateOf<Sight?>(pretend.sight) }
    var found by remember(item) { mutableStateOf(pretend.found) }
    var looked by remember(item) { mutableIntStateOf(0) }
    var broken by remember { mutableStateOf(false) }
    val doubt = remember(item) { item?.let { Doubt(it.sure) } }

    LaunchedEffect(item) { while (!still) { delay(1000); doing.searched++; looked++ } }
    LaunchedEffect(found) {
        if (!found || still) return@LaunchedEffect
        onTouch()
        Buzz.yes(view)
        delay(1000)
        doing.progress = (doing.counted + 1) / doing.things.size.toFloat()
        if (doing.counted + 1 >= doing.things.size) onSolved() else doing.counted++
    }

    // A box appears as soon as it could be the thing, and turns green when it is.
    val seen = sight?.takeIf { item != null && (found || it.sure >= item.sure * .8f) }
    SquareLens(
        title = if (found) "That’s it" else "Find ${item?.ask ?: "it"}",
        sub = when {
            found -> if (doing.counted + 1 < doing.things.size) "One more." else "Good. You are on your feet."
            loud -> "Loud again. It stops when you find it."
            seen != null -> "Hold it there."
            doing.things.size > 1 -> "Number ${doing.counted + 1} of ${doing.things.size}. Show it to the camera."
            else -> "Get up and show it to the camera."
        },
        mood = if (found) ScanMood.FOUND else ScanMood.LOOKING,
        aim = Aim.Mark(seen?.let { Rect(it.left, it.top, it.right, it.bottom) }),
        why = "to see what you found",
        alert = loud && !found,
        eye = { c ->
            thingEye(c, { wanted }, seen = { now ->
                // A picture of the last thing can still arrive when the next has been named.
                if (now.item == wanted && !found) {
                    sight = now
                    if (doubt?.settles(now.sure, now.area) == true) found = true
                }
            }, failed = { broken = true })
        },
        onFailure = { broken = true },
        leave = leave
    ) {
        if (found) return@SquareLens
        val other = remember(item) { doing.canNameAnother(spec) }
        if (!broken && leave.granted && other && looked >= NOT_HERE && doing.searched < SEARCH_SECONDS) {
            QuietLink("Not at home? Name another thing") { onTouch(); doing.nameAnother(spec, luck) }
        } else WayOut(s, doing, open = broken || !leave.granted, "Can’t find it?", onTouch)
    }
}
