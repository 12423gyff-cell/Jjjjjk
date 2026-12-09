package com.example.ui

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prayer.PrayerState
import com.example.prayer.PrayerUiState
import com.example.ui.theme.KhalidArtFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

/**
 * Six authentic Mosque Clock Board themes inspired by Tawkit mosque displays.
 */
enum class MosqueBoardTheme(
    val id: String,
    val labelAr: String,
    val bgTop: Color,
    val bgBottom: Color,
    val spandrelBg: Color,
    val spandrelPattern: Color,
    val archBorder: Color,
    val primaryText: Color,
    val timeAccent: Color,
    val highlightRowBg: Color,
    val headerMuted: Color
) {
    ROYAL_BLUE(
        id = "royal_blue",
        labelAr = "الأزرق الملكي",
        bgTop = Color(0xFF0A5CA8),
        bgBottom = Color(0xFF032D5C),
        spandrelBg = Color(0xFFEAF0F7),
        spandrelPattern = Color(0xFFC7D6E8),
        archBorder = Color(0xFFF3C969),
        primaryText = Color(0xFFFFFFFF),
        timeAccent = Color(0xFFF8CA5E),
        highlightRowBg = Color(0x30FFD166),
        headerMuted = Color(0xFFD5E6FA)
    ),
    EMERALD_TEAL(
        id = "emerald_teal",
        labelAr = "الزمردي الداكن",
        bgTop = Color(0xFF154745),
        bgBottom = Color(0xFF082221),
        spandrelBg = Color(0xFFE9EFEE),
        spandrelPattern = Color(0xFFC4D4D2),
        archBorder = Color(0xFFE7C26B),
        primaryText = Color(0xFFFAF8F2),
        timeAccent = Color(0xFFF3CD72),
        highlightRowBg = Color(0x2EF3CD72),
        headerMuted = Color(0xFFCFE2DF)
    ),
    CRIMSON_ROYAL(
        id = "crimson_royal",
        labelAr = "العنابي الدافئ",
        bgTop = Color(0xFF6B121D),
        bgBottom = Color(0xFF33060C),
        spandrelBg = Color(0xFFF5EFE6),
        spandrelPattern = Color(0xFFDECBB9),
        archBorder = Color(0xFFF4D078),
        primaryText = Color(0xFFFFFBF4),
        timeAccent = Color(0xFFF9D47E),
        highlightRowBg = Color(0x2EF9D47E),
        headerMuted = Color(0xFFF2D4D7)
    ),
    MIDNIGHT_OBSIDIAN(
        id = "midnight_obsidian",
        labelAr = "الأسود الفاخر",
        bgTop = Color(0xFF131D22),
        bgBottom = Color(0xFF060A0D),
        spandrelBg = Color(0xFF1F2B30),
        spandrelPattern = Color(0xFF34444C),
        archBorder = Color(0xFFEEC462),
        primaryText = Color(0xFFFFFFFF),
        timeAccent = Color(0xFFF5C963),
        highlightRowBg = Color(0x28F5C963),
        headerMuted = Color(0xFFBFCBD0)
    ),
    IVORY_GOLD(
        id = "ivory_gold",
        labelAr = "الكريمي الذهبي",
        bgTop = Color(0xFFFBF7EC),
        bgBottom = Color(0xFFECE2CA),
        spandrelBg = Color(0xFF473A26),
        spandrelPattern = Color(0xFF6C5A3D),
        archBorder = Color(0xFFC59B3B),
        primaryText = Color(0xFF2B2112),
        timeAccent = Color(0xFF9C7114),
        highlightRowBg = Color(0x24C59B3B),
        headerMuted = Color(0xFF6A5739)
    ),
    CLASSIC_WHITE(
        id = "classic_white",
        labelAr = "الأبيض السماوي",
        bgTop = Color(0xFFFFFFFF),
        bgBottom = Color(0xFFF0F4FA),
        spandrelBg = Color(0xFF0A4F91),
        spandrelPattern = Color(0xFF2872B8),
        archBorder = Color(0xFF0D5AA6),
        primaryText = Color(0xFF152A44),
        timeAccent = Color(0xFF0A4F91),
        highlightRowBg = Color(0x1E0A4F91),
        headerMuted = Color(0xFF4D6480)
    );

    companion object {
        private const val PREFS_NAME = "prayer_settings"
        private const val KEY_MOSQUE_THEME = "mosque_board_theme_id"

        fun fromId(id: String?): MosqueBoardTheme =
            entries.firstOrNull { it.id == id } ?: ROYAL_BLUE

        fun loadSaved(context: Context): MosqueBoardTheme {
            val saved = context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_MOSQUE_THEME, ROYAL_BLUE.id)
            return fromId(saved)
        }

        fun save(context: Context, theme: MosqueBoardTheme) {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_MOSQUE_THEME, theme.id)
                .apply()
            try {
                val intent = android.content.Intent("com.example.widget.ACTION_PRAYER_SYNC").apply {
                    setPackage(context.packageName)
                }
                context.sendBroadcast(intent)
            } catch (_: Exception) {}
        }
    }
}

