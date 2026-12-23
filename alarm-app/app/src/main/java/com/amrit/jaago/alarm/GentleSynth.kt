package com.amrit.jaago.alarm

import com.amrit.jaago.model.GentleSound
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Generates the gentle first-minute sound: temple bells, a tanpura drone or
 * a raga melody. Warm and calm, so the sleeper surfaces slowly.
 */
class GentleSynth(private val kind: GentleSound) {

    private var sampleIndex: Long = 0
    private var phase1 = 0.0
    private var phase2 = 0.0
    private var phase3 = 0.0
    private var phase4 = 0.0

    fun render(out: ShortArray, count: Int) {
        for (i in 0 until count) {
            val t = sampleIndex.toDouble() / SAMPLE_RATE
            val value = when (kind) {
                GentleSound.BELLS -> bells(t)
                GentleSound.TANPURA -> tanpura(t)
                GentleSound.RAGA -> raga(t)
            }
            val gain = rampGain(t)
            out[i] = (clip(value) * gain * PEAK).toInt().toShort()
            sampleIndex++
        }
    }

    private fun rampGain(t: Double): Double =
        if (t >= RAMP) 1.0 else 0.05 + 0.95 * (t / RAMP)

    /**
     * Temple bells: a struck bell has odd and even harmonics that decay at different
     * rates. A new strike every 4.5 seconds, with a slight pitch variation.
     */
    private fun bells(t: Double): Double {
        val period = 4.5
        val cycle = t % period
        val strike = t.toLong() / period.toLong()
        val pitchShift = 1.0 + 0.008 * sin(strike.toDouble() * 1.7)
        val base = 523.0 * pitchShift
        step(base, base * 2.76, base * 5.4, base * 8.93)
        val env1 = exp(-cycle * 1.2)
        val env2 = exp(-cycle * 2.8)
        val env3 = exp(-cycle * 5.0)
        val env4 = exp(-cycle * 7.5)
        return 0.4 * sine(phase1) * env1 +
            0.25 * sine(phase2) * env2 +
            0.15 * sine(phase3) * env3 +
            0.08 * sine(phase4) * env4
    }

    /**
     * Tanpura drone: four strings tuned Pa-Sa-Sa-Sa (a fifth apart), each with a
     * slow pluck cycle and characteristic overtone shimmer from the bridge contact.
     */
    private fun tanpura(t: Double): Double {
        val sa = 130.81
        val pa = sa * 1.5
        val pluck1 = pluckEnv(t, 3.3, 0.0)
        val pluck2 = pluckEnv(t, 3.3, 0.8)
        val pluck3 = pluckEnv(t, 3.3, 1.6)
        val pluck4 = pluckEnv(t, 3.3, 2.4)
        step(pa, sa, sa * 2.0, sa * 0.5)
        val shimmer = 1.0 + 0.3 * sin(TWO_PI * 0.7 * t)
        return 0.3 * sine(phase1) * pluck1 * shimmer +
            0.25 * sine(phase2) * pluck2 +
            0.2 * sine(phase3) * pluck3 +
            0.15 * sine(phase4) * pluck4
    }

    /**
     * Raga Bhairav melody: a slow ascending flute line (Sa Re Ga Ma Pa) over a
     * tanpura drone. The melody uses komal Re and komal Dha, the signature of Bhairav.
     */
    private fun raga(t: Double): Double {
        val sa = 261.63
        val drone = tanpuraDrone(t, sa)
        val melody = fluteMelody(t, sa)
        return 0.4 * drone + 0.6 * melody
    }

    private fun tanpuraDrone(t: Double, sa: Double): Double {
        val pa = sa * 1.5
        step(sa * 0.5, pa * 0.5, sa, 0.0)
        val pluck = pluckEnv(t, 4.0, 0.0)
        return (0.35 * sine(phase1) + 0.25 * sine(phase2) + 0.15 * sine(phase3)) * pluck
    }

    private fun fluteMelody(t: Double, sa: Double): Double {
        val komalRe = sa * 256.0 / 243.0
        val ga = sa * 32.0 / 27.0
        val ma = sa * 4.0 / 3.0
        val pa = sa * 3.0 / 2.0
        val komalDha = sa * 128.0 / 81.0
        val notes = doubleArrayOf(sa, komalRe, ga, ma, pa, komalDha, pa, ma, ga, komalRe, sa, sa)
        val noteDuration = 2.5
        val totalCycle = notes.size * noteDuration
        val pos = t % totalCycle
        val noteIndex = (pos / noteDuration).toInt().coerceIn(0, notes.lastIndex)
        val noteTime = pos - noteIndex * noteDuration
        val freq = notes[noteIndex]
        val nextFreq = notes[(noteIndex + 1).coerceAtMost(notes.lastIndex)]
        val glide = if (noteTime > noteDuration - 0.3) {
            val g = (noteTime - (noteDuration - 0.3)) / 0.3
            freq + (nextFreq - freq) * g
        } else freq

        val vibrato = 1.0 + 0.012 * sin(TWO_PI * 5.2 * t)
        val f = glide * vibrato
        step(0.0, 0.0, 0.0, f)
        val breath = 0.04 * sin(TWO_PI * 37.0 * t) * exp(-noteTime * 3.0)
        val env = if (noteTime < 0.15) noteTime / 0.15 else exp(-(noteTime - 0.15) * 0.25)
        return (sine(phase4) + breath) * env
    }

    private fun pluckEnv(t: Double, period: Double, offset: Double): Double {
        val cycle = ((t + period - offset) % period)
        return exp(-cycle * 1.5) * 0.7 + 0.3
    }

    private fun step(f1: Double, f2: Double, f3: Double, f4: Double) {
        phase1 = wrap(phase1 + TWO_PI * f1 / SAMPLE_RATE)
        phase2 = wrap(phase2 + TWO_PI * f2 / SAMPLE_RATE)
        phase3 = wrap(phase3 + TWO_PI * f3 / SAMPLE_RATE)
        phase4 = wrap(phase4 + TWO_PI * f4 / SAMPLE_RATE)
    }

    private fun wrap(p: Double): Double = if (p >= TWO_PI) p - TWO_PI else p
    private fun sine(p: Double): Double = sin(p)
    private fun clip(v: Double): Double = v.coerceIn(-1.0, 1.0)

    companion object {
        const val SAMPLE_RATE = 44100
        private const val TWO_PI = 2.0 * PI
        private const val PEAK = 28000.0
        private const val RAMP = 3.0
    }
}
