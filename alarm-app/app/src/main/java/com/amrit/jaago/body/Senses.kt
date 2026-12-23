package com.amrit.jaago.body

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow

/** What the phone can feel by itself. Neither of the two needs a permission. */
interface Senses {
    val hasLight: Boolean
    val hasMotion: Boolean

    /** How bright it is around the phone, in lux, every time that changes. */
    fun light(): Flow<Float>

    /** About fifty readings a second, for as long as somebody listens. */
    fun motion(): Flow<Push>
}

class PhoneSenses(context: Context) : Senses {

    private val manager = context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val eye: Sensor? = manager?.getDefaultSensor(Sensor.TYPE_LIGHT)
    private val ear: Sensor? = manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    override val hasLight: Boolean get() = eye != null
    override val hasMotion: Boolean get() = ear != null

    override fun light(): Flow<Float> = listen(eye, SensorManager.SENSOR_DELAY_UI) { it.values[0] }

    override fun motion(): Flow<Push> = listen(ear, SensorManager.SENSOR_DELAY_GAME) {
        Push(it.timestamp / 1e9, it.values[0], it.values[1], it.values[2])
    }

    private fun <T : Any> listen(sensor: Sensor?, rate: Int, read: (SensorEvent) -> T): Flow<T> = callbackFlow {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) { trySend(read(event)) }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (sensor != null) manager?.registerListener(listener, sensor, rate)
        awaitClose { manager?.unregisterListener(listener) }
    }.buffer(256)
}

/** Stands in for the sensors in pictures and tests. */
val LocalSenses = staticCompositionLocalOf<Senses?> { null }

@Composable
fun rememberSenses(): Senses {
    val pretend = LocalSenses.current
    val context = LocalContext.current
    return pretend ?: remember { PhoneSenses(context) }
}
