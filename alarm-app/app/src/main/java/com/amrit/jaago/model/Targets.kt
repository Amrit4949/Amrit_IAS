package com.amrit.jaago.model

import org.json.JSONArray
import org.json.JSONObject

/** One thing that has to be done today. */
data class Target(
    val text: String,
    val done: Boolean = false,
    /** How long it should take, in minutes. 0 means no estimate given. */
    val minutes: Int = 0,
    /** When in the day: "before breakfast", "afternoon", etc. Empty means unspecified. */
    val slot: String = ""
) {
    fun timeText(): String = when {
        minutes <= 0 -> ""
        minutes < 60 -> "$minutes min"
        minutes % 60 == 0 -> "${minutes / 60} h"
        else -> "${minutes / 60} h ${minutes % 60} min"
    }
}

/** What somebody wrote down one morning, to switch the alarm off. */
data class DayTargets(val at: Long, val list: List<Target>) {

    /** They stay in sight until late in the evening, also for those who sit up after midnight. */
    fun isFresh(now: Long): Boolean = list.isNotEmpty() && now >= at - 60_000L && now - at < 20 * 3_600_000L

    val left: Int get() = list.count { !it.done }

    val totalMinutes: Int get() = list.sumOf { it.minutes }

    fun turn(index: Int): DayTargets = copy(list = list.mapIndexed { i, t -> if (i == index) t.copy(done = !t.done) else t })

    fun toJson(): String = JSONObject().put("at", at).put(
        "list", JSONArray().also { arr ->
            list.forEach { arr.put(JSONObject().put("text", it.text).put("done", it.done).put("minutes", it.minutes).put("slot", it.slot)) }
        }
    ).toString()

    companion object {
        fun from(raw: String?): DayTargets? = runCatching {
            val o = JSONObject(raw.orEmpty())
            val arr = o.getJSONArray("list")
            DayTargets(o.getLong("at"), List(arr.length()) { i ->
                arr.getJSONObject(i).let {
                    Target(it.getString("text"), it.optBoolean("done"), it.optInt("minutes", 0), it.optString("slot", ""))
                }
            })
        }.getOrNull()
    }
}
