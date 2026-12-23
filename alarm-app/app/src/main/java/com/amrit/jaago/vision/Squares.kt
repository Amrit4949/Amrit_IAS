package com.amrit.jaago.vision

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * The largest square from the middle of a picture, turned upright: what the window on
 * the screen shows. [turn] is how far the picture has to be turned clockwise.
 */
internal fun middleSquare(from: Bitmap, turn: Int): Bitmap {
    val side = minOf(from.width, from.height)
    // The middle stays the middle however it is turned.
    val m = Matrix().apply {
        postTranslate(-from.width / 2f, -from.height / 2f)
        postRotate(turn.toFloat())
        postTranslate(side / 2f, side / 2f)
    }
    val out = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
    Canvas(out).drawBitmap(from, m, Paint(Paint.FILTER_BITMAP_FLAG))
    return out
}

/** Smaller in steps of one half, so that nothing between the pixels is lost. */
internal fun shrink(from: Bitmap, to: Int): Bitmap {
    var b = from
    while (b.width >= 2 * to && b.height >= 2 * to) b = Bitmap.createScaledBitmap(b, b.width / 2, b.height / 2, true)
    return if (b.width == to && b.height == to) b else Bitmap.createScaledBitmap(b, to, to, true)
}

/** What is wrong with a picture that has to be recognised tomorrow. */
enum class Fault { DARK, PLAIN }

/** A dark picture or a bare wall looks like many others. Null when it is good enough. */
internal fun faultOf(square: Bitmap): Fault? {
    val n = 64
    val px = IntArray(n * n)
    shrink(square, n).getPixels(px, 0, n, 0, 0, n, n)
    val grey = FloatArray(px.size) { i -> ((px[i] shr 16 and 255) * .3f + (px[i] shr 8 and 255) * .59f + (px[i] and 255) * .11f) }
    return faultOf(grey, n)
}

/** The same on [n] by [n] grey values from 0 to 255. */
internal fun faultOf(grey: FloatArray, n: Int): Fault? {
    val mean = grey.average()
    if (mean < 28) return Fault.DARK
    val spread = sqrt(grey.sumOf { (it - mean) * (it - mean) } / grey.size)
    var edges = 0
    for (y in 0 until n - 1) for (x in 0 until n - 1) {
        val here = grey[y * n + x]
        if (abs(grey[y * n + x + 1] - here) > 14 || abs(grey[(y + 1) * n + x] - here) > 14) edges++
    }
    return if (spread < 12 || edges < n * n / 50) Fault.PLAIN else null
}
