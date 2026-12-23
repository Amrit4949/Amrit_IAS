package com.amrit.jaago.ui.kit

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A panel that comes up from the bottom. It lives in the same window as the rest,
 * so it also works above the lock screen, and it keeps its content while it leaves.
 * Pull it down, tap beside it or go back to close it. What is longer than the phone
 * scrolls, but the buttons in the [foot] always stay in sight.
 */
@Composable
fun <T : Any> BoxScope.Sheet(
    target: T?,
    title: (T) -> String? = { null },
    sub: (T) -> String? = { null },
    onClose: () -> Unit,
    foot: (@Composable ColumnScope.(T) -> Unit)? = null,
    content: @Composable ColumnScope.(T) -> Unit
) {
    var shown by remember { mutableStateOf(target) }
    if (target != null) shown = target
    val still = LocalStill.current
    // 1 is fully below the edge of the screen, 0 is open.
    val away = remember { Animatable(if (target != null && still) 0f else 1f) }
    var tall by remember { mutableFloatStateOf(1f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(target != null) {
        when {
            still -> { away.snapTo(if (target != null) 0f else 1f); if (target == null) shown = null }
            target != null -> away.animateTo(0f, spring(.86f, 360f))
            else -> { away.animateTo(1f, tween(220)); shown = null }
        }
    }
    val item = shown ?: return
    BackHandler(enabled = target != null, onBack = onClose)
    val page = LocalPage.current

    Box(
        Modifier.fillMaxSize()
            .graphicsLayer { alpha = (1f - away.value).coerceIn(0f, 1f) }
            .background(Color(0xB8040B10))
            .clickable(remember { MutableInteractionSource() }, null, enabled = target != null, onClickLabel = "Close", onClick = onClose)
    )
    Column(
        Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            .imePadding()
            .onSizeChanged { tall = it.height.toFloat().coerceAtLeast(1f) }
            .graphicsLayer { translationY = away.value.coerceAtLeast(0f) * tall }
            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(Hue.Sheet)
            // Keeps taps on the panel from falling through and closing it. It is not a
            // button, or a screen reader would read the whole panel as one.
            .pointerInput(Unit) { detectTapGestures {} }
            .heightIn(max = page.height * .88f)
    ) {
        Column(
            Modifier.fillMaxWidth().draggable(
                state = rememberDraggableState { dy ->
                    scope.launch { away.snapTo((away.value + dy / tall).coerceIn(0f, 1f)) }
                },
                orientation = Orientation.Vertical,
                onDragStopped = { speed ->
                    if (away.value > .28f || speed > 1400f) onClose() else away.animateTo(0f, spring(.86f, 360f))
                }
            ).padding(start = 24.dp, end = 24.dp, top = 10.dp)
        ) {
            Box(Modifier.align(Alignment.CenterHorizontally).size(38.dp, 4.dp).background(Hue.Snow20, RoundedCornerShape(2.dp)))
            Spacer(Modifier.height(18.dp))
            title(item)?.let { Text(it, style = Type.of(24.0, 660, 1.15, -.028), color = Hue.Snow) }
            sub(item)?.let {
                Spacer(Modifier.height(5.dp))
                Text(it, style = Type.Body, color = Hue.Snow70)
            }
            if (title(item) != null) Spacer(Modifier.height(16.dp))
        }
        val roll = rememberScrollState()
        Column(
            Modifier.weight(1f, fill = false).fillMaxWidth().more(roll).verticalScroll(roll)
                .padding(start = 24.dp, end = 24.dp, bottom = if (foot == null) page.bottom + 4.dp else 0.dp)
        ) { content(item) }
        if (foot != null) {
            // Above the keyboard there is no edge of the phone to keep clear of.
            val typing = WindowInsets.ime.getBottom(LocalDensity.current) > 0
            Column(
                Modifier.fillMaxWidth().padding(
                    start = 24.dp, end = 24.dp,
                    top = if (typing) 12.dp else 20.dp, bottom = if (typing) 12.dp else page.bottom + 4.dp
                )
            ) { foot(item) }
        }
    }
}

/** Lets the lines fade at the upper and at the lower edge as long as there are more behind it. */
private fun Modifier.more(roll: ScrollState) = drawWithContent {
    drawContent()
    val high = 34.dp.toPx()
    val clear = Hue.Sheet.copy(alpha = 0f)
    fun fade(top: Float, hidden: Int, from: Color, to: Color) {
        if (hidden > 0) drawRect(
            Brush.verticalGradient(listOf(from, to), top, top + high),
            Offset(0f, top), Size(size.width, high), alpha = (hidden / high).coerceAtMost(1f)
        )
    }
    fade(0f, roll.value, Hue.Sheet, clear)
    fade(size.height - high, roll.maxValue - roll.value, clear, Hue.Sheet)
}

/** A short line that appears at the bottom and leaves by itself. */
class Notices {
    internal var current by mutableStateOf<Notice?>(null)
    internal class Notice(val text: String, val icon: Int?)

    fun show(text: String, icon: Int? = R.drawable.ic_check) {
        current = Notice(text, icon)
    }
}

val LocalNotices = compositionLocalOf { Notices() }

@Composable
fun BoxScope.NoticeHost(notices: Notices, bottom: androidx.compose.ui.unit.Dp) {
    val now = notices.current
    var shown by remember { mutableStateOf(now) }
    if (now != null) shown = now
    val here = remember { Animatable(0f) }
    LaunchedEffect(now) {
        if (now != null) {
            here.animateTo(1f, spring(.8f, 420f))
            delay(2600)
            here.animateTo(0f, tween(200))
            if (notices.current === now) notices.current = null
            shown = null
        }
    }
    val notice = shown ?: return
    Row(
        Modifier.align(Alignment.BottomCenter).padding(start = 20.dp, end = 20.dp, bottom = bottom)
            .graphicsLayer {
                alpha = here.value.coerceIn(0f, 1f)
                translationY = (1f - here.value) * 24.dp.toPx()
            }
            .background(Hue.Snow, RoundedCornerShape(24.dp)).padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        notice.icon?.let { Sym(it, 20.dp, Hue.Ink, modifier = Modifier.padding(end = 9.dp).size(20.dp)) }
        Text(notice.text, style = Type.of(15.0, 600, 1.25), color = Hue.Ink)
    }
}

/** For things drawn twice on purpose, so a screen reader says them once. */
fun Modifier.silent(): Modifier = clearAndSetSemantics { }
