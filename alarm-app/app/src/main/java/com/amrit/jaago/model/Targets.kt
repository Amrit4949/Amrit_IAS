package com.amrit.jaago.model

import org.json.JSONArray
import org.json.JSONObject

/** One thing that has to be done today. */
data class Target(val text: String, val done: Boolean = false)

/** What somebody wrote down one morning, to switch the alarm off. */
data class DayTargets(val at: Long, val list: List<Target>) {

    /** They stay in sight until late in the evening, also for those who sit up after midnight. */
    fun isFresh(now: Long): Boolean = list.isNotEmpty() && now >= at - 60_000L && now - at < 20 * 3_600_000L

    val left: Int get() = list.count { !it.done }

    fun turn(index: Int): DayTargets = copy(list = list.mapIndexed { i, t -> if (i == index) t.copy(done = !t.done) else t })

    fun toJson(): String = JSONObject().put("at", at).put(
        "list", JSONArray().also { arr -> list.forEach { arr.put(JSONObject().put("text", it.text).put("done", it.done)) } }
    ).toString()

    companion object {
        fun from(raw: String?): DayTargets? = runCatching {
            val o = JSONObject(raw.orEmpty())
            val arr = o.getJSONArray("list")
            DayTargets(o.getLong("at"), List(arr.length()) { i -> arr.getJSONObject(i).let { Target(it.getString("text"), it.optBoolean("done")) } })
        }.getOrNull()
    }
}
