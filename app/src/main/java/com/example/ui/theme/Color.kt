package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Primary Luxury Islamic Palette — Midnight Royal Navy & Warm Antique Gold & Parchment Ivory
val DeepNavy = Color(0xFF0A1428)
val NavySurface = Color(0xFF111F3B)
val NavyCard = Color(0xFF17284B)
val NavyElevated = Color(0xFF1F335C)

val ParchmentCream = Color(0xFFFBF7EE)
val ParchmentSurface = Color(0xFFF4ECDC)
val ParchmentCard = Color(0xFFFFFCF5)
val InkEspresso = Color(0xFF1A1E2E)
val InkMuted = Color(0xFF565D72)

val AntiqueGold = Color(0xFFD4AF37)
val WarmGold = Color(0xFFE6C668)
val DeepGold = Color(0xFF9C7A1F)
val SoftGoldBg = Color(0x22D4AF37)

val EmeraldAccent = Color(0xFF147A5E)
val EmeraldLight = Color(0xFF22A681)
val CrimsonAccent = Color(0xFF8B1E3F)
val SoftCreamText = Color(0xFFF4EFE4)
val SoftSlateText = Color(0xFFB5C0D8)

enum class AppColorHarmony(
    val id: String,
    val arabicName: String,
    val primaryDark: Color,
    val primaryLight: Color,
    val accent: Color
) {
    ROYAL_NAVY_GOLD(
        id = "royal_navy_gold",
        arabicName = "كحلي ملكي وذهبي",
        primaryDark = AntiqueGold,
        primaryLight = Color(0xFF16325B),
        accent = AntiqueGold
    ),
    EMERALD_SANCTUARY(
        id = "emerald_sanctuary",
        arabicName = "زمردي وذهبي",
        primaryDark = Color(0xFF39C69B),
        primaryLight = Color(0xFF0E5E4B),
        accent = Color(0xFFD9B24C)
    ),
    CRIMSON_MIHRAB(
        id = "crimson_mihrab",
        arabicName = "عنابي ومذهب",
        primaryDark = Color(0xFFE3A857),
        primaryLight = Color(0xFF7A1C37),
        accent = Color(0xFFD4AF37)
    )
}
