package com.amrit.jaago.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.util.Log
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.GentleSound
import com.amrit.jaago.model.SoundProfile

/**
 * Owns the noise and the buzzing. Created and destroyed by AlarmService, and also
 * used by the editor to preview a tone.
 */
class AlarmPlayer(private val context: Context) {

    private val rampHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private var track: AudioTrack? = null
    private var renderThread: Thread? = null
    private var mediaPlayer: MediaPlayer? = null
    @Volatile private var running = false

    private var previousAlarmVolume: Int? = null
    private var targetVolume: Int? = null
    @Volatile private var level = 1f

    @Volatile private var inGentlePhase = false
    private var escalateTask: Runnable? = null
    private var torchOn = false

    /**
     * [volumePercent] sets the alarm stream for the duration of the ring and is
     * restored afterwards; null leaves the phone's volume alone (used by previews).
     */
    fun start(
        profile: SoundProfile,
        volumePercent: Int?,
        vibrate: Boolean,
        extraLoud: Boolean,
        rampSeconds: Int = 0
    ) {
        stop()
        running = true
        synthIsFallback = false
        level = 1f
        inGentlePhase = false
        if (volumePercent != null) {
            setAlarmVolume(volumePercent)
            takeFocus()
        }
        if (profile == SoundProfile.SYSTEM) startRingtone(rampSeconds) else startSynth(profile, extraLoud, rampSeconds)
        buzzes = vibrate
        buzzing = false
        setStill(false)
    }

    fun start(alarm: Alarm) {
        if (alarm.gentleFirst) {
            startGentle(alarm)
        } else {
            start(alarm.sound, alarm.volumePercent, alarm.vibrate, alarm.extraLoud, alarm.rampSeconds)
        }
        if (alarm.flashTorch) startTorch()
        if (alarm.speakTime) speakTime(alarm)
    }

    private fun startGentle(alarm: Alarm) {
        stop()
        running = true
        synthIsFallback = false
        inGentlePhase = true
        level = 1f
        setAlarmVolume((alarm.volumePercent * 0.5f).toInt().coerceAtLeast(20))
        takeFocus()
        startGentleSynth(alarm.gentleSound)
        buzzes = false
        buzzing = false
        val task = Runnable { escalateToSiren(alarm) }
        escalateTask = task
        rampHandler.postDelayed(task, GENTLE_DURATION_MS)
    }

    private fun escalateToSiren(alarm: Alarm) {
        if (!running) return
        inGentlePhase = false
        renderThread?.let { running = false; it.join(400); running = true }
        track?.let { t -> runCatching { if (t.state == AudioTrack.STATE_INITIALIZED) t.stop() }; runCatching { t.release() } }
        track = null
        setAlarmVolume(alarm.volumePercent)
        val profile = if (alarm.sound == SoundProfile.SYSTEM) SoundProfile.DEEP else alarm.sound
        startSynth(profile, alarm.extraLoud, 0)
        buzzes = alarm.vibrate
        buzzing = false
        setStill(false)
    }

    private fun startGentleSynth(gentle: GentleSound) {
        val minBuffer = AudioTrack.getMinBufferSize(
            GentleSynth.SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferBytes = if (minBuffer > 0) minBuffer * 4 else GentleSynth.SAMPLE_RATE
        val audioTrack = try {
            AudioTrack.Builder().setAudioAttributes(ALARM_AUDIO)
                .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(GentleSynth.SAMPLE_RATE).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setBufferSizeInBytes(bufferBytes).setTransferMode(AudioTrack.MODE_STREAM).build()
        } catch (t: Throwable) {
            Log.e(TAG, "AudioTrack unavailable for gentle sound", t)
            return
        }
        track = audioTrack
        runCatching { audioTrack.setVolume(level) }
        audioTrack.play()
        val synth = GentleSynth(gentle)
        val chunk = ShortArray(2048)
        val thread = Thread({
            while (running && inGentlePhase) {
                synth.render(chunk, chunk.size)
                var written = 0
                while (written < chunk.size && running) {
                    val n = try { audioTrack.write(chunk, written, chunk.size - written) } catch (_: Throwable) { -1 }
                    if (n <= 0) break
                    written += n
                }
            }
        }, "jaago-gentle")
        thread.priority = Thread.MAX_PRIORITY
        renderThread = thread
        thread.start()
    }

    /**
     * Turns the noise down while a mission is being worked on, so you can think,
     * and back up the moment you stop. The vibration carries on.
     */
    fun setDucked(ducked: Boolean) {
        level = if (ducked) DUCK_LEVEL else 1f
        runCatching { track?.setVolume(level) }
        runCatching { mediaPlayer?.setVolume(level, level) }
    }

    fun stop() {
        running = false
        inGentlePhase = false
        escalateTask?.let { rampHandler.removeCallbacks(it) }
        escalateTask = null
        rampHandler.removeCallbacksAndMessages(null)
        renderThread?.let { thread ->
            try {
                thread.join(400)
            } catch (ie: InterruptedException) {
                Thread.currentThread().interrupt()
            }
        }
        renderThread = null
        track?.let { t ->
            runCatching { if (t.state == AudioTrack.STATE_INITIALIZED) t.stop() }
            runCatching { t.release() }
        }
        track = null
        mediaPlayer?.let { mp ->
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.release() }
        }
        mediaPlayer = null
        buzzing = false
        stopVibration()
        stopTorch()
        stopTts()
        restoreAlarmVolume()
        giveFocusBack()
    }

