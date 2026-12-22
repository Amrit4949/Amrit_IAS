package com.amrit.jaago.ui.ring

import android.content.Context
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.amrit.jaago.alarm.Ringing
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.TypingDifficulty
import kotlin.random.Random

/** Where the questions and paragraphs come from. Pictures and tests load the dice. */
val LocalLuck = staticCompositionLocalOf<Random> { Random.Default }

enum class Phase {
    /** The sun waits to be pulled up. */
    LANDING,
    MISSIONS,
    /** Quiet at last. */
    MORNING,
    SNOOZED,
    /** The ten-second test has run out. */
    TESTED
}

/**
 * One ring, from the first noise to silence. It belongs to the process and not to
 * the screen, so a screen that has to be rebuilt goes on where it was.
 */
@Stable
class RingSession(val ringing: Ringing, missions: List<ChallengeSpec>, val photo: String?) {

    val alarm get() = ringing.alarm
    val missions = mutableStateListOf<ChallengeSpec>().apply { addAll(missions) }

    var phase by mutableStateOf(Phase.LANDING)

    /** How many missions are done; also the place of the current one. */
    var step by mutableIntStateOf(0)
        private set

    /** Seconds spent so far looking for a code. */
    var searched by mutableIntStateOf(0)

    val mission: ChallengeSpec? get() = missions.getOrNull(step)

    /** Marks the current mission as done. True when it was the last one. */
    fun next(): Boolean {
        step++
        searched = 0
        return step >= missions.size
    }

    /** The code is lost: something harder than finding it takes its place. */
    fun replaceCode() {
        if (mission !is ChallengeSpec.Barcode) return
        missions.removeAt(step)
        missions.addAll(step, listOf(ChallengeSpec.Maths(MathDifficulty.HARD, 5), ChallengeSpec.Typing(TypingDifficulty.VERY_HARD, 1)))
    }

    /** No keyboard on this phone wants to open. */
    fun replaceTyping() {
        if (mission !is ChallengeSpec.Typing) return
        missions[step] = ChallengeSpec.Maths(MathDifficulty.HARD, 4)
    }

    companion object {
        private var last: RingSession? = null

        fun of(context: Context, ringing: Ringing): RingSession {
            last?.takeIf { it.ringing.since == ringing.since && it.alarm.id == ringing.alarm.id }?.let { return it }
            // Before the first unlock after a restart the camera library and the
            // user's picture are out of reach.
            val unlocked = AlarmStore.isUnlocked(context)
            val missions = if (unlocked) ringing.missions else ringing.missions.map {
                if (it is ChallengeSpec.Barcode) ChallengeSpec.Maths(MathDifficulty.HARD, 3) else it
            }
            return RingSession(ringing, missions, if (unlocked) ringing.alarm.photo else null).also { last = it }
        }
    }
}
