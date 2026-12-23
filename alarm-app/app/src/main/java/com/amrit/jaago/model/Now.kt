package com.amrit.jaago.model

import java.util.TimeZone

/** The clock the whole app reads. Tests and pictures can stop it. */
object Now {
    @Volatile
    var fixed: Long? = null

    fun millis(): Long = fixed ?: System.currentTimeMillis()

    /** Today as a number that goes up by one at every midnight here. */
    fun day(at: Long = millis()): Int = Math.floorDiv(at + TimeZone.getDefault().getOffset(at), 86_400_000L).toInt()
}
