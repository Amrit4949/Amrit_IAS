package com.amrit.jaago

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.body.LocalSenses
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.WakeEvent
import com.amrit.jaago.ui.App
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.kit.Frame
import com.amrit.jaago.ui.ring.LocalLuck
import com.amrit.jaago.ui.ring.LocalPretend
import com.amrit.jaago.ui.ring.Pretend
import com.amrit.jaago.ui.scan.LocalPretendCamera
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.ui.scene.Paintings
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.robolectric.Shadows.shadowOf
import java.io.File
import kotlin.math.abs
import kotlin.random.Random

/**
 * Opens the real screens on a make-believe phone and photographs them. The
 * pictures land in build/shots; look at them after every change to the looks.
 */
abstract class Studio(private val file: String) {

    @get:Rule(order = 0) val phone = Phone()
    @get:Rule(order = 1) val rule = createAndroidComposeRule<ComponentActivity>()

    /** Where the questions come from. Another number, other questions. */
    var seed = 7

    /** Three buttons at the bottom instead of the gesture bar. */
    var buttons = false

    /** How tall the status bar is. Phones with a large camera hole have more. */
    var head = 36

    /** Off, nothing moves by itself and nothing goes on to the next screen. */
    var still = true

    /** What the sensors feel. */
    val feel = Feel()

    /** What the camera looks at; without it, a bathroom shelf with a barcode. */
    var view: Bitmap? = null

    /** No camera at all, only Android's question whether it may be used. */
    var blind = false

    /** What a mission shows as if somebody had done it. */
    internal var pretend = Pretend()

    private var shot = 0

    fun time(hour: Int, minute: Int, day: Int = 18) = phone.clock(at(5, day, hour, minute))

    // ------------------------------------------------------------- the set