    // --- quieten music and videos that were left running ----------------------

    private var focus: AudioFocusRequest? = null

    private fun takeFocus() {
        runCatching {
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(ALARM_AUDIO)
                .build()
            audioManager().requestAudioFocus(request)
            focus = request
        }
    }

    private fun giveFocusBack() {
        focus?.let { request -> runCatching { audioManager().abandonAudioFocusRequest(request) } }
        focus = null
    }

    // --- generated tone -------------------------------------------------------

    private fun startSynth(profile: SoundProfile, extraLoud: Boolean, rampSeconds: Int) {
        val minBuffer = AudioTrack.getMinBufferSize(
            ToneSynth.SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferBytes = if (minBuffer > 0) minBuffer * 4 else ToneSynth.SAMPLE_RATE
        val audioTrack = try {
            AudioTrack.Builder()
                .setAudioAttributes(ALARM_AUDIO)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(ToneSynth.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (t: Throwable) {
            Log.e(TAG, "AudioTrack unavailable, falling back to the system ringtone", t)
            if (!synthIsFallback) startRingtone(rampSeconds)
            return
        }

        track = audioTrack
        runCatching { audioTrack.setVolume(level) }
        audioTrack.play()

        val synth = ToneSynth(profile, drive = if (extraLoud) 1.7 else 1.0, rampSeconds = rampSeconds.toDouble())
        val chunk = ShortArray(2048)
        val thread = Thread({
            while (running) {
                synth.render(chunk, chunk.size)
                var written = 0
                while (written < chunk.size && running) {
                    val n = try {
                        audioTrack.write(chunk, written, chunk.size - written)
                    } catch (t: Throwable) {
                        -1
                    }
                    if (n <= 0) break
                    written += n
                }
            }
        }, "jaago-tone")
        thread.priority = Thread.MAX_PRIORITY
        renderThread = thread
        thread.start()
    }

    // --- the merciful option --------------------------------------------------

    /** Set once the phone's own tone has failed, so the two never call each other in circles. */
    private var synthIsFallback = false

    /** The system tone cannot be shaped per sample, so a gentle start steps its volume up. */
    private fun startRingtone(rampSeconds: Int) {
        // Before the first unlock after a restart the chosen ringtone file cannot
        // be read, but Android keeps a copy of it behind this address.
        val beforeUnlock = !AlarmStore.isUnlocked(context)
        val uri: Uri = if (beforeUnlock) {
            Settings.System.DEFAULT_ALARM_ALERT_URI
        } else {
            runCatching { RingtoneManager.getActualDefaultRingtoneUri(context, RingtoneManager.TYPE_ALARM) }.getOrNull()
                ?: runCatching { RingtoneManager.getActualDefaultRingtoneUri(context, RingtoneManager.TYPE_RINGTONE) }.getOrNull()
                ?: Settings.System.DEFAULT_ALARM_ALERT_URI
        }
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(ALARM_AUDIO)
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "The phone's alarm tone stopped working ($what, $extra)")
                    rampHandler.post { fallBackToSynth() }
                    true
                }
                setDataSource(context, uri)
                isLooping = true
                prepare()
                setVolume(if (rampSeconds > 0) 0.08f else level, if (rampSeconds > 0) 0.08f else level)
                start()
            }
            if (rampSeconds > 0) {
                val player = mediaPlayer
                val steps = 20
                for (i in 1..steps) {
                    rampHandler.postDelayed({
                        if (running && mediaPlayer === player) {
                            val v = (0.08f + 0.92f * i / steps) * level
                            runCatching { player?.setVolume(v, v) }
                        }
                    }, rampSeconds * 1000L * i / steps)
                }
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Could not play the system alarm tone", t)
            fallBackToSynth()
        }
    }

    /** An alarm must never be silent: a tone that will not play is replaced by the klaxon. */
    private fun fallBackToSynth() {
        if (!running || synthIsFallback) return
        synthIsFallback = true
        mediaPlayer?.let { mp -> runCatching { mp.release() } }
        mediaPlayer = null
        startSynth(SoundProfile.KLAXON, extraLoud = true, rampSeconds = 0)
    }

