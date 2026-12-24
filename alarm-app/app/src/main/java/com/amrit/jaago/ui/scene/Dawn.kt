package com.amrit.jaago.ui.scene

import androidx.compose.ui.graphics.Color
import com.amrit.jaago.R

/**
 * The six landscapes the app can show. Himalaya is always open;
 * the rest unlock every seven mornings in a row.
 */
enum class Dawn(
    val title: String,
    val subtitle: String,
    val morningsNeeded: Int,
    internal val phases: List<Phase>
) {
    HIMALAYA(
        "Himalaya",
        "Fold mountains, raised where two plates collide",
        0,
        listOf(
            Phase(R.drawable.him_sky_night, R.drawable.him_land_night, Color(0xFF07131A), Color(0xFFFFF7E4), Color(0xFFF3E5C8), Color(0xFF8F9EAB)),
            Phase(R.drawable.him_sky_first, R.drawable.him_land_first, Color(0xFF07131F), Color(0xFFFFF9EA), Color(0xFFFFE9C6), Color(0xFFF39A62)),
            Phase(R.drawable.him_sky_civil, R.drawable.him_land_civil, Color(0xFF0A1820), Color(0xFFFFFDF5), Color(0xFFFFF1DA), Color(0xFFFFC9A0)),
            Phase(R.drawable.him_sky_sunrise, R.drawable.him_land_sunrise, Color(0xFF0D1C23), Color(0xFF17324A), Color(0xFF2B3F56), Color(0xFF8B6B60)),
            Phase(R.drawable.him_sky_morning, R.drawable.him_land_morning, Color(0xFF0E2026), Color(0xFF0F3A55), Color(0xFF1B4C68), Color(0xFF7FA0AC)),
            Phase(R.drawable.him_sky_day, R.drawable.him_land_day, Color(0xFF0F2228), Color(0xFF0F3C5C), Color(0xFF1C5070), Color(0xFF86A9B6)),
            Phase(R.drawable.him_sky_dusk, R.drawable.him_land_dusk, Color(0xFF12131F), Color(0xFFFFF2E2), Color(0xFFFFD9C4), Color(0xFFC9828C))
        )
    ),
    KANYA(
        "Kanyakumari",
        "The southern tip of mainland India",
        7,
        listOf(
            Phase(R.drawable.kan_sky_night, R.drawable.kan_land_night, Color(0xFF06101A), Color(0xFFFFF7E4), Color(0xFFF3E5C8), Color(0xFF8898A6)),
            Phase(R.drawable.kan_sky_first, R.drawable.kan_land_first, Color(0xFF081520), Color(0xFFFFF9EA), Color(0xFFFFE6C0), Color(0xFFF09060)),
            Phase(R.drawable.kan_sky_civil, R.drawable.kan_land_civil, Color(0xFF0C1E28), Color(0xFFFFFDF5), Color(0xFFFFF0D6), Color(0xFFFFC494)),
            Phase(R.drawable.kan_sky_sunrise, R.drawable.kan_land_sunrise, Color(0xFF10242E), Color(0xFF16304A), Color(0xFF2A3E56), Color(0xFF8A6A5E)),
            Phase(R.drawable.kan_sky_morning, R.drawable.kan_land_morning, Color(0xFF102830), Color(0xFF0E3854), Color(0xFF1A4A66), Color(0xFF7E9EAA)),
            Phase(R.drawable.kan_sky_morning, R.drawable.kan_land_morning, Color(0xFF122A32), Color(0xFF0E3A5A), Color(0xFF1B4E6E), Color(0xFF84A6B4)),
            Phase(R.drawable.kan_sky_dusk, R.drawable.kan_land_dusk, Color(0xFF101420), Color(0xFFFFF0DE), Color(0xFFFFD6C0), Color(0xFFC67E8A))
        )
    ),
    THAR(
        "Thar",
        "The Great Indian Desert",
        14,
        listOf(
            Phase(R.drawable.thr_sky_night, R.drawable.thr_land_night, Color(0xFF0A0E18), Color(0xFFFFF6E0), Color(0xFFF0E2C4), Color(0xFF8A94A2)),
            Phase(R.drawable.thr_sky_first, R.drawable.thr_land_first, Color(0xFF10141E), Color(0xFFFFF8E6), Color(0xFFFFE4BC), Color(0xFFE88C5C)),
            Phase(R.drawable.thr_sky_civil, R.drawable.thr_land_civil, Color(0xFF141C22), Color(0xFFFFFCF0), Color(0xFFFFEED2), Color(0xFFFFBE90)),
            Phase(R.drawable.thr_sky_sunrise, R.drawable.thr_land_sunrise, Color(0xFF1A2228), Color(0xFF1A3048), Color(0xFF2E3E52), Color(0xFF8E6E5A)),
            Phase(R.drawable.thr_sky_morning, R.drawable.thr_land_morning, Color(0xFF1A2630), Color(0xFF123654), Color(0xFF1E4864), Color(0xFF809CA8)),
            Phase(R.drawable.thr_sky_day, R.drawable.thr_land_day, Color(0xFF1C2832), Color(0xFF12385A), Color(0xFF1E4C6C), Color(0xFF88A4B2)),
            Phase(R.drawable.thr_sky_dusk, R.drawable.thr_land_dusk, Color(0xFF14121E), Color(0xFFFFF0DC), Color(0xFFFFD4BC), Color(0xFFC47C88))
        )
    ),
    GHATS(
        "Western Ghats",
        "UNESCO World Heritage since 2012",
        21,
        listOf(
            Phase(R.drawable.gha_sky_night, R.drawable.gha_land_night, Color(0xFF061210), Color(0xFFF8F4E0), Color(0xFFE8E0C4), Color(0xFF7C9496)),
            Phase(R.drawable.gha_sky_first, R.drawable.gha_land_first, Color(0xFF081618), Color(0xFFFFF8E6), Color(0xFFFFE6C2), Color(0xFFE89462)),
            Phase(R.drawable.gha_sky_civil, R.drawable.gha_land_civil, Color(0xFF0C1E1C), Color(0xFFFFFCF2), Color(0xFFF8F0D8), Color(0xFFD0C4A0)),
            Phase(R.drawable.gha_sky_sunrise, R.drawable.gha_land_sunrise, Color(0xFF102420), Color(0xFF183248), Color(0xFF2C4050), Color(0xFF7A7060)),
            Phase(R.drawable.gha_sky_morning, R.drawable.gha_land_morning, Color(0xFF102824), Color(0xFF103852), Color(0xFF1C4A60), Color(0xFF6C9A8C)),
            Phase(R.drawable.gha_sky_day, R.drawable.gha_land_day, Color(0xFF122A26), Color(0xFF103A58), Color(0xFF1E4E66), Color(0xFF74A290)),
            Phase(R.drawable.gha_sky_dusk, R.drawable.gha_land_dusk, Color(0xFF10121A), Color(0xFFFFF0DE), Color(0xFFFFD8C2), Color(0xFFB4808C))
        )
    ),
    RANN(
        "White Rann",
        "Kutch\u2019s salt marsh under a full moon",
        28,
        listOf(
            Phase(R.drawable.ran_sky_night, R.drawable.ran_land_night, Color(0xFF080E18), Color(0xFFF8F4EE), Color(0xFFE8E4DE), Color(0xFF8A90A0)),
            Phase(R.drawable.ran_sky_first, R.drawable.ran_land_first, Color(0xFF0C1420), Color(0xFFFFF8EA), Color(0xFFFFE6C4), Color(0xFFE89060)),
            Phase(R.drawable.ran_sky_civil, R.drawable.ran_land_civil, Color(0xFF101C26), Color(0xFFFFFCF4), Color(0xFFF8F2E0), Color(0xFFD0C8AA)),
            Phase(R.drawable.ran_sky_sunrise, R.drawable.ran_land_sunrise, Color(0xFF16222C), Color(0xFF183048), Color(0xFF2C3E54), Color(0xFF887868)),
            Phase(R.drawable.ran_sky_morning, R.drawable.ran_land_morning, Color(0xFF162830), Color(0xFF103854), Color(0xFF1C4A66), Color(0xFF7E9EAC)),
            Phase(R.drawable.ran_sky_day, R.drawable.ran_land_day, Color(0xFF182A34), Color(0xFF123A5C), Color(0xFF1E4E6E), Color(0xFF86A6B6)),
            Phase(R.drawable.ran_sky_dusk, R.drawable.ran_land_dusk, Color(0xFF121220), Color(0xFFFFF0E0), Color(0xFFFFD6C0), Color(0xFFC0808C))
        )
    ),
    HANLE(
        "Hanle, Ladakh",
        "India\u2019s first dark sky reserve",
        35,
        listOf(
            Phase(R.drawable.han_sky_night, R.drawable.han_land_night, Color(0xFF060C14), Color(0xFFF4F0E4), Color(0xFFE4DEC6), Color(0xFF8088A0)),
            Phase(R.drawable.han_sky_first, R.drawable.han_land_first, Color(0xFF0A121C), Color(0xFFFFF8E8), Color(0xFFFFE4BE), Color(0xFFE48C5A)),
            Phase(R.drawable.han_sky_civil, R.drawable.han_land_civil, Color(0xFF0E1A22), Color(0xFFFFFCF2), Color(0xFFF6EED4), Color(0xFFCCC09E)),
            Phase(R.drawable.han_sky_sunrise, R.drawable.han_land_sunrise, Color(0xFF142028), Color(0xFF162E46), Color(0xFF2A3C52), Color(0xFF866C5C)),
            Phase(R.drawable.han_sky_morning, R.drawable.han_land_morning, Color(0xFF14262E), Color(0xFF0E3650), Color(0xFF1A4862), Color(0xFF7C9AA8)),
            Phase(R.drawable.han_sky_day, R.drawable.han_land_day, Color(0xFF162830), Color(0xFF103858), Color(0xFF1C4C6A), Color(0xFF82A2B2)),
            Phase(R.drawable.han_sky_dusk, R.drawable.han_land_dusk, Color(0xFF0E1018), Color(0xFFF8EED8), Color(0xFFFFD2B8), Color(0xFFB87C86))
        )
    );

    companion object {
        fun byName(name: String?): Dawn = entries.firstOrNull { it.name == name } ?: HIMALAYA
    }
}
