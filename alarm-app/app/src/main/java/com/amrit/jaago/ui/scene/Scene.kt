package com.amrit.jaago.ui.scene

import android.graphics.Bitmap
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.amrit.jaago.sky.Light
import com.amrit.jaago.ui.kit.Hue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** True when the phone asks for no animations, and while pictures are taken for tests. */
val LocalStill = staticCompositionLocalOf { false }

@Composable
fun rememberStill(): Boolean {
    val context = LocalContext.current
    return remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }
}

/**
 * How the picture is composed on one screen, in design units (360 wide).
 * The dark that rises from the bottom goes through three points: y0 with a0,
 * y1 with a1, y2 with a2, and stays at a2 below.
 */
@Immutable
data class Look(
    val top: Float,
    val size: Float = 240f,
    val width: Float = 322f,
    val left: Float = 19f,
    val weight: Int = 620,
    val skyShift: Float = 0f,
    val landShift: Float = 0f,
    val y0: Float,
    val a0: Float = 0f,
    val y1: Float,
    val a1: Float,
    val y2: Float,
    val a2: Float = 1f,
    /** 1 shows the numerals, 0 sinks them behind the mountains. */
    val risen: Float = 1f
) {
    /** The same picture with its dark foot [by] units higher, for short phones. */
    fun lifted(by: Float): Look = if (by == 0f) this else copy(y0 = y0 - by, y1 = y1 - by, y2 = y2 - by)

    /** The whole picture [by] units higher. */
    fun raised(by: Float): Look = if (by == 0f) this else
        lifted(by).copy(top = top - by, skyShift = skyShift - by, landShift = landShift - by)

    companion object {
        val Home = Look(top = 150f, y0 = 390f, y1 = 488f, a1 = .74f, y2 = 587f)
        val Set = Look(top = 112f, y0 = 370f, y1 = 465f, a1 = .62f, y2 = 542f)
        val Ring = Look(top = 196f, y0 = 420f, y1 = 534f, a1 = .55f, y2 = 800f, a2 = .90f)
        val Mission = Look(
            top = 104f, size = 150f, width = 218f, left = 122f, weight = 640, landShift = -108f,
            y0 = 292f, y1 = 332f, a1 = .5f, y2 = 372f
        )
        val Typing = Look(
            top = 98f, size = 132f, width = 218f, left = 122f, weight = 640, landShift = -146f,
            y0 = 222f, y1 = 263f, a1 = .5f, y2 = 304f
        )
        /** A sun that fills up stands where the time was, high above the whole range. */
        val Sun = Look(
            top = 104f, size = 150f, width = 218f, left = 122f, weight = 640, risen = 0f,
            y0 = 0f, a0 = .10f, y1 = 416f, a1 = .55f, y2 = 624f, a2 = .94f
        )
        /** Little more than a hint of the mountains, behind a page full of other things. */
        val Dim = Look(
            top = 60f, skyShift = -150f, landShift = -150f, risen = 0f,
            y0 = 40f, a0 = .30f, y1 = 130f, a1 = .66f, y2 = 250f, a2 = .97f
        )
        val Morning = Look(top = 126f, y0 = 470f, y1 = 590f, a1 = .74f, y2 = 690f)
        val Ready = Look(
            top = 60f, skyShift = -150f, landShift = -150f, risen = 0f,
            y0 = 60f, a0 = .15f, y1 = 190f, a1 = .5f, y2 = 290f
        )
        val Mornings = Look(
            top = 86f, size = 190f, width = 150f, left = 20f, weight = 660, skyShift = -96f, landShift = -96f,
            y0 = 252f, y1 = 318f, a1 = .86f, y2 = 356f
        )

        fun mix(a: Look, b: Look, t: Float): Look {
            if (t >= 1f) return b
            fun m(x: Float, y: Float) = x + (y - x) * t
            return Look(
                m(a.top, b.top), m(a.size, b.size), m(a.width, b.width), m(a.left, b.left), b.weight,
                m(a.skyShift, b.skyShift), m(a.landShift, b.landShift),
                m(a.y0, b.y0), m(a.a0, b.a0), m(a.y1, b.y1), m(a.a1, b.a1), m(a.y2, b.y2), m(a.a2, b.a2),
                m(a.risen, b.risen)
            )
        }
    }
}

