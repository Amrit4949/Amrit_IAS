package com.amrit.jaago.check

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.amrit.jaago.alarm.AlarmNotifications
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.Now

/**
 * Looks at the phone in the evening, while there is still time to fix something.
 * It runs when the phone is plugged in, and once more about eight hours before the
 * alarm for people who do not charge at night. It only speaks when something is wrong.
 */
object NightCheck {

    private const val JOB_ID = 7001
    private const val EIGHT_HOURS = 8 * 3_600_000L
    private const val TONIGHT = 14 * 3_600_000L

    /** Called whenever the alarms change. Cheap, and safe before the first unlock. */
    fun plan(context: Context) {
        runCatching { planJob(context) }
        runCatching { planAlarm(context) }
    }

    private fun wanted(): Boolean = AlarmStore.nightCheck && AlarmScheduler.nextUp() != null

    private fun planJob(context: Context) {
        val jobs = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler
        if (!wanted()) {
            jobs.cancel(JOB_ID)
            return
        }
        if (jobs.getPendingJob(JOB_ID) != null) return
        jobs.schedule(
            JobInfo.Builder(JOB_ID, ComponentName(context, NightCheckJob::class.java))
                .setRequiresCharging(true)
                .setPeriodic(4 * 3_600_000L)
                .setPersisted(true)
                .build()
        )
    }

    private fun planAlarm(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val operation = PendingIntent.getBroadcast(
            context, 7002, Intent(context, NightCheckReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val next = AlarmScheduler.nextUp()?.second
        val at = (next ?: 0L) - EIGHT_HOURS
        if (!AlarmStore.nightCheck || next == null || at <= Now.millis()) {
            am.cancel(operation)
            return
        }
        // Inexact on purpose: this one does not have to be on the minute.
        am.setWindow(AlarmManager.RTC_WAKEUP, at, 20 * 60_000L, operation)
    }

    /** Checks tonight's alarm. Returns what is wrong, if anything. */
    fun run(context: Context, now: Long = Now.millis()): List<Check> {
        AlarmStore.init(context)
        if (!AlarmStore.nightCheck) return emptyList()
        val (alarm, at) = AlarmScheduler.nextUp(now) ?: return emptyList()
        if (at - now > TONIGHT) return emptyList()
        val wrong = ReadyCheck.run(context, alarm, at, now).filter { !it.ok }
        AlarmStore.lastCheck = now
        if (wrong.isEmpty()) {
            AlarmNotifications.clearWarning(context)
        } else if (AlarmStore.warnedFor != at) {
            AlarmStore.warnedFor = at
            val time = alarm.clockFull(AlarmNotifications.is24(context))
            AlarmNotifications.warnTonight(
                context,
                "Your $time alarm needs you",
                wrong.first().warning +
                    if (wrong.size > 1) " And ${wrong.size - 1} more to fix." else ""
            )
        }
        return wrong
    }
}

/** Runs when the phone is charging. */
class NightCheckJob : JobService() {
    override fun onStartJob(params: JobParameters?): Boolean {
        runCatching {
            NightCheck.run(this)
            // While we are here: put every alarm back in case the system lost one.
            AlarmScheduler.rescheduleAll(this)
        }
        return false
    }

    override fun onStopJob(params: JobParameters?): Boolean = false
}

/** Runs about eight hours before the alarm. */
class NightCheckReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        runCatching { NightCheck.run(context) }
    }
}
