package com.amrit.jaago.ui.scene

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal object Paintings {

    private var loadedDawn: Dawn? = null
    private val skies = mutableStateMapOf<Int, ImageBitmap>()
    private val lands = mutableStateMapOf<Int, ImageBitmap>()

    fun sky(phase: Int): ImageBitmap? = skies[phase]
    fun land(phase: Int): ImageBitmap? = lands[phase]

    fun loadNow(context: Context, phase: Int) {
        ensureDawn()
        if (skies[phase] == null) skies[phase] = decode(context, PHASES[phase].sky)
        if (lands[phase] == null) lands[phase] = decode(context, PHASES[phase].land)
    }

    suspend fun load(context: Context, phase: Int) {
        ensureDawn()
        if (skies[phase] == null) {
            val image = withContext(Dispatchers.Default) { decode(context, PHASES[phase].sky) }
            skies[phase] = image
        }
        if (lands[phase] == null) {
            val image = withContext(Dispatchers.Default) { decode(context, PHASES[phase].land) }
            lands[phase] = image
        }
    }

    private fun ensureDawn() {
        val current = activeDawn
        if (loadedDawn != current) {
            skies.clear()
            lands.clear()
            loadedDawn = current
        }
    }

    private fun decode(context: Context, id: Int): ImageBitmap {
        val options = BitmapFactory.Options().apply { inScaled = false }
        val bitmap = BitmapFactory.decodeResource(context.resources, id, options)
        bitmap.prepareToDraw()
        return bitmap.asImageBitmap()
    }
}
