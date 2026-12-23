package com.amrit.jaago.alarm

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.amrit.jaago.R
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.WakeEvent
import com.amrit.jaago.ui.ring.RingActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The alarm that is making noise, and what it takes to end it. */
data class Ringing(
    val alarm: Alarm,
    val since: Long,
    val missions: List<ChallengeSpec>,
    val snoozesUsed: Int
) {
    val isTest: Boolean get() = alarm.id == Alarm.TEST_ID
    val canSnooze: Boolean get() = !isTest && alarm.snoozeEnabled && snoozesUsed < alarm.maxSnoozes
}

/**
 * Keeps making noise until the missions are done, and keeps putting the alarm
 * screen in front of you until you are looking at it.
 *
 * Three ways the screen is brought up, because phone makers block each of them
 * somewhere:
 *  1. a direct startActivity, which Android allows from the background only when
 *     the user has granted "Display over other apps";
 *  2. the notification's full screen intent, which Android launches by itself on
 *     a locked or sleeping phone;
 *  3. a tappable heads-up notification with a "Solve to stop" button, for when
 *     the phone is unlocked and in use.
 * All three are retried every few seconds while the alarm screen is not showing.
 */
class AlarmService : Service() {

    private var player: AlarmPlayer? = null
    private var cpuLock: PowerManager.WakeLock? = null
    private val handler = Handler(Looper.getMainLooper())
    private var current: Ringing? = null

    private val autoSilenceTask = Runnable { autoSilence() }

    private val reRaiseTask = object : Runnable {
        override fun run() {
            val ringing = current ?: return
            player?.holdVolume()
            if (!RingActivity.isShowing) {
                wakeScreen()
                launchRingScreen(ringing.alarm.id)
                notifyAgain(ringing)
            }
            handler.postDelayed(this, RE_RAISE_INTERVAL_MS)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_RING -> startRinging(intent.getIntExtra(EXTRA_ALARM_ID, -1))
            ACTION_SNOOZE -> handleSnooze()
            ACTION_DISMISS -> handleDismiss()
            ACTION_DUCK -> {
                val p = player
                if (p == null || current == null) stopSelf() else p.setDucked(intent.getBooleanExtra(EXTRA_DUCKED, false))
            }
            ACTION_STILL -> {
                val p = player
                if (p == null || current == null) stopSelf() else p.setStill(intent.getBooleanExtra(EXTRA_STILL, false))
            }
            // Android brought the service back after the process was killed mid-ring.
            else -> if (current == null) resumeOrStop()
        }
        return if (current != null) START_STICKY else START_NOT_STICKY
    }

    private fun resumeOrStop() {
        AlarmStore.init(this)
        val alarm = AlarmStore.get(AlarmStore.ringingId)
        val age = Now.millis() - AlarmStore.ringingSince
        val limit = (alarm?.autoSilenceMinutes?.takeIf { it > 0 } ?: 20) * 60_000L
        if (alarm != null && age in 0..limit) startRinging(alarm.id) else stopEverything()
    }

    private fun startRinging(alarmId: Int) {
        val alarm = AlarmStore.get(alarmId)
        if (alarm == null) {
            Log.w(TAG, "Alarm $alarmId no longer exists")
            stopEverything()
            return
        }

        if (current?.alarm?.id == alarm.id && player != null) {
            // Already ringing for this alarm; just make sure it is on screen.
            launchRingScreen(alarm.id)
            return
        }

        current?.let { first ->
            // A test must not end a real alarm after ten seconds.
            if (alarm.id == Alarm.TEST_ID && !first.isTest) return
            // A different alarm arriving mid-ring takes over from the first.
            if (!first.isTest) {
                AlarmStore.resetSnoozes(first.alarm.id)
                AlarmStore.clearFirstRing(first.alarm.id)
            }
        }
        player?.stop()
        player = null

        val now = Now.millis()
        val used = if (alarm.id == Alarm.TEST_ID) 0 else AlarmStore.snoozesUsed(alarm.id)
        val ringing = Ringing(alarm, now, alarm.missionsAfter(used), used)
        current = ringing
        _ringing.value = ringing

        // Must happen within a few seconds of the service starting.
        startForegroundCompat(ringing)

        if (!ringing.isTest) AlarmStore.markRinging(alarm.id, now)

        acquireCpuLock(alarm)
        wakeScreen()
        player = AlarmPlayer(this).also { it.start(alarm) }
        launchRingScreen(alarm.id)

        handler.removeCallbacks(autoSilenceTask)
        when {
            ringing.isTest -> handler.postDelayed(autoSilenceTask, TEST_LENGTH_MS)
            alarm.autoSilenceMinutes > 0 -> handler.postDelayed(autoSilenceTask, alarm.autoSilenceMinutes * 60_000L)
        }
        handler.removeCallbacks(reRaiseTask)
        handler.postDelayed(reRaiseTask, FIRST_RE_RAISE_MS)
    }

