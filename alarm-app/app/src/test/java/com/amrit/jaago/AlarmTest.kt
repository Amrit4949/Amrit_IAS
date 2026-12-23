package com.amrit.jaago

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.UserManager
import com.amrit.jaago.alarm.AlarmReceiver
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.alarm.AlarmService
import com.amrit.jaago.alarm.BootReceiver
import com.amrit.jaago.alarm.Ringing
import com.amrit.jaago.check.NightCheck
import com.amrit.jaago.check.ReadyCheck
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmJson
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.DayTargets
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.Target
import com.amrit.jaago.quiz.Memo
import com.amrit.jaago.quiz.QuizLog
import com.amrit.jaago.ui.QuickAlarms
import com.amrit.jaago.ui.ring.RingSession
import com.amrit.jaago.ui.scan.Spots
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.util.Calendar

/** Does it ring? */
@RunWith(RobolectricTestRunner::class)
class AlarmTest {

    @get:Rule val phone = Phone()

    private val system get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val now get() = Now.millis()

    private fun lock(locked: Boolean) =
        shadowOf(context.getSystemService(Context.USER_SERVICE) as UserManager).setUserUnlocked(!locked)

    /** The alarm that rings in [minutes] by the phone's clock. */
    private fun soon(minutes: Int, days: Set<Int> = emptySet()): Alarm {
        val c = Calendar.getInstance().apply { timeInMillis = now + minutes * 60_000L }
        return alarm(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE)).copy(days = days)
    }

    @Test fun `the next ring is worked out by day`() {
        val a = alarm(5, 0).copy(days = Alarm.WEEKDAYS)
        // Wednesday 19 May 2027
        assertEquals(at(5, 20, 5, 0), AlarmScheduler.nextTrigger(a, at(5, 19, 21, 0)))
        assertEquals(at(5, 19, 5, 0), AlarmScheduler.nextTrigger(a, at(5, 19, 4, 59)))
        // Friday evening: not before Monday
        assertEquals(at(5, 24, 5, 0), AlarmScheduler.nextTrigger(a, at(5, 21, 21, 0)))
        assertEquals(at(5, 20, 5, 0), AlarmScheduler.nextTrigger(a.copy(days = emptySet()), at(5, 19, 5, 0)))
    }

    @Test fun `a saved alarm is handed to Android as an alarm clock`() {
        val a = soon(90)
        AlarmStore.upsert(a)
        val at = AlarmScheduler.schedule(context, a)
        assertEquals(at, system.nextAlarmClock.triggerTime)
        assertEquals(a.id, AlarmScheduler.nextUp()!!.first.id)
    }

    @Test fun `switching an alarm off takes it away from Android`() {
        val a = soon(90)
        AlarmStore.upsert(a)
        AlarmScheduler.schedule(context, a)
        AlarmStore.upsert(a.copy(enabled = false))
        AlarmScheduler.schedule(context, a.copy(enabled = false))
        assertNull(system.nextAlarmClock)
        assertNull(AlarmScheduler.nextUp())
    }

    @Test fun `alarms of the old version come along, before and after the first unlock`() {
        // What version 1.3 left behind in the ordinary storage
        AlarmStore.forget()
        context.createDeviceProtectedStorageContext().getSharedPreferences("jaago_store", 0).edit().clear().commit()
        val old = Alarm(3, 5, 0, "Polity", days = Alarm.WEEKDAYS, challenges = listOf(MATHS, CODE))
        context.getSharedPreferences("jaago_store", 0).edit()
            .putString("alarms", JSONArray().put(AlarmJson.alarmToJson(old)).toString())
            .putInt("next_id", 4).putString("user_name", "Asha").commit()

        // The phone restarts straight after the update: the old file cannot be read yet.
        lock(true)
        AlarmStore.init(context)
        assertFalse(AlarmStore.hasMoved)
        assertTrue(AlarmStore.all().isEmpty())

        lock(false)
        AlarmStore.init(context)
        assertTrue(AlarmStore.hasMoved)
        assertEquals(listOf(old), AlarmStore.all())
        assertEquals(4, AlarmStore.newId())
        assertEquals("Asha", AlarmStore.userName)

        // From now on they are there before the PIN is typed.
        AlarmStore.forget()
        lock(true)
        AlarmStore.init(context)
        assertEquals(listOf(old), AlarmStore.all())
    }

    @Test fun `a restart in the night sets every alarm again without an unlock`() {
        val a = soon(120, Alarm.DAY_ORDER.toSet())
        AlarmStore.upsert(a)
        AlarmScheduler.schedule(context, a)
        AlarmScheduler.cancel(context, a.id)
        assertNull(system.nextAlarmClock)
        lock(true)
        BootReceiver().onReceive(context, Intent(Intent.ACTION_LOCKED_BOOT_COMPLETED))
        assertNotNull(system.nextAlarmClock)
    }

    @Test fun `an alarm the phone slept through rings when it is switched on, unless it is long past`() {
        val fresh = alarm(5, 0).copy(days = Alarm.DAY_ORDER.toSet())
        AlarmStore.upsert(fresh)
        AlarmStore.setArmedAt(fresh.id, now - 10 * 60_000L)
        AlarmScheduler.catchUp(context)
        assertTrue(AlarmStore.overrideAt(fresh.id) in now..now + 60_000L)
        assertTrue("It counts as a morning", AlarmStore.firstRingAt(fresh.id) > 0L)

        val stale = alarm(6, 0).copy(days = Alarm.DAY_ORDER.toSet())
        AlarmStore.upsert(stale)
        AlarmStore.setArmedAt(stale.id, now - 5 * 3_600_000L)
        AlarmScheduler.catchUp(context)
        assertEquals(0L, AlarmStore.overrideAt(stale.id))
        assertTrue(AlarmStore.history.value.first().missed)
    }

    @Test fun `switching the phone off does not end a ring`() {
        val a = alarm(5, 0).copy(challenges = listOf(MATHS))
        AlarmStore.upsert(a)
        AlarmStore.markRinging(a.id, now - 60_000L)
        AlarmScheduler.catchUp(context)
        assertTrue(AlarmStore.overrideAt(a.id) > now)
    }

    @Test fun `it rings, snoozes at a price and is written down`() {
        val a = alarm(5, 0, "Polity").copy(challenges = listOf(MATHS), snoozeMinutes = 5, maxSnoozes = 1, enabled = true)
        AlarmStore.upsert(a)
        AlarmReceiver().onReceive(
            context, Intent(context, AlarmReceiver::class.java).putExtra(AlarmScheduler.EXTRA_ALARM_ID, a.id)
        )
        // Rings once only: it is spent now.
        assertFalse(AlarmStore.get(a.id)!!.enabled)
        val service = Robolectric.buildService(AlarmService::class.java, start(AlarmService.ACTION_RING, a.id)).create().startCommand(0, 1)
        val ringing = AlarmService.ringing.value!!
        assertEquals(a.id, ringing.alarm.id)
        assertTrue(ringing.canSnooze)

        service.withIntent(start(AlarmService.ACTION_SNOOZE, a.id)).startCommand(0, 2)
        assertNull(AlarmService.ringing.value)
        assertTrue(AlarmStore.overrideAt(a.id) > now + 4 * 60_000L)

        service.withIntent(start(AlarmService.ACTION_RING, a.id)).startCommand(0, 3)
        val again = AlarmService.ringing.value!!
        assertFalse(again.canSnooze)
        assertEquals(4, (again.missions.single() as ChallengeSpec.Maths).count)

        service.withIntent(start(AlarmService.ACTION_DISMISS, a.id)).startCommand(0, 4)
        assertNull(AlarmService.ringing.value)
        assertTrue(AlarmStore.history.value.first().woke)
        assertEquals(0, AlarmStore.snoozesUsed(a.id))
    }

    @Test fun `trying an alarm by hand is not a morning`() {
        val a = alarm(5, 0, "Polity").copy(challenges = listOf(MATHS), snoozeMinutes = 5, maxSnoozes = 2)
        AlarmStore.upsert(a)
        val service = Robolectric.buildService(AlarmService::class.java, start(AlarmService.ACTION_RING, a.id)).create().startCommand(0, 1)
        service.withIntent(start(AlarmService.ACTION_SNOOZE, a.id)).startCommand(0, 2)
        AlarmReceiver().onReceive(
            context, Intent(context, AlarmReceiver::class.java).putExtra(AlarmScheduler.EXTRA_ALARM_ID, a.id)
                .putExtra(AlarmScheduler.EXTRA_SNOOZED, true)
        )
        service.withIntent(start(AlarmService.ACTION_RING, a.id)).startCommand(0, 3)
        service.withIntent(start(AlarmService.ACTION_DISMISS, a.id)).startCommand(0, 4)
        assertNotNull("Good morning wants to say how long it took", AlarmService.lastWake.value)
        assertTrue(AlarmStore.history.value.toString(), AlarmStore.history.value.isEmpty())
    }

    @Test fun `a nap is not a morning`() {
        val nap = QuickAlarms.create(context, 20, label = "Nap, 20 min")
        AlarmReceiver().onReceive(
            context, Intent(context, AlarmReceiver::class.java).putExtra(AlarmScheduler.EXTRA_ALARM_ID, nap.id)
        )
        val service = Robolectric.buildService(AlarmService::class.java, start(AlarmService.ACTION_RING, nap.id)).create().startCommand(0, 1)
        assertEquals(nap.id, AlarmService.ringing.value!!.alarm.id)
        service.withIntent(start(AlarmService.ACTION_DISMISS, nap.id)).startCommand(0, 2)
        assertNull("It is gone once it has rung", AlarmStore.get(nap.id))
        // Neither is one the phone slept through.
        val late = QuickAlarms.create(context, 20, label = "Nap, 20 min")
        AlarmStore.setArmedAt(late.id, now - 5 * 3_600_000L)
        AlarmScheduler.catchUp(context)
        assertNull(AlarmStore.get(late.id))
        assertTrue(AlarmStore.history.value.toString(), AlarmStore.history.value.isEmpty())
    }

    @Test fun `a ten-second test never replaces a real ring`() {
        val a = alarm(5, 0).copy(challenges = listOf(MATHS))
        AlarmStore.upsert(a)
        AlarmScheduler.scheduleShortTest(context, a)
        val service = Robolectric.buildService(AlarmService::class.java, start(AlarmService.ACTION_RING, a.id)).create().startCommand(0, 1)
        service.withIntent(start(AlarmService.ACTION_RING, Alarm.TEST_ID)).startCommand(0, 2)
        assertEquals(a.id, AlarmService.ringing.value!!.alarm.id)
        // Another real alarm does.
        val b = alarm(5, 5).copy(challenges = listOf(TYPING))
        AlarmStore.upsert(b)
        service.withIntent(start(AlarmService.ACTION_RING, b.id)).startCommand(0, 3)
        assertEquals(b.id, AlarmService.ringing.value!!.alarm.id)
        service.withIntent(start(AlarmService.ACTION_DISMISS, b.id)).startCommand(0, 4)
        assertNull(AlarmService.ringing.value)
    }

    @Test fun `the snoozes of yesterday do not count today`() {
        val a = alarm(5, 0).copy(challenges = listOf(MATHS), days = Alarm.DAY_ORDER.toSet(), snoozeMinutes = 5, maxSnoozes = 1)
        AlarmStore.upsert(a)
        // Snoozed, and then the phone was off until the evening.
        AlarmStore.noteSnoozeUsed(a.id)
        AlarmStore.setFirstRingAt(a.id, now - 13 * 3_600_000L)
        val fires = Intent(context, AlarmReceiver::class.java).putExtra(AlarmScheduler.EXTRA_ALARM_ID, a.id)
        AlarmReceiver().onReceive(context, fires)
        assertEquals(0, AlarmStore.snoozesUsed(a.id))
        assertEquals(now, AlarmStore.firstRingAt(a.id))
        // The one of this morning does.
        AlarmStore.noteSnoozeUsed(a.id)
        AlarmReceiver().onReceive(context, fires.putExtra(AlarmScheduler.EXTRA_SNOOZED, true))
        assertEquals(1, AlarmStore.snoozesUsed(a.id))
    }

    @Test fun `snooze on a notification that outlived its process goes on ringing`() {
        val a = alarm(5, 0).copy(challenges = listOf(MATHS))
        AlarmStore.upsert(a)
        AlarmStore.markRinging(a.id, now - 30_000L)
        val service = Robolectric.buildService(AlarmService::class.java, start(AlarmService.ACTION_SNOOZE, a.id)).create().startCommand(0, 1)
        assertEquals(a.id, AlarmService.ringing.value!!.alarm.id)
        assertEquals(0, AlarmStore.snoozesUsed(a.id))
        service.withIntent(start(AlarmService.ACTION_DISMISS, a.id)).startCommand(0, 2)
        assertNull(AlarmService.ringing.value)
    }

    private fun start(action: String, id: Int) = Intent(context, AlarmService::class.java).apply {
        this.action = action
        putExtra(AlarmService.EXTRA_ALARM_ID, id)
    }

    @Test fun `before the first unlock the camera and the photo are left out`() {
        val a = alarm(5, 0).copy(challenges = listOf(CODE, TYPING), wallpaper = "photo:x.jpg")
        lock(true)
        val early = RingSession.of(context, Ringing(a, 1L, a.challenges, 0))
        assertTrue(early.missions.none { it is ChallengeSpec.Barcode })
        assertEquals(2, early.missions.size)
        assertNull(early.photo)
        lock(false)
        assertEquals(a.challenges, RingSession.of(context, Ringing(a, 2L, a.challenges, 0)).missions.toList())
    }

    @Test fun `a lost pack can be paid for, and a rebuilt screen goes on where it was`() {
        val a = alarm(5, 0).copy(challenges = listOf(MATHS, CODE))
        val ringing = Ringing(a, 5L, a.challenges, 0)
        val s = RingSession.of(context, ringing)
        assertFalse(s.next())
        s.giveUpLooking()
        assertEquals(3, s.missions.size)
        assertTrue(s.mission is ChallengeSpec.Maths)
        assertTrue(s === RingSession.of(context, ringing))
        assertFalse(s.next())
        assertTrue(s.next())
    }

    @Test fun `the night check speaks up once, and only when something is wrong`() {
        val a = soon(8 * 60)
        AlarmStore.upsert(a)
        AlarmScheduler.schedule(context, a)
        val at = AlarmScheduler.nextUp()!!.second
        val wrong = ReadyCheck.run(context, a, at).filter { !it.ok }.map { it.title }
        // A fresh phone has not allowed anything yet.
        assertTrue(wrong.toString(), "Lock screen" in wrong)
        assertFalse(wrong.toString(), "Exact alarms" in wrong)
        assertTrue(NightCheck.run(context).isNotEmpty())
        val shade = shadowOf(context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
        val told = shade.allNotifications.size
        NightCheck.run(context)
        assertEquals(told, shade.allNotifications.size)
        AlarmStore.nightCheck = false
        assertTrue(NightCheck.run(context).isEmpty())
    }

    @Test fun `a code needs the camera, and the check of the evening knows it`() {
        phone.allow()
        val a = soon(6 * 60).copy(challenges = listOf(MATHS, CODE))
        AlarmStore.upsert(a)
        AlarmScheduler.schedule(context, a)
        assertEquals(emptyList<String>(), NightCheck.run(context).map { it.title })
        // "Only this time": Android takes it back when the app is out of sight.
        shadowOf(context as Application).denyPermissions(Manifest.permission.CAMERA)
        assertEquals(listOf("Camera"), NightCheck.run(context).map { it.title })
        // Without a code nobody needs the camera.
        val sums = a.copy(challenges = listOf(MATHS))
        assertEquals(emptyList<String>(), ReadyCheck.run(context, sums, AlarmScheduler.nextUp()!!.second).filter { !it.ok }.map { it.title })
    }

    @Test fun `the camera missions need the camera, and the photo spot its picture`() {
        phone.allow()
        val a = soon(6 * 60).copy(challenges = listOf(ChallengeSpec.FindIt()))
        AlarmStore.upsert(a)
        AlarmScheduler.schedule(context, a)
        val at = AlarmScheduler.nextUp()!!.second
        fun wrong(m: ChallengeSpec) = ReadyCheck.run(context, a.copy(challenges = listOf(m)), at).filter { !it.ok }.map { it.title }
        val spot = ChallengeSpec.PhotoSpot("s7.jpg", "Washbasin")
        assertEquals(emptyList<String>(), wrong(ChallengeSpec.FindIt()))
        assertEquals("nobody took a picture yet", listOf("Photo spot"), wrong(spot))
        File(context.filesDir, "spots/s7.jpg").apply { parentFile!!.mkdirs(); writeText("x") }
        assertEquals(emptyList<String>(), wrong(spot))
        phone.forbid(Manifest.permission.CAMERA)
        assertEquals(listOf("Camera"), wrong(spot))
        assertEquals(listOf("Camera"), wrong(ChallengeSpec.FindIt()))
        assertEquals(emptyList<String>(), wrong(ChallengeSpec.Squats()))
    }

    @Test fun `what this phone cannot do now is replaced by something it can`() {
        val feel = Feel()
        fun now(c: ChallengeSpec, unlocked: Boolean = true) = RingSession.possible(context, c, unlocked, feel)
        val spot = ChallengeSpec.PhotoSpot("s8.jpg", "Washbasin")
        for (c in listOf(CODE, spot, ChallengeSpec.FindIt())) assertTrue("$c", now(c, unlocked = false) is ChallengeSpec.Maths)
        assertTrue("without its picture", now(spot) is ChallengeSpec.Maths)
        File(context.filesDir, "spots/s8.jpg").apply { parentFile!!.mkdirs(); writeText("x") }
        assertEquals(spot, now(spot))
        for (c in listOf(ChallengeSpec.Light(), ChallengeSpec.Steps(), ChallengeSpec.Quiz(), MATHS, TYPING)) {
            assertEquals(c, now(c))
            assertEquals("before the first unlock too", c, now(c, unlocked = false))
        }
        feel.hasLight = false
        assertTrue(now(ChallengeSpec.Light()) is ChallengeSpec.Squats)
        feel.hasMotion = false
        for (c in listOf(ChallengeSpec.Light(), ChallengeSpec.Steps(), ChallengeSpec.Shake(), ChallengeSpec.Squats())) {
            assertTrue("$c", now(c) is ChallengeSpec.Maths)
        }
    }

    @Test fun `pictures that no alarm uses any more are thrown away`() {
        val b = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888)
        val first = Spots.keep(context, b, null)!!
        AlarmStore.upsert(alarm(5, 0).copy(challenges = listOf(ChallengeSpec.PhotoSpot(first, "Stove"))))
        Now.fixed = now + 5
        val draft = Spots.keep(context, b, null)!!
        Now.fixed = now + 5
        val last = Spots.keep(context, b, alarm(6, 0).copy(challenges = listOf(ChallengeSpec.PhotoSpot(draft, "Door"))))!!
        assertEquals("all three are in use", 3, listOf(first, draft, last).mapNotNull { Spots.file(context, it) }.toSet().size)
        Now.fixed = now + 5
        Spots.keep(context, b, null)
        assertNotNull(Spots.file(context, first))
        assertNull(Spots.file(context, draft))
        lock(true)
        assertNull("not before the first unlock", Spots.file(context, first))
    }

    @Test fun `what the quiz and the targets remember outlives the app`() {
        AlarmStore.setTargets(DayTargets(now, listOf(Target("Polity, chapter 7"), Target("One answer", done = true))))
        QuizLog(mapOf(5 to Memo(100, 101, 1))).save()
        AlarmStore.forget()
        assertNull(AlarmStore.targets.value)
        AlarmStore.init(context)
        assertEquals(1, AlarmStore.targets.value!!.left)
        assertEquals(101, QuizLog.load().all.getValue(5).due)
    }

    @Test fun `with everything in order the check is quiet`() {
        phone.allow()
        val a = soon(6 * 60)
        AlarmStore.upsert(a)
        AlarmScheduler.schedule(context, a)
        assertEquals(emptyList<String>(), NightCheck.run(context).map { it.title })
        phone.battery(9)
        assertEquals(listOf("Battery 9%"), NightCheck.run(context).map { it.title })
    }
}
