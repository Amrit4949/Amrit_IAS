package com.amrit.jaago.ui.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Dot
import com.amrit.jaago.ui.kit.Field
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Sheet
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.scan.ScanMood
import com.amrit.jaago.ui.scan.ScanView

private class Hit(val value: String, val format: String)

/** Save a code to look for in the morning. Only its text is kept, on this phone. */
@Composable
fun ScanPage(app: AppState, found: Pair<String, String>? = null) {
    val page = LocalPage.current
    val view = LocalView.current
    val focus = LocalFocusManager.current
    var hit by remember { mutableStateOf(found?.let { Hit(it.first, it.second) }) }
    var place by remember {
        mutableStateOf((app.scanSlot?.let { app.draft?.challenges?.getOrNull(it) } as? ChallengeSpec.Barcode)?.label.orEmpty())
    }

    fun use(h: Hit) {
        val alarm = app.draft ?: return app.back()
        val spec = ChallengeSpec.Barcode(h.value, h.format, place.trim())
        val list = alarm.challenges.toMutableList()
        val slot = app.scanSlot
        if (slot != null && slot in list.indices) list[slot] = spec
        else if (list.size < Alarm.MAX_MISSIONS) list.add(spec)
        app.draft = alarm.copy(challenges = list)
        app.scanSlot = null
        app.back()
    }

    Box(Modifier.fillMaxSize().background(Hue.Ground)) {
        ScanView(
            "Scan something\nfar from your bed", "Toothpaste, a book, the tea packet. Any barcode or QR code.",
            if (hit == null) ScanMood.LOOKING else ScanMood.FOUND,
            onFailure = {},
            onCode = { value, format ->
                if (hit == null) {
                    Buzz.yes(view)
                    hit = Hit(value, format)
                }
            }
        ) {
            Text(
                "It has to be there every morning.",
                style = Type.of(15.0, 520, 1.3, align = TextAlign.Center), color = Hue.Snow70
            )
        }
        Box(Modifier.padding(start = 14.dp, top = 44.dp + page.top)) {
            IconButton(R.drawable.ic_arrow_back, "Back", Hue.Snow) { app.scanSlot = null; app.back() }
        }

        Sheet(hit, onClose = { hit = null }) { h ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Dot(R.drawable.ic_check, 52.dp, Hue.Leaf, Hue.OnLeaf, 30.dp)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Got it", style = Type.Header, color = Hue.Snow)
                    Text("${h.format}  ${mask(h.value)}", style = Type.Note, color = Hue.Snow70, maxLines = 1)
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("What is it, and where?", style = Type.Row, color = Hue.Snow)
            Spacer(Modifier.height(9.dp))
            Field(
                place, "Toothpaste, bathroom shelf",
                keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                actions = KeyboardActions(onDone = { focus.clearFocus() })
            ) { place = it.take(40) }
            Spacer(Modifier.height(8.dp))
            Text("You will read this half asleep. Only this exact code stops the alarm.", style = Type.Small, color = Hue.Snow50)
            Spacer(Modifier.height(20.dp))
            BigButton("Use this code") { use(h) }
            Spacer(Modifier.height(10.dp))
            BigButton("Scan something else", Modifier.fillMaxWidth(), tint = Tint.SOFT) { hit = null }
        }
    }
}

/** Enough of the code to recognise it, not enough to type it from memory. */
internal fun mask(value: String): String {
    val v = value.trim()
    return when {
        v.length <= 4 -> "•".repeat(v.length)
        v.length <= 10 -> v.take(2) + "•".repeat(v.length - 4) + v.takeLast(2)
        else -> v.take(3) + "••••••" + v.takeLast(3)
    }
}
