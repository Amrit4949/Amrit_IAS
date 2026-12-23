package com.amrit.jaago.ui.ring

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.edit.mask
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scan.ScanMood
import com.amrit.jaago.ui.scan.ScanView
import com.amrit.jaago.ui.scan.rememberCameraLeave
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.delay
import java.util.Locale

/** How long you have to look before a lost pack may be replaced by another mission. */
internal const val SEARCH_SECONDS = 180

/** Get up, find the thing, hold its code in the frame. */
@Composable
internal fun ScanStep(
    spec: ChallengeSpec.Barcode,
    session: RingSession,
    loud: Boolean,
    onTouch: () -> Unit,
    onSolved: () -> Unit
) {
    val view = LocalView.current
    val still = LocalStill.current
    val leave = rememberCameraLeave()
    val doing = remember { session.doing }
    var mood by remember { mutableStateOf(ScanMood.LOOKING) }
    var broken by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (!still) {
            delay(1000)
            doing.searched++
        }
    }
    LaunchedEffect(mood) {
        when (mood) {
            ScanMood.LOOKING -> Unit
            ScanMood.WRONG -> { Buzz.no(view); delay(1900); mood = ScanMood.LOOKING }
            ScanMood.FOUND -> { Buzz.yes(view); delay(520); onSolved() }
        }
    }

    val thing = remember(spec) { Thing.of(spec.label) }
    ScanView(
        title = when (mood) {
            ScanMood.FOUND -> "That’s it"
            ScanMood.WRONG -> "Not this one"
            ScanMood.LOOKING -> if (thing == null) "Scan your code" else "Scan ${thing.name}"
        },
        sub = when {
            mood == ScanMood.FOUND -> "Good. You are on your feet."
            mood == ScanMood.WRONG -> if (thing == null) "Another code is saved" else "Find ${thing.name}"
            loud -> "Loud again. It stops when you find it"
            thing?.place != null -> thing.place
            thing == null -> "${spec.format} ${mask(spec.value)}"
            else -> "Get up and find it"
        },
        mood = mood,
        onFailure = { broken = true },
        onCode = { value, _ ->
            if (mood != ScanMood.FOUND) {
                onTouch()
                if (sameCode(value, spec.value)) mood = ScanMood.FOUND
                else if (mood == ScanMood.LOOKING) mood = ScanMood.WRONG
            }
        },
        leave = leave
    ) {
        if (mood != ScanMood.FOUND) WayOut(session, doing, open = broken || !leave.granted, "Lost it?", onTouch)
    }
}

/**
 * The words below a camera mission: how long until another mission may take its place,
 * and then the way there. It is [open] at once when the camera does not work.
 */
@Composable
internal fun WayOut(s: RingSession, doing: Doing, open: Boolean, why: String, onTouch: () -> Unit) {
    val left = SEARCH_SECONDS - doing.searched
    if (left <= 0 || open) QuietLink(if (left <= 0) "$why Solve something else" else "Solve something else instead") {
        onTouch()
        s.giveUpLooking()
    } else Text(
        "$why Another mission opens in ${left / 60}:${(left % 60).toString().padStart(2, '0')}",
        Modifier.padding(vertical = 14.dp), style = Type.of(14.5, 540, 1.3, align = TextAlign.Center), color = Hue.Snow70
    )
}

@Composable
internal fun QuietLink(text: String, onClick: () -> Unit) {
    Box(Modifier.heightIn(min = 48.dp).tap(text, onClick = onClick).padding(horizontal = 18.dp), contentAlignment = Alignment.Center) {
        Text(text, style = Type.of(15.5, 640, 1.3, align = TextAlign.Center), color = Hue.Sun)
    }
}

/** "Toothpaste, bathroom shelf" read as a thing and a place. */
internal class Thing private constructor(val name: String, val place: String?) {
    companion object {
        fun of(label: String): Thing? {
            val first = label.substringBefore(',').trim()
            if (first.isEmpty()) return null
            val place = label.substringAfter(',', "").trim().ifEmpty { null }
                ?.replaceFirstChar { it.titlecase(Locale.ENGLISH) }
            // "Toothpaste" becomes "the toothpaste", but NCERT stays as it is.
            val word = first.substringBefore(' ')
            val name = if (word.drop(1).none { it.isUpperCase() || it.isDigit() }) first.replaceFirstChar { it.lowercase(Locale.ENGLISH) } else first
            val owned = name.split(' ').first().replace('’', '\'') in setOf("my", "the", "our", "a", "an", "mum's", "mom's", "dad's")
            return Thing(if (owned) name else "the $name", place)
        }
    }
}

/** Some readers drop the leading zero of a product code, some keep it. */
internal fun sameCode(a: String, b: String): Boolean {
    if (a == b) return true
    fun product(s: String) = s.length in 11..14 && s.all { it.isDigit() }
    return product(a) && product(b) && a.trimStart('0') == b.trimStart('0')
}