/** What one screen wants the landscape to be. */
@Immutable
data class Stage(
    val light: Float,
    val digits: String,
    val look: Look,
    /** Numerals of another kind sink and rise again instead of just changing. */
    val kind: String = "clock",
    /** Follow the light closely, for when a finger is moving the time. */
    val quick: Boolean = false,
    /** The user's own picture ("photo:..."), or null for the painting. */
    val photo: String? = null
)

/** The landscape that stays where it is while screens come and go above it. */
@Stable
class SceneState(first: Stage, private val still: Boolean = false) {

    private var from by mutableStateOf(first.look)
    private var to by mutableStateOf(first.look)
    private var travel by mutableFloatStateOf(1f)
    private var travelling: Job? = null
    private val lightAnim = Animatable(first.light)
    private val sink = Animatable(if (still) 0f else 1f)
    private var kind = first.kind

    /** Lives as long as the picture itself, so a screen that leaves takes no animation with it. */
    private var scope: CoroutineScope? = null

    var digits by mutableStateOf(first.digits)
        private set

    var photo by mutableStateOf(first.photo)
        private set

    /** The loaded [photo]; null while the painting is shown. */
    var picture by mutableStateOf<ImageBitmap?>(null)
        internal set

    val light: Float get() = lightAnim.value
    val look: Look get() = Look.mix(from, to, travel)

    /** 0 standing, 1 fully behind the mountains. */
    val sunk: Float get() = (sink.value + (1f - look.risen)).coerceIn(0f, 1f)

    /** Dark text on a bright sky, cream on a dark one or on a photo. */
    val darkInk: Boolean by derivedStateOf { picture == null && Light.wantsDarkInk(((light % 7f) + 7f) % 7f) }

    /** The colour the land sinks into right now. */
    val ground: Color get() = Blend(light).ground

    // How far the page has been scrolled up, in pixels. The dark at the foot goes with it.
    private var liftFrom by mutableFloatStateOf(0f)
    private var liftNow by mutableStateOf(NO_LIFT)
    internal val lift: Float get() = liftFrom + (liftNow() - liftFrom) * travel

    internal fun attach(scope: CoroutineScope) {
        if (this.scope != null) return
        this.scope = scope
        if (!still) scope.launch { sink.animateTo(0f, tween(900, easing = Glide)) }
    }

    /** Ties the picture to a scrolling page. */
    fun follow(lift: () -> Float) {
        liftNow = lift
    }

    fun moveTo(stage: Stage) {
        val scope = scope ?: return
        photo = stage.photo
        if (stage.look != to) {
            travelling?.cancel()
            from = look
            liftFrom = lift
            to = stage.look
            travel = if (still) 1f else 0f
            if (!still) travelling = scope.launch {
                animate(0f, 1f, animationSpec = tween(620, easing = Glide)) { v, _ -> travel = v }
            }
        }
        val target = nearest(stage.light, lightAnim.value)
        if (abs(target - lightAnim.targetValue) > .0005f) scope.launch {
            if (still) lightAnim.snapTo(target)
            else lightAnim.animateTo(target, spring(1f, if (stage.quick) 420f else 46f, .001f))
        }
        if (stage.kind != kind) {
            kind = stage.kind
            scope.launch {
                if (!still) sink.animateTo(1f, tween(190, easing = FastOutLinearInEasing))
                digits = stage.digits
                if (still) sink.snapTo(0f) else sink.animateTo(0f, tween(560, easing = Glide))
            }
        } else {
            digits = stage.digits
        }
    }

    /** Night comes after dusk as well as before dawn, so go the short way round. */
    private fun nearest(target: Float, current: Float): Float {
        var t = target
        while (t - current > 3.5f) t -= 7f
        while (current - t > 3.5f) t += 7f
        return t
    }

    companion object {
        val Glide = CubicBezierEasing(.2f, .75f, .2f, 1f)
        private val NO_LIFT: () -> Float = { 0f }
    }
}

/** What a page asks of the landscape for as long as it is the page on screen. */
@Composable
fun SceneState.Show(stage: Stage, active: Boolean, scroll: ScrollState? = null) {
    LaunchedEffect(stage, active) { if (active) moveTo(stage) }
    LaunchedEffect(scroll, active) {
        if (active) follow { scroll?.value?.toFloat() ?: 0f }
    }
}

/**
 * Sky, stars, numerals, mountains, and the dark rising from the bottom, each on a
 * layer of its own so that only what changes is drawn again.
 */
