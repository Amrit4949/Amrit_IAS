package com.amrit.jaago.ui.kit

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role

/** Small knocks in the fingertip. They follow the phone's own touch-feedback switch. */
object Buzz {
    fun tap(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    fun tick(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    fun long(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }

    fun yes(view: View) {
        view.performHapticFeedback(if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.CONTEXT_CLICK)
    }

    fun no(view: View) {
        view.performHapticFeedback(if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS)
    }
}

/**
 * Something that can be pressed. It dips under the finger instead of flashing a
 * ripple. Put it before the background, so the background dips along.
 */
fun Modifier.tap(
    label: String? = null,
    role: Role? = Role.Button,
    enabled: Boolean = true,
    dip: Float = .965f,
    onLongLabel: String? = null,
    onLong: (() -> Unit)? = null,
    onClick: () -> Unit
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) dip else 1f, spring(.55f, 900f), label = "dip")
    val view = LocalView.current
    graphicsLayer {
        scaleX = scale
        scaleY = scale
        alpha = if (enabled) 1f else .42f
    }.combinedClickable(
        interactionSource = source,
        indication = null,
        enabled = enabled,
        onClickLabel = label,
        role = role,
        onLongClickLabel = onLongLabel,
        onLongClick = onLong?.let { act -> { Buzz.long(view); act() } },
        onClick = { Buzz.tap(view); onClick() }
    )
}
