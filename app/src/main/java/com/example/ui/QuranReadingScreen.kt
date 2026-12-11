package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.QuranRepository
import com.example.model.QuranSurah
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.QuranGlyphs
import com.example.ui.theme.QuranOrnamentFontFamily
import com.example.ui.theme.QuranSurahStampFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranReadingScreen(
    state: MainAppState,
    onChangeFontSize: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSurah by remember { mutableStateOf<QuranSurah?>(null) }
    var search by rememberSaveable { mutableStateOf("") }
    val palette = LocalAppPalette.current
    val isDark = LocalIsDarkTheme.current

    if (selectedSurah != null) {
        val surah = selectedSurah!!
        BackHandler { selectedSurah = null }
        val surahCalligraphy = remember(surah.number) { QuranGlyphs.surahNameGlyph(surah.number) }

        WallpaperBackdrop(wallpaper = state.selectedWallpaper) {
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text(surah.name, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = "${if (surah.revelationType == "Meccan") "مكية" else "مدنية"} • ${QuranRepository.toArabicDigits(surah.ayahs.size)} آية",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = { selectedSurah = null }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "رجوع",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = { onChangeFontSize(state.fontSizeSp - 2f) }) {
                                Icon(Icons.Default.Remove, contentDescription = "تصغير الخط")
                            }
                            IconButton(onClick = { onChangeFontSize(state.fontSizeSp + 2f) }) {
                                Icon(Icons.Default.Add, contentDescription = "تكبير الخط")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = if (isDark) palette.surfaceDark.copy(alpha = 0.94f)
                            else palette.surfaceLight.copy(alpha = 0.94f)
                        )
                    )
                }
            ) { pad ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(pad),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Ornate Surah Header Banner using calligraphic Surah Name Stamp font
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(106.dp)
                                .clip(RoundedCornerShape(22.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.mushaf_surah_banner_1788890447888),
                                contentDescription = surah.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(palette.scrimTintDark.copy(alpha = 0.58f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = QuranGlyphs.STAR_DIVIDER,
                                        fontFamily = QuranOrnamentFontFamily,
                                        fontSize = 24.sp,
                                        color = palette.accent
                                    )
                                    if (surahCalligraphy != null) {
                                        Text(
                                            text = surahCalligraphy,
                                            fontFamily = QuranSurahStampFontFamily,
                                            fontSize = 44.sp,
                                            color = Color(0xFFFFF4D2),
                                            textAlign = TextAlign.Center
                                        )
                                    } else {
                                        Text(
                                            text = surah.name,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = Color(0xFFFFF4D2),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = QuranGlyphs.STAR_DIVIDER,
                                        fontFamily = QuranOrnamentFontFamily,
                                        fontSize = 24.sp,
                                        color = palette.accent
                                    )
                                }
                            }
                        }
                    }

                    // Calligraphic Bismillah ornament for Surahs other than Al-Fatiha & At-Tawbah
                    if (surah.number != 1 && surah.number != 9) {
                        item {
                            Text(
                                text = QuranGlyphs.BISMILLAH_WIDE,
                                fontFamily = QuranOrnamentFontFamily,
                                fontSize = 54.sp,
                                color = palette.accent,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                            )
                        }
                    }

                    // Continuous Mushaf Card with ornate Ayah numbering markers from aboyassin_quran_tshkel
                    item {
                        val accentColor = palette.accent
                        val mushafText = remember(surah, state.fontSizeSp, accentColor) {
                            buildAnnotatedString {
                                surah.ayahs.forEach { ayah ->
                                    append(ayah.text.trim())
                                    append(" ")
                                    withStyle(
                                        SpanStyle(
                                            fontFamily = QuranOrnamentFontFamily,
                                            color = accentColor,
                                            fontSize = (state.fontSizeSp * 0.95f).sp
                                        )
                                    ) {
                                        append(QuranGlyphs.AYAH_RING_OPEN)
                                    }
                                    withStyle(
                                        SpanStyle(
                                            color = accentColor,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (state.fontSizeSp * 0.78f).sp
                                        )
                                    ) {
                                        append(QuranRepository.toArabicDigits(ayah.numberInSurah))
                                    }
                                    withStyle(
                                        SpanStyle(
                                            fontFamily = QuranOrnamentFontFamily,
                                            color = accentColor,
                                            fontSize = (state.fontSizeSp * 0.95f).sp
                                        )
                                    ) {
                                        append(QuranGlyphs.AYAH_RING_CLOSE)
                                    }
                                    append("  ")
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDark) palette.cardDark else palette.cardLight
                            ),
                            border = BorderStroke(1.2.dp, palette.accent.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = mushafText,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = state.fontSizeSp.sp,
                                        lineHeight = (state.fontSizeSp * 2.05f).sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Justify
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "${QuranGlyphs.STAR_DIVIDER}  ${QuranGlyphs.ROSETTE_DIVIDER}  ${QuranGlyphs.STAR_DIVIDER}",
                                    fontFamily = QuranOrnamentFontFamily,
                                    fontSize = 22.sp,
                                    color = palette.accent.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }
        return
    }

    val filtered = remember(state.quranSurahs, search) {
        val q = search.trim()
        if (q.isEmpty()) state.quranSurahs
        else state.quranSurahs.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.englishName.contains(q, ignoreCase = true) ||
                it.number.toString() == q
        }
    }

    WallpaperBackdrop(wallpaper = state.selectedWallpaper, modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(bottom = 6.dp)) {
                    Text(
                        text = "القرآن الكريم",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "السور بمخطوطاتها القرآنية وفواصل ترقيم الآيات",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_search_input"),
                    placeholder = { Text("ابحث باسم السورة...") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "بحث",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = if (isDark) palette.cardDark else palette.cardLight,
                        unfocusedContainerColor = if (isDark) palette.cardDark else palette.cardLight
                    )
                )
            }

            items(filtered, key = { it.number }) { surah ->
                val surahStamp = remember(surah.number) { QuranGlyphs.surahNameGlyph(surah.number) }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("surah_card_${surah.number}")
                        .clickable { selectedSurah = surah },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) palette.cardDark else palette.cardLight
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = QuranGlyphs.AYAH_MEDALLION_FRAME,
                                fontFamily = QuranOrnamentFontFamily,
                                fontSize = 42.sp,
                                color = palette.accent
                            )
                            Text(
                                text = QuranRepository.toArabicDigits(surah.number),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = surah.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${if (surah.revelationType == "Meccan") "مكية" else "مدنية"} • ${QuranRepository.toArabicDigits(surah.ayahs.size)} آية",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (surahStamp != null) {
                            Text(
                                text = surahStamp,
                                fontFamily = QuranSurahStampFontFamily,
                                fontSize = 30.sp,
                                color = palette.accent
                            )
                        }
                    }
                }
            }
        }
    }
}
