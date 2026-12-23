package com.amrit.jaago

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import com.amrit.jaago.body.Push
import com.amrit.jaago.body.Senses
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

/** A room and a hand for the phone to feel. The test sets the light and moves the hand. */
class Feel : Senses {
    override var hasLight = true
    override var hasMotion = true
    val room = MutableStateFlow(3f)
    val hand = MutableSharedFlow<Push>(extraBufferCapacity = 50_000)

    override fun light(): Flow<Float> = room
    override fun motion(): Flow<Push> = hand
}

/** What the camera looks at in the pictures: 900 by 900, drawn by hand. */
object Views {

    private fun draw(work: Canvas.(Paint) -> Unit): Bitmap = Bitmap.createBitmap(900, 900, Bitmap.Config.ARGB_8888).also {
        Canvas(it).work(Paint(Paint.ANTI_ALIAS_FLAG))
    }

    private fun Paint.fade(y0: Float, y1: Float, vararg colours: Long): Paint = apply {
        shader = LinearGradient(0f, y0, 0f, y1, colours.map { it.toInt() }.toIntArray(), null, Shader.TileMode.CLAMP)
    }

    private fun Paint.plain(colour: Long): Paint = apply { shader = null; color = colour.toInt() }

    /** A washbasin below a mirror. */
    fun basin(): Bitmap = draw { p ->
        drawRect(0f, 0f, 900f, 900f, p.fade(0f, 900f, 0xFFB9C7C4, 0xFF8EA19F))
        p.plain(0xFFA9BAB7)
        for (i in 0..9) { drawRect(0f, i * 100f, 900f, i * 100f + 4, p); drawRect(i * 100f, 0f, i * 100f + 4, 900f, p) }
        drawRoundRect(230f, 60f, 670f, 470f, 40f, 40f, p.plain(0xFF5B4632))
        drawRoundRect(256f, 86f, 644f, 444f, 26f, 26f, p.fade(86f, 444f, 0xFFDDE8EA, 0xFF9FB6BC))
        p.plain(0x66FFFFFF)
        drawPath(Path().apply { moveTo(300f, 444f); lineTo(470f, 86f); lineTo(540f, 86f); lineTo(370f, 444f); close() }, p)
        drawRect(120f, 520f, 780f, 548f, p.plain(0xFF6E5842))
        // Soap, two brushes in a glass
        drawRoundRect(170f, 448f, 236f, 520f, 14f, 14f, p.plain(0xFFE07A5F))
        drawRoundRect(690f, 430f, 756f, 520f, 10f, 10f, p.plain(0xFFCFE3E8))
        drawRoundRect(702f, 350f, 716f, 500f, 6f, 6f, p.plain(0xFF3D8361))
        drawRoundRect(728f, 336f, 742f, 500f, 6f, 6f, p.plain(0xFFD9A441))
        drawRoundRect(150f, 640f, 750f, 800f, 80f, 80f, p.fade(640f, 800f, 0xFFFFFFFF, 0xFFD3DBDB))
        drawOval(210f, 610f, 690f, 700f, p.plain(0xFFE9EFEF))
        drawOval(250f, 628f, 650f, 690f, p.fade(628f, 690f, 0xFF93A5A6, 0xFFC4D0D0))
        drawRoundRect(432f, 560f, 468f, 640f, 12f, 12f, p.plain(0xFF79878B))
        drawRoundRect(400f, 556f, 500f, 584f, 14f, 14f, p.plain(0xFF8F9DA1))
        drawRoundRect(380f, 800f, 520f, 900f, 10f, 10f, p.fade(800f, 900f, 0xFFD3DBDB, 0xFFA9B5B5))
    }

    /** A cup and a book on a table; the cup stands from .33, .38 to .70, .78. */
    fun table(): Bitmap = draw { p ->
        drawRect(0f, 0f, 900f, 420f, p.fade(0f, 420f, 0xFF7C8D86, 0xFF5E6E69))
        drawRect(0f, 420f, 900f, 900f, p.fade(420f, 900f, 0xFFB07F4F, 0xFF7E5431))
        p.plain(0x33000000)
        for (i in 0..7) drawRect(0f, 470f + i * 58, 900f, 473f + i * 58, p)
        drawRoundRect(40f, 560f, 330f, 640f, 10f, 10f, p.plain(0xFF27566B))
        drawRoundRect(52f, 612f, 322f, 632f, 4f, 4f, p.plain(0xFFF1E9D8))
        drawOval(300f, 660f, 640f, 730f, p.plain(0x55000000))
        p.plain(0xFFF4EFE6)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 30f
        drawOval(520f, 430f, 630f, 580f, p)
        p.style = Paint.Style.FILL
        drawPath(Path().apply { moveTo(310f, 370f); lineTo(566f, 370f); lineTo(530f, 690f); lineTo(346f, 690f); close() }, p.fade(370f, 690f, 0xFFFBF7EF, 0xFFD2C8B6))
        drawOval(310f, 340f, 566f, 402f, p.plain(0xFFFFFFFF))
        drawOval(330f, 352f, 546f, 394f, p.plain(0xFF5A3622))
    }
}
