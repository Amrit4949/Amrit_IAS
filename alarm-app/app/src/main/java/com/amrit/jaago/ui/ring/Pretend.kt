package com.amrit.jaago.ui.ring

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.amrit.jaago.vision.Sight

/** Puts a mission into the state that a picture wants to show, without anybody doing it. */
@Immutable
internal class Pretend(
    /** How far the sun has been pulled up. */
    val pull: Float = 0f,
    /** What has been typed, as an answer or into the paragraph. */
    val typed: String? = null,
    val passage: String? = null,
    val recall: Recall? = null,
    /** The answer tapped in the quiz, 0 being the right one. */
    val pick: Int? = null,
    val targets: List<String> = emptyList(),
    /** How near the photo spot is. */
    val near: Float = 0f,
    /** What the camera sees, and whether that settles it. */
    val sight: Sight? = null,
    val found: Boolean = false
)

internal val LocalPretend = staticCompositionLocalOf { Pretend() }
