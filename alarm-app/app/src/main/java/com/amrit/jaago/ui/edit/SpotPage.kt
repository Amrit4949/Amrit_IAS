package com.amrit.jaago.ui.edit

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.amrit.jaago.R
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Sheet
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scan.Aim
import com.amrit.jaago.ui.scan.ScanMood
import com.amrit.jaago.ui.scan.Spots
import com.amrit.jaago.ui.scan.SquareEye
import com.amrit.jaago.ui.scan.SquareLens
import com.amrit.jaago.vision.Fault
import com.amrit.jaago.vision.faultOf
import java.util.concurrent.atomic.AtomicBoolean

/** Takes the picture of the place to go to in the morning. It stays on this phone. */
@Composable
fun SpotPage(app: AppState, taken: Bitmap? = null) {
    val context = LocalContext.current
    val page = LocalPage.current
    val view = LocalView.current
    val focus = LocalFocusManager.current
    val notices = LocalNotices.current
    var picture by remember { mutableStateOf(taken) }
    var place by remember {
        mutableStateOf((app.scanSlot?.let { app.draft?.challenges?.getOrNull(it) } as? ChallengeSpec.PhotoSpot)?.label.orEmpty())
    }
    // Pressed, and waiting for the camera's next picture
    val pressed = remember { AtomicBoolean(false) }

    fun use(square: Bitmap) {
        val alarm = app.draft ?: return app.back()
        val name = Spots.keep(context, square, alarm) ?: return notices.show("The picture could not be saved.", R.drawable.ic_info)
        val spec = ChallengeSpec.PhotoSpot(name, place.trim())
        val list = alarm.challenges.toMutableList()
        val slot = app.scanSlot
        if (slot != null && slot in list.indices) list[slot] = spec
        else if (list.size < Alarm.MAX_MISSIONS) list.add(spec)
        app.draft = alarm.copy(challenges = list)
        app.scanSlot = null
        app.back()
    }

    Box(Modifier.fillMaxSize().background(Hue.Ground)) {
        SquareLens(
            title = "Take its picture",
            sub = "A place far from your bed.\nIn the morning you have to stand there again.",
            mood = if (picture == null) ScanMood.LOOKING else ScanMood.FOUND,
            aim = Aim.Mark(null),
            why = "to take the picture",
            eye = { c ->
                val main = ContextCompat.getMainExecutor(c)
                SquareEye { square ->
                    if (!pressed.getAndSet(false)) return@SquareEye
                    val fault = faultOf(square)
                    main.execute {
                        when (fault) {
                            Fault.DARK -> { Buzz.no(view); notices.show("Too dark to know it again. Switch a light on.", R.drawable.ic_info) }
                            Fault.PLAIN -> { Buzz.no(view); notices.show("Too plain to know it again. Take in more.", R.drawable.ic_info) }
                            null -> { Buzz.yes(view); picture = square }
                        }
                    }
                }
            },
            onFailure = {},
            under = 84.dp,
            // As much room on the left as the lamp takes on the right.
            beside = { Box(Modifier.fillMaxWidth().padding(start = 72.dp), contentAlignment = Alignment.Center) { Shutter { pressed.set(true) } } }
        ) {
            Text(
                "Washbasin, stove, balcony door: things that stay.",
                style = Type.of(15.0, 520, 1.3, align = TextAlign.Center), color = Hue.Snow70
            )
        }
        Box(Modifier.padding(start = 14.dp, top = 44.dp + page.top)) {
            IconButton(R.drawable.ic_arrow_back, "Back", Hue.Snow) { app.scanSlot = null; app.back() }
        }

        Sheet(picture, onClose = { picture = null }) { square ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    remember(square) { square.asImageBitmap() }, "Your picture",
                    Modifier.size(112.dp).clip(RoundedCornerShape(24.dp)), contentScale = ContentScale.Crop
                )
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("Got it", style = Type.Header, color = Hue.Snow)
                    Spacer(Modifier.height(4.dp))
                    Text("Take it with the light you will have in the morning.", style = Type.Note, color = Hue.Snow70)
                }
            }
            Spacer(Modifier.height(20.dp))
            Label(place, "Washbasin, bathroom", onDone = { focus.clearFocus() }) { place = it }
            Spacer(Modifier.height(20.dp))
            BigButton("Use this picture") { use(square) }
            Spacer(Modifier.height(10.dp))
            BigButton("Take another picture", tint = Tint.SOFT) { picture = null }
        }
    }
}

@Composable
private fun Shutter(onPress: () -> Unit) {
    Box(
        Modifier.size(76.dp).semantics { contentDescription = "Take the picture" }.tap("Take the picture", dip = .9f, onClick = onPress)
            .border(4.dp, Hue.Snow, CircleShape).padding(8.dp).background(Hue.Snow, CircleShape)
    )
}
