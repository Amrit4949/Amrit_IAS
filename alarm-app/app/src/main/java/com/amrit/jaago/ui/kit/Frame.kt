package com.amrit.jaago.ui.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max

/** The screen in design units: 360 wide on every phone, taller on taller ones. */
@Immutable
data class Page(
    val width: Dp,
    val height: Dp,
    /** How far everything at the top moves down for a tall status bar or camera hole. */
    val top: Dp,
    /** The gap to keep under anything that stands at the bottom. */
    val bottom: Dp
)

val LocalPage = staticCompositionLocalOf { Page(360.dp, 800.dp, 0.dp, 24.dp) }

/**
 * The root of every window. The screens were drawn on a canvas 360 units wide, so
 * the density is chosen to make the phone exactly that wide. What was approved in
 * the pictures is then what appears on the phone, whatever its display size setting.
 */
@Composable
fun Frame(content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Hue.Ground)) {
        val heightPx = constraints.maxHeight.toFloat()
        // On a tablet or an unfolded phone the picture stands in the middle.
        val widthPx = minOf(constraints.maxWidth.toFloat(), heightPx * .5625f)
        val unit = (widthPx / 360f).coerceAtLeast(.1f)
        val fontScale = LocalConfiguration.current.fontScale.coerceIn(.9f, 1.15f)
        val density = Density(unit, fontScale)
        val status = with(density) { WindowInsets.statusBars.getTop(density).toDp() }
        val navigation = with(density) { WindowInsets.navigationBars.getBottom(density).toDp() }
        val page = Page(
            width = with(density) { widthPx.toDp() },
            height = with(density) { heightPx.toDp() },
            top = max(status - 36.dp, 0.dp),
            // A gesture bar sits in the gap that is there anyway. Three buttons need room.
            bottom = if (navigation > 26.dp) navigation + 12.dp else 24.dp
        )
        MaterialTheme(colorScheme = Scheme) {
            CompositionLocalProvider(
                LocalDensity provides density,
                LocalPage provides page,
                LocalContentColor provides Hue.Snow,
                LocalTextStyle provides Type.Body,
                LocalTextSelectionColors provides TextSelectionColors(Hue.Sun, Hue.Sun.copy(alpha = .3f))
            ) {
                Box(Modifier.align(Alignment.TopCenter).width(page.width).fillMaxHeight()) { content() }
            }
        }
    }
}

private val Scheme = darkColorScheme(
    primary = Hue.Sun,
    onPrimary = Hue.OnSun,
    background = Hue.Ground,
    onBackground = Hue.Snow,
    surface = Hue.Ground,
    onSurface = Hue.Snow,
    surfaceVariant = Hue.Bar,
    onSurfaceVariant = Hue.Snow70,
    error = Hue.Rose
)