@Composable
fun Scene(
    state: SceneState,
    modifier: Modifier = Modifier,
    behindLand: (DrawScope.(unit: Float) -> Unit)? = null
) {
    val context = LocalContext.current
    val still = LocalStill.current
    val scope = rememberCoroutineScope()
    remember { state.attach(scope) }
    LaunchedEffect(state.photo) { state.picture = state.photo?.let { Photos.load(context, it) } }
    val photo = state.picture
    val numerals = remember { Numerals(context.applicationContext) }
    remember { Blend(state.light).let { b -> Paintings.loadNow(context, b.from); if (b.t > .01f) Paintings.loadNow(context, b.to) } }

    val blend by remember { derivedStateOf { Blend(state.light) } }
    val pair by remember { derivedStateOf { blend.from to blend.to } }
    LaunchedEffect(pair) {
        Paintings.load(context, pair.first)
        Paintings.load(context, pair.second)
        // One more in the direction dawn goes, so sliding the time never waits.
        Paintings.load(context, (pair.second + 1) % 7)
    }

    val starry by remember { derivedStateOf { photo == null && Light.stars(blend.from + blend.t) > 0f } }
    var clock by remember { mutableFloatStateOf(0f) }
    if (starry && !still) LaunchedEffect(Unit) {
        while (true) {
            delay(66)
            withFrameNanos { clock = (it / 1_000_000L % 3_600_000L) / 1000f }
        }
    }

    Box(modifier.fillMaxSize()) {
        // Sky
        Canvas(Modifier.fillMaxSize().graphicsLayer()) {
            val u = size.width / 360f
            drawRect(blend.ground)
            if (photo != null) {
                drawCover(photo)
            } else {
                val look = state.look
                val shift = look.skyShift * u
                // Where the mountains stand lower, the sky has to reach further down behind them.
                val reach = (SKY_HEIGHT + maxOf(0f, look.landShift - look.skyShift)) * u
                val b = blend
                drawSky(Paintings.sky(b.from) ?: Paintings.sky(b.to), reach, shift, 1f)
                if (b.t > 0f) drawSky(Paintings.sky(b.to), reach, shift, b.t)
            }
        }
        // Stars
        if (starry) Canvas(Modifier.fillMaxSize().graphicsLayer()) {
            val u = size.width / 360f
            val b = blend
            val shown = Light.stars(b.from + b.t)
            val shift = state.look.skyShift * .5f * u
            for (s in STARS) {
                val wave = if (s.speed == 0f) 1f else .62f + .38f * sin(clock * s.speed + s.phase)
                drawCircle(StarColour, s.r * u, Offset(s.x * u, s.y * u + shift), alpha = s.a * wave * shown)
            }
        }
        // Numerals, between the sky and the mountains
        Canvas(Modifier.fillMaxSize().graphicsLayer()) {
            val u = size.width / 360f
            behindLand?.invoke(this, u)
            val look = state.look
            val sunk = state.sunk
            // A page that scrolls takes them along, slower, and they are gone before
            // the list gets there.
            val lift = state.lift
            val stay = 1f - ((lift / u - 8f) / 100f).coerceIn(0f, 1f)
            if (sunk < 1f && stay > 0f) {
                val pad = 8f * u
                val top = look.top * u - lift * .35f
                val s = look.size * u
                val drop = sunk * (if (photo == null) 150f else 26f) * u
                val fade = if (photo == null) (1f - ((sunk - .75f) / .25f).coerceIn(0f, 1f)) else 1f - sunk
                val colours = if (photo == null) blend.numerals() else PHOTO_INK
                drawIntoCanvas {
                    numerals.draw(
                        it.nativeCanvas, state.digits, look.left * u,
                        Numerals.baseline(top, s, pad) + drop, s, look.width * u, look.weight,
                        Numerals.gradient(top + drop, s, pad, colours, NUMERAL_STOPS), fade * stay
                    )
                }
            }
        }
        // Mountains
        if (photo == null) Canvas(Modifier.fillMaxSize().graphicsLayer()) {
            val u = size.width / 360f
            val shift = state.look.landShift * u
            val b = blend
            drawLand(Paintings.land(b.from) ?: Paintings.land(b.to), u, shift, 1f)
            if (b.t > 0f) drawLand(Paintings.land(b.to), u, shift, b.t)
        }
        // The dark at the foot, and a breath of grain that keeps the sky from banding
        val grain = remember { grain() }
        Canvas(Modifier.fillMaxSize().graphicsLayer()) {
            val u = size.width / 360f
            val look = state.look
            val g = blend.ground
            if (photo != null) {
                drawRect(Brush.verticalGradient(listOf(Color.Black.copy(alpha = .34f), Color.Transparent), 0f, 200f * u))
            }
            val foot = maxOf(size.height, look.y2 * u + 1f)
            val lift = state.lift
            fun at(y: Float) = ((y * u - lift) / foot).coerceIn(0f, 1f)
            drawRect(
                Brush.verticalGradient(
                    at(look.y0) to g.copy(alpha = look.a0),
                    at(look.y1) to g.copy(alpha = look.a1),
                    at(look.y2) to g.copy(alpha = look.a2),
                    startY = 0f, endY = foot
                )
            )
            drawRect(grain, alpha = 1f)
        }
    }
}

