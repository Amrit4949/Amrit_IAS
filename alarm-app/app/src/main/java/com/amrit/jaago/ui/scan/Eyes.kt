package com.amrit.jaago.ui.scan

import android.content.Context
import android.util.Log
import androidx.core.content.ContextCompat
import com.amrit.jaago.model.Item
import com.amrit.jaago.vision.Closeness
import com.amrit.jaago.vision.Fault
import com.amrit.jaago.vision.PlaceReader
import com.amrit.jaago.vision.Sight
import com.amrit.jaago.vision.ThingReader
import com.amrit.jaago.vision.faultOf
import com.amrit.jaago.vision.likeness

/** Pictures in a row that could not be looked at before the way out opens. */
private const val PATIENCE = 3

/**
 * Compares what the camera sees with the evening's [picture]. [seen] says how near it
 * is, 1 being the place itself, and whether it is too dark to tell. [seen] and
 * [failed] are called on the main thread.
 */
internal fun placeEye(context: Context, picture: String, seen: (near: Float, dark: Boolean) -> Unit, failed: () -> Unit): Eye {
    val main = ContextCompat.getMainExecutor(context)
    val closeness = Closeness()
    var reader: PlaceReader? = null
    var evening: FloatArray? = null
    var trouble = 0
    return SquareEye(gone = { reader?.close() }) { square ->
        try {
            val r = reader ?: PlaceReader(context).also { reader = it }
            val then = evening ?: r.read(checkNotNull(Spots.load(context, picture)) { "The picture is gone" }).also { evening = it }
            val near = closeness.after(likeness(r.read(square), then))
            val dark = faultOf(square) == Fault.DARK
            trouble = 0
            main.execute { seen(near, dark) }
        } catch (t: Throwable) {
            Log.w("AriseEye", "Could not compare the place", t)
            if (++trouble == PATIENCE) main.execute(failed)
        }
    }
}

/** Looks for the [wanted] thing. [seen] gets the best sight of it in every picture. */
internal fun thingEye(context: Context, wanted: () -> Item?, seen: (Sight) -> Unit, failed: () -> Unit): Eye {
    val main = ContextCompat.getMainExecutor(context)
    var reader: ThingReader? = null
    var trouble = 0
    return SquareEye(gone = { reader?.close() }) { square ->
        val item = wanted() ?: return@SquareEye
        try {
            val r = reader ?: ThingReader(context).also { reader = it }
            val sight = r.look(square, listOf(item)).first()
            trouble = 0
            main.execute { seen(sight) }
        } catch (t: Throwable) {
            Log.w("AriseEye", "Could not look for the thing", t)
            if (++trouble == PATIENCE) main.execute(failed)
        }
    }
}
