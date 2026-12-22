package com.amrit.jaago.ui.kit

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.amrit.jaago.R

/**
 * One rounded variable typeface. The optical size axis is set twice: a sturdier
 * cut for small text and a finer one for headings.
 */
object Type {

    @OptIn(ExperimentalTextApi::class)
    private fun cut(opticalSize: Float) = FontFamily(
        (400..700 step 20).map { w ->
            Font(
                R.font.arise_text,
                FontWeight(w),
                FontStyle.Normal,
                FontLoadingStrategy.Blocking,
                FontVariation.Settings(FontVariation.weight(w), FontVariation.Setting("opsz", opticalSize))
            )
        }
    )

    val Text: FontFamily = cut(15f)
    val Heading: FontFamily = cut(30f)

    /** The verse on the ringing screen. Its marks stand high, so the line has to be tall. */
    val Sanskrit = TextStyle(
        fontFamily = FontFamily(Font(R.font.arise_sanskrit)),
        fontSize = 27.sp,
        lineHeight = 38.sp,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
    )

    fun of(
        size: Double,
        weight: Int = 500,
        line: Double = 1.3,
        track: Double = if (size >= 20) -0.025 else -0.005,
        color: Color = Color.Unspecified,
        align: TextAlign? = null
    ): TextStyle = TextStyle(
        color = color,
        fontFamily = if (size >= 20) Heading else Text,
        fontWeight = FontWeight((weight / 20 * 20).coerceIn(400, 700)),
        fontSize = size.sp,
        lineHeight = (size * line).sp,
        letterSpacing = track.em,
        textAlign = align ?: TextAlign.Unspecified,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
        // Headings that need two lines share the words out evenly.
        lineBreak = if (size >= 20) LineBreak.Heading else LineBreak.Simple
    )

    val Title = of(30.0, 660, 1.08, -.03)
    val Header = of(24.0, 640, 1.15)
    val Big = of(27.0, 620, 1.12)
    val Section = of(19.0, 660, 1.2, -.02)
    val Row = of(16.0, 600, 1.2, -.01)
    val Body = of(15.0, 480, 1.36)
    val Small = of(13.5, 480, 1.28)
    val Note = of(14.5, 500, 1.3)
    val Label = of(13.0, 540, 1.2)
    val Button = of(18.0, 680, 1.2, -.01)
}
