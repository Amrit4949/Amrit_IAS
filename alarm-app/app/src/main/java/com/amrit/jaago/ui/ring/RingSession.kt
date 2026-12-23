package com.amrit.jaago.ui.ring

import android.content.Context
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.amrit.jaago.alarm.Ringing
import com.amrit.jaago.body.PhoneSenses
import com.amrit.jaago.body.Senses
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.Item
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.TypingDifficulty
import com.amrit.jaago.ui.scan.Spots
import kotlin.random.Random

/** Where the questions and paragraphs come from. Pictures and tests load the dice. */
val LocalLuck = staticCompositionLocalOf<Random> { Random.Default }

enum class Phase {
    /** The sun waits to be pulled up. */
    LANDING,
    MISSIONS,
    /** Quiet at last. */
    MORNING,
    /** Five minutes after Good morning: "Still up?" with a countdown. */
    STILL_UP,
    SNOOZED,
    /** The ten-second test has run out. */
    TESTED
}

/**
 * How far one mission has got. Every mission begins with a new one, so the screen of
 * the last one stays as it was while it leaves.
 */
@Stable
class Doing {

    /** Seconds spent so far looking for a code, a place or a thing. */
    var searched by mutableIntStateOf(0)

    /** Steps, shakes or squats felt, or things found. */
    var counted by mutableIntStateOf(0)

    /** How much of it is done, from 0 to 1. The sky grows brighter with it. */
    var progress by mutableFloatStateOf(0f)

    /** The things that have to be found; [counted] of them have been. */
    var things by mutableStateOf<List<Item>>(emptyList())
        private set
    private val refused = HashSet<Item>()

    /** Chooses what has to be found, once for this mission. */
    fun nameThings(spec: ChallengeSpec.FindIt, luck: Random) {
        if (things.isEmpty()) things = spec.items.shuffled(luck).take(spec.count)
    }

    private fun others(spec: ChallengeSpec.FindIt) = spec.items.filter { it !in things && it !in refused }

    fun canNameAnother(spec: ChallengeSpec.FindIt): Boolean = others(spec).isNotEmpty()

    /** The thing asked for now is not at home, or stands somewhere out of reach. */
    fun nameAnother(spec: ChallengeSpec.FindIt, luck: Random) {
        val now = things.getOrNull(counted) ?: return
        val next = others(spec).randomOrNull(luck) ?: return
        refused += now
        things = things.map { if (it == now) next else it }
    }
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

    /** How far the current mission has got. */
    var doing by mutableStateOf(Doing())
        private set

    /** How bright the room is, and the darkest it has been since the alarm began. */
    var lux by mutableStateOf<Float?>(null)
        private set
    var darkest by mutableFloatStateOf(Float.MAX_VALUE)
        private set

    val mission: ChallengeSpec? get() = missions.getOrNull(step)

    fun seeLight(now: Float) {
        lux = now
        if (now < darkest) darkest = now
    }

    /** Marks the current mission as done. True when it was the last one. */
    fun next(): Boolean {
        step++
        doing = Doing()
        return step >= missions.size
    }

    /** This one cannot be done here and now. Something else takes its place. */
    fun swap(vararg instead: ChallengeSpec) {
        if (mission == null) return
        missions.removeAt(step)
        missions.addAll(step, instead.toList())
        doing = Doing()
    }

    /** What stands in for something that is lost: harder than looking for it. */
    fun giveUpLooking() = swap(ChallengeSpec.Maths(MathDifficulty.HARD, 5), ChallengeSpec.Typing(TypingDifficulty.VERY_HARD, 1))

    /** What stands in for the light switch: something else that gets you out of bed. */
    fun moveInstead(senses: Senses): ChallengeSpec =
        if (senses.hasMotion) ChallengeSpec.Squats(20) else ChallengeSpec.Maths(MathDifficulty.HARD, 5)

    companion object {
        private var last: RingSession? = null

        fun of(context: Context, ringing: Ringing, senses: Senses = PhoneSenses(context)): RingSession {
            last?.takeIf { it.ringing.since == ringing.since && it.alarm.id == ringing.alarm.id }?.let { return it }
            val unlocked = AlarmStore.isUnlocked(context)
            val missions = ringing.missions.map { possible(context, it, unlocked, senses) }
            return RingSession(ringing, missions, if (unlocked) ringing.alarm.photo else null).also { last = it }
        }

        /** One mission on its own, to try it out in the evening. Nothing rings. */
        fun rehearse(context: Context, alarm: Alarm, spec: ChallengeSpec, senses: Senses): RingSession =
            RingSession(Ringing(alarm, 0L, listOf(spec), 0), listOf(possible(context, spec, true, senses)), alarm.photo)
                .apply { phase = Phase.MISSIONS }

        /**
         * The mission itself, or what takes its place when this phone cannot do it now.
         * Before the first unlock after a restart the camera library and the user's
         * pictures are out of reach.
         */
        internal fun possible(context: Context, c: ChallengeSpec, unlocked: Boolean, senses: Senses): ChallengeSpec {
            val sums = ChallengeSpec.Maths(MathDifficulty.HARD, 3)
            return when {
                c.usesCamera && !unlocked -> sums
                c is ChallengeSpec.PhotoSpot && Spots.file(context, c.picture) == null -> sums
                c.usesMotion && !senses.hasMotion -> sums
                c is ChallengeSpec.Light && !senses.hasLight -> if (senses.hasMotion) ChallengeSpec.Squats(20) else sums
                else -> c
            }
        }
    }
}
