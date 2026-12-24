package com.amrit.jaago.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.amrit.jaago.MainActivity
import com.amrit.jaago.check.NightCheck
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.WakeEvent
import java.util.Calendar

object AlarmScheduler {

    const val EXTRA_ALARM_ID = "com.amrit.jaago.ALARM_ID"
    const val EXTRA_SNOOZED = "com.amrit.jaago.SNOOZED"
    const val EXTRA_TEST = "com.amrit.jaago.TEST"

    private fun manager(context: Context): AlarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    /**
     * One PendingIntent per alarm. Snooze and test reuse it, so re-arming always
     * replaces whatever was pending rather than stacking a second trigger.
     */
    private fun firePendingIntent(
        context: Context,
        alarmId: Int,
        snoozed: Boolean,
        test: Boolean
    ): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.amrit.jaago.FIRE"
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_SNOOZED, snoozed)
            putExtra(EXTRA_TEST, test)
            data = Uri.parse("jaago://alarm/$alarmId")
        }
        return PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun showPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun canScheduleExact(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            manager(context).canScheduleExactAlarms()
        } else {
            true
        }

    private fun epochDay(millis: Long): Long = millis / 86_400_000L

    /** The next moment this alarm should go off by its own schedule. */
    fun nextTrigger(alarm: Alarm, from: Long = Now.millis()): Long {
        val skipDay = AlarmStore.skipDay(alarm.id)
        val oneOff = AlarmStore.oneOff(alarm.id)
        val base = Calendar.getInstance().apply {
            timeInMillis = from
            set(Calendar.HOUR_OF_DAY, alarm.hour)
            set(Calendar.MINUTE, alarm.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (alarm.days.isEmpty()) {
            if (base.timeInMillis <= from) base.add(Calendar.DAY_OF_YEAR, 1)
            val day = epochDay(base.timeInMillis)
            if (oneOff != null && day == oneOff.first) {
                base.set(Calendar.HOUR_OF_DAY, oneOff.second)
                base.set(Calendar.MINUTE, oneOff.third)
                if (base.timeInMillis <= from) base.add(Calendar.DAY_OF_YEAR, 1)
            }
            return base.timeInMillis
        }
        for (offset in 0..14) {
            val candidate = base.clone() as Calendar
            candidate.add(Calendar.DAY_OF_YEAR, offset)
            if (candidate.timeInMillis <= from) continue
            if (!alarm.days.contains(candidate.get(Calendar.DAY_OF_WEEK))) continue
            val day = epochDay(candidate.timeInMillis)
            if (day == skipDay) continue
            if (oneOff != null && day == oneOff.first) {
                candidate.set(Calendar.HOUR_OF_DAY, oneOff.second)
                candidate.set(Calendar.MINUTE, oneOff.third)
                if (candidate.timeInMillis <= from) continue
            }
            return candidate.timeInMillis
        }
        base.add(Calendar.DAY_OF_YEAR, 1)
        return base.timeInMillis
    }

    /** When this alarm will actually ring next: a pending snooze or test wins. */
    fun effectiveNext(alarm: Alarm, from: Long = Now.millis()): Long? {
        val override = AlarmStore.overrideAt(alarm.id)
        if (override > from) return override
        return if (alarm.enabled) nextTrigger(alarm, from) else null
    }

    /** The alarm that will ring first, and when. */
    fun nextUp(from: Long = Now.millis()): Pair<Alarm, Long>? =
        AlarmStore.all()
            .mapNotNull { alarm -> effectiveNext(alarm, from)?.let { alarm to it } }
            .minByOrNull { it.second }

    /**
     * Arms the alarm. A snooze or test that is still pending is kept, so editing
     * an alarm, rebooting, or the process restarting never throws one away.
     */
    fun schedule(context: Context, alarm: Alarm): Long {
        val at = arm(context, alarm)
        NightCheck.plan(context)
        runCatching { com.amrit.jaago.widget.NextAlarmWidget.refresh(context) }
        return at
    }

    private fun arm(context: Context, alarm: Alarm): Long {
        val now = Now.millis()
        if (!alarm.enabled) {
            cancel(context, alarm.id)
            AlarmStore.clearOverride(alarm.id)
            if (AlarmStore.ringingId != alarm.id) endMorning(alarm.id)
            return 0L
        }
        val override = AlarmStore.overrideAt(alarm.id)
        if (override > now) {
            armAt(context, alarm.id, override, snoozed = true, test = false)
            return override
        }
        AlarmStore.clearOverride(alarm.id)
        val at = nextTrigger(alarm, now)
        armAt(context, alarm.id, at, snoozed = false, test = false)
        AlarmStore.setArmedAt(alarm.id, at)
        return at
    }

    fun scheduleSnooze(context: Context, alarm: Alarm, minutes: Int): Long {
        val at = Now.millis() + minutes * 60_000L
        AlarmStore.setOverride(alarm.id, at)
        armAt(context, alarm.id, at, snoozed = true, test = false)
        return at
    }

    /**
     * Rings this alarm for real after [delayMs], through AlarmManager and the
     * receiver, exactly like a scheduled morning. The only honest way to check
     * that it will appear on a locked screen.
     */
    fun scheduleTest(context: Context, alarm: Alarm, delayMs: Long = 60_000L): Long {
        val at = Now.millis() + delayMs
        AlarmStore.setOverride(alarm.id, at)
        armAt(context, alarm.id, at, snoozed = true, test = true)
        return at
    }

    /**
     * Rings for ten seconds, a few seconds from now, with the sound and volume of
     * [like]. Takes the same road as a real alarm and never shows up in the list.
     */
    fun scheduleShortTest(context: Context, like: Alarm?, delayMs: Long = 4_000L): Long {
        val at = Now.millis() + delayMs
        val clock = Calendar.getInstance().apply { timeInMillis = at }
        AlarmStore.setTestAlarm(
            (like ?: Alarm(id = Alarm.TEST_ID, hour = 0, minute = 0)).copy(
                hour = clock.get(Calendar.HOUR_OF_DAY),
                minute = clock.get(Calendar.MINUTE),
                label = "Test",
                days = emptySet(),
                challenges = emptyList(),
                snoozeMinutes = 0,
                rampSeconds = 0,
                enabled = true
            )
        )
        armAt(context, Alarm.TEST_ID, at, snoozed = false, test = true)
        return at
    }

    private fun armAt(context: Context, alarmId: Int, at: Long, snoozed: Boolean, test: Boolean) {
        val am = manager(context)
        val operation = firePendingIntent(context, alarmId, snoozed, test)
        try {
            if (canScheduleExact(context)) {
                // Survives Doze, shows the alarm icon, and gives the app a short
                // allow-list window so the foreground service may start.
                am.setAlarmClock(AlarmManager.AlarmClockInfo(at, showPendingIntent(context)), operation)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation)
            }
        } catch (se: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation)
        }
    }

    fun cancel(context: Context, alarmId: Int) {
        manager(context).cancel(firePendingIntent(context, alarmId, snoozed = false, test = false))
        AlarmStore.clearArmedAt(alarmId)
    }

    /** Takes an alarm away for good. */
    fun remove(context: Context, alarmId: Int) {
        cancel(context, alarmId)
        AlarmStore.delete(alarmId)
        NightCheck.plan(context)
    }

    /** Re-arms every alarm. Used after boot, an app update and clock changes. */
    fun rescheduleAll(context: Context) {
        if (AlarmStore.noteBoot(bootCount(context))) catchUp(context)
        val now = Now.millis()
        AlarmStore.all().forEach { alarm ->
            val override = AlarmStore.overrideAt(alarm.id)
            when {
                override > now -> armAt(context, alarm.id, override, snoozed = true, test = false)
                alarm.enabled -> arm(context, alarm)
                else -> {
                    cancel(context, alarm.id)
                    AlarmStore.clearOverride(alarm.id)
                }
            }
        }
        NightCheck.plan(context)
        runCatching { com.amrit.jaago.widget.NextAlarmWidget.refresh(context) }
    }

    /** Forgets a morning that was never finished: its snoozes and when it began. */
    private fun endMorning(alarmId: Int) {
        AlarmStore.resetSnoozes(alarmId)
        AlarmStore.clearFirstRing(alarmId)
        clearStaleOverrides(alarmId)
    }

    /** Clears skip and one-off when their day has passed. */
    private fun clearStaleOverrides(alarmId: Int) {
        val today = epochDay(Now.millis())
        val skip = AlarmStore.skipDay(alarmId)
        if (skip in 1 until today) AlarmStore.clearSkipDay(alarmId)
        val oneOff = AlarmStore.oneOff(alarmId)
        if (oneOff != null && oneOff.first < today) AlarmStore.clearOneOff(alarmId)
    }

    private fun bootCount(context: Context): Int = runCatching {
        Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT)
    }.getOrDefault(0)

    /**
     * Runs once after the phone was switched off and on. An alarm that was
     * interrupted, or whose time passed while the phone was off, rings now if that
     * is less than an hour ago. Anything older is written down as missed.
     */
    fun catchUp(context: Context, now: Long = Now.millis()) {
        AlarmStore.all().forEach { alarm ->
            val snooze = AlarmStore.overrideAt(alarm.id)
            val interrupted = AlarmStore.ringingId == alarm.id || snooze in 1..now
            val due = when {
                AlarmStore.ringingId == alarm.id -> AlarmStore.ringingSince
                interrupted -> snooze
                alarm.enabled -> AlarmStore.armedAt(alarm.id)
                else -> 0L
            }
            if (due <= 0L || due > now) return@forEach
            AlarmStore.clearArmedAt(alarm.id)
            // A one-time alarm has had its day either way.
            if (alarm.days.isEmpty() && alarm.enabled) AlarmStore.upsert(alarm.copy(enabled = false))
            if (now - due <= LATE_LIMIT_MS) {
                AlarmStore.setOverride(alarm.id, now + LATE_DELAY_MS)
                if (!interrupted) {
                    endMorning(alarm.id)
                    if (!alarm.isQuick) AlarmStore.setFirstRingAt(alarm.id, now + LATE_DELAY_MS)
                }
            } else {
                val onlyTried = interrupted && AlarmStore.firstRingAt(alarm.id) == 0L
                AlarmStore.clearOverride(alarm.id)
                endMorning(alarm.id)
                if (!onlyTried) {
                    if (!alarm.isQuick) AlarmStore.logEvent(
                        WakeEvent(due, alarm.label.ifBlank { alarm.clockFull(false) }, "Missed, the phone was off", 0)
                    )
                    AlarmNotifications.missed(context, alarm, "The phone was switched off at that time.")
                }
                if (alarm.isQuick) AlarmStore.delete(alarm.id)
            }
        }
        AlarmStore.clearRinging()
    }

    private const val LATE_LIMIT_MS = 60 * 60_000L
    private const val LATE_DELAY_MS = 4_000L

    /** "Rings in 6 h 12 min". */
    fun ringsInText(at: Long, from: Long = Now.millis()): String =
        "Rings in " + lengthText(at - from)

    /** "6 h 12 min", "2 days 3 h", "less than a minute". */
    fun lengthText(millis: Long): String {
        val seconds = millis.coerceAtLeast(0L) / 1000L
        if (seconds < 60) return "less than a minute"
        val total = (seconds + 59) / 60
        val days = total / (24 * 60)
        val hours = (total % (24 * 60)) / 60
        val mins = total % 60
        return when {
            days > 0 && hours > 0 -> (if (days == 1L) "1 day" else "$days days") + " $hours h"
            days > 0 -> if (days == 1L) "1 day" else "$days days"
            hours > 0 && mins > 0 -> "$hours h $mins min"
            hours > 0 -> "$hours h"
            else -> "$mins min"
        }
    }
}
