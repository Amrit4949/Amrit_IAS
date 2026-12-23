package com.amrit.jaago.vision

import android.content.Context
import android.graphics.Bitmap
import java.io.Closeable
import kotlin.math.sqrt

/**
 * Turns the picture of a place into 1,024 numbers. Two pictures of the same place
 * give nearly the same ones, whatever stands on the shelf today. The network is a
 * MobileNetV3.
 */
class PlaceReader(context: Context) : Closeable {

    private val net = Net(context, "places.tflite")
    private val input = room(SIDE * SIDE * 3 * 4)
    private val output = room(NUMBERS * 4)
    private val pixels = IntArray(SIDE * SIDE)

    fun read(square: Bitmap): FloatArray {
        shrink(square, SIDE).getPixels(pixels, 0, SIDE, 0, 0, SIDE, SIDE)
        input.rewind()
        for (p in pixels) {
            input.putFloat((p shr 16 and 255) / 255f)
            input.putFloat((p shr 8 and 255) / 255f)
            input.putFloat((p and 255) / 255f)
        }
        net.run(input, mapOf(0 to output))
        val v = FloatArray(NUMBERS)
        output.apply { rewind() }.asFloatBuffer().get(v)
        var sum = 0.0
        for (x in v) sum += x * x
        val k = (1 / sqrt(sum.coerceAtLeast(1e-9))).toFloat()
        for (i in v.indices) v[i] *= k
        return v
    }

    override fun close() = net.close()

    private companion object {
        const val SIDE = 224
        const val NUMBERS = 1024
    }
}

/** From 0, nothing in common, to 1, the same picture. */
internal fun likeness(a: FloatArray, b: FloatArray): Float {
    var sum = 0f
    for (i in a.indices) sum += a[i] * b[i]
    return sum
}

/** Watches the likeness over the last three pictures, so that one lucky blur is not enough. */
class Closeness {
    private val last = ArrayDeque<Float>()

    /** How near the place is now, from 0 to 1. At 1 it is found. */
    fun after(likeness: Float): Float {
        last.addLast(likeness)
        if (last.size > 3) last.removeFirst()
        val mean = last.sum() / 3
        return ((mean - FAR) / (SAME - FAR)).coerceIn(0f, 1f)
    }

    private companion object {
        /** Other places hardly ever reach .52, the same one under another lamp has .75 (design/README.md). */
        const val SAME = .55f
        const val FAR = .15f
    }
}
