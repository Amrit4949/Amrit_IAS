package com.amrit.jaago.alarm

import com.amrit.jaago.model.AmbientSound
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates loopable ambient textures for wind-down. Each sound is a mix of
 * filtered noise and slow modulation, designed to fade into the background.
 */
class AmbientSynth(private val mix: Map<AmbientSound, Float>) {

    private var sampleIndex: Long = 0
    private val rand = Random(System.nanoTime())
    private var noiseState = 0.0
    private var brownState = 0.0

    fun render(out: ShortArray, count: Int) {
        for (i in 0 until count) {
            val t = sampleIndex.toDouble() / SAMPLE_RATE
            var value = 0.0
            for ((sound, level) in mix) {
                if (level <= 0f) continue
                value += level * when (sound) {
                    AmbientSound.RAIN -> rain(t)
                    AmbientSound.RIVER -> river(t)
                    AmbientSound.TANPURA -> tanpura(t)
                    AmbientSound.FOREST -> forest(t)
                    AmbientSound.FAN -> fan(t)
                }
            }
            out[i] = (clip(value) * PEAK).toInt().toShort()
            sampleIndex++
        }
    }

    private fun rain(t: Double): Double {
        val drop = white() * 0.3
        val patter = if ((t * 11.0) % 1.0 < 0.03) white() * 0.6 else 0.0
        val wash = brown() * 0.5
        val swell = 0.7 + 0.3 * sin(TWO_PI * 0.08 * t)
        return (drop + patter + wash) * swell
    }

    private fun river(t: Double): Double {
        val flow = brown() * 0.6
        val ripple = white() * 0.15 * (0.5 + 0.5 * sin(TWO_PI * 0.3 * t))
        val gurgle = sin(TWO_PI * (180.0 + 40.0 * sin(TWO_PI * 0.7 * t)) * t / SAMPLE_RATE) * 0.1
        return flow + ripple + gurgle
    }

    private fun tanpura(t: Double): Double {
        val sa = 65.41
        val pa = sa * 1.5
        val pluck1 = pluckEnv(t, 5.0, 0.0)
        val pluck2 = pluckEnv(t, 5.0, 1.25)
        val pluck3 = pluckEnv(t, 5.0, 2.5)
        val pluck4 = pluckEnv(t, 5.0, 3.75)
        val shimmer = 1.0 + 0.25 * sin(TWO_PI * 0.5 * t)
        return 0.3 * sin(TWO_PI * pa * t / SAMPLE_RATE + sampleIndex * TWO_PI * pa / SAMPLE_RATE) * pluck1 * shimmer +
            0.25 * sin(TWO_PI * sa * t / SAMPLE_RATE + sampleIndex * TWO_PI * sa / SAMPLE_RATE) * pluck2 +
            0.2 * sin(sampleIndex * TWO_PI * sa * 2.0 / SAMPLE_RATE) * pluck3 +
            0.15 * sin(sampleIndex * TWO_PI * sa * 0.5 / SAMPLE_RATE) * pluck4
    }

    private fun forest(t: Double): Double {
        val wind = brown() * 0.3 * (0.6 + 0.4 * sin(TWO_PI * 0.05 * t))
        val bird1 = if ((t % 8.0) in 3.0..3.4) sin(TWO_PI * (2200.0 + 400.0 * sin(TWO_PI * 12.0 * t)) * t / SAMPLE_RATE) * 0.15 else 0.0
        val bird2 = if ((t % 11.0) in 5.0..5.2) sin(TWO_PI * (3100.0 + 200.0 * sin(TWO_PI * 8.0 * t)) * t / SAMPLE_RATE) * 0.1 else 0.0
        val leaves = white() * 0.08 * (0.5 + 0.5 * sin(TWO_PI * 0.12 * t))
        return wind + bird1 + bird2 + leaves
    }

    private fun fan(t: Double): Double {
        val base = brown() * 0.55
        val hum = sin(TWO_PI * 60.0 * t / SAMPLE_RATE + sampleIndex * TWO_PI * 60.0 / SAMPLE_RATE) * 0.08
        val wobble = 0.95 + 0.05 * sin(TWO_PI * 0.9 * t)
        return (base + hum) * wobble
    }

    private fun white(): Double {
        noiseState = rand.nextDouble() * 2.0 - 1.0
        return noiseState
    }

    private fun brown(): Double {
        brownState += (rand.nextDouble() * 2.0 - 1.0) * 0.05
        brownState *= 0.998
        return brownState.coerceIn(-1.0, 1.0)
    }

    private fun pluckEnv(t: Double, period: Double, offset: Double): Double {
        val cycle = ((t + period - offset) % period)
        return exp(-cycle * 0.8) * 0.6 + 0.4
    }

    private fun clip(v: Double): Double = v.coerceIn(-1.0, 1.0)

    companion object {
        const val SAMPLE_RATE = 44100
        private const val TWO_PI = 2.0 * PI
        private const val PEAK = 24000.0
    }
}
