package com.amrit.jaago.ui.scene

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.amrit.jaago.R

/**
 * The huge clock numerals. Their height never changes; the width axis of the
 * typeface stretches or narrows them until they fill the line exactly.
 */
class Numerals(context: Context) {

    private val face: Typeface = ResourcesCompat.getFont(context, R.font.arise_num) ?: Typeface.DEFAULT
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = face }

    /** Advance of each character, per em, at a few widths. Between them it is a straight line. */
    private class Widths(val byChar: Map<Char, FloatArray>)

    private val tables = HashMap<Int, Widths>()

    private fun table(weight: Int): Widths = tables.getOrPut(weight) {
        val map = CHARS.associateWith { FloatArray(STOPS.size) }
        paint.textSize = 200f
        STOPS.forEachIndexed { i, w ->
            setAxes(w, weight)
            CHARS.forEach { c -> map.getValue(c)[i] = paint.measureText(c.toString()) / 200f }
        }
        Widths(map)
    }

    private var axes = ""

    private fun setAxes(width: Float, weight: Int) {
        val wanted = "'wdth' $width, 'wght' $weight"
        if (wanted == axes) return
        // Setting the axes swaps the typeface for a derived one. Start from the
        // original each time, or the derivations would pile up.
        paint.typeface = face
        paint.fontVariationSettings = wanted
        axes = wanted
    }

    private fun advance(table: Widths, c: Char, width: Float): Float {
        val row = table.byChar[c] ?: table.byChar.getValue('0')
        val x = width.coerceIn(STOPS.first(), STOPS.last())
        var i = 0
        while (i < STOPS.size - 2 && x > STOPS[i + 1]) i++
        val t = (x - STOPS[i]) / (STOPS[i + 1] - STOPS[i])
        return row[i] + (row[i + 1] - row[i]) * t
    }

    private fun length(table: Widths, text: String, width: Float): Float =
        text.sumOf { (advance(table, it, width) + TRACKING).toDouble() }.toFloat() - TRACKING

    /** The width-axis value that makes [text] exactly [target] wide at [size]. */
    fun fit(text: String, size: Float, target: Float, weight: Int): Float {
        val t = table(weight)
        var lo = STOPS.first()
        var hi = STOPS.last()
        repeat(16) {
            val mid = (lo + hi) / 2
            if (length(t, text, mid) * size > target) hi = mid else lo = mid
        }
        return lo
    }

    /** Real length of [text] once fitted: very short texts cannot always fill the line. */
    fun measure(text: String, size: Float, target: Float, weight: Int): Float =
        length(table(weight), text, fit(text, size, target, weight)) * size

    fun draw(
        canvas: Canvas,
        text: String,
        left: Float,
        baseline: Float,
        size: Float,
        target: Float,
        weight: Int,
        shader: Shader?,
        alpha: Float = 1f,
        color: Int = 0xFFFFFFFF.toInt()
    ) {
        if (text.isEmpty() || alpha <= 0f) return
        val t = table(weight)
        val width = fit(text, size, target, weight)
        setAxes(width, weight)
        paint.textSize = size
        paint.shader = shader
        paint.color = color
        paint.alpha = (alpha * 255).toInt().coerceIn(0, 255)
        var x = left
        for (c in text) {
            canvas.drawText(c.toString(), x, baseline, paint)
            x += (advance(t, c, width) + TRACKING) * size
        }
        paint.shader = null
    }

    companion object {
        private const val CHARS = "0123456789:+-−×÷=.,()? %"
        private val STOPS = floatArrayOf(25f, 40f, 55f, 70f, 85f, 100f, 112f, 125f, 138f, 151f)
        private const val TRACKING = -.03f

        // hhea of the typeface, per em
        private const val ASCENT = .966f
        private const val DESCENT = .286f

        /** Where the digits stand for a block whose top edge is at [top]. */
        fun baseline(top: Float, size: Float, pad: Float): Float =
            top + pad + (.72f * size - (ASCENT + DESCENT) * size) / 2 + ASCENT * size

        fun gradient(top: Float, size: Float, pad: Float, colors: IntArray, stops: FloatArray): LinearGradient =
            LinearGradient(0f, top, 0f, top + 2 * pad + .72f * size, colors, stops, Shader.TileMode.CLAMP)
    }
}
