package com.amrit.jaago

import com.amrit.jaago.vision.Closeness
import com.amrit.jaago.vision.Doubt
import com.amrit.jaago.vision.Fault
import com.amrit.jaago.vision.ThingReader
import com.amrit.jaago.vision.faultOf
import com.amrit.jaago.vision.likeness
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sin
import kotlin.random.Random

/** What the app makes of the numbers that come out of the two networks. The networks themselves run on the test phone. */
class EyeTest {

    @Test fun `a box lands where the network means it`() {
        // Worked out separately in Python, in the way the network was trained.
        fun box(at: Int, y: Float, x: Float, h: Float, w: Float, vararg want: Double) {
            val got = ThingReader.box(at, y, x, h, w)
            want.forEachIndexed { i, v -> assertEquals("place $at, side $i", v, got[i].toDouble(), .0002) }
        }
        box(0, 0f, 0f, 0f, 0f, -.025, -.025, .05, .05)
        box(1, 0f, 0f, 0f, 0f, -.04, -.0137, .065, .0387)
        box(5, .1f, -.2f, .3f, -.4f, -.0229, -.0636, .0214, .115)
        box(14_399, 0f, 0f, 0f, 0f, .9458, .9042, 1.0292, 1.0708)
        box(14_400, 0f, 0f, 0f, 0f, -.05, -.05, .1, .1)
        box(18_000, .5f, .25f, -.1f, .2f, -.0582, .0643, .3082, .3357)
        box(19_125, 0f, 0f, 0f, 0f, -.4, -.4, .8, .8)
        box(19_205, -.3f, .2f, .1f, 0f, .6, -1.2737, 1.9334, 1.6736)
    }

    @Test fun `one lucky look does not settle it`() {
        val d = Doubt(.4f)
        assertFalse(d.settles(.5f, .2f))
        assertFalse(d.settles(.1f, .2f))
        assertFalse(d.settles(.5f, .2f))
        assertTrue("three of the last four", d.settles(.5f, .2f))
        val sure = Doubt(.4f)
        assertFalse(sure.settles(.8f, .2f))
        assertTrue("two in a row beyond doubt", sure.settles(.8f, .2f))
        val far = Doubt(.4f)
        repeat(6) { assertFalse("only a speck", far.settles(.9f, .01f)) }
    }

    @Test fun `the frame fills on the way there and is full only at the place`() {
        val c = Closeness()
        assertEquals(0f, c.after(.1f), .001f)
        val way = listOf(.2f, .3f, .4f, .45f).map { c.after(it) }
        assertTrue("$way", way.zipWithNext().all { (a, b) -> b > a } && way.last() < 1f)
        assertTrue("one good picture is not enough", c.after(.7f) < 1f)
        assertEquals(1f, listOf(.7f, .7f).map { c.after(it) }.last(), 0f)
        // Another room of the same home reaches one half.
        val other = Closeness()
        repeat(10) { assertTrue(other.after(.5f) < 1f) }
        assertEquals(1f, likeness(floatArrayOf(.6f, .8f), floatArrayOf(.6f, .8f)), .0001f)
    }

    @Test fun `a dark room and a bare wall make no picture to go by`() {
        val n = 64
        val luck = Random(2)
        fun grey(f: (Int, Int) -> Double) = FloatArray(n * n) { (f(it % n, it / n) + luck.nextDouble(-2.0, 2.0)).toFloat().coerceIn(0f, 255f) }
        assertEquals(Fault.DARK, faultOf(grey { x, _ -> 12.0 + x * .2 }, n))
        assertEquals(Fault.PLAIN, faultOf(grey { _, _ -> 180.0 }, n))
        assertEquals("a wall with a shadow on it", Fault.PLAIN, faultOf(grey { x, _ -> 90.0 + x * 1.5 }, n))
        assertNull(faultOf(grey { x, y -> 120.0 + 60 * sin(x * .5) + if (y in 20..40 && x in 10..30) 70 else 0 }, n))
    }
}
