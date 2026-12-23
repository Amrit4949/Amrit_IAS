package com.amrit.jaago.ui.scan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.Now
import java.io.File

/**
 * The pictures of the places to go to in the morning. Like the user's other pictures
 * they stay in the locked part of the phone and are read again only by this app.
 */
object Spots {

    private const val FOLDER = "spots"

    fun file(context: Context, name: String): File? {
        if (name.isBlank() || !AlarmStore.isUnlocked(context)) return null
        return File(File(context.filesDir, FOLDER), name).takeIf { it.exists() }
    }

    fun load(context: Context, name: String): Bitmap? =
        runCatching { file(context, name)?.let { BitmapFactory.decodeFile(it.absolutePath) } }.getOrNull()

    /** Keeps a picture and forgets those that no alarm uses any more, [draft] included. */
    fun keep(context: Context, square: Bitmap, draft: Alarm?): String? = runCatching {
        val folder = File(context.filesDir, FOLDER).apply { mkdirs() }
        val used = (AlarmStore.all() + listOfNotNull(AlarmStore.template(), draft)).flatMap { it.challenges }
            .filterIsInstance<ChallengeSpec.PhotoSpot>().map { it.picture }.toSet()
        folder.listFiles()?.filter { it.name !in used }?.forEach { it.delete() }
        val name = "s${Now.millis()}.jpg"
        File(folder, name).outputStream().use { square.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        name
    }.onFailure { Log.w("AriseSpots", "Could not keep the picture", it) }.getOrNull()
}