/**
 * Pure helper: parses a "HH:mm" 24-hour prayer time string, adds [offsetMinutes] (e.g. Iqamah delay),
 * and formats cleanly in crisp 12-hour mosque board display format (e.g., "4:42", "12:30").
 */
fun computeIqamahTime12Hour(adhanTime24: String, offsetMinutes: Int): String {
    val clean = adhanTime24.replace("٠", "0").replace("١", "1")
        .replace("٢", "2").replace("٣", "3").replace("٤", "4")
        .replace("٥", "5").replace("٦", "6").replace("٧", "7")
        .replace("٨", "8").replace("٩", "9").trim()
    val parts = clean.split(":")
    if (parts.size < 2) return adhanTime24
    val h = parts[0].toIntOrNull() ?: return adhanTime24
    val m = parts[1].take(2).toIntOrNull() ?: return adhanTime24
    val total = ((h * 60 + m + offsetMinutes) % 1440 + 1440) % 1440
    val newH24 = total / 60
    val newM = total % 60
    val h12 = if (newH24 % 12 == 0) 12 else newH24 % 12
    return String.format(Locale.US, "%d:%02d", h12, newM)
}

fun formatAdhanTime12Hour(adhanTime24: String): String = computeIqamahTime12Hour(adhanTime24, 0)

private val MosqueVerses = listOf(
    "يَا أَيُّهَا الَّذِينَ آمَنُوا إِن تَنصُرُوا اللَّهَ يَنصُرْكُمْ",
    "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا",
    "وَذَكِّرْ فَإِنَّ الذِّكْرَىٰ تَنفَعُ الْمُؤْمِنِينَ",
    "رَبِّ إِنِّي ظَلَمْتُ نَفْسِي فَاغْفِرْ لِي",
    "وَمَن يُؤْمِن بِاللَّهِ يَهْدِ قَلْبَهُ",
    "فَاصْبِرْ صَبْرًا جَمِيلًا"
)

/**
 * Full Mosque Clock Board composable matching the 3 attached mosque display boards:
 * - Islamic scalloped Mihrab arch header with arabesque spandrel lattice
 * - Live Day of Week + Hijri Date + Gregorian Date
 * - Oversized live clock with seconds + AM/PM
 * - Rotating Quranic verse framed by ornate brackets
 * - Automatic dramatic "المتبقي للإقامة" countdown during Iqamah window (Image 3)
 * - 3-column prayer schedule (الأذان | الصلاة | الإقامة) with per-prayer Iqamah times
 * - 6 switchable Mosque Board themes right underneath
 */