    // --- volume ---------------------------------------------------------------

    private fun audioManager(): AudioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private fun setAlarmVolume(percent: Int) {
        try {
            val am = audioManager()
            val max = am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            val target = ((max * percent.coerceIn(10, 100)) / 100f).toInt().coerceIn(1, max)
            previousAlarmVolume = am.getStreamVolume(AudioManager.STREAM_ALARM)
            targetVolume = target
            if (previousAlarmVolume != target) {
                am.setStreamVolume(AudioManager.STREAM_ALARM, target, 0)
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Could not set the alarm volume", t)
        }
    }

    /** Puts the volume back up if somebody slid it down while the alarm rings. */
    fun holdVolume() {
        val target = targetVolume ?: return
        runCatching {
            val am = audioManager()
            if (am.getStreamVolume(AudioManager.STREAM_ALARM) < target) {
                am.setStreamVolume(AudioManager.STREAM_ALARM, target, 0)
            }
        }
    }

    private fun restoreAlarmVolume() {
        targetVolume = null
        val previous = previousAlarmVolume ?: return
        previousAlarmVolume = null
        try {
            audioManager().setStreamVolume(AudioManager.STREAM_ALARM, previous, 0)
        } catch (t: Throwable) {
            Log.w(TAG, "Could not restore the alarm volume", t)
        }
    }

    // --- vibration ------------------------------------------------------------

    /** Whether this alarm buzzes at all, and whether it does so right now. */
    private var buzzes = false
    private var buzzing = false

    /**
     * Holds the phone still while steps, shakes or squats are counted. Its own
     * buzzing has a rhythm too, and would be counted along with them.
     */
    fun setStill(still: Boolean) {
        val wanted = buzzes && !still
        if (wanted == buzzing) return
        buzzing = wanted
        if (wanted) startVibration() else stopVibration()
    }

    private fun vibrator(): Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    } catch (t: Throwable) {
        null
    }

    private fun startVibration() {
        val vib = vibrator() ?: return
        if (!vib.hasVibrator()) return
        val timings = longArrayOf(0, 500, 220, 500, 220, 900, 400)
        val amplitudes = intArrayOf(0, 255, 0, 255, 0, 255, 0)
        try {
            val effect = VibrationEffect.createWaveform(timings, amplitudes, 0)
            vib.vibrate(effect, ALARM_AUDIO)
        } catch (t: Throwable) {
            Log.w(TAG, "Could not start vibration", t)
        }
    }

    private fun stopVibration() {
        runCatching { vibrator()?.cancel() }
    }

    // --- torch ---------------------------------------------------------------

    private fun startTorch() {
        try {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as android.hardware.camera2.CameraManager
            val id = cm.cameraIdList.firstOrNull() ?: return
            torchOn = true
            flashLoop(cm, id)
        } catch (t: Throwable) {
            Log.w(TAG, "Could not start torch", t)
        }
    }

    private fun flashLoop(cm: android.hardware.camera2.CameraManager, id: String) {
        if (!running || !torchOn) return
        runCatching { cm.setTorchMode(id, true) }
        rampHandler.postDelayed({
            runCatching { cm.setTorchMode(id, false) }
            rampHandler.postDelayed({ flashLoop(cm, id) }, 300)
        }, 700)
    }

    private fun stopTorch() {
        if (!torchOn) return
        torchOn = false
        runCatching {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as android.hardware.camera2.CameraManager
            cm.cameraIdList.firstOrNull()?.let { cm.setTorchMode(it, false) }
        }
    }

    // --- text to speech ------------------------------------------------------

    private var tts: android.speech.tts.TextToSpeech? = null

    private fun speakTime(alarm: Alarm) {
        val text = buildString {
            append("It is ${alarm.clockFull(android.text.format.DateFormat.is24HourFormat(context))}.")
            val targets = AlarmStore.targets.value
            if (targets != null && targets.isFresh(com.amrit.jaago.model.Now.millis())) {
                append(" Today: ")
                append(targets.list.take(4).joinToString(", ") { it.text })
                append(".")
            }
        }
        tts = android.speech.tts.TextToSpeech(context) { status ->
            if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                engine.language = java.util.Locale.ENGLISH
                engine.setSpeechRate(0.85f)
                rampHandler.postDelayed({
                    if (running) runCatching { engine.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "arise_wake") }
                }, if (alarm.gentleFirst) GENTLE_DURATION_MS + 2000L else 3000L)
            }
        }
    }

    private fun stopTts() {
        tts?.let { engine ->
            runCatching { engine.stop() }
            runCatching { engine.shutdown() }
        }
        tts = null
    }

    companion object {
        private const val TAG = "ArisePlayer"
        private const val DUCK_LEVEL = 0.22f
        const val GENTLE_DURATION_MS = 60_000L

        private val ALARM_AUDIO: AudioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
    }
}
