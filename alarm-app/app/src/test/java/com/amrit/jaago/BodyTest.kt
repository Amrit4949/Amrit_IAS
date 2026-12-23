package com.amrit.jaago

import com.amrit.jaago.body.Push
import com.amrit.jaago.body.ShakeCounter
import com.amrit.jaago.body.SquatCounter
import com.amrit.jaago.body.StepCounter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** The three counters, fed with movements worked out by hand. The real recordings are in design/README.md. */
class BodyTest {

    private class Felt(val steps: Int, val shakes: Int, val squats: Int) {
        override fun toString() = "$steps steps, $shakes shakes, $squats squats"
    }

    /** Fifty readings a second, with the noise of a real sensor. */
    private fun feel(moves: Sequence<Push>): Felt {
        val luck = Random(3)
        fun noise() = luck.nextDouble(-.06, .06).toFloat()
        val steps = StepCounter()
        val shakes = ShakeCounter()
        val squats = SquatCounter()
        var a = 0
        var b = 0
        var c = 0
        for (m in moves) {
            val p = Push(m.at, m.x + noise(), m.y + noise(), m.z + noise())
            a += steps.feel(p)
            b += shakes.feel(p)
            c += squats.feel(p)
        }
        return Felt(a, b, c)
    }

    @Test fun `every squat is counted once, however the phone is held`() {
        for (tilt in listOf(0.0, 45.0, 90.0, 160.0)) for (n in listOf(5, 15)) {
            val felt = feel(Moves.squats(n, tilt))
            assertEquals("tilt $tilt: $felt", n, felt.squats)
        }
    }

    @Test fun `a walk is counted step by step`() {
        for (pace in listOf(1.5, 1.8, 2.1)) {
            val felt = feel(Moves.walk(40, pace))
            assertTrue("at $pace a second: $felt", felt.steps in 39..41)
            assertEquals("at $pace a second: $felt", 0, felt.squats)
        }
    }

    @Test fun `three steps are not a walk yet`() = assertEquals(0, feel(Moves.walk(3, 1.8)).steps)

    @Test fun `one shake is there and back`() {
        for (a in listOf(2.5, 3.0, 4.0)) {
            val felt = feel(Moves.shake(30, a))
            assertTrue("$a a second: $felt", felt.shakes in 28..31)
        }
    }

    @Test fun `a phone that lies there or is turned over does nothing`() {
        feel(Moves.rest(60.0)).let { assertEquals("0 steps, 0 shakes, 0 squats", it.toString()) }
        val over = Moves.play(20.0) { t -> (PI * t / 2).let { f -> Triple(G * sin(f), 0.0, G * cos(f)) } }
        feel(over).let { assertEquals("$it", 0, it.shakes + it.squats) }
    }

    @Test fun `typing on the screen counts for nothing`() {
        val taps = Moves.play(20.0) { t -> Triple(0.0, 0.0, G + if (t % .4 < .04) 1.2 else 0.0) }
        feel(taps).let { assertEquals("$it", 0, it.steps + it.shakes + it.squats) }
    }
}

private const val G = 9.81

/** Movements as the sensor would feel them. */
object Moves {

    fun play(seconds: Double, from: Double = 1000.0, how: (Double) -> Triple<Double, Double, Double>): Sequence<Push> =
        (0 until (seconds * 50).toInt()).asSequence().map { i ->
            val t = i * .02
            how(t).let { (x, y, z) -> Push(from + t, x.toFloat(), y.toFloat(), z.toFloat()) }
        }

    fun rest(seconds: Double) = play(seconds) { Triple(0.0, 0.0, G) }

    /** Down forty centimetres and up again in 1.8 seconds, and a short breath. */
    fun squats(n: Int, tilt: Double = 0.0): Sequence<Push> = play(1.0 + n * 2.4 + 1) { t ->
        val u = (t - 1) % 2.4
        val push = if (t < 1 || t >= 1 + n * 2.4 || u > 1.8) 0.0 else -.2 * (2 * PI / 1.8) * (2 * PI / 1.8) * cos(2 * PI * u / 1.8)
        val a = tilt * PI / 180
        Triple((G + push) * sin(a), 0.0, (G + push) * cos(a))
    }

    /** [n] steps, [pace] of them in a second. */
    fun walk(n: Int, pace: Double): Sequence<Push> = play(1.0 + n / pace + 1) { t ->
        val on = t >= 1 && t < 1 + n / pace
        Triple(0.0, if (on) .5 * sin(PI * pace * t) else 0.0, G + if (on) 2.4 * sin(2 * PI * pace * (t - 1)) else 0.0)
    }

    /** [n] times there and back, [pace] of them in a second, twelve centimetres wide. */
    fun shake(n: Int, pace: Double): Sequence<Push> = play(1.0 + n / pace + 1) { t ->
        val w = 2 * PI * pace
        val on = t >= 1 && t < 1 + n / pace
        val push = if (on) .06 * w * w * sin(w * (t - 1)) else 0.0
        Triple(push, .2 * push, G)
    }
}
