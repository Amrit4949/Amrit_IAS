package com.amrit.jaago.model

import android.content.Context
import android.content.SharedPreferences
import android.os.UserManager
import android.util.Log
import com.amrit.jaago.challenge.TypingChallenge
import com.amrit.jaago.sky.Place
import com.amrit.jaago.sky.Places
import com.amrit.jaago.ui.scene.Dawn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Everything is kept in one SharedPreferences file as JSON. There are at most a
 * few dozen alarms, so a database would only add build complexity.
 *
 * The file lives in device-protected storage. That is the part of the phone that
 * can be read after a restart, before anybody has typed the PIN, so an alarm set
 * for 5:00 still rings when the phone restarted itself at 3:00. Versions before
 * the redesign kept the file in the ordinary storage; it is copied over once.
 *
 * init() is called from JaagoApp.onCreate(), which Android always runs before any
 * activity, service or broadcast receiver in this process.
 */
object AlarmStore {

    private const val FILE = "jaago_store"
    private const val KEY_MOVED = "moved_to_device_storage"
    private const val KEY_ALARMS = "alarms"
    private const val KEY_NEXT_ID = "next_id"
    private const val KEY_HISTORY = "history"
    private const val KEY_PASSAGES = "custom_passages"
    private const val KEY_USE_CUSTOM = "use_custom_passages"
    private const val KEY_TARGETS = "targets"
    private const val SNOOZE_PREFIX = "snoozes_"
    private const val HISTORY_LIMIT = 400

    private var opened: SharedPreferences? = null
    private val prefs: SharedPreferences get() = checkNotNull(opened) { "AlarmStore.init() has not run yet" }

    private val _alarms = MutableStateFlow<List<Alarm>>(emptyList())
    val alarms: StateFlow<List<Alarm>> = _alarms.asStateFlow()

    private val _history = MutableStateFlow<List<WakeEvent>>(emptyList())
    val history: StateFlow<List<WakeEvent>> = _history.asStateFlow()

    private val _customPassages = MutableStateFlow<List<String>>(emptyList())
    val customPassages: StateFlow<List<String>> = _customPassages.asStateFlow()

    private val _targets = MutableStateFlow<DayTargets?>(null)

    /** What was last written down as the day's targets. */
    val targets: StateFlow<DayTargets?> = _targets.asStateFlow()

    private val _changes = MutableStateFlow(0)

    /** Goes up when a one-off time (a snooze or a test) is set or dropped. */
    val changes: StateFlow<Int> = _changes.asStateFlow()

    val isReady: Boolean get() = opened != null

    /** False only when the phone restarted right after an update and was not unlocked yet. */
    val hasMoved: Boolean get() = isReady && prefs.getBoolean(KEY_MOVED, false)

    @Synchronized
    fun init(context: Context) {
        if (hasMoved) return
        val app = context.applicationContext ?: context
        val device = app.createDeviceProtectedStorageContext()
            .getSharedPreferences(FILE, Context.MODE_PRIVATE)
        if (!device.getBoolean(KEY_MOVED, false) && isUnlocked(app)) {
            copyOldStore(app, device)
        }
        opened = device
        _alarms.value = readAlarms()
        _history.value = readHistory()
        _customPassages.value = readPassages()
        _targets.value = DayTargets.from(prefs.getString(KEY_TARGETS, null))
        _place.value = Places.byName(prefs.getString(KEY_PLACE, null))
        _dawn.value = Dawn.byName(prefs.getString(KEY_DAWN, null))
    }

    /** Tests start every case with a fresh phone. */
    @androidx.annotation.VisibleForTesting
    fun forget() {
        opened = null
        _alarms.value = emptyList()
        _history.value = emptyList()
        _customPassages.value = emptyList()
        _targets.value = null
        _place.value = Places.default
        _dawn.value = Dawn.HIMALAYA
    }

    fun isUnlocked(context: Context): Boolean =
        (context.getSystemService(Context.USER_SERVICE) as? UserManager)?.isUserUnlocked ?: true

    /**
     * Copies, never deletes: the old file stays behind untouched. The alarms and
     * the "moved" mark are written in one commit, so a half finished copy cannot
     * be mistaken for a finished one.
     */
    private fun copyOldStore(app: Context, target: SharedPreferences) {
        val old = app.getSharedPreferences(FILE, Context.MODE_PRIVATE).all
        val edit = target.edit()
        old.forEach { (key, value) ->
            when (value) {
                is String -> edit.putString(key, value)
                is Int -> edit.putInt(key, value)
                is Long -> edit.putLong(key, value)
                is Boolean -> edit.putBoolean(key, value)
                is Float -> edit.putFloat(key, value)
                is Set<*> -> edit.putStringSet(key, value.filterIsInstance<String>().toSet())
            }
        }
        edit.putBoolean(KEY_MOVED, true)
        if (!edit.commit()) Log.e("AriseStore", "Could not copy the alarms to device storage")
    }