@Composable
fun MosqueClockPrayerBoard(
    state: PrayerUiState.Success,
    iqamahDurations: Map<String, Int>,
    selectedTheme: MosqueBoardTheme,
    onSelectTheme: (MosqueBoardTheme) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val cal = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }
    val dayOfWeekAr = remember(cal.get(Calendar.DAY_OF_WEEK)) {
        when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> "السبت"
            Calendar.SUNDAY -> "الأحد"
            Calendar.MONDAY -> "الإثنين"
            Calendar.TUESDAY -> "الثلاثاء"
            Calendar.WEDNESDAY -> "الأربعاء"
            Calendar.THURSDAY -> "الخميس"
            else -> "الجمعة"
        }
    }
    val gregorianDateAr = remember(cal.get(Calendar.DAY_OF_YEAR)) {
        try {
            SimpleDateFormat("d MMMM yyyy", Locale("ar")).format(cal.time)
        } catch (_: Exception) {
            SimpleDateFormat("yyyy/MM/dd", Locale.US).format(cal.time)
        }
    }
    val (clockH12, isPm) = from24Hour(cal.get(Calendar.HOUR_OF_DAY))
    val clockMin = String.format(Locale.US, "%02d", cal.get(Calendar.MINUTE))
    val clockSec = String.format(Locale.US, "%02d", cal.get(Calendar.SECOND))
    val amPmText = if (isPm) "مساءً" else "صباحاً"

    val verseIndex = remember(cal.get(Calendar.HOUR_OF_DAY)) {
        cal.get(Calendar.HOUR_OF_DAY) % MosqueVerses.size
    }

    val countdown = state.countdownState
    val isIqamahActive = countdown.state == PrayerState.IQAMAH

    val prayerRows = remember(state.timings, iqamahDurations) {
        listOf(
            Triple("الفجر", state.timings.fajr, iqamahDurations["الفجر"] ?: 20),
            Triple("الشروق", state.timings.sunrise, 15), // Ishraq / Duha time (+15m after Sunrise as in mosque boards)
            Triple("الظهر", state.timings.dhuhr, iqamahDurations["الظهر"] ?: 15),
            Triple("العصر", state.timings.asr, iqamahDurations["العصر"] ?: 15),
            Triple("المغرب", state.timings.maghrib, iqamahDurations["المغرب"] ?: 10),
            Triple("العشاء", state.timings.isha, iqamahDurations["العشاء"] ?: 15)
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Main Mosque Clock Board Frame
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("mosque_prayer_board"),
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 10.dp,
            border = BorderStroke(1.8.dp, selectedTheme.archBorder.copy(alpha = 0.72f)),
            color = selectedTheme.bgBottom
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(selectedTheme.bgTop, selectedTheme.bgBottom)))
            ) {
                // 1. Arabesque Scalloped Mosque Mihrab Arch Backdrop at the Top
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                ) {
                    val w = size.width
                    val h = size.height

                    // Fill top spandrel area
                    drawRect(color = selectedTheme.spandrelBg, size = size)

                    // Subtle Islamic geometric diamond lattice across spandrel
                    val step = 22.dp.toPx()
                    var x = -step
                    while (x < w + step) {
                        var y = -step
                        while (y < h + step) {
                            val dPath = Path().apply {
                                moveTo(x, y - step * 0.45f)
                                lineTo(x + step * 0.45f, y)
                                lineTo(x, y + step * 0.45f)
                                lineTo(x - step * 0.45f, y)
                                close()
                            }
                            drawPath(dPath, color = selectedTheme.spandrelPattern.copy(alpha = 0.55f), style = Stroke(width = 1.dp.toPx()))
                            y += step
                        }
                        x += step
                    }

                    // Carve out the iconic scalloped Mosque Mihrab Arch filled with the board gradient
                    val archPath = Path().apply {
                        moveTo(0f, h)
                        lineTo(0f, h * 0.88f)
                        quadraticTo(w * 0.06f, h * 0.70f, w * 0.14f, h * 0.66f)
                        quadraticTo(w * 0.17f, h * 0.46f, w * 0.28f, h * 0.41f)
                        quadraticTo(w * 0.34f, h * 0.22f, w * 0.44f, h * 0.19f)
                        quadraticTo(w * 0.48f, h * 0.10f, w * 0.50f, h * 0.05f)
                        quadraticTo(w * 0.52f, h * 0.10f, w * 0.56f, h * 0.19f)
                        quadraticTo(w * 0.66f, h * 0.22f, w * 0.72f, h * 0.41f)
                        quadraticTo(w * 0.83f, h * 0.46f, w * 0.86f, h * 0.66f)
                        quadraticTo(w * 0.94f, h * 0.70f, w, h * 0.88f)
                        lineTo(w, h)
                        close()
                    }
                    drawPath(
                        path = archPath,
                        brush = Brush.verticalGradient(listOf(selectedTheme.bgTop, selectedTheme.bgTop))
                    )
                    drawPath(
                        path = archPath,
                        color = selectedTheme.archBorder.copy(alpha = 0.85f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                // Subtle arabesque watermark pattern across lower board
                Canvas(modifier = Modifier.matchParentSize()) {
                    val step = 54.dp.toPx()
                    var y = 176.dp.toPx()
                    while (y < size.height) {
                        var x = 0f
                        while (x < size.width + step) {
                            drawCircle(
                                color = selectedTheme.primaryText.copy(alpha = 0.035f),
                                radius = step * 0.38f,
                                center = Offset(x, y),
                                style = Stroke(width = 1.dp.toPx())
                            )
                            x += step
                        }
                        y += step
                    }
                }

                // 2. Foreground Board Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Corner City Badge + Settings Trigger
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = selectedTheme.bgBottom.copy(alpha = 0.82f),
                            border = BorderStroke(0.8.dp, selectedTheme.archBorder.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = state.selectedCityNameAr,
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = KhalidArtFontFamily,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            onClick = onOpenSettings,
                            shape = CircleShape,
                            color = selectedTheme.bgBottom.copy(alpha = 0.82f),
                            border = BorderStroke(0.8.dp, selectedTheme.archBorder.copy(alpha = 0.55f)),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "تعديل أوقات الإقامة والأذان",
                                    tint = selectedTheme.timeAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Day of Week + Hijri & Gregorian Dates centered inside the Mihrab arch
                    Text(
                        text = dayOfWeekAr,
                        color = selectedTheme.timeAccent,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = KhalidArtFontFamily
                    )
                    if (state.timings.hijriDate.isNotBlank()) {
                        Text(
                            text = state.timings.hijriDate,
                            color = selectedTheme.primaryText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = KhalidArtFontFamily
                        )
                    }
                    Text(
                        text = gregorianDateAr,
                        color = selectedTheme.headerMuted,
                        fontSize = 13.sp,
                        fontFamily = KhalidArtFontFamily
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // HUGE Live Digital Clock with Seconds & AM/PM (exact Mosque Clock typography)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "$clockH12:$clockMin",
                                color = selectedTheme.primaryText,
                                fontSize = 54.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-1).sp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = clockSec,
                                    color = selectedTheme.primaryText.copy(alpha = 0.92f),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = selectedTheme.timeAccent.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = amPmText,
                                        color = selectedTheme.timeAccent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = KhalidArtFontFamily,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Quranic Verse / Supplication Banner framed in ornate brackets
                    Text(
                        text = if (isIqamahActive) {
                            "« الدعاء بين الأذان والإقامة لا يُرد »"
                        } else {
                            "﴿ ${MosqueVerses[verseIndex]} ﴾"
                        },
                        color = selectedTheme.primaryText.copy(alpha = 0.95f),
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = KhalidArtFontFamily,
                        textAlign = TextAlign.Center,
                        lineHeight = 25.sp,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Dramatic Live Iqamah Countdown Banner (matching Image 3!) OR Next Prayer Countdown Strip
                    if (isIqamahActive) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Black.copy(alpha = 0.28f),
                            border = BorderStroke(1.2.dp, selectedTheme.timeAccent.copy(alpha = 0.8f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "المتبقي لإقامة صلاة ${countdown.currentPrayerName}",
                                    color = selectedTheme.timeAccent,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = KhalidArtFontFamily
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = countdown.countdownText,
                                        color = selectedTheme.timeAccent,
                                        fontSize = 56.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = selectedTheme.highlightRowBg,
                            border = BorderStroke(0.9.dp, selectedTheme.archBorder.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (countdown.state == PrayerState.PRAYING) {
                                        "أُقيمت صلاة ${countdown.currentPrayerName}"
                                    } else {
                                        "المتبقي لصلاة ${countdown.nextPrayerName}"
                                    },
                                    color = selectedTheme.primaryText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = KhalidArtFontFamily
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = countdown.countdownText,
                                        color = selectedTheme.timeAccent,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // 3. Iconic 3-Column Mosque Table Header: الأذان | الصلاة | الإقامة
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "الأذان",
                            color = selectedTheme.headerMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = KhalidArtFontFamily,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "الصلاة",
                            color = selectedTheme.headerMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = KhalidArtFontFamily,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1.1f)
                        )
                        Text(
                            text = "الإقامة",
                            color = selectedTheme.headerMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = KhalidArtFontFamily,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(color = selectedTheme.archBorder.copy(alpha = 0.35f), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(4.dp))

                    // 4. Six Mosque Prayer Rows (Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha)
                    prayerRows.forEachIndexed { idx, (name, adhanTime24, iqamahOffset) ->
                        val isHighlighted = when (countdown.state) {
                            PrayerState.IQAMAH, PrayerState.PRAYING -> countdown.currentPrayerName == name
                            PrayerState.COUNTDOWN -> countdown.nextPrayerName == name
                        }
                        val adhan12 = formatAdhanTime12Hour(adhanTime24)
                        val iqamah12 = computeIqamahTime12Hour(adhanTime24, iqamahOffset)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isHighlighted) selectedTheme.highlightRowBg else Color.Transparent)
                                .then(
                                    if (isHighlighted) {
                                        Modifier.border(
                                            1.dp,
                                            selectedTheme.timeAccent.copy(alpha = 0.65f),
                                            RoundedCornerShape(14.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable(onClick = onOpenSettings)
                                .padding(horizontal = 8.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Adhan Time
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = adhan12,
                                    color = selectedTheme.timeAccent,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Prayer Name
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1.1f)
                            ) {
                                Text(
                                    text = name,
                                    color = selectedTheme.primaryText,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = KhalidArtFontFamily,
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Iqamah Time (+ minute offset badge)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = iqamah12,
                                        color = selectedTheme.timeAccent,
                                        fontSize = 23.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                Text(
                                    text = if (name == "الشروق") "الضحى +$iqamahOffset د" else "+$iqamahOffset د",
                                    color = selectedTheme.headerMuted.copy(alpha = 0.85f),
                                    fontSize = 10.sp,
                                    fontFamily = KhalidArtFontFamily
                                )
                            }
                        }

                        if (idx < prayerRows.lastIndex) {
                            HorizontalDivider(
                                color = selectedTheme.primaryText.copy(alpha = 0.08f),
                                thickness = 0.7.dp,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = selectedTheme.archBorder.copy(alpha = 0.35f), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Bottom Mosque Dhikr Strip (matching Image 1 & 2 footer)
                    Text(
                        text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
                        color = selectedTheme.primaryText.copy(alpha = 0.90f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = KhalidArtFontFamily,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // 5. Six Mosque Board Theme Swatch Selector (matching Image 2 multi-theme gallery!)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = androidx.compose.material3.MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "ثيمات لوحة ساعة المسجد",
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = KhalidArtFontFamily
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(MosqueBoardTheme.entries, key = { it.id }) { theme ->
                        val isSelected = theme == selectedTheme
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectTheme(theme) }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .testTag("mosque_theme_${theme.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom)))
                                    .border(
                                        width = if (isSelected) 2.6.dp else 1.2.dp,
                                        color = if (isSelected) theme.archBorder else theme.archBorder.copy(alpha = 0.55f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = theme.labelAr,
                                        tint = theme.timeAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = theme.labelAr,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = if (isSelected) 1f else 0.72f
                                ),
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontFamily = KhalidArtFontFamily
                            )
                        }
                    }
                }
            }
        }
    }
}
