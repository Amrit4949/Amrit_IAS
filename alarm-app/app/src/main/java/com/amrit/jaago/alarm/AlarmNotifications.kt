package com.amrit.jaago.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.amrit.jaago.MainActivity
import com.amrit.jaago.R
import com.amrit.jaago.model.Alarm

object AlarmNotifications {

    /**
     * A new channel id. Channel settings are frozen the first time a channel is
     * created, and the first version of the app shipped a ringing notification
     * that suppressed its own full screen intent. Starting a fresh channel makes
     * sure every phone gets the high-importance, lock-screen-visible settings.
     */
    const val CHANNEL_ALARM = "jaago_alarm_v2"
    const val CHANNEL_INFO = "jaago_info"
    private const val OLD_CHANNEL_RING = "jaago_ring"

    const val CHANNEL_CHECK = "arise_night_check"

    const val NOTIF_RING = 1001
    const val NOTIF_MISSED = 1002
    const val NOTIF_CHECK = 1003

    const val SUN_COLOUR = 0xFFFFC062.toInt()

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        runCatching { nm.deleteNotificationChannel(OLD_CHANNEL_RING) }

        // No sound and no vibration on the channel itself: AlarmPlayer makes the
        // noise on the alarm stream. The notification is NOT marked silent,
        // because a silent notification is not allowed to launch its full screen
        // intent or to pop up as a banner.
        val alarm = NotificationChannel(
            CHANNEL_ALARM,
            context.getString(R.string.channel_ring_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_ring_desc)
            setSound(null, null)
            enableVibration(false)
            enableLights(true)
            setBypassDnd(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setShowBadge(false)
        }

        val info = NotificationChannel(
            CHANNEL_INFO,
            context.getString(R.string.channel_info_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.channel_info_desc)
            setSound(null, null)
        }

        // Speaks up in the evening, and only when something would stop the alarm.
        val check = NotificationChannel(
            CHANNEL_CHECK,
            context.getString(R.string.channel_check_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_check_desc)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        nm.createNotificationChannel(alarm)
        nm.createNotificationChannel(info)
        nm.createNotificationChannel(check)
    }

    private fun open(context: Context, page: String?, code: Int): PendingIntent = PendingIntent.getActivity(
        context,
        code,
        Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra(MainActivity.EXTRA_PAGE, page),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun missed(context: Context, alarm: Alarm, why: String) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notice = NotificationCompat.Builder(context, CHANNEL_INFO)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setColor(SUN_COLOUR)
            .setContentTitle("Missed alarm: ${alarm.clockFull(is24(context))}")
            .setContentText(why)
            .setContentIntent(open(context, null, 61))
            .setAutoCancel(true)
            .build()
        runCatching { nm.notify(NOTIF_MISSED, notice) }
    }

    fun warnTonight(context: Context, title: String, text: String) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notice = NotificationCompat.Builder(context, CHANNEL_CHECK)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setColor(SUN_COLOUR)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(open(context, MainActivity.PAGE_READY, 62))
            .setAutoCancel(true)
            .build()
        runCatching { nm.notify(NOTIF_CHECK, notice) }
    }

    fun clearWarning(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        runCatching { nm.cancel(NOTIF_CHECK) }
    }

    fun is24(context: Context): Boolean =
        runCatching { android.text.format.DateFormat.is24HourFormat(context) }.getOrDefault(false)
}
