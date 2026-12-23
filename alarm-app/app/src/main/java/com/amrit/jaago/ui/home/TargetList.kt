package com.amrit.jaago.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.DayTargets
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap

/** What was written down this morning. A tap ticks it off, another one takes that back. */
@Composable
fun TargetList(targets: DayTargets, modifier: Modifier = Modifier, height: Dp = 46.dp) {
    val view = LocalView.current
    Column(modifier) {
        targets.list.forEachIndexed { i, target ->
            val mark by animateColorAsState(if (target.done) Hue.Leaf else Hue.Snow50, label = "mark")
            Row(
                Modifier.fillMaxWidth().height(height)
                    .semantics { stateDescription = if (target.done) "Done" else "Not done yet" }
                    .tap(if (target.done) "Take the tick back" else "Tick it off", Role.Checkbox, dip = .985f) {
                        if (!target.done) Buzz.yes(view)
                        AlarmStore.targets.value?.let { AlarmStore.setTargets(it.turn(i)) }
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Sym(if (target.done) R.drawable.ic_check_circle_fill else R.drawable.ic_radio_button_unchecked, 25.dp, mark)
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        target.text,
                        style = Type.of(17.0, 580, 1.25).copy(textDecoration = if (target.done) TextDecoration.LineThrough else null),
                        color = if (target.done) Hue.Snow50 else Hue.Snow, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    val detail = buildString {
                        if (target.minutes > 0) append(target.timeText())
                        if (target.slot.isNotEmpty()) {
                            if (isNotEmpty()) append(" \u00b7 ")
                            append(target.slot)
                        }
                    }
                    if (detail.isNotEmpty()) Text(detail, style = Type.Small, color = Hue.Snow50, maxLines = 1)
                }
            }
        }
    }
}