    private fun launchRingScreen(alarmId: Int) {
        try {
            startActivity(ringIntent(this, alarmId))
        } catch (t: Throwable) {
            // Blocked as a background activity start. The full screen intent
            // and the heads-up notification are still on their way.
            Log.w(TAG, "Direct start of the ring screen was refused", t)
        }
    }

    /**
     * Physically switches the screen on. The flag is deprecated in favour of the
     * activity's turnScreenOn, but several phone makers only honour this one when
     * the activity is started from the background.
     */
    @Suppress("DEPRECATION")
    private fun wakeScreen() {
        runCatching {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            pm.newWakeLock(
                PowerManager.FULL_WAKE_LOCK or
                    PowerManager.ACQUIRE_CAUSES_WAKEUP or
                    PowerManager.ON_AFTER_RELEASE,
                "jaago:screen"
            ).acquire(SCREEN_WAKE_MS)
        }
    }

    private fun handleSnooze() {
        // Pressed on a notification that outlived its process: carry on ringing.
        val ringing = current ?: return resumeOrStop()
        val alarm = ringing.alarm
        if (!ringing.canSnooze) {
            Log.w(TAG, "Snooze refused for alarm ${alarm.id}")
            return
        }
        AlarmStore.noteSnoozeUsed(alarm.id)
        AlarmScheduler.scheduleSnooze(this, alarm, alarm.snoozeMinutes)
        logEvent(ringing, "Snoozed for ${alarm.snoozeMinutes} min")
        stopEverything()
    }

    private fun handleDismiss() {
        val ringing = current
        if (ringing != null && !ringing.isTest) {
            val alarm = ringing.alarm
            _lastWake.value = logEvent(ringing, "Woke up")
            AlarmStore.resetSnoozes(alarm.id)
            AlarmStore.clearFirstRing(alarm.id)
            if (alarm.isQuick) AlarmStore.delete(alarm.id)
        }
        stopEverything()
    }

    private fun autoSilence() {
        val ringing = current ?: return
        if (!ringing.isTest) {
            val alarm = ringing.alarm
            logEvent(ringing, "Missed, silenced automatically")
            AlarmStore.resetSnoozes(alarm.id)
            AlarmStore.clearFirstRing(alarm.id)
            AlarmNotifications.missed(
                this, alarm, "It rang for ${alarm.autoSilenceMinutes} minutes and nobody solved it."
            )
            if (alarm.isQuick) AlarmStore.delete(alarm.id)
        }
        stopEverything()
    }

    private fun logEvent(ringing: Ringing, outcome: String): WakeEvent {
        val first = AlarmStore.firstRingAt(ringing.alarm.id)
        val event = WakeEvent(
            atMillis = ringing.since,
            label = ringing.alarm.label.ifBlank { ringing.alarm.clockFull(AlarmNotifications.is24(this)) },
            outcome = outcome,
            secondsTaken = ((Now.millis() - ringing.since) / 1000L).toInt().coerceAtLeast(0),
            firstRingMillis = if (first > 0L) first else ringing.since
        )
        // Neither a nap nor an alarm that was only tried by hand is a morning.
        if (first > 0L) AlarmStore.logEvent(event)
        return event
    }

    private fun stopEverything() {
        if (AlarmStore.isReady) AlarmStore.clearRinging()
        silence()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun silence() {
        handler.removeCallbacks(autoSilenceTask)
        handler.removeCallbacks(reRaiseTask)
        player?.stop()
        player = null
        current = null
        _ringing.value = null
        releaseCpuLock()
    }

    override fun onDestroy() {
        // The "still ringing" mark stays when Android, not the user, ends us.
        silence()
        super.onDestroy()
    }

    // --- notification -------------------------------------------------------

    private fun startForegroundCompat(ringing: Ringing) {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        } else {
            0
        }
        try {
            ServiceCompat.startForeground(this, AlarmNotifications.NOTIF_RING, buildNotification(ringing), type)
        } catch (t: Throwable) {
            Log.e(TAG, "startForeground failed", t)
        }
    }

