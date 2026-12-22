package com.amrit.jaago.ui.kit

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow

/** One line of a heading. A long name makes it smaller instead of pushing it into a second line. */
@Composable
fun OneLine(text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier) {
        val wide = remember(text, style, LocalDensity.current) {
            measurer.measure(text, style, maxLines = 1, softWrap = false).size.width
        }
        val k = if (wide > 0) ((constraints.maxWidth - 1f) / wide).coerceIn(.62f, 1f) else 1f
        Text(text, style = style.copy(fontSize = style.fontSize * k), color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
