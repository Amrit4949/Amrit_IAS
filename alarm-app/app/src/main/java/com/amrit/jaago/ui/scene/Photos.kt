package com.amrit.jaago.ui.scene

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * The user's own pictures. They stay in the ordinary, locked part of the phone:
 * before the first unlock after a restart they cannot be read, and the painted
 * landscape is shown instead.
 */
object Photos {

    private const val FOLDER = "wallpapers"
    private const val LONG_SIDE = 2400

    fun file(context: Context, id: String): File? {
        if (!id.startsWith(Alarm.PHOTO_PREFIX) || !AlarmStore.isUnlocked(context)) return null
        return File(File(context.filesDir, FOLDER), id.removePrefix(Alarm.PHOTO_PREFIX)).takeIf { it.exists() }
    }

    suspend fun load(context: Context, id: String): ImageBitmap? = withContext(Dispatchers.IO) {
        runCatching { file(context, id)?.let { BitmapFactory.decodeFile(it.absolutePath)?.asImageBitmap() } }.getOrNull()
    }

    /**
     * Copies a chosen picture into the app, the right way up and no larger than a
     * phone screen, so the original can be moved or deleted. Pictures that no
     * alarm uses any more are cleaned up.
     */
    suspend fun import(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val picture = decode(context, uri) ?: return@runCatching null
            val folder = File(context.filesDir, FOLDER).apply { mkdirs() }
            val used = AlarmStore.all().mapNotNull { it.photo?.removePrefix(Alarm.PHOTO_PREFIX) }.toSet() +
                setOfNotNull(AlarmStore.template()?.photo?.removePrefix(Alarm.PHOTO_PREFIX))
            folder.listFiles()?.filter { it.name !in used }?.forEach { it.delete() }
            val name = "w${System.currentTimeMillis()}.jpg"
            File(folder, name).outputStream().use { picture.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            Alarm.PHOTO_PREFIX + name
        }.onFailure { Log.w("ArisePhotos", "Could not copy the picture", it) }.getOrNull()
    }

    private fun decode(context: Context, uri: Uri): Bitmap? {
        val resolver = context.contentResolver
        if (Build.VERSION.SDK_INT >= 28) {
            // Turns the picture upright by itself.
            return ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val longest = maxOf(info.size.width, info.size.height)
                if (longest > LONG_SIDE) {
                    val k = LONG_SIDE.toFloat() / longest
                    decoder.setTargetSize(
                        (info.size.width * k).toInt().coerceAtLeast(1), (info.size.height * k).toInt().coerceAtLeast(1)
                    )
                }
            }
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > LONG_SIDE) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    }
}
