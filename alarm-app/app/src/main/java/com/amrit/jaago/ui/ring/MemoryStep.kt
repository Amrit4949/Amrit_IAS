package com.amrit.jaago.ui.ring

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.delay

/** Where one round of the memory mission stands. */
internal enum class Recall { WATCH, REPEAT, RIGHT, WRONG }

/** Misses after which the pattern gets one tile smaller. It should wake you, not beat you. */
private const val MERCY = 3

/** Some tiles light up together and go dark again. Tap the same ones, in any order. */
@Composable
internal fun MemoryStep(
    spec: ChallengeSpec.Memory,
    loud: Boolean,
    onTouch: () -> Unit,
    onTop: (Float) -> Unit,
    onSolved: () -> Unit
) {
    val page = LocalPage.current
    val view = LocalView.current
    val luck = LocalLuck.current
    val still = LocalStill.current
    val unit = LocalDensity.current.density
    val side = spec.level.side
    val pretend = LocalPretend.current.recall
    var round by remember { mutableIntStateOf(0) }
    var turn by remember { mutableIntStateOf(0) }
    var misses by remember { mutableIntStateOf(0) }
    val lit = remember(turn) {
        val tiles = (spec.level.tiles + minOf(round, 2) - misses / MERCY).coerceAtLeast(2)
        (0 until side * side).shuffled(luck).take(tiles).toSet()
    }
    var found by remember(turn) { mutableStateOf(if (pretend == null || pretend == Recall.WATCH) emptySet() else lit.take(lit.size / 2).toSet()) }
    var wrong by remember(turn) { mutableStateOf(if (pretend == Recall.WRONG) (0 until side * side).first { it !in lit } else null) }
    var mood by remember(turn) { mutableStateOf(pretend ?: Recall.WATCH) }

    LaunchedEffect(turn, mood) {
        if (still) return@LaunchedEffect
        when (mood) {
            Recall.WATCH -> { delay(700L + 1500L + 280L * lit.size); mood = Recall.REPEAT }
            Recall.REPEAT -> Unit
            Recall.RIGHT -> {
                Buzz.yes(view)
                delay(700)
                if (round + 1 >= spec.count) onSolved() else { round++; turn++ }
            }
            Recall.WRONG -> { Buzz.no(view); misses++; delay(2000); turn++ }
        }
    }

    val board = minOf(320.dp, page.height * .4f)
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(bottom = page.bottom + 6.dp + board)
                .onSizeChanged { onTop(page.height.value - (page.bottom.value + 6f + board.value) - it.height / unit) }
        ) {
            StepHead(
                left = when {
                    loud -> "Loud again. Go on and it gets quieter"
                    spec.count == 1 -> "One round"
                    else -> "Round ${round + 1} of ${spec.count}"
                },
                right = spec.level.title, alert = loud
            )
            Spacer(Modifier.height(9.dp))
            Text(
                when (mood) {
                    Recall.WATCH -> "Look closely"
                    Recall.REPEAT -> (lit.size - found.size).let { if (it == lit.size) "Now tap those $it tiles" else if (it == 1) "One more" else "$it more" }
                    Recall.RIGHT -> "Right"
                    Recall.WRONG -> "Not that one. Look again"
                },
                Modifier.padding(horizontal = 24.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = Type.of(26.0, 650, 1.2), color = if (mood == Recall.WRONG) Hue.Rose else if (mood == Recall.RIGHT) Hue.Leaf else Hue.Snow
            )
            Spacer(Modifier.height(16.dp))
        }
        Column(
            Modifier.align(Alignment.BottomCenter).padding(bottom = page.bottom + 6.dp).size(board),
            verticalArrangement = Arrangement.spacedBy(gap(side))
        ) {
            repeat(side) { row ->
                Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(gap(side))) {
                    repeat(side) { col ->
                        val i = row * side + col
                        val shows = when (mood) {
                            Recall.WATCH -> i in lit
                            Recall.WRONG -> i in lit
                            else -> i in found
                        }
                        Tile(
                            Modifier.weight(1f).fillMaxHeight(), i, shows, i == wrong,
                            glad = mood == Recall.RIGHT, faint = mood == Recall.WRONG && i !in found,
                            enabled = mood == Recall.REPEAT && i !in found, round = tileRound(side)
                        ) {
                            onTouch()
                            if (i in lit) {
                                found = found + i
                                if (found.size == lit.size) mood = Recall.RIGHT
                            } else {
                                wrong = i
                                mood = Recall.WRONG
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun gap(side: Int): Dp = if (side >= 5) 8.dp else 10.dp

private fun tileRound(side: Int): Dp = when (side) { 3 -> 26.dp; 4 -> 21.dp; else -> 17.dp }

@Composable
private fun Tile(
    modifier: Modifier, place: Int, lit: Boolean, wrong: Boolean, glad: Boolean, faint: Boolean, enabled: Boolean, round: Dp, onTap: () -> Unit
) {
    val colour by animateColorAsState(
        when {
            wrong -> Hue.Rose
            lit && glad -> Hue.Leaf
            lit && faint -> Hue.Sun.copy(alpha = .5f)
            lit -> Hue.Sun
            else -> Color(0xFF1B3644)
        }, tween(170), label = "tile"
    )
    // A lit tile stands out of the board a little.
    val size by animateFloatAsState(if (lit || wrong) 1f else .955f, spring(.5f, 500f), label = "size")
    Box(
        modifier.graphicsLayer { scaleX = size; scaleY = size }
            .semantics { contentDescription = "Tile ${place + 1}"; selected = lit }
            .then(if (enabled) Modifier.tap("Tap", dip = .92f, onClick = onTap) else Modifier)
            .background(colour, RoundedCornerShape(round))
    )
}