    // ----- where the sun rises -----

    private const val KEY_PLACE = "place"
    private val _place = MutableStateFlow(Places.default)

    /** The city whose sunrise is used. Chosen by hand; the app never asks for location. */
    val place: StateFlow<Place> = _place.asStateFlow()

    fun setPlace(place: Place) {
        if (isReady) prefs.edit().putString(KEY_PLACE, place.name).apply()
        _place.value = place
    }

    // ----- which dawn the landscape shows -----

    private const val KEY_DAWN = "dawn"
    private val _dawn = MutableStateFlow(Dawn.HIMALAYA)
    val dawn: StateFlow<Dawn> = _dawn.asStateFlow()

    fun setDawn(dawn: Dawn) {
        if (isReady) prefs.edit().putString(KEY_DAWN, dawn.name).apply()
        _dawn.value = dawn
    }

    // ----- the moment each alarm was last armed for -----
    //
    // Lets the boot receiver notice that an alarm came and went while the phone
    // was switched off.

    private const val ARMED_PREFIX = "armed_at_"

    fun armedAt(alarmId: Int): Long = prefs.getLong(ARMED_PREFIX + alarmId, 0L)

    fun setArmedAt(alarmId: Int, at: Long) {
        if (armedAt(alarmId) != at) prefs.edit().putLong(ARMED_PREFIX + alarmId, at).apply()
    }

    fun clearArmedAt(alarmId: Int) {
        prefs.edit().remove(ARMED_PREFIX + alarmId).apply()
    }

    // ----- a ring that is still going on -----
    //
    // Written when an alarm starts to ring and removed when it is solved, snoozed
    // or gives up. If the process dies or somebody restarts the phone to get out
    // of the missions, it is still here afterwards and the alarm rings again.

    val ringingId: Int get() = prefs.getInt("ringing_id", -1)
    val ringingSince: Long get() = prefs.getLong("ringing_since", 0L)

    fun markRinging(alarmId: Int, since: Long) {
        prefs.edit().putInt("ringing_id", alarmId).putLong("ringing_since", since).commit()
    }

    fun clearRinging() {
        prefs.edit().remove("ringing_id").remove("ringing_since").apply()
    }

    /**
     * When this alarm's own time came this morning, before any snooze. 0 when it has
     * not, or when somebody only tries the alarm by hand.
     */
    fun firstRingAt(alarmId: Int): Long = prefs.getLong("first_ring_$alarmId", 0L)

    fun setFirstRingAt(alarmId: Int, at: Long) {
        prefs.edit().putLong("first_ring_$alarmId", at).apply()
    }

    fun clearFirstRing(alarmId: Int) {
        prefs.edit().remove("first_ring_$alarmId").apply()
    }

    /** True exactly once after the phone was switched off and on again. */
    fun noteBoot(bootCount: Int): Boolean {
        val seen = prefs.getInt("boot_count", -1)
        if (seen == bootCount) return false
        prefs.edit().putInt("boot_count", bootCount).commit()
        return seen != -1
    }

    // ----- night check -----

    /** The alarm time the last night-check warning was about, so it is said once. */
    var warnedFor: Long
        get() = if (isReady) prefs.getLong("night_warned_for", 0L) else 0L
        set(value) { if (isReady) prefs.edit().putLong("night_warned_for", value).apply() }

    /** When the phone was last looked over in the evening. */
    var lastCheck: Long
        get() = if (isReady) prefs.getLong("night_last_check", 0L) else 0L
        set(value) { if (isReady) prefs.edit().putLong("night_last_check", value).apply() }

    var nightCheck: Boolean
        get() = !isReady || prefs.getBoolean("night_check", true)
        set(value) { if (isReady) prefs.edit().putBoolean("night_check", value).apply() }

    /** Set once the first-run walk through the phone's permissions has been seen. */
    var welcomed: Boolean
        get() = isReady && (prefs.getBoolean("welcomed", false) || prefs.getBoolean("setup_dismissed", false))
        set(value) { if (isReady) prefs.edit().putBoolean("welcomed", value).apply() }

    // ----- alarms -----

