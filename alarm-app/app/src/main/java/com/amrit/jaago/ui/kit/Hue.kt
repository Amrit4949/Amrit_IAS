package com.amrit.jaago.ui.kit

import androidx.compose.ui.graphics.Color

/** Every colour in the app, named by what it is for. */
object Hue {
    // Text and icons
    val Snow = Color(0xFFF7F1E6)
    val Snow70 = Snow.copy(alpha = .72f)
    val Snow50 = Snow.copy(alpha = .56f)
    val Snow30 = Snow.copy(alpha = .32f)
    val Snow20 = Snow.copy(alpha = .18f)
    /** Text on cream, and header text under a bright sky. */
    val Ink = Color(0xFF10212A)
    val Daylight = Color(0xFF0F3044)

    // The accent: the sun
    val Sun = Color(0xFFFFC062)
    val OnSun = Color(0xFF2A1803)
    val SunSoft = Color(0xFFFFD08A)
    val Dawn = Color(0xFFEF866B)

    // States
    val Leaf = Color(0xFFA5D6AE)
    val OnLeaf = Color(0xFF0B2A17)
    val Rose = Color(0xFFFF9477)
    val OnRose = Color(0xFF33110A)

    // Land, from the ground up
    val Ground = Color(0xFF0A1820)
    val Low = Color(0xFF0F222B)
    val Sheet = Color(0xFF12262F)
    val Key = Color(0xFF152C37)
    val Circle = Color(0xFF17313C)
    val Bar = Color(0xFF1A313C)
    val Raised = Color(0xFF1F3A46)
    val High = Color(0xFF27434F)
    val DayOff = Color(0xFF142A34)
    val Track = Color(0xFF1B323D)
}