    fun show(keyboard: Boolean = false, content: @Composable () -> Unit) {
        (0..6).forEach { Paintings.loadNow(context, it) }
        // Something always moves on a real phone, so time only passes when it is told to.
        if (!still) rule.mainClock.autoAdvance = false
        rule.setContent {
            CompositionLocalProvider(
                LocalStill provides still,
                LocalLuck provides remember { Random(seed) },
                LocalPretendCamera provides if (blind) null else { modifier ->
                    val picture = view
                    if (picture == null) Shelf(modifier)
                    else Image(remember(picture) { picture.asImageBitmap() }, null, modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                },
                LocalSenses provides feel,
                LocalPretend provides pretend
            ) { Frame { content() } }
        }
        bars(keyboard)
        settle()
    }

    /** What the system bars and the keyboard cover, as on a tall phone with a camera hole. */
    fun bars(keyboard: Boolean = false) = rule.runOnUiThread {
        val px = rule.activity.resources.displayMetrics.density
        val foot = if (buttons) 48 else 24
        val insets = WindowInsetsCompat.Builder()
            .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, (head * px).toInt(), 0, 0))
            .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, (foot * px).toInt()))
            .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, if (keyboard) (316 * px).toInt() else 0))
            .setVisible(WindowInsetsCompat.Type.ime(), keyboard)
            .build()
        ViewCompat.dispatchApplyWindowInsets(rule.activity.findViewById(android.R.id.content), insets)
    }

    fun app(vararg start: Screen, prepare: AppState.() -> Unit = {}): AppState {
        val app = AppState(*start).apply(prepare)
        show { App(app) }
        return app
    }

    /** Pictures are loaded on other threads, so ask a few times. */
    fun settle() {
        repeat(5) {
            rule.waitForIdle()
            Thread.sleep(20)
            shadowOf(Looper.getMainLooper()).idle()
        }
        rule.waitForIdle()
    }

    /** Lets [millis] pass on the screen. */
    fun pass(millis: Long) {
        rule.mainClock.advanceTimeBy(millis)
        settle()
    }

    fun press(words: String) {
        val node = rule.onAllNodesWithText(words, substring = true, useUnmergedTree = true).onFirst()
        runCatching { node.performScrollTo() }
        node.performClick()
        settle()
    }

    /** Something that says exactly this, and is on top. */
    fun key(words: String) {
        rule.onAllNodesWithText(words, useUnmergedTree = true).onLast().performClick()
        settle()
    }

    fun pressIcon(name: String) {
        val node = rule.onAllNodesWithContentDescription(name, substring = true).onFirst()
        runCatching { node.performScrollTo() }
        node.performClick()
        settle()
    }

    fun hold(words: String) {
        rule.onAllNodesWithText(words, substring = true).onFirst().performTouchInput { longClick() }
        settle()
    }

    /** Pushes the page up a few times, or down for less than none. */
    fun scrollDown(times: Int = 1) {
        repeat(abs(times)) {
            rule.onRoot().performTouchInput {
                if (times > 0) swipeUp(startY = height * .8f, endY = height * .2f, durationMillis = 300)
                else swipeDown(startY = height * .3f, endY = height * .8f, durationMillis = 300)
            }
            settle()
        }
    }


    // ------------------------------------------------------------- the camera

    /** One picture. [part] tells several from the same test apart. */
    fun shoot(part: String = "") {
        val name = if (part.isEmpty()) file else "${file}_$part"
        settle()
        val view = rule.activity.window.decorView
        val picture = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        var result = -1
        rule.runOnUiThread {
            PixelCopy.request(rule.activity.window, picture, { result = it }, Handler(Looper.getMainLooper()))
        }
        settle()
        assertTrue("no picture: $result", result == PixelCopy.SUCCESS)
        val folder = File(System.getProperty("arise.shots") ?: "build/shots")
        save(picture, File(folder, "full/$name.jpg"), 92)
        val half = Bitmap.createScaledBitmap(picture, picture.width / 2, picture.height / 2, true)
        save(half, File(folder, "half/$name.jpg"), 84)
        shot++
    }

    private fun save(picture: Bitmap, to: File, quality: Int) {
        to.parentFile!!.mkdirs()
        to.outputStream().use { picture.compress(Bitmap.CompressFormat.JPEG, quality, it) }
    }

    fun run(work: Studio.() -> Unit) {
        work()
        if (shot == 0) shoot()
    }

    // ------------------------------------------------------------- the actors

    fun add(alarm: Alarm): Alarm {
        AlarmStore.upsert(alarm)
        AlarmScheduler.schedule(context, alarm)
        return alarm
    }

    /** The alarms of the approved pictures. */
    fun alarms(): Alarm {
        val main = add(
            alarm(5, 0).copy(days = Alarm.WEEKDAYS + java.util.Calendar.SATURDAY, challenges = listOf(MATHS, TYPING, CODE), snoozeMinutes = 5)
        )
        add(alarm(6, 30, "Sunday revision").copy(days = setOf(java.util.Calendar.SUNDAY), challenges = listOf(MATHS)))
        add(alarm(13, 45, "Power nap").copy(enabled = false))
        return main
    }

    fun mornings() {
        val luck = Random(12)
        for (day in 1..30) if (day % 9 != 4) AlarmStore.logEvent(woke(at(4, day, 5, 0), 200 + luck.nextInt(900)))
        for (day in 1..18) {
            val sunday = day % 7 == 2
            val ring = at(5, day, if (sunday) 6 else 5, if (sunday) 30 else 0)
            if (day == 4) AlarmStore.logEvent(WakeEvent(ring, "Polity", "Missed, silenced automatically", 900, ring))
            else AlarmStore.logEvent(woke(ring, 150 + luck.nextInt(620)))
        }
    }

    /** The evening's picture of the washbasin, kept as the app keeps it. */
    fun spot(): ChallengeSpec.PhotoSpot {
        val to = File(context.filesDir, "spots/basin.jpg").apply { parentFile!!.mkdirs() }
        to.outputStream().use { Views.basin().compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return ChallengeSpec.PhotoSpot(to.name, "Washbasin, bathroom")
    }

    /** A picture of the user's own: hills in the evening. */
    fun photo(): String {
        val b = Bitmap.createBitmap(900, 1600, Bitmap.Config.ARGB_8888)
        val c = android.graphics.Canvas(b)
        val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        p.shader = android.graphics.LinearGradient(
            0f, 0f, 0f, 1600f, intArrayOf(0xFF365C7D.toInt(), 0xFFE58C5A.toInt(), 0xFF5A3A2E.toInt()), null, android.graphics.Shader.TileMode.CLAMP
        )
        c.drawRect(0f, 0f, 900f, 1600f, p)
        p.shader = null
        listOf(0xFF6B4A44, 0xFF4A3735, 0xFF2C2425).forEachIndexed { i, colour ->
            p.color = colour.toInt()
            c.drawCircle(200f + 260 * i, 1700f + 60 * i, 760f - 90 * i, p)
        }
        val to = File(context.filesDir, "wallpapers/hills.jpg").apply { parentFile!!.mkdirs() }
        to.outputStream().use { b.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return Alarm.PHOTO_PREFIX + to.name
    }
}

/** A bathroom shelf for the camera to look at. */
@Composable
private fun Shelf(modifier: Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val u = size.width / 360f
        drawRect(Brush.verticalGradient(listOf(Color(0xFF5E564C), Color(0xFF8D8271), Color(0xFF4A4238))))
        drawRect(Color(0xFF3B332B), Offset(0f, 560 * u), Size(size.width, 40 * u))
        drawRoundRect(Color(0xFFB9D2D6), Offset(292 * u, 250 * u), Size(90 * u, 310 * u), CornerRadius(20 * u))
        drawRoundRect(Color(0xFFF4F1EA), Offset(48 * u, 330 * u), Size(262 * u, 232 * u), CornerRadius(8 * u))
        drawRect(Color(0xFFC8372D), Offset(48 * u, 330 * u), Size(262 * u, 58 * u))
        val bars = Random(3)
        var x = 96f
        while (x < 262f) {
            val w = 1.2f + bars.nextInt(4) * 1.1f
            drawRect(Color(0xFF15120F), Offset(x * u, 412 * u), Size(w * u, 92 * u))
            x += w + 1.4f + bars.nextInt(3) * 1.2f
        }
    }
}