    private fun readAlarms(): List<Alarm> {
        val raw = prefs.getString(KEY_ALARMS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val out = ArrayList<Alarm>(arr.length())
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { out.add(AlarmJson.alarmFromJson(it)) }
            }
            out.sortedWith(compareBy({ it.hour }, { it.minute }))
        } catch (t: Throwable) {
            emptyList()
        }
    }

    private fun writeAlarms(list: List<Alarm>) {
        val arr = JSONArray()
        list.forEach { arr.put(AlarmJson.alarmToJson(it)) }
        prefs.edit().putString(KEY_ALARMS, arr.toString()).apply()
        _alarms.value = list.sortedWith(compareBy({ it.hour }, { it.minute }))
    }

    fun all(): List<Alarm> = _alarms.value

    fun get(id: Int): Alarm? =
        if (id == Alarm.TEST_ID) testAlarm() else _alarms.value.firstOrNull { it.id == id }

    private fun testAlarm(): Alarm? = prefs.getString("test_alarm", null)?.let { raw ->
        runCatching { AlarmJson.alarmFromJson(JSONObject(raw)) }.getOrNull()
    }

    fun setTestAlarm(alarm: Alarm) {
        prefs.edit().putString("test_alarm", AlarmJson.alarmToJson(alarm.copy(id = Alarm.TEST_ID)).toString()).commit()
    }

    fun upsert(alarm: Alarm) {
        val current = _alarms.value.toMutableList()
        val index = current.indexOfFirst { it.id == alarm.id }
        if (index >= 0) current[index] = alarm else current.add(alarm)
        writeAlarms(current)
    }

    fun delete(id: Int) {
        writeAlarms(_alarms.value.filterNot { it.id == id })
        prefs.edit().remove(SNOOZE_PREFIX + id).remove(OVERRIDE_PREFIX + id).remove(ARMED_PREFIX + id)
            .remove("first_ring_$id").remove(SKIP_PREFIX + id).remove(ONE_OFF_PREFIX + id).apply()
    }

    fun newId(): Int {
        val next = prefs.getInt(KEY_NEXT_ID, 1)
        prefs.edit().putInt(KEY_NEXT_ID, next + 1).apply()
        return next
    }

    // ----- snooze bookkeeping (survives the process being killed between snoozes) -----

    fun snoozesUsed(alarmId: Int): Int = prefs.getInt(SNOOZE_PREFIX + alarmId, 0)

    fun noteSnoozeUsed(alarmId: Int) {
        prefs.edit().putInt(SNOOZE_PREFIX + alarmId, snoozesUsed(alarmId) + 1).apply()
    }

    fun resetSnoozes(alarmId: Int) {
        prefs.edit().remove(SNOOZE_PREFIX + alarmId).apply()
    }

    // ----- skip next / change time for one day -----
    //
    // A skip means "don't ring at the next scheduled occurrence". Stored as the
    // epoch day (millis / 86 400 000) of the day whose morning should be silent.
    // A one-off time replaces the hour and minute of one day only: the alarm rings
    // at a different time and then returns to its regular schedule.

    private const val SKIP_PREFIX = "skip_day_"
    private const val ONE_OFF_PREFIX = "one_off_"

    fun skipDay(alarmId: Int): Long = prefs.getLong(SKIP_PREFIX + alarmId, 0L)

    fun setSkipDay(alarmId: Int, epochDay: Long) {
        prefs.edit().putLong(SKIP_PREFIX + alarmId, epochDay).apply()
        _changes.value++
    }

    fun clearSkipDay(alarmId: Int) {
        if (skipDay(alarmId) == 0L) return
        prefs.edit().remove(SKIP_PREFIX + alarmId).apply()
        _changes.value++
    }

    /** Returns (epochDay, hour, minute) or null. */
    fun oneOff(alarmId: Int): Triple<Long, Int, Int>? {
        val raw = prefs.getString(ONE_OFF_PREFIX + alarmId, null) ?: return null
        return runCatching {
            val o = JSONObject(raw)
            Triple(o.getLong("d"), o.getInt("h"), o.getInt("m"))
        }.getOrNull()
    }

    fun setOneOff(alarmId: Int, epochDay: Long, hour: Int, minute: Int) {
        val o = JSONObject().put("d", epochDay).put("h", hour).put("m", minute)
        prefs.edit().putString(ONE_OFF_PREFIX + alarmId, o.toString()).apply()
        _changes.value++
    }

    fun clearOneOff(alarmId: Int) {
        if (prefs.getString(ONE_OFF_PREFIX + alarmId, null) == null) return
        prefs.edit().remove(ONE_OFF_PREFIX + alarmId).apply()
        _changes.value++
    }

    // ----- one-off firing times (snooze, "test in 1 minute") -----
    //
    // A snooze or a test re-arms the alarm's own PendingIntent at an unusual time.
    // If the process restarts before it fires, rescheduleAll() must put back that
    // time, not the alarm's regular one, or the snooze is silently lost.

    private const val OVERRIDE_PREFIX = "override_at_"

    fun overrideAt(alarmId: Int): Long = prefs.getLong(OVERRIDE_PREFIX + alarmId, 0L)

    fun setOverride(alarmId: Int, at: Long) {
        prefs.edit().putLong(OVERRIDE_PREFIX + alarmId, at).apply()
        _changes.value++
    }

    fun clearOverride(alarmId: Int) {
        if (overrideAt(alarmId) == 0L) return
        prefs.edit().remove(OVERRIDE_PREFIX + alarmId).apply()
        _changes.value++
    }

    // ----- personalisation -----

    var userName: String
        get() = if (isReady) prefs.getString("user_name", "") ?: "" else ""
        set(value) {
            if (isReady) prefs.edit().putString("user_name", value.trim().take(24)).apply()
        }

    // ----- phone setup -----

    /** The manufacturer auto-start screen cannot be read back, so the user ticks it. */
    var oemStepConfirmed: Boolean
        get() = isReady && prefs.getBoolean("oem_step_confirmed", false)
        set(value) {
            if (isReady) prefs.edit().putBoolean("oem_step_confirmed", value).apply()
        }

    // ----- wake-up log -----

    private fun readHistory(): List<WakeEvent> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val out = ArrayList<WakeEvent>(arr.length())
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { out.add(AlarmJson.eventFromJson(it)) }
            }
            out
        } catch (t: Throwable) {
            emptyList()
        }
    }

    fun logEvent(event: WakeEvent) {
        if (!isReady) return
        val list = (listOf(event) + _history.value).take(HISTORY_LIMIT)
        val arr = JSONArray()
        list.forEach { arr.put(AlarmJson.eventToJson(it)) }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
        _history.value = list
    }

    fun clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply()
        _history.value = emptyList()
    }

    // ----- user supplied typing passages -----

    private fun readPassages(): List<String> {
        val raw = prefs.getString(KEY_PASSAGES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }
        } catch (t: Throwable) {
            emptyList()
        }
    }

    fun addPassage(text: String) {
        val cleaned = TypingChallenge.tidy(text)
        if (cleaned.length < 20) return
        val list = _customPassages.value + cleaned
        savePassages(list)
    }

    fun removePassage(text: String) = savePassages(_customPassages.value.filterNot { it == text })

    private fun savePassages(list: List<String>) {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        prefs.edit().putString(KEY_PASSAGES, arr.toString()).apply()
        _customPassages.value = list
    }

    var useCustomPassages: Boolean
        get() = isReady && prefs.getBoolean(KEY_USE_CUSTOM, false)
        set(value) {
            if (isReady) prefs.edit().putBoolean(KEY_USE_CUSTOM, value).apply()
        }

    // ----- what the missions leave behind -----

    fun setTargets(targets: DayTargets) {
        if (isReady) prefs.edit().putString(KEY_TARGETS, targets.toJson()).apply()
        _targets.value = targets
    }

    /** Which questions were asked and which come back, as JSON. */
    var quizMemory: String
        get() = if (isReady) prefs.getString("quiz_memory", "").orEmpty() else ""
        set(value) { if (isReady) prefs.edit().putString("quiz_memory", value).apply() }

    /** Remembers the last alarm shape you built, so the next one starts from it. */
    fun saveTemplate(alarm: Alarm) {
        if (!isReady) return
        prefs.edit().putString("template", AlarmJson.alarmToJson(alarm).toString()).apply()
    }

    fun template(): Alarm? {
        if (!isReady) return null
        val raw = prefs.getString("template", null) ?: return null
        return try {
            AlarmJson.alarmFromJson(JSONObject(raw))
        } catch (t: Throwable) {
            null
        }
    }

    // ----- bedtime and sleep -----

    /** When the user tapped "Wind down" or "Lights out". */
    var bedtime: Long
        get() = if (isReady) prefs.getLong("bedtime", 0L) else 0L
        set(value) { if (isReady) prefs.edit().putLong("bedtime", value).apply() }

    /** How many minutes of sleep the user wants per night. */
    var sleepGoalMinutes: Int
        get() = if (isReady) prefs.getInt("sleep_goal_min", 420) else 420
        set(value) { if (isReady) prefs.edit().putInt("sleep_goal_min", value.coerceIn(180, 720)).apply() }

    /** Records that the user slept [minutes] on the night whose morning is [morningMillis]. */
    fun logSleep(morningMillis: Long, minutes: Int) {
        if (!isReady) return
        val raw = prefs.getString("sleep_log", null).orEmpty()
        val arr = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        arr.put(JSONObject().put("at", morningMillis).put("min", minutes))
        while (arr.length() > 60) arr.remove(0)
        prefs.edit().putString("sleep_log", arr.toString()).apply()
    }

    /** Minutes slept in the last seven days whose mornings are before [now]. */
    fun sleepThisWeek(now: Long): Int {
        if (!isReady) return 0
        val raw = prefs.getString("sleep_log", null) ?: return 0
        val week = 7 * 24 * 3_600_000L
        return runCatching {
            val arr = JSONArray(raw)
            var total = 0
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                if (now - o.optLong("at") in 0..week) total += o.optInt("min")
            }
            total
        }.getOrDefault(0)
    }
}
