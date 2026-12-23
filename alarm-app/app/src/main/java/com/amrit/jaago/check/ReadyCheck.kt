package com.amrit.jaago.check

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.Now
import com.amrit.jaago.ui.Perms
import com.amrit.jaago.ui.scan.Spots
import kotlin.math.ceil

/** Where a tap on a failed check leads. */
enum class Fix { NONE, LOCK_SCREEN, EXACT, VOLUME, CAMERA, PICTURE, DO_NOT_DISTURB, AUTO_START }

/** One line of the evening check. [detail] is the state in plain words. */
data class Check(
    val icon: Int,
    val title: String,
    val detail: String,
    val ok: Boolean,
    val fix: Fix = Fix.NONE,
    /** What to say in a notification, when this is the thing that is wrong. */
    val warning: String = detail
)

/** Everything that could keep tomorrow's alarm from waking you, looked at one by one. */
object ReadyCheck {

    fun run(context: Context, alarm: Alarm, ringsAt: Long, now: Long = Now.millis()): List<Check> = listOfNotNull(
        lockScreen(context),
        exact(context, ringsAt),
        volume(context, alarm),
        camera(context, alarm),
        picture(context, alarm),
        battery(context, alarm, ringsAt, now),
        doNotDisturb(context),
        restart()
    )

    private fun lockScreen(context: Context): Check {
        val p = Perms.read(context)
        val ok = p.notifications && p.overlay && p.fullScreen
        return Check(
            R.drawable.ic_mobile_fill, "Lock screen",
            when {
                ok -> "Opens by itself when it rings"
                !p.notifications -> "Notifications are switched off"
                !p.overlay -> "“Display over other apps” is off"
                else -> "Full screen is switched off"
            },
            ok, Fix.LOCK_SCREEN,
            "It may ring without showing up on the screen."
        )
    }

    private fun exact(context: Context, ringsAt: Long): Check {
        val allowed = AlarmScheduler.canScheduleExact(context)
        val system = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        var next = runCatching { system.nextAlarmClock?.triggerTime }.getOrNull()
        if (allowed && (next == null || next > ringsAt)) {
            // Android lost it. Put it back and look again.
            AlarmScheduler.rescheduleAll(context)
            next = runCatching { system.nextAlarmClock?.triggerTime }.getOrNull()
        }
        val armed = next != null && next <= ringsAt
        return Check(
            R.drawable.ic_alarm_on_fill, "Exact alarms",
            when {
                !allowed -> "Off, so it can ring late"
                !armed -> "Android has not stored the alarm"
                else -> "Rings on the minute"
            },
            allowed && armed, Fix.EXACT,
            "Android may ring it late. Allow exact alarms."
        )
    }

    private fun volume(context: Context, alarm: Alarm): Check {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val fixed = runCatching { am.isVolumeFixed }.getOrDefault(false)
        val quiet = alarm.volumePercent < 40
        return Check(
            R.drawable.ic_volume_up_fill, "Volume",
            when {
                fixed -> "This phone does not let apps raise it"
                quiet -> "Only ${alarm.volumePercent}% when it rings"
                alarm.volumePercent >= 100 -> "Goes to full when it rings"
                else -> "Goes to ${alarm.volumePercent}% when it rings"
            },
            !fixed && !quiet, Fix.VOLUME,
            "Its volume is set to only ${alarm.volumePercent}%."
        )
    }

    /**
     * Only for an alarm with something to show to the camera. Somebody who answered
     * "Only this time" when saving it has to be told: Android takes that back within minutes.
     */
    private fun camera(context: Context, alarm: Alarm): Check? {
        val eyes = alarm.challenges.filter { it.usesCamera }.distinctBy { it.typeId }
        if (eyes.isEmpty()) return null
        val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        return Check(
            if (eyes[0] is ChallengeSpec.Barcode) R.drawable.ic_barcode_scanner else R.drawable.ic_photo_camera_fill, "Camera",
            when {
                !ok -> "Not allowed. Choose “While using the app”"
                eyes.size > 1 -> "Ready for ${eyes.size} of your missions"
                eyes[0] is ChallengeSpec.Barcode -> "Can read your code"
                eyes[0] is ChallengeSpec.PhotoSpot -> "Can see your photo spot"
                else -> "Can see what you find"
            },
            ok, Fix.CAMERA,
            "The camera is not allowed, but one of your missions needs it."
        )
    }

    /** The evening's picture is kept as a file. Without it there is nothing to compare with. */
    private fun picture(context: Context, alarm: Alarm): Check? {
        val gone = alarm.challenges.any { it is ChallengeSpec.PhotoSpot && Spots.file(context, it.picture) == null }
        if (!gone || !AlarmStore.isUnlocked(context)) return null
        return Check(
            R.drawable.ic_image_fill, "Photo spot", "The picture is gone. Take a new one", false, Fix.PICTURE,
            "The picture of your photo spot is gone. Take a new one."
        )
    }

    /** What an idle phone may use up overnight, with some to spare. */
    fun batteryNeeded(hours: Double): Int = ceil(5 + hours * 1.5).toInt().coerceAtMost(60)

    private fun battery(context: Context, alarm: Alarm, ringsAt: Long, now: Long): Check {
        val status = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = status?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = status?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (level >= 0 && scale > 0) level * 100 / scale else 100
        val charging = (status?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0
        val enough = charging || percent >= batteryNeeded((ringsAt - now) / 3_600_000.0)
        return Check(
            if (enough) R.drawable.ic_battery_charging_full_fill else R.drawable.ic_battery_alert_fill,
            "Battery $percent%",
            when {
                charging -> "Charging"
                enough -> if (alarm.hour < 12) "Enough until morning" else "Enough until it rings"
                else -> "May run out before it rings. Plug in"
            },
            enough, Fix.NONE,
            "The battery is at $percent% and may run out first. Plug the phone in."
        )
    }

    private fun doNotDisturb(context: Context): Check {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val filter = runCatching { nm.currentInterruptionFilter }.getOrDefault(NotificationManager.INTERRUPTION_FILTER_ALL)
        val alarmsAllowed = if (filter == NotificationManager.INTERRUPTION_FILTER_PRIORITY && Build.VERSION.SDK_INT >= 30) {
            runCatching {
                nm.consolidatedNotificationPolicy.priorityCategories and
                    NotificationManager.Policy.PRIORITY_CATEGORY_ALARMS != 0
            }.getOrDefault(true)
        } else {
            true
        }
        val ok = filter != NotificationManager.INTERRUPTION_FILTER_NONE && alarmsAllowed
        return Check(
            R.drawable.ic_do_not_disturb_off_fill, "Do Not Disturb",
            when {
                filter == NotificationManager.INTERRUPTION_FILTER_NONE -> "Total silence is on. It mutes alarms too"
                !alarmsAllowed -> "It is on and alarms are not let through"
                else -> "Arise can ring through it"
            },
            ok, Fix.DO_NOT_DISTURB,
            "Do Not Disturb is set to mute alarms too."
        )
    }

    private fun restart(): Check {
        val needsAutoStart = Perms.oem() != null && !AlarmStore.oemStepConfirmed
        val ok = AlarmStore.hasMoved && !needsAutoStart
        return Check(
            R.drawable.ic_restart_alt, "Phone restart",
            when {
                !AlarmStore.hasMoved -> "Unlock the phone once first"
                needsAutoStart -> "Allow auto-start, so it rings after one"
                else -> "Still rings, even before you unlock"
            },
            ok, Fix.AUTO_START,
            "Allow auto-start, or it will not ring if the phone restarts."
        )
    }
}
