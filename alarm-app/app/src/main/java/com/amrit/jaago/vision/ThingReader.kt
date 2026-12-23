package com.amrit.jaago.vision

import android.content.Context
import android.graphics.Bitmap
import com.amrit.jaago.model.Item
import java.io.Closeable
import kotlin.math.exp
import kotlin.math.pow

/** Something the camera sees, how sure that is, and where: all four sides as parts of the picture, 0 to 1. */
class Sight(val item: Item, val sure: Float, val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val area: Float get() = (right - left).coerceAtLeast(0f) * (bottom - top).coerceAtLeast(0f)
}

/**
 * Finds things in a picture. The network is EfficientDet-Lite0. For 19,206 places in
 * the picture it says how much each looks like each of 90 kinds of things.
 */
class ThingReader(context: Context) : Closeable {

    private val net = Net(context, "things.tflite")
    private val input = room(SIDE * SIDE * 3)
    private val scores = room(PLACES * KINDS * 4)
    private val boxes = room(PLACES * 4 * 4)
    private val pixels = IntArray(SIDE * SIDE)

    /** The best sight of each of the [items], however unsure it is. */
    fun look(square: Bitmap, items: Collection<Item>): List<Sight> {
        shrink(square, SIDE).getPixels(pixels, 0, SIDE, 0, 0, SIDE, SIDE)
        input.rewind()
        for (p in pixels) {
            input.put((p shr 16).toByte())
            input.put((p shr 8).toByte())
            input.put(p.toByte())
        }
        net.run(input, mapOf(0 to scores, 1 to boxes))
        val s = scores.apply { rewind() }.asFloatBuffer()
        val b = boxes.apply { rewind() }.asFloatBuffer()
        return items.map { item ->
            var best = 0f
            var at = 0
            for (kind in item.classes) for (i in 0 until PLACES) {
                val v = s.get(i * KINDS + kind)
                if (v > best) {
                    best = v
                    at = i
                }
            }
            val (left, top, right, bottom) = box(at, b.get(at * 4), b.get(at * 4 + 1), b.get(at * 4 + 2), b.get(at * 4 + 3))
            Sight(item, best, left, top, right, bottom)
        }
    }

    override fun close() = net.close()

    internal companion object {
        const val SIDE = 320
        const val KINDS = 90
        const val PLACES = 19_206
        private val WIDER = doubleArrayOf(1.0, 1.4, .7)
        private val HIGHER = doubleArrayOf(1.0, .7, 1.4)

        /**
         * Where place number [index] is, once the network has moved it by [y] and [x] and
         * stretched it by [h] and [w]. The places lie on five grids, from fine to coarse,
         * nine shapes in every cell.
         */
        fun box(index: Int, y: Float, x: Float, h: Float, w: Float): FloatArray {
            var i = index
            for (level in 3..7) {
                val cell = 1 shl level
                val n = (SIDE + cell - 1) / cell
                if (i >= n * n * 9) {
                    i -= n * n * 9
                    continue
                }
                val shape = i % 9
                val base = 3.0 * cell * 2.0.pow(shape / 3 / 3.0)
                val high = base * HIGHER[shape % 3]
                val wide = base * WIDER[shape % 3]
                val cy = y * high + (i / 9 / n + .5) * cell
                val cx = x * wide + (i / 9 % n + .5) * cell
                val dy = exp(h.toDouble()) * high / 2
                val dx = exp(w.toDouble()) * wide / 2
                return floatArrayOf(
                    ((cx - dx) / SIDE).toFloat(), ((cy - dy) / SIDE).toFloat(), ((cx + dx) / SIDE).toFloat(), ((cy + dy) / SIDE).toFloat()
                )
            }
            return FloatArray(4)
        }
    }
}

/**
 * One look can be wrong. A thing counts as found when three of the last four pictures
 * showed it, or two in a row beyond doubt, and it was not just a speck far away.
 */
class Doubt(private val need: Float) {
    private val last = ArrayDeque<Float>()

    fun settles(sure: Float, area: Float): Boolean {
        last.addLast(if (area >= SPECK) sure else 0f)
        if (last.size > 4) last.removeFirst()
        return last.count { it >= need } >= 3 || last.size >= 2 && last.takeLast(2).all { it >= need + .2f }
    }

    private companion object {
        const val SPECK = .03f
    }
}
