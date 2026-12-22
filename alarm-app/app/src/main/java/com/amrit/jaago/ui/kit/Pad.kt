package com.amrit.jaago.ui.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R

/** Large keys that can be hit half asleep. Hold the back key to clear everything. */
@Composable
fun NumberPad(
    modifier: Modifier = Modifier,
    height: Dp = 248.dp,
    enabled: Boolean = true,
    canFinish: Boolean = true,
    onDigit: (Char) -> Unit,
    onBack: () -> Unit,
    onClear: () -> Unit,
    onDone: () -> Unit
) {
    Column(modifier.fillMaxWidth().height(height), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("123", "456", "789").forEach { row ->
            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { c ->
                    PadKey(Modifier.weight(1f), c.toString(), enabled, onClick = { onDigit(c) }) {
                        Text(c.toString(), style = Type.of(30.0, 600, 1.1), color = Hue.Snow)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PadKey(Modifier.weight(1f), "Delete", enabled, back = Hue.Low, onLong = onClear, onClick = onBack) {
                Sym(R.drawable.ic_backspace, 26.dp, Hue.Snow70, "Delete")
            }
            PadKey(Modifier.weight(1f), "0", enabled, onClick = { onDigit('0') }) {
                Text("0", style = Type.of(30.0, 600, 1.1), color = Hue.Snow)
            }
            PadKey(Modifier.weight(1f), "Done", enabled && canFinish, back = Hue.Sun, onClick = onDone) {
                Sym(R.drawable.ic_check, 30.dp, Hue.OnSun, "Done")
            }
        }
    }
}

@Composable
private fun PadKey(
    modifier: Modifier,
    label: String,
    enabled: Boolean,
    back: androidx.compose.ui.graphics.Color = Hue.Key,
    onLong: (() -> Unit)? = null,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier.fillMaxHeight()
            .tap(label, enabled = enabled, dip = .94f, onLongLabel = if (onLong != null) "Clear" else null, onLong = onLong, onClick = onClick)
            .background(back, RoundedCornerShape(22.dp)),
        contentAlignment = Alignment.Center
    ) { content() }
}
