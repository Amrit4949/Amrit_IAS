package com.amrit.jaago.alarm

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.amrit.jaago.model.AmbientSound

object AmbientPlayer {

    private var track: AudioTrack? = null
    private var thread: Thread? = null
    @Volatile private var running = false
    private val handler = Handler(Looper.getMainLooper())
    private var fadeTask: Runnable? = null

    fun play(mix: Map<AmbientSound, Float>) {
        stop()
        if (mix.isEmpty() || mix.values.all { it <= 0f }) return
        running = true
        val synth = AmbientSynth(mix)
        val bufSize = AudioTrack.getMinBufferSize(
            AmbientSynth.SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(8192)
        val t = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(AmbientSynth.SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build()
            )
            .setBufferSizeInBytes(bufSize * 2)
            .build()
        track = t
        t.play()
        thread = Thread({
            val frames = bufSize / 2
            val buf = ShortArray(frames)
            while (running) {
                synth.render(buf, frames)
                if (running) t.write(buf, 0, frames)
            }
        }, "AmbientPlay").also { it.start() }
    }

    fun fadeOut(durationMs: Long) {
        val t = track ?: return
        val steps = 20
        val interval = durationMs / steps
        var step = 0
        fadeTask = object : Runnable {
            override fun run() {
                step++
                val vol = 1f - step.toFloat() / steps
                runCatching { t.setVolume(vol.coerceIn(0f, 1f)) }
                if (step < steps && running) handler.postDelayed(this, interval)
                else stop()
            }
        }
        handler.postDelayed(fadeTask!!, interval)
    }

    fun stop() {
        running = false
        fadeTask?.let { handler.removeCallbacks(it) }
        fadeTask = null
        thread?.let { t -> runCatching { t.join(400) } }
        thread = null
        track?.let { t ->
            runCatching { if (t.state == AudioTrack.STATE_INITIALIZED) t.stop() }
            runCatching { t.release() }
        }
        track = null
    }

    val isPlaying get() = running
}
