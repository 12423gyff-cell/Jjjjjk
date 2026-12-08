package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BushraFontFamily
import com.example.ui.theme.HadithFontFamily

/**
 * Extracts a concise narrator / collection tag (e.g. "الترمذي", "متفق عليه", "مسلم")
 * from the full Hadith source citation to display in the badge above the counter button.
 */
fun extractShortNarratorBadge(sourceText: String?, grading: String?): String? {
    val src = sourceText?.trim().orEmpty()
    if (src.isEmpty() && grading.isNullOrBlank()) return null

    return when {
        src.contains("متفق عليه") || (src.contains("البخاري") && src.contains("مسلم")) -> "متفق عليه"
        src.contains("البخاري") -> "البخاري"
        src.contains("مسلم") -> "مسلم"
        src.contains("الترمذي") -> "الترمذي"
        src.contains("أبو داود") || src.contains("أبي داود") -> "أبو داود"
        src.contains("النسائي") -> "النسائي"
        src.contains("ابن ماجه") || src.contains("ابن ماجة") -> "ابن ماجه"
        src.contains("أحمد") -> "أحمد"
        src.contains("الحاكم") -> "الحاكم"
        src.contains("الدارمي") -> "الدارمي"
        src.contains("ابن حبان") -> "ابن حبان"
        src.contains("ابن السني") -> "ابن السني"
        src.contains("الطبراني") -> "الطبراني"
        src.contains("البيهقي") -> "البيهقي"
        src.contains("مالك") || src.contains("الموطأ") -> "الموطأ"
        !grading.isNullOrBlank() -> grading.trim()
        else -> null
    }
}

/**
 * Renders the introductory Hadith narrative / preamble above the core Dhikr/Dua
 * when a separate short preamble exists.
 */
@Composable
fun HadithPreambleCard(
    preamble: String,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val goldColor = if (isDark) Color(0xFFD6BA7B) else Color(0xFF7A5C2E)
    val boxRes = if (isDark) R.drawable.bg_hadith_box_dark else R.drawable.bg_hadith_box_light

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = boxRes),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.FillBounds
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_hadith_ornament),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = preamble,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = HadithFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 29.sp,
                    color = goldColor,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Image(
                painter = painterResource(id = R.drawable.ic_hadith_ornament),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Renders the Hadith narrative / context box using the v2 assets:
 * - bg_hadith_box_light.png in Light mode
 * - bg_hadith_box_dark.png in Dark mode
 * - ic_hadith_ornament.png flanking the header "نَصُّ الْحَدِيثِ الشَّرِيفِ وَسِيَاقُ الرِّوَايَةِ"
 */
@Composable
fun HadithContextCard(
    contextText: String,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val boxRes = if (isDark) R.drawable.bg_hadith_box_dark else R.drawable.bg_hadith_box_light
    val headerGold = if (isDark) Color(0xFFD6BA7B) else Color(0xFF7A5C2E)
    val bodyColor = if (isDark) Color(0xFFF7F4EE) else Color(0xFF141414)

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = boxRes),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.FillBounds
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header row with golden Islamic rosettes on both sides
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_hadith_ornament),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "نَصُّ الْحَدِيثِ الشَّرِيفِ وَسِيَاقُ الرِّوَايَةِ",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = HadithFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = headerGold,
                        textAlign = TextAlign.Center
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Image(
                    painter = painterResource(id = R.drawable.ic_hadith_ornament),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Hadith / narrative body text
            Text(
                text = contextText,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = HadithFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.5.sp,
                    lineHeight = 33.sp,
                    textAlign = TextAlign.Center,
                    color = bodyColor
                )
            )
        }
    }
}

/**
 * Renders the Hadith Takhrīj (source citation) and authentication badge (صحيح / متفق عليه / حسن)
 * using ic_open_book.png on the right and an oval gold-bordered pill on the left,
 * matching the v2 reference previews.
 */
@Composable
fun HadithSourceCard(
    sourceText: String,
    grading: String? = null,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val containerBg = if (isDark) Color(0xFF1A222D).copy(alpha = 0.72f) else Color(0xFFF3ECE0).copy(alpha = 0.78f)
    val borderColor = if (isDark) Color(0xFFC5A870).copy(alpha = 0.45f) else Color(0xFFC9B386).copy(alpha = 0.65f)
    val sourceTextColor = if (isDark) Color(0xFFF2EFE9) else Color(0xFF1A1A1A)
    val gradingTextColor = if (isDark) Color(0xFFD6BA7B) else Color(0xFF7A5C2E)
    val gradingPillBg = if (isDark) Color(0xFF282B29).copy(alpha = 0.85f) else Color(0xFFEBE1CD).copy(alpha = 0.90f)
    val gradingPillBorder = if (isDark) Color(0xFFC5A870).copy(alpha = 0.65f) else Color(0xFFB5965B).copy(alpha = 0.70f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(containerBg)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Right side in RTL: Golden open book icon + source citation text
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_open_book),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = sourceText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = BushraFontFamily,
                    fontSize = 14.5.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = sourceTextColor
                )
            )
        }

        // Left side in RTL: Authentication grading pill (e.g., صحيح / متفق عليه / حسن)
        if (!grading.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(10.dp))
            Surface(
                color = gradingPillBg,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, gradingPillBorder)
            ) {
                Text(
                    text = grading,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = BushraFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = gradingTextColor
                    ),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }
        }
    }
}