    private fun notifyAgain(ringing: Ringing) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        try {
            nm.notify(AlarmNotifications.NOTIF_RING, buildNotification(ringing))
        } catch (t: Throwable) {
            Log.w(TAG, "Could not re-post the alarm notification", t)
        }
    }

    private fun buildNotification(ringing: Ringing): Notification {
        val alarm = ringing.alarm
        val openScreen = PendingIntent.getActivity(
            this,
            9000 + alarm.id,
            ringIntent(this, alarm.id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val time = alarm.clockFull(AlarmNotifications.is24(this))
        val title = if (alarm.label.isBlank()) "Alarm  $time" else "$time  ${alarm.label}"
        val text = when {
            ringing.isTest -> "A ten-second test. It stops by itself."
            ringing.missions.isEmpty() -> "Tap to stop the alarm"
            else -> "Tap to solve: " + ringing.missions.joinToString(", then ") { it.describe() }
        }

        val builder = NotificationCompat.Builder(this, AlarmNotifications.CHANNEL_ALARM)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setColor(AlarmNotifications.SUN_COLOUR)
            .setOngoing(true)
            .setAutoCancel(false)
            .setOnlyAlertOnce(false)
            .setShowWhen(true)
            .setWhen(ringing.since)
            .setUsesChronometer(true)
            .setContentIntent(openScreen)
            .setFullScreenIntent(openScreen, true)

        if (ringing.missions.isEmpty()) {
            builder.addAction(0, "Stop", servicePendingIntent(this, ACTION_DISMISS, alarm.id, 7200))
        } else {
            builder.addAction(0, "Solve to stop", openScreen)
        }
        if (ringing.canSnooze) {
            builder.addAction(
                0,
                "Snooze ${alarm.snoozeMinutes} min",
                servicePendingIntent(this, ACTION_SNOOZE, alarm.id, 7100)
            )
        }
        return builder.build()
    }

    // --- CPU wake lock -------------------------------------------------------

    private fun acquireCpuLock(alarm: Alarm) {
        releaseCpuLock()
        val minutes = if (alarm.autoSilenceMinutes > 0) alarm.autoSilenceMinutes else 20
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        cpuLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "jaago:ringing").apply {
            setReferenceCounted(false)
            runCatching { acquire(minutes * 60_000L + 60_000L) }
        }
    }

    private fun releaseCpuLock() {
        cpuLock?.let { lock -> runCatching { if (lock.isHeld) lock.release() } }
        cpuLock = null
    }

    companion object {
        private const val TAG = "AriseService"
        private const val FIRST_RE_RAISE_MS = 2_500L
        private const val RE_RAISE_INTERVAL_MS = 6_000L
        private const val SCREEN_WAKE_MS = 12_000L
        const val TEST_LENGTH_MS = 10_000L

        const val ACTION_RING = "com.amrit.jaago.action.RING"
        const val ACTION_SNOOZE = "com.amrit.jaago.action.SNOOZE"
        const val ACTION_DISMISS = "com.amrit.jaago.action.DISMISS"
        const val ACTION_DUCK = "com.amrit.jaago.action.DUCK"
        const val ACTION_STILL = "com.amrit.jaago.action.STILL"
        const val EXTRA_ALARM_ID = "com.amrit.jaago.extra.ALARM_ID"
        const val EXTRA_DUCKED = "com.amrit.jaago.extra.DUCKED"
        const val EXTRA_STILL = "com.amrit.jaago.extra.STILL"

        private val _ringing = MutableStateFlow<Ringing?>(null)

        /** The alarm making noise right now, if any. */
        val ringing: StateFlow<Ringing?> = _ringing.asStateFlow()

        private val _lastWake = MutableStateFlow<WakeEvent?>(null)

        /** The last alarm that was beaten while this process was alive. */
        val lastWake: StateFlow<WakeEvent?> = _lastWake.asStateFlow()

        /** True when Android will let the service open the alarm screen by itself. */
        fun canPopUp(context: Context): Boolean = Settings.canDrawOverlays(context)

        fun ringIntent(context: Context, alarmId: Int): Intent =
            Intent(context, RingActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_NO_USER_ACTION
                )
                putExtra(EXTRA_ALARM_ID, alarmId)
            }

        private fun servicePendingIntent(
            context: Context,
            action: String,
            alarmId: Int,
            requestBase: Int
        ): PendingIntent {
            val intent = Intent(context, AlarmService::class.java).apply {
                this.action = action
                putExtra(EXTRA_ALARM_ID, alarmId)
            }
            return PendingIntent.getService(
                context,
                requestBase + alarmId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        fun ring(context: Context, alarmId: Int) {
            val intent = Intent(context, AlarmService::class.java).apply {
                action = ACTION_RING
                putExtra(EXTRA_ALARM_ID, alarmId)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun dismiss(context: Context) {
            val intent = Intent(context, AlarmService::class.java).apply { action = ACTION_DISMISS }
            runCatching { context.startService(intent) }
        }

        fun snooze(context: Context) {
            val intent = Intent(context, AlarmService::class.java).apply { action = ACTION_SNOOZE }
            runCatching { context.startService(intent) }
        }

        fun reRaise(context: Context, alarm: Alarm) {
            ring(context, alarm.id)
        }

        fun setDucked(context: Context, ducked: Boolean) {
            val intent = Intent(context, AlarmService::class.java).apply {
                action = ACTION_DUCK
                putExtra(EXTRA_DUCKED, ducked)
            }
            runCatching { context.startService(intent) }
        }

        /** No buzzing for as long as the phone counts how it is moved. */
        fun setStill(context: Context, still: Boolean) {
            val intent = Intent(context, AlarmService::class.java).apply {
                action = ACTION_STILL
                putExtra(EXTRA_STILL, still)
            }
            runCatching { context.startService(intent) }
        }

        /** Lets previews and screenshots show the ringing screen without any noise. */
        @androidx.annotation.VisibleForTesting
        fun pretend(ringing: Ringing?, wake: WakeEvent? = null) {
            _ringing.value = ringing
            _lastWake.value = wake
        }
    }
}
