package com.amrit.jaago.model

/** The clock the whole app reads. Tests and pictures can stop it. */
object Now {
    @Volatile
    var fixed: Long? = null

    fun millis(): Long = fixed ?: System.currentTimeMillis()
}