private val StarColour = Color(0xFFF4F6FF)
private val PHOTO_INK = intArrayOf(0xFFFFFFFF.toInt(), 0xFFFFFAF0.toInt(), 0xFFF3E6D2.toInt())

private const val SKY_HEIGHT = 1172f / 3f
private const val LAND_TOP = 896f / 3f
private const val LAND_HEIGHT = 1504f / 3f

private fun DrawScope.drawSky(image: ImageBitmap?, reach: Float, shift: Float, alpha: Float) {
    if (image == null) return
    drawImage(
        image, IntOffset.Zero, IntSize(image.width, image.height),
        IntOffset(0, shift.roundToInt()), IntSize(size.width.roundToInt(), reach.roundToInt()),
        alpha, filterQuality = FilterQuality.Low
    )
}

private fun DrawScope.drawLand(image: ImageBitmap?, u: Float, shift: Float, alpha: Float) {
    if (image == null) return
    drawImage(
        image, IntOffset.Zero, IntSize(image.width, image.height),
        IntOffset(0, (LAND_TOP * u + shift).roundToInt()),
        IntSize(size.width.roundToInt(), (LAND_HEIGHT * u).roundToInt()),
        alpha, filterQuality = FilterQuality.Medium
    )
}

private fun DrawScope.drawCover(image: ImageBitmap) {
    val k = maxOf(size.width / image.width, size.height / image.height)
    val w = image.width * k
    val h = image.height * k
    drawImage(
        image, IntOffset.Zero, IntSize(image.width, image.height),
        IntOffset(((size.width - w) / 2).roundToInt(), ((size.height - h) / 2).roundToInt()),
        IntSize(w.roundToInt(), h.roundToInt()), filterQuality = FilterQuality.Medium
    )
}

private class Star(val x: Float, val y: Float, val r: Float, val a: Float, val speed: Float, val phase: Float)

/** The same sky every night. */
private val STARS: List<Star> = Random(11).let { rnd ->
    List(260) { i ->
        val bright = i < 34
        val y = rnd.nextFloat().let { it * it * .55f + it * .45f } * 372f
        Star(
            x = rnd.nextFloat() * 360f,
            y = y,
            r = if (bright) .62f + rnd.nextFloat() * .5f else .34f + rnd.nextFloat() * .3f,
            a = (if (bright) .75f + rnd.nextFloat() * .25f else .22f + rnd.nextFloat() * .45f) * (1f - y / 372f * .55f),
            speed = if (i % 3 == 0) 1.1f + rnd.nextFloat() * 2.4f else 0f,
            phase = rnd.nextFloat() * 6.28f
        )
    }
}

/** Faint noise, a level or two either way, tiled over the picture. */
private fun grain(): ShaderBrush {
    val n = 128
    val rnd = Random(5)
    val pixels = IntArray(n * n) {
        val v = rnd.nextInt(-4, 5)
        if (v >= 0) (v shl 24) or 0xFFFFFF else (-v) shl 24
    }
    val bitmap = Bitmap.createBitmap(pixels, n, n, Bitmap.Config.ARGB_8888)
    return ShaderBrush(ImageShader(bitmap.asImageBitmap(), TileMode.Repeated, TileMode.Repeated))
}

/** Header text over the sky: cream at night, dark by day, changed in one go. */
fun SceneState.inkColour(): Color = if (darkInk) Hue.Daylight else Hue.Snow
