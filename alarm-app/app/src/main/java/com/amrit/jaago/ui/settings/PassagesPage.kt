package com.amrit.jaago.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.edit.SwitchRow
import com.amrit.jaago.ui.kit.Field
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.OptionRow
import com.amrit.jaago.ui.kit.Pill
import com.amrit.jaago.ui.kit.Type

private const val SHORTEST = 20
private const val LONGEST = 600

/** The user's own notes as something to type in the morning. */
@Composable
fun PassagesPage(app: AppState) {
    val page = LocalPage.current
    val notices = LocalNotices.current
    val focus = LocalFocusManager.current
    val saved by AlarmStore.customPassages.collectAsState()
    var use by remember { mutableStateOf(AlarmStore.useCustomPassages) }
    var draft by remember { mutableStateOf("") }

    Plain("My own paragraphs", "Type your notes in the morning, and the punishment becomes revision.", app) {
        SwitchRow(
            R.drawable.ic_keyboard_fill, "Use these for typing",
            if (saved.isEmpty()) "Add one first" else "Instead of the built-in ones", use && saved.isNotEmpty()
        ) {
            if (saved.isEmpty()) notices.show("Add a paragraph first", R.drawable.ic_info)
            else { use = it; AlarmStore.useCustomPassages = it }
        }
        Spacer(Modifier.height(12.dp))
        Field(
            draft, "Write or paste a paragraph", singleLine = false, minHeight = 132.dp,
            keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences), style = Type.of(16.0, 500, 1.4)
        ) { draft = it.take(LONGEST) }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            val n = draft.trim().length
            Text(
                if (n < SHORTEST) "At least $SHORTEST letters" else "$n letters",
                Modifier.weight(1f), style = Type.Small, color = Hue.Snow50
            )
            Pill("Save", enabled = n >= SHORTEST) {
                AlarmStore.addPassage(draft)
                draft = ""
                focus.clearFocus()
                if (saved.isEmpty()) { use = true; AlarmStore.useCustomPassages = true }
                notices.show("Saved")
            }
        }
        Spacer(Modifier.height(20.dp))
        saved.asReversed().forEach { text ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 5.dp).background(Hue.Low, RoundedCornerShape(22.dp))
                    .padding(start = 18.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text, Modifier.weight(1f).padding(vertical = 8.dp), style = Type.of(15.0, 480, 1.4), color = Hue.Snow)
                IconButton(R.drawable.ic_delete, "Delete this paragraph", Hue.Rose, 22.dp) { AlarmStore.removePassage(text) }
            }
        }
        Spacer(Modifier.height(30.dp + page.bottom))
    }
}

/** A quiet page of text and fields. */
@Composable
internal fun Plain(title: String, sub: String, app: AppState, content: @Composable () -> Unit) {
    val page = LocalPage.current
    Box(Modifier.fillMaxSize().background(Hue.Ground)) {
        Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(100.dp + page.top))
            Text(title, style = Type.Title, color = Hue.Snow)
            Spacer(Modifier.height(6.dp))
            Text(sub, style = Type.Note, color = Hue.Snow70)
            Spacer(Modifier.height(16.dp))
            content()
        }
        Box(Modifier.fillMaxWidth().background(Hue.Ground).padding(start = 14.dp, top = 40.dp + page.top, bottom = 6.dp)) {
            IconButton(R.drawable.ic_arrow_back, "Back", Hue.Snow) { app.back() }
        }
    }
}

/** Who made the parts that are not ours. */
@Composable
fun LicencesPage(app: AppState) {
    val context = LocalContext.current
    val page = LocalPage.current
    var open by remember { mutableStateOf<String?>(null) }
    Plain("Licences", "Arise stands on the work of these people. Thank you.", app) {
        for ((title, by, file) in PARTS) {
            OptionRow(R.drawable.ic_gavel, title, by, onClick = { open = if (open == title) null else title }, trailing = {})
            if (open == title) {
                val text = remember(file) {
                    runCatching { context.assets.open("licenses/$file").bufferedReader().use { it.readText() } }.getOrDefault("")
                }
                Text(
                    text, Modifier.fillMaxWidth().background(Hue.Low, RoundedCornerShape(22.dp)).padding(16.dp),
                    style = Type.of(11.5, 440, 1.45, 0.0), color = Hue.Snow70
                )
                Spacer(Modifier.height(8.dp))
            }
        }
        Spacer(Modifier.height(30.dp + page.bottom))
    }
}

private val PARTS = listOf(
    Triple("Google Sans Flex", "Letters and numerals. SIL OFL 1.1", "GoogleSansFlex-OFL.txt"),
    Triple("Tiro Devanagari Sanskrit", "The verse in the morning. SIL OFL 1.1", "TiroDevanagariSanskrit-OFL.txt"),
    Triple("Material Symbols", "Icons. Apache License 2.0", "MaterialSymbols-Apache-2.0.txt"),
    Triple("TensorFlow Lite", "Runs the camera’s two networks. Apache License 2.0", "MaterialSymbols-Apache-2.0.txt"),
    Triple("EfficientDet and MobileNet", "Know things and places, by Google. Apache License 2.0", "MaterialSymbols-Apache-2.0.txt"),
    Triple("AndroidX, Kotlin and CameraX", "Building blocks. Apache License 2.0", "MaterialSymbols-Apache-2.0.txt")
)
