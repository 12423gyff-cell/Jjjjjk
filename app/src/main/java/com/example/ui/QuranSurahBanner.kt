package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.QuranFontFamily

/**
 * Authentic Holy Quran Surah / Ayah Banner inspired by the Madinah Mushaf illumination.
 * Elegantly presents the Surah/Ayah title and optional verse numbers, harmonized with
 * the golden arabesque borders and linework.
 */
@Composable
fun QuranSurahBanner(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    // Exact gold tones matching the illumination linework
    val goldStrokeColor = Color(0xFFD4AF37)
    val goldAccentColor = Color(0xFFC5A85C)
    val containerShape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(if (subtitle.isNullOrBlank()) 74.dp else 84.dp)
            .clip(containerShape)
            .background(Color(0xFF131A22).copy(alpha = 0.90f))
            .border(1.dp, goldAccentColor.copy(alpha = 0.50f), containerShape)
            .then(
                if (onClick != null) Modifier.clickable { onClick() } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        // High-precision ornate Islamic illumination vector frame
        Image(
            painter = painterResource(id = R.drawable.quran_surah_banner_ornate),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.dp, vertical = 2.dp),
            contentScale = ContentScale.FillBounds
        )

        // Surah / Ayah Title and optional verse numbers centered
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 48.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = QuranFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center,
                    color = goldStrokeColor
                ),
                maxLines = 1
            )

            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = QuranFontFamily,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        color = goldAccentColor.copy(alpha = 0.90f)
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Calligraphic Basmalah rendered beneath the Surah Banner in authentic Quran font.
 */
@Composable
fun QuranBasmalah(
    modifier: Modifier = Modifier,
    fontSize: Float = 22f
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val goldColor = if (isDark) Color(0xFFE5C158) else Color(0xFF7A5800)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "ـ ۞ ـ",
            color = goldColor.copy(alpha = if (isDark) 0.7f else 0.85f),
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Text(
            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = QuranFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = fontSize.sp,
                textAlign = TextAlign.Center,
                color = goldColor
            )
        )
        Text(
            text = "ـ ۞ ـ",
            color = goldColor.copy(alpha = if (isDark) 0.7f else 0.85f),
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}
