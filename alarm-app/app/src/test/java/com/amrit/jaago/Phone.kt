package com.amrit.jaago

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.BatteryManager
import android.os.PowerManager
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.compose.runtime.snapshots.Snapshot
import androidx.test.core.app.ApplicationProvider
import com.amrit.jaago.alarm.AlarmService
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.TypingDifficulty
import com.amrit.jaago.model.WakeEvent
import org.junit.rules.ExternalResource
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowAlarmManager
import org.robolectric.shadows.ShadowSettings
import java.util.Calendar
import java.util.TimeZone

val context: Context get() = ApplicationProvider.getApplicationContext()

/** A phone in India on 18 May 2027 with nothing on it, given back clean. */
class Phone : ExternalResource() {
    override fun before() {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"))
        clock(at(5, 18, 0, 5))
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        HonestNotificationManager.fullScreen = false
        // What an earlier test left unsaid would keep the next screen waiting for ever.
        Snapshot.sendApplyNotifications()
        AlarmStore.forget()
        AlarmStore.init(context)
        // Lets a bare window be opened without putting one into the real app.
        val app = context as Application
        shadowOf(app.packageManager).addOrUpdateActivity(ActivityInfo().apply {
            name = ComponentActivity::class.java.name
            packageName = app.packageName
            theme = R.style.Theme_Jaago
        })
    }

    override fun after() {
        AlarmService.pretend(null)
        AlarmStore.forget()
        Now.fixed = null
        Snapshot.sendApplyNotifications()
    }

    /** Sets the phone's clock. It stands still until it is set again. */
    fun clock(to: Long) {
        SystemClock.setCurrentTimeMillis(to)
        Now.fixed = to
    }

    /** Everything an alarm needs, allowed and in order. */
    fun allow() {
        val app = context as Application
        shadowOf(app).grantPermissions(
            Manifest.permission.POST_NOTIFICATIONS, Manifest.permission.CAMERA, Manifest.permission.USE_FULL_SCREEN_INTENT
        )
        ShadowSettings.setCanDrawOverlays(true)
        HonestNotificationManager.fullScreen = true
        shadowOf(context.getSystemService(Context.POWER_SERVICE) as PowerManager)
            .setIgnoringBatteryOptimizations(context.packageName, true)
        battery(84)
    }

    fun forbid(permission: String) = shadowOf(context as Application).denyPermissions(permission)

    fun battery(percent: Int) {
        @Suppress("DEPRECATION")
        context.sendStickyBroadcast(
            Intent(Intent.ACTION_BATTERY_CHANGED).putExtra(BatteryManager.EXTRA_LEVEL, percent)
                .putExtra(BatteryManager.EXTRA_SCALE, 100).putExtra(BatteryManager.EXTRA_PLUGGED, 0)
        )
    }
}

/** [day] of [month] 2027 (1 is January) at [hour]:[minute], Indian time. */
fun at(month: Int, day: Int, hour: Int, minute: Int, second: Int = 0): Long =
    Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
        clear()
        set(2027, month - 1, day, hour, minute, second)
    }.timeInMillis

val MATHS = ChallengeSpec.Maths(MathDifficulty.HARD, 3)
val TYPING = ChallengeSpec.Typing(TypingDifficulty.HARD, 1)
val CODE = ChallengeSpec.Barcode("8901030865275", "EAN 13", "Toothpaste, bathroom shelf")

fun alarm(hour: Int, minute: Int, label: String = "", id: Int = AlarmStore.newId()) =
    Alarm(id = id, hour = hour, minute = minute, label = label)

fun woke(first: Long, seconds: Int, label: String = "Polity") = WakeEvent(first, label, "Woke up", seconds, first)
