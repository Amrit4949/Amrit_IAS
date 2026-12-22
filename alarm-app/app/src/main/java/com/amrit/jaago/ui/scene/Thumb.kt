package com.amrit.jaago.ui.scene

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.amrit.jaago.ui.kit.Hue
import kotlin.math.roundToInt

/** A small window onto a landscape, at the given light, or onto the user's photo. */
@Composable
fun Thumb(light: Float, photo: String?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var picture by remember(photo) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(photo) { if (photo != null) picture = Photos.load(context, photo) }
    val phase = Blend(light).let { if (it.t > .5f) it.to else it.from }
    if (photo == null) LaunchedEffect(phase) { Paintings.load(context, phase) }
    Canvas(modifier.clipToBounds()) {
        drawRect(Hue.Raised)
        val own = picture
        if (photo != null) {
            if (own == null) return@Canvas
            val k = maxOf(size.width / own.width, size.height / own.height)
            val w = (own.width * k).roundToInt()
            val h = (own.height * k).roundToInt()
            drawImage(
                own, IntOffset.Zero, IntSize(own.width, own.height),
                IntOffset(((size.width - w) / 2).roundToInt(), ((size.height - h) / 2).roundToInt()), IntSize(w, h),
                filterQuality = FilterQuality.Medium
            )
            return@Canvas
        }
        // The stretch of the painting around the summits: 344 is their middle.
        val u = maxOf(size.width / 360f, size.height / 190f)
        val left = ((size.width - 360 * u) / 2).roundToInt()
        val top = size.height / 2 - 352 * u
        Paintings.sky(phase)?.let {
            drawImage(
                it, IntOffset.Zero, IntSize(it.width, it.height), IntOffset(left, top.roundToInt()),
                IntSize((360 * u).roundToInt(), (392 * u).roundToInt()), filterQuality = FilterQuality.Medium
            )
        }
        Paintings.land(phase)?.let {
            drawImage(
                it, IntOffset.Zero, IntSize(it.width, it.height), IntOffset(left, (top + 896f / 3f * u).roundToInt()),
                IntSize((360 * u).roundToInt(), (1504f / 3f * u).roundToInt()), filterQuality = FilterQuality.Medium
            )
        }
    }
}
