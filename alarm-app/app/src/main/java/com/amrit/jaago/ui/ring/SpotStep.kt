package com.amrit.jaago.ui.ring

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.scan.Aim
import com.amrit.jaago.ui.scan.ScanMood
import com.amrit.jaago.ui.scan.Spots
import com.amrit.jaago.ui.scan.SquareLens
import com.amrit.jaago.ui.scan.placeEye
import com.amrit.jaago.ui.scan.rememberCameraLeave
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Get up, go to the place in the evening's picture and show it to the camera. */
@Composable
internal fun SpotStep(
    spec: ChallengeSpec.PhotoSpot,
    s: RingSession,
    loud: Boolean,
    onTouch: () -> Unit,
    onSolved: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val still = LocalStill.current
    val leave = rememberCameraLeave()
    val doing = remember { s.doing }
    val pretend = LocalPretend.current.near
    val evening by produceState<ImageBitmap?>(null, spec) {
        value = withContext(Dispatchers.IO) { Spots.load(context, spec.picture)?.asImageBitmap() }
    }
    var near by remember { mutableFloatStateOf(pretend) }
    var dark by remember { mutableStateOf(false) }
    var broken by remember { mutableStateOf(false) }
    var found by remember { mutableStateOf(pretend >= 1f) }
    val warm = near >= .7f

    LaunchedEffect(Unit) { while (!still) { delay(1000); doing.searched++ } }
    LaunchedEffect(warm) { if (warm) onTouch() }
    LaunchedEffect(found) { if (found && !still) { onTouch(); Buzz.yes(view); delay(900); onSolved() } }

    val place = remember(spec) { Thing.of(spec.label) }
    SquareLens(
        title = if (found) "That’s the place" else "Go to ${place?.name ?: "your photo spot"}",
        sub = when {
            found -> "Good. You are out of bed."
            dark -> "Too dark to see. Switch a light on."
            loud -> "Loud again. It stops when you are there."
            warm -> "Nearly. Hold the phone as in your picture."
            else -> place?.place ?: "Show it the place in your picture."
        },
        mood = if (found) ScanMood.FOUND else ScanMood.LOOKING,
        aim = Aim.Fill(near),
        why = "to see the place",
        alert = loud && !found,
        eye = { c ->
            placeEye(c, spec.picture, seen = { now, tooDark ->
                near = now
                dark = tooDark
                if (now >= 1f) found = true
            }, failed = { broken = true })
        },
        onFailure = { broken = true },
        leave = leave,
        under = 92.dp,
        beside = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                evening?.let {
                    Image(it, "Your picture of the place", Modifier.size(92.dp).clip(RoundedCornerShape(22.dp)), contentScale = ContentScale.Crop)
                    Spacer(Modifier.width(14.dp))
                }
                Column {
                    Text("Your picture", style = Type.of(16.0, 640, 1.2), color = Hue.Snow)
                    Spacer(Modifier.height(3.dp))
                    Text("The frame fills as\nyou get there.", style = Type.of(13.5, 500, 1.3), color = Hue.Snow70)
                }
            }
        }
    ) { if (!found) WayOut(s, doing, open = broken || !leave.granted, "Can’t get there?", onTouch) }
}
