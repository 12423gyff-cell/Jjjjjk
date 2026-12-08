package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BushraFontFamily
import com.example.ui.theme.HadithFontFamily

import androidx.compose.ui.graphics.luminance

/**
 * Renders the introductory Hadith narrative / preamble above the core Dhikr/Dua.
 * Example: "عَلَّمَ النَّبِيُّ صلى الله عليه وسلم أَعْرَابِيًّا فَقَالَ: قُلْ:"
 */
@Composable
fun HadithPreambleCard(
    preamble: String,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val goldColor = if (isDark) MaterialTheme.colorScheme.secondary else Color(0xFF7A5800)
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(goldColor.copy(alpha = if (isDark) 0.12f else 0.08f))
            .border(1.dp, goldColor.copy(alpha = if (isDark) 0.40f else 0.35f), shape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "📜 ",
                fontSize = 15.sp
            )
            Text(
                text = preamble,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = HadithFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 29.sp,
                    color = goldColor,
                    textAlign = TextAlign.Center
                )
            )
        }
    }
}

/**
 * Renders the Hadith virtue / context / commentary card below the core Dhikr/Dua.
 * Exactly matching the user's requested layout from Hisn al-Muslim (e.g. Image 3).
 * Example: "قال رسولُ اللهِ صلَّى اللهُ علَيهِ وسلَّمَ: إِنَّها حق فادرسوها ثم تعلموها"
 */
@Composable
fun HadithContextCard(
    contextText: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val goldColor = if (isDark) MaterialTheme.colorScheme.secondary else Color(0xFF7A5800)
    val bgCard = if (isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f) else Color(0xFFF7F4EB)
    val textColor = if (isDark) Color(0xFFEDEDED) else Color(0xFF1E242B)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgCard)
            .border(1.dp, goldColor.copy(alpha = if (isDark) 0.35f else 0.30f), shape)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val trimmed = contextText.trim()
        val isNarrative = trimmed.startsWith("عَنْ") || trimmed.startsWith("عن") ||
                          trimmed.startsWith("قَالَ") || trimmed.startsWith("قال") ||
                          trimmed.startsWith("كَانَ") || trimmed.startsWith("كان") ||
                          trimmed.startsWith("أَنَّ") || trimmed.startsWith("أن")
        val headerTitle = if (isNarrative) "📜 نَصُّ الْحَدِيثِ الشَّرِيفِ وَسِيَاقُ الرِّوَايَةِ 📜" else "✨ سِيَاقُ الْحَدِيثِ وَفَضْلُهُ ✨"

        // Prophetic badge or title indicator
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Text(
                text = headerTitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = BushraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = goldColor,
                    textAlign = TextAlign.Center
                )
            )
        }

        // Context / virtue narrative
        Text(
            text = contextText,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = HadithFontFamily,
                fontSize = 18.sp,
                lineHeight = 30.sp,
                textAlign = TextAlign.Center,
                color = textColor
            )
        )
    }
}

/**
 * Renders the Hadith Takhrīj (source citation) and authentication badge (صحيح / متفق عليه / حسن)
 * matching the authentic print of Hisn Al-Muslim (Hassan Othman / Al-Qahtani edition).
 */
@Composable
fun HadithSourceCard(
    sourceText: String,
    grading: String? = null,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val goldColor = if (isDark) MaterialTheme.colorScheme.secondary else Color(0xFF7A5800)
    val badgeBg = if (isDark) goldColor.copy(alpha = 0.20f) else Color(0xFFEFE8D3)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(badgeBg.copy(alpha = if (isDark) 0.35f else 0.65f))
            .border(1.dp, goldColor.copy(alpha = 0.30f), shape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Source citation text
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Text(
                text = "📖 ",
                fontSize = 13.sp
            )
            Text(
                text = sourceText,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = HadithFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isDark) Color(0xFFD4AF37) else Color(0xFF5C4300)
                )
            )
        }

        // Authentication grading badge (e.g., صحيح / متفق عليه)
        if (!grading.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = if (isDark) goldColor.copy(alpha = 0.25f) else goldColor.copy(alpha = 0.15f),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, goldColor.copy(alpha = 0.5f))
            ) {
                Text(
                    text = grading,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = BushraFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = goldColor
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
