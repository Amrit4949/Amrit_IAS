package com.amrit.jaago.ui.edit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.Numerals

enum class Kind(val label: String) { MATHS("Maths"), TYPE("Type it out"), BARCODE("Barcode") }

/** A mission as a small poster. [places] are its turns in the morning, first is 1. */
@Composable
fun MissionTile(kind: Kind, places: List<Int>, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val context = LocalContext.current
    val measurer = rememberTextMeasurer()
    val numerals = remember { Numerals(context.applicationContext) }
    Column(modifier.tap("Add ${kind.label}", onClick = onClick)) {
        Box(Modifier.fillMaxWidth().height(92.dp)) {
            Canvas(Modifier.fillMaxSize().clip(RoundedCornerShape(22.dp))) {
                // The art is drawn on a card of 104 by 92 and fills the tile.
                val k = maxOf(size.width / 104f, size.height / 92f)
                val x0 = (size.width - 104 * k) / 2
                when (kind) {
                    Kind.MATHS -> {
                        drawRect(Color(0xFF253A73))
                        drawIntoCanvas {
                            numerals.draw(
                                it.nativeCanvas, "7×8", x0 + 9 * k, 62 * k, 45 * k, 86 * k, 700, null,
                                color = 0xFFFFD79A.toInt()
                            )
                        }
                    }
                    Kind.TYPE -> typeArt(measurer, x0, k)
                    Kind.BARCODE -> barcodeArt(measurer, x0, k)
                }
            }
            if (places.isNotEmpty()) Box(
                Modifier.align(Alignment.TopEnd).padding(6.dp).height(25.dp).widthIn(min = 25.dp)
                    .background(Hue.Ground, RoundedCornerShape(12.5.dp)).border(2.dp, Hue.Snow, RoundedCornerShape(12.5.dp))
                    .padding(horizontal = 7.dp).semantics { contentDescription = "Mission " + places.joinToString(" and ") },
                contentAlignment = Alignment.Center
            ) {
                Text(places.joinToString(", "), style = Type.of(13.5, 700, 1.0, align = TextAlign.Center), color = Hue.Snow, maxLines = 1)
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(kind.label, Modifier.padding(start = 1.dp), style = Type.of(13.5, 600, 1.2), color = Hue.Snow)
    }
}

private fun DrawScope.words(m: TextMeasurer, text: String, x: Float, baseline: Float, size: Double, weight: Int, color: Color, k: Float) {
    // Units of the card, whatever the tile's real size and the phone's text size are.
    val laid = m.measure(text, Type.of(size * k / density / fontScale, weight, 1.2, 0.0))
    drawText(laid, color, Offset(x, baseline * k - laid.firstBaseline))
}

private fun DrawScope.typeArt(m: TextMeasurer, x0: Float, k: Float) {
    val ink = Color(0xFF14252E)
    val faint = Color(0xFFB9AF9B)
    drawRect(Color(0xFFF9F3E6))
    words(m, "WE, THE", x0 + 13 * k, 29f, 11.5, 700, ink, k)
    words(m, "PEOPLE OF", x0 + 13 * k, 45f, 11.5, 700, ink, k)
    words(m, "INDIA,", x0 + 13 * k, 61f, 11.5, 700, ink, k)
    words(m, "having", x0 + 54 * k, 61f, 11.5, 560, faint, k)
    words(m, "solemnly re", x0 + 13 * k, 77f, 11.5, 560, faint, k)
    drawRoundRect(Color(0xFFEF7B5B), Offset(x0 + 49.5f * k, 50 * k), Size(2.4f * k, 14 * k), CornerRadius(1.2f * k))
}

private val BARS = floatArrayOf(3f, 1.5f, 1.5f, 4f, 2f, 1.5f, 3f, 1.5f, 2f, 4.5f, 1.5f, 3f, 2f, 1.5f, 4f, 1.5f, 3f)

private fun DrawScope.barcodeArt(m: TextMeasurer, x0: Float, k: Float) {
    val ink = Color(0xFF14252E)
    drawRect(Color(0xFFF4ECDD))
    var x = 16f
    BARS.forEachIndexed { i, w ->
        drawRect(ink, Offset(x0 + x * k, 20 * k), Size(w * k, (if (i % 5 == 0) 51f else 45f) * k))
        x += w + if (i % 3 != 0) 1.7f else 2.6f
    }
    drawRect(Color(0xFFF0523D), Offset(x0, 34 * k), Size(104 * k, 20 * k), alpha = .13f)
    drawRoundRect(Color(0xFFF0523D), Offset(x0 + 6 * k, 42 * k), Size(92 * k, 3.2f * k), CornerRadius(1.6f * k))
    words(m, "8 901030 865275", x0 + 17 * k, 82f, 9.5, 560, ink, k)
}
