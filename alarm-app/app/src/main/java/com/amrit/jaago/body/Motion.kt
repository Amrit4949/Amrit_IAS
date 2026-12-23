package com.amrit.jaago.body

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sqrt

/** One reading of the accelerometer, in m/s², gravity included. [at] is in seconds. */
class Push(val at: Double, val x: Float, val y: Float, val z: Float) {
    val size: Double get() = sqrt((x * x + y * y + z * z).toDouble())
}

/** Watches the phone move and says how many times something was just done. */
interface Counter {
    /** How many more to count after this reading; nearly always 0. */
    fun feel(p: Push): Int
}

/**
 * The strength of the push, without its direction and without its shaking, compared
 * with what it was over the last seconds. That way it does not matter how the phone
 * is held, nor that no two phones agree on what 9.81 is.
 */
private class Strength(private val cut: Double, private val memory: Double, private val gravityOnly: Boolean) {
    private var last = Double.NaN
    private var one = 0.0
    private var two = 0.0
    private var rest = 0.0
    var dt = 0.0
        private set

    fun of(p: Push): Double {
        val m = p.size
        if (last.isNaN()) {
            val start = if (!gravityOnly || m in 8.8..10.8) m else GRAVITY
            one = start
            two = start
            rest = start
            last = p.at
            return 0.0
        }
        dt = (p.at - last).coerceIn(0.0, .1)
        last = p.at
        val k = 1 - exp(-2 * PI * cut * dt)
        one += (m - one) * k
        two += (one - two) * k
        rest += (two - rest) * dt / memory
        if (gravityOnly) rest = rest.coerceIn(9.2, 10.4)
        return two - rest
    }
}

/**
 * Squats. Standing up takes one broad push from the legs, and that push is what is
 * counted: its strength added up over its length. Tapping, turning or trembling the
 * phone gives short peaks that never add up to as much. Checked against 39 sets of
 * ten squats recorded with real phones (design/README.md).
 */
class SquatCounter : Counter {
    private val strength = Strength(cut = 1.6, memory = 5.0, gravityOnly = true)
    private var since = Double.NaN
    private var area = 0.0
    private var top = 0.0
    private var last = Double.NEGATIVE_INFINITY

    override fun feel(p: Push): Int {
        val a = strength.of(p)
        if (since.isNaN()) {
            if (a <= EDGE) return 0
            since = p.at
            area = 0.0
            top = 0.0
        }
        area += a * strength.dt
        top = maxOf(top, a)
        if (a >= EDGE) return 0
        val long = p.at - since
        since = Double.NaN
        if (area <= AREA || top <= PEAK || long <= SHORT || long >= LONG || p.at - last <= GAP) return 0
        last = p.at
        return 1
    }

    private companion object {
        const val EDGE = .15
        const val AREA = .4
        const val PEAK = .9
        const val SHORT = .3
        const val LONG = 2.6
        const val GAP = 1.0
    }
}

/**
 * Steps. Every step is one peak, and only peaks in the rhythm of walking count: the
 * first four are held back until the fourth has come, so that picking the phone up
 * is not a walk. Hard shaking is far stronger than any step and starts it all over.
 * Checked against walks whose steps were measured in the shoes (design/README.md).
 */
class StepCounter : Counter {
    private val strength = Strength(cut = 3.0, memory = 1.6, gravityOnly = false)
    private var up = false
    private var top = 0.0
    private var at = 0.0
    private var last = Double.NEGATIVE_INFINITY
    private var run = 0

    override fun feel(p: Push): Int {
        val a = strength.of(p)
        if (!up) {
            if (a > PEAK) {
                up = true
                top = a
                at = p.at
            }
            return 0
        }
        if (a > top) {
            top = a
            at = p.at
        }
        if (a > 0) return 0
        up = false
        val gap = at - last
        if (top > SHAKEN) {
            run = 0
            last = at
            return 0
        }
        if (gap < SHORT) {
            if (gap < SHORT / 2) last = at
            return 0
        }
        last = at
        run = if (gap < LONG) run + 1 else 1
        return if (run < IN_A_ROW) 0 else if (run == IN_A_ROW) IN_A_ROW else 1
    }

    private companion object {
        const val PEAK = .48
        const val SHAKEN = 8.0
        const val SHORT = .30
        const val LONG = 1.4
        const val IN_A_ROW = 4
    }
}

/**
 * Shakes. One shake is there and back again: the phone is thrown hard one way, then
 * hard the other way. Gravity is taken out first, so turning it over is not a shake.
 */
class ShakeCounter : Counter {
    private var last = Double.NaN
    private val down = DoubleArray(3)
    /** The throw that is going on: where it was strongest, and since when. */
    private val way = DoubleArray(3)
    private var since = Double.NEGATIVE_INFINITY
    private var turns = 0

    override fun feel(p: Push): Int {
        val now = doubleArrayOf(p.x.toDouble(), p.y.toDouble(), p.z.toDouble())
        if (last.isNaN()) {
            now.copyInto(down)
            last = p.at
            return 0
        }
        val k = 1 - exp(-(p.at - last).coerceIn(0.0, .1) / .4)
        last = p.at
        for (i in 0..2) {
            down[i] += (now[i] - down[i]) * k
            now[i] -= down[i]
        }
        val force = length(now)
        if (force < HARD) return 0
        val gap = p.at - since
        if (gap > SLOW) {
            // The first throw after a rest counts only once it has come back.
            turns = 0
        } else {
            val along = now[0] * way[0] + now[1] * way[1] + now[2] * way[2]
            if (along > -.35 * force * length(way)) {
                if (force > length(way)) now.copyInto(way)
                return 0
            }
            if (gap < FAST) return 0
            turns++
        }
        now.copyInto(way)
        since = p.at
        return if (turns > 0 && turns % 2 == 0) 1 else 0
    }

    private fun length(v: DoubleArray) = sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2])

    private companion object {
        const val HARD = 8.0
        const val FAST = .035
        const val SLOW = .6
    }
}

private const val GRAVITY = 9.81
