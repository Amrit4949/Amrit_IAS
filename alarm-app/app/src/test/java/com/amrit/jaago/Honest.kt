package com.amrit.jaago

import android.app.AlarmManager
import android.app.NotificationManager
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowAlarmManager
import org.robolectric.shadows.ShadowNotificationManager

// Two places where the make-believe Android answers differently from a real phone.
// They are named in robolectric.properties.

/** A real phone says which alarm clock rings first, not which one it finds first. */
@Implements(AlarmManager::class)
class HonestAlarmManager : ShadowAlarmManager() {
    @Implementation
    override fun getNextAlarmClock(): AlarmManager.AlarmClockInfo? =
        getScheduledAlarms().mapNotNull { it.getAlarmClockInfo() }.minByOrNull { it.triggerTime }
}

/** Knows the switch for full-screen alarms that came with Android 14. */
@Implements(NotificationManager::class)
class HonestNotificationManager : ShadowNotificationManager() {
    @Implementation(minSdk = 34)
    fun canUseFullScreenIntent(): Boolean = fullScreen

    companion object {
        @JvmField var fullScreen = false
    }
}
