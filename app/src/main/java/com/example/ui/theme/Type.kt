package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

enum class AppFontOption(
    val id: String,
    val arabicName: String,
    val previewSample: String
) {
    VESTERBRO("vesterbro", "الخط الأساسي المميز (Vesterbro • salt)", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ"),
    AMIRI("amiri", "أميري الأصيل", "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"),
    UTHMANI("uthmani", "الخط العثماني", "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ"),
    KHALID_ART("khalid_art", "خالد آرت", "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ");

    companion object {
        fun fromId(id: String): AppFontOption = entries.firstOrNull { it.id == id } ?: VESTERBRO
    }
}

val VesterbroFontFamily = FontFamily(
    Font(R.font.vesterbro_light, FontWeight.Light),
    Font(R.font.vesterbro_regular, FontWeight.Normal),
    Font(R.font.vesterbro_medium, FontWeight.Medium),
    Font(R.font.vesterbro_bold, FontWeight.SemiBold),
    Font(R.font.vesterbro_bold, FontWeight.Bold),
    Font(R.font.vesterbro_extrabold, FontWeight.ExtraBold),
    Font(R.font.vesterbro_black, FontWeight.Black)
)

val AmiriFontFamily = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_regular, FontWeight.Medium),
    Font(R.font.amiri_bold, FontWeight.SemiBold),
    Font(R.font.amiri_bold, FontWeight.Bold)
)

val QuranUthmaniFontFamily = FontFamily(
    Font(R.font.quran_font, FontWeight.Normal),
    Font(R.font.quran_font, FontWeight.Medium),
    Font(R.font.quran_font, FontWeight.SemiBold),
    Font(R.font.quran_font, FontWeight.Bold)
)

val KhalidArtFontFamily = FontFamily(
    Font(R.font.khalid_art_bold, FontWeight.Normal),
    Font(R.font.khalid_art_bold, FontWeight.Medium),
    Font(R.font.khalid_art_bold, FontWeight.SemiBold),
    Font(R.font.khalid_art_bold, FontWeight.Bold)
)

// Dedicated calligraphic Quran Surah Names & Islamic Honorifics font (arab-quran-islamic-140.ttf)
val QuranSurahStampFontFamily = FontFamily(
    Font(R.font.arab_quran_islamic_140, FontWeight.Normal)
)

// Dedicated Quranic Dividers, Rosettes, Surah Cartouches & Ayah Numbering Markers (aboyassin-quran-tshkel.ttf)
val QuranOrnamentFontFamily = FontFamily(
    Font(R.font.aboyassin_quran_tshkel, FontWeight.Normal)
)

object QuranGlyphs {
    /**
     * Maps Surah number 1..114 to its calligraphic glyph codepoint inside arab_quran_islamic_140.ttf.
     * Verified against the font cmap: 1 -> 0x31 ('1'), ..., 111 -> 0x9F, 112 -> 0xA1, 113 -> 0xA2, 114 -> 0xA3.
     */
    fun surahNameGlyph(surahNumber: Int): String? {
        if (surahNumber !in 1..114) return null
        val cp = if (surahNumber <= 111) 0x30 + surahNumber else 0xA1 + (surahNumber - 112)
        return cp.toChar().toString()
    }

    // Verified glyphs in aboyassin_quran_tshkel.ttf
    const val STAR_DIVIDER = "1"
    const val ROSETTE_DIVIDER = "5"
    const val SUNBURST_SEAL = "6"
    const val SURAH_CARTOUCHE = "7"
    const val BISMILLAH_WIDE = "9"
    const val AYAH_RING_OPEN = "a"
    const val AYAH_RING_CLOSE = "b"
    const val AYAH_MEDALLION_FRAME = "B"
    const val AYAH_OVAL_FRAME = "F"
}

const val VESTERBRO_FEATURE_SETTINGS = "salt, ss01, calt"

fun resolveFontPair(option: AppFontOption): Pair<FontFamily, FontFamily> = when (option) {
    AppFontOption.VESTERBRO -> VesterbroFontFamily to VesterbroFontFamily
    AppFontOption.AMIRI -> AmiriFontFamily to AmiriFontFamily
    AppFontOption.UTHMANI -> QuranUthmaniFontFamily to QuranUthmaniFontFamily
    AppFontOption.KHALID_ART -> KhalidArtFontFamily to VesterbroFontFamily
}

fun buildAppTypography(option: AppFontOption): Typography {
    val (displayFamily, bodyFamily) = resolveFontPair(option)
    val features = if (option == AppFontOption.VESTERBRO || option == AppFontOption.KHALID_ART) {
        VESTERBRO_FEATURE_SETTINGS
    } else null

    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 38.sp,
            lineHeight = 50.sp,
            fontFeatureSettings = features
        ),
        displayMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = 40.sp,
            fontFeatureSettings = features
        ),
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 25.sp,
            lineHeight = 35.sp,
            fontFeatureSettings = features
        ),
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 23.sp,
            lineHeight = 33.sp,
            fontFeatureSettings = features
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 30.sp,
            fontFeatureSettings = features
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 28.sp,
            fontFeatureSettings = features
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            lineHeight = 28.sp,
            fontFeatureSettings = features
        ),
        titleMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontFeatureSettings = features
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            fontFeatureSettings = features
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 18.sp,
            lineHeight = 31.sp,
            fontFeatureSettings = features
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 24.sp,
            fontFeatureSettings = features
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            fontFeatureSettings = features
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontFeatureSettings = features
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontFeatureSettings = features
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            fontFeatureSettings = features
        )
    )
}
