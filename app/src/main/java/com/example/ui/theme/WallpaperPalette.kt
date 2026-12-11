package com.example.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

data class AppPalette(
    val id: String,
    val arabicName: String,
    val primaryDark: Color,
    val primaryLight: Color,
    val accent: Color,
    val secondaryDark: Color,
    val secondaryLight: Color,
    val surfaceDark: Color,
    val cardDark: Color,
    val surfaceLight: Color,
    val cardLight: Color,
    val counterGlow: Color,
    val counterOuterDark: Color,
    val counterOuterLight: Color,
    val scrimTintDark: Color,
    val scrimTintLight: Color
)

data class AppWallpaper(
    val id: String,
    val arabicName: String,
    @DrawableRes val drawableRes: Int,
    val palette: AppPalette
)

val APP_WALLPAPERS: List<AppWallpaper> = listOf(
    AppWallpaper(
        id = "wp_01_kaaba",
        arabicName = "الكعبة المشرفة",
        drawableRes = R.drawable.wp_01_kaaba,
        palette = AppPalette(
            id = "wp_01_kaaba",
            arabicName = "ذهب الكعبة السماوي",
            primaryDark = Color(0xFFE0BA63),
            primaryLight = Color(0xFF4A627A),
            accent = Color(0xFFD6AC4C),
            secondaryDark = Color(0xFF7FA9CE),
            secondaryLight = Color(0xFF3E6A8F),
            surfaceDark = Color(0xFF12151C),
            cardDark = Color(0xCC1B202A),
            surfaceLight = Color(0xFFF6F4F0),
            cardLight = Color(0xE8FFFFFF),
            counterGlow = Color(0xFFD6AC4C),
            counterOuterDark = Color(0xFF1F2532),
            counterOuterLight = Color(0xFFEAE5DA),
            scrimTintDark = Color(0xFF0E121A),
            scrimTintLight = Color(0xFFF5F2EC)
        )
    ),
    AppWallpaper(
        id = "wp_02_nabawi",
        arabicName = "المسجد النبوي",
        drawableRes = R.drawable.wp_02_nabawi,
        palette = AppPalette(
            id = "wp_02_nabawi",
            arabicName = "زمرد الروضة النبوية",
            primaryDark = Color(0xFF45C4B6),
            primaryLight = Color(0xFF146B6E),
            accent = Color(0xFFE2BE68),
            secondaryDark = Color(0xFF6CD6C8),
            secondaryLight = Color(0xFF1C857A),
            surfaceDark = Color(0xFF0A1D24),
            cardDark = Color(0xCC102B35),
            surfaceLight = Color(0xFFF0F7F6),
            cardLight = Color(0xE8FFFFFF),
            counterGlow = Color(0xFF38B8A8),
            counterOuterDark = Color(0xFF11323D),
            counterOuterLight = Color(0xFFD9EFEC),
            scrimTintDark = Color(0xFF081A21),
            scrimTintLight = Color(0xFFEDF6F5)
        )
    ),
    AppWallpaper(
        id = "wp_03_egyptian_arch",
        arabicName = "العمارة الإسلامية",
        drawableRes = R.drawable.wp_03_egyptian_arch,
        palette = AppPalette(
            id = "wp_03_egyptian_arch",
            arabicName = "برونز ورمال القاهرة",
            primaryDark = Color(0xFFD9BE8A),
            primaryLight = Color(0xFF6E5B3E),
            accent = Color(0xFFC8A464),
            secondaryDark = Color(0xFFB59A6C),
            secondaryLight = Color(0xFF8C724A),
            surfaceDark = Color(0xFF1B1712),
            cardDark = Color(0xCC29231B),
            surfaceLight = Color(0xFFF8F4EC),
            cardLight = Color(0xEBFFFDF8),
            counterGlow = Color(0xFFC8A464),
            counterOuterDark = Color(0xFF2F281F),
            counterOuterLight = Color(0xFFECE3D2),
            scrimTintDark = Color(0xFF18140F),
            scrimTintLight = Color(0xFFF7F2E8)
        )
    ),
    AppWallpaper(
        id = "wp_04_clock_day",
        arabicName = "برج الساعة نهاراً",
        drawableRes = R.drawable.wp_04_clock_day,
        palette = AppPalette(
            id = "wp_04_clock_day",
            arabicName = "فيروز سماء مكة",
            primaryDark = Color(0xFF8EC5CE),
            primaryLight = Color(0xFF3D6975),
            accent = Color(0xFFDAB65C),
            secondaryDark = Color(0xFF6CA5B2),
            secondaryLight = Color(0xFF4F7D89),
            surfaceDark = Color(0xFF131D20),
            cardDark = Color(0xCC1C2A2E),
            surfaceLight = Color(0xFFF2F6F6),
            cardLight = Color(0xECFFFFFF),
            counterGlow = Color(0xFF7CB6C2),
            counterOuterDark = Color(0xFF223338),
            counterOuterLight = Color(0xFFDFECEE),
            scrimTintDark = Color(0xFF10191C),
            scrimTintLight = Color(0xFFEEF4F5)
        )
    ),
    AppWallpaper(
        id = "wp_05_clock_cloudy",
        arabicName = "برج الساعة والغيوم",
        drawableRes = R.drawable.wp_05_clock_cloudy,
        palette = AppPalette(
            id = "wp_05_clock_cloudy",
            arabicName = "فضي سحابي وذهبي",
            primaryDark = Color(0xFFC7CEDB),
            primaryLight = Color(0xFF4B5466),
            accent = Color(0xFFE0B85A),
            secondaryDark = Color(0xFF9AA5BA),
            secondaryLight = Color(0xFF636E82),
            surfaceDark = Color(0xFF15161B),
            cardDark = Color(0xCC21232B),
            surfaceLight = Color(0xFFF3F4F7),
            cardLight = Color(0xEBFFFFFF),
            counterGlow = Color(0xFFC7CEDB),
            counterOuterDark = Color(0xFF282B36),
            counterOuterLight = Color(0xFFE2E5EC),
            scrimTintDark = Color(0xFF111217),
            scrimTintLight = Color(0xFFF0F2F6)
        )
    ),
    AppWallpaper(
        id = "wp_06_kaaba_kiswah",
        arabicName = "كسوة الكعبة",
        drawableRes = R.drawable.wp_06_kaaba_kiswah,
        palette = AppPalette(
            id = "wp_06_kaaba_kiswah",
            arabicName = "حرير الكسوة المذهب",
            primaryDark = Color(0xFFE2BA67),
            primaryLight = Color(0xFF6F532E),
            accent = Color(0xFFD6A849),
            secondaryDark = Color(0xFFC39C59),
            secondaryLight = Color(0xFF8C6B3C),
            surfaceDark = Color(0xFF14100C),
            cardDark = Color(0xCC211A13),
            surfaceLight = Color(0xFFF9F5ED),
            cardLight = Color(0xEBFFFDF9),
            counterGlow = Color(0xFFDFA943),
            counterOuterDark = Color(0xFF2B2218),
            counterOuterLight = Color(0xFFEEE4D3),
            scrimTintDark = Color(0xFF110D09),
            scrimTintLight = Color(0xFFF7F2E7)
        )
    ),
    AppWallpaper(
        id = "wp_07_lantern_window",
        arabicName = "الفانوس والنافذة",
        drawableRes = R.drawable.wp_07_lantern_window,
        palette = AppPalette(
            id = "wp_07_lantern_window",
            arabicName = "ضوء الفانوس الدافئ",
            primaryDark = Color(0xFF7CB2C4),
            primaryLight = Color(0xFF2B4D5C),
            accent = Color(0xFFE5BC66),
            secondaryDark = Color(0xFFC7C49B),
            secondaryLight = Color(0xFF5A6D5E),
            surfaceDark = Color(0xFF0E141C),
            cardDark = Color(0xCC17212E),
            surfaceLight = Color(0xFFF3F6F7),
            cardLight = Color(0xEBFFFFFF),
            counterGlow = Color(0xFF6BA6BA),
            counterOuterDark = Color(0xFF1D2A3A),
            counterOuterLight = Color(0xFFDDE7EC),
            scrimTintDark = Color(0xFF0A1017),
            scrimTintLight = Color(0xFFEFF3F5)
        )
    ),
    AppWallpaper(
        id = "wp_08_calligraphy",
        arabicName = "زخارف الخط العربي",
        drawableRes = R.drawable.wp_08_calligraphy,
        palette = AppPalette(
            id = "wp_08_calligraphy",
            arabicName = "عنبر الخط الأصيل",
            primaryDark = Color(0xFFDFA978),
            primaryLight = Color(0xFF754A2C),
            accent = Color(0xFFE5B87B),
            secondaryDark = Color(0xFFB98459),
            secondaryLight = Color(0xFF8F5F3D),
            surfaceDark = Color(0xFF1B1310),
            cardDark = Color(0xCC2A1E19),
            surfaceLight = Color(0xFFF9F3EE),
            cardLight = Color(0xEBFFFBF7),
            counterGlow = Color(0xFFD99A64),
            counterOuterDark = Color(0xFF33241D),
            counterOuterLight = Color(0xFFF0E1D5),
            scrimTintDark = Color(0xFF17100D),
            scrimTintLight = Color(0xFFF8F1EB)
        )
    ),
    AppWallpaper(
        id = "wp_09_mosque_motion",
        arabicName = "رحاب المسجد",
        drawableRes = R.drawable.wp_09_mosque_motion,
        palette = AppPalette(
            id = "wp_09_mosque_motion",
            arabicName = "وردي عنابي مخملي",
            primaryDark = Color(0xFFE39B9B),
            primaryLight = Color(0xFF8E3B3B),
            accent = Color(0xFFDF9E99),
            secondaryDark = Color(0xFFC97373),
            secondaryLight = Color(0xFFA64F4E),
            surfaceDark = Color(0xFF1D1112),
            cardDark = Color(0xCC2C1A1B),
            surfaceLight = Color(0xFFFBF3F3),
            cardLight = Color(0xEBFFFBFB),
            counterGlow = Color(0xFFD97D7C),
            counterOuterDark = Color(0xFF361F21),
            counterOuterLight = Color(0xFFF3DFDF),
            scrimTintDark = Color(0xFF180D0E),
            scrimTintLight = Color(0xFFFAF0F0)
        )
    ),
    AppWallpaper(
        id = "wp_10_dome_rock",
        arabicName = "قبة الصخرة",
        drawableRes = R.drawable.wp_10_dome_rock,
        palette = AppPalette(
            id = "wp_10_dome_rock",
            arabicName = "فيروز القدس والذهب",
            primaryDark = Color(0xFFE3B96A),
            primaryLight = Color(0xFF28525A),
            accent = Color(0xFFD8A84C),
            secondaryDark = Color(0xFF5FA3A8),
            secondaryLight = Color(0xFF387279),
            surfaceDark = Color(0xFF101F23),
            cardDark = Color(0xCC182F35),
            surfaceLight = Color(0xFFF3F7F6),
            cardLight = Color(0xEBFFFFFF),
            counterGlow = Color(0xFFD8A84C),
            counterOuterDark = Color(0xFF1E3A40),
            counterOuterLight = Color(0xFFDCEBE9),
            scrimTintDark = Color(0xFF0D1B1E),
            scrimTintLight = Color(0xFFEEF5F4)
        )
    ),
    AppWallpaper(
        id = "wp_11_kaaba_corner",
        arabicName = "ركن الكعبة المذهّب",
        drawableRes = R.drawable.wp_11_kaaba_corner,
        palette = AppPalette(
            id = "wp_11_kaaba_corner",
            arabicName = "أسود ملكي وذهب الكسوة",
            primaryDark = Color(0xFFE8C15A),
            primaryLight = Color(0xFF3D3426),
            accent = Color(0xFFD4A73C),
            secondaryDark = Color(0xFFC5B698),
            secondaryLight = Color(0xFF7B6334),
            surfaceDark = Color(0xFF111114),
            cardDark = Color(0xCC1C1C21),
            surfaceLight = Color(0xFFF7F6F2),
            cardLight = Color(0xEEFFFFFF),
            counterGlow = Color(0xFFE2B84A),
            counterOuterDark = Color(0xFF232227),
            counterOuterLight = Color(0xFFEBE7DC),
            scrimTintDark = Color(0xFF0C0C0F),
            scrimTintLight = Color(0xFFF5F4F0)
        )
    ),
    AppWallpaper(
        id = "wp_12_clock_crescent",
        arabicName = "هلال برج الساعة",
        drawableRes = R.drawable.wp_12_clock_crescent,
        palette = AppPalette(
            id = "wp_12_clock_crescent",
            arabicName = "أردوازي وهلال ذهبي",
            primaryDark = Color(0xFF9EB4CE),
            primaryLight = Color(0xFF2E4E68),
            accent = Color(0xFFE5BD58),
            secondaryDark = Color(0xFF4E98B3),
            secondaryLight = Color(0xFF246A84),
            surfaceDark = Color(0xFF141820),
            cardDark = Color(0xCC1E2530),
            surfaceLight = Color(0xFFF2F5F8),
            cardLight = Color(0xECFFFFFF),
            counterGlow = Color(0xFFE2B952),
            counterOuterDark = Color(0xFF252E3C),
            counterOuterLight = Color(0xFFE0E7F0),
            scrimTintDark = Color(0xFF10141B),
            scrimTintLight = Color(0xFFEEF2F6)
        )
    )
)

fun findWallpaper(id: String): AppWallpaper =
    APP_WALLPAPERS.firstOrNull { it.id == id } ?: APP_WALLPAPERS.first()

fun resolveActivePalette(wallpaperId: String, paletteId: String): AppPalette {
    if (paletteId == "auto" || paletteId.isBlank()) {
        return findWallpaper(wallpaperId).palette
    }
    return APP_WALLPAPERS.firstOrNull { it.palette.id == paletteId }?.palette
        ?: findWallpaper(wallpaperId).palette
}
