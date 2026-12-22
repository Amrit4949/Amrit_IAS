package com.amrit.jaago.ui.scene

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The painted layers, shared by every window of the app and loaded only when a
 * light is about to be seen.
 */
internal object Paintings {

    private val skies = mutableStateMapOf<Int, ImageBitmap>()
    private val lands = mutableStateMapOf<Int, ImageBitmap>()

    fun sky(phase: Int): ImageBitmap? = skies[phase]
    fun land(phase: Int): ImageBitmap? = lands[phase]

    /** For the very first frame, so the app never opens on an empty sky. */
    fun loadNow(context: Context, phase: Int) {
        if (skies[phase] == null) skies[phase] = decode(context, PHASES[phase].sky)
        if (lands[phase] == null) lands[phase] = decode(context, PHASES[phase].land)
    }

    suspend fun load(context: Context, phase: Int) {
        if (skies[phase] == null) {
            val image = withContext(Dispatchers.Default) { decode(context, PHASES[phase].sky) }
            skies[phase] = image
        }
        if (lands[phase] == null) {
            val image = withContext(Dispatchers.Default) { decode(context, PHASES[phase].land) }
            lands[phase] = image
        }
    }

    /** Lets go of the lights that are not needed now. */
    fun keepOnly(phases: Set<Int>) {
        lands.keys.toList().filter { it !in phases }.forEach { lands.remove(it) }
    }

    private fun decode(context: Context, id: Int): ImageBitmap {
        val options = BitmapFactory.Options().apply { inScaled = false }
        val bitmap = BitmapFactory.decodeResource(context.resources, id, options)
        bitmap.prepareToDraw()
        return bitmap.asImageBitmap()
    }
}
