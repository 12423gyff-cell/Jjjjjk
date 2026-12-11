package com.example.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.prayer.ARAB_CITIES
import com.example.prayer.CityPreset
import com.example.prayer.PrayerAudioPlayer
import com.example.prayer.PrayerCalculator
import com.example.prayer.PrayerEntry
import com.example.prayer.rememberCompassAzimuth
import com.example.ui.theme.AntiqueGold
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Locale

enum class MosqueBoardTheme(
    val id: String,
    val arabicName: String,
    val drawableRes: Int,
    val isLightSurface: Boolean,
    val accentGold: Color
) {
    ROYAL_BLUE(
        "royal_blue",
        "الأزرق الملكي",
        R.drawable.img_mosque_board_royal_blue_1796837409539,
        false,
        Color(0xFFF3D57B)
    ),
    EMERALD_TEAL(
        "emerald_teal",
        "الزمردي المذهب",
        R.drawable.img_mosque_board_emerald_teal_1796837411336,
        false,
        Color(0xFFF5D87E)
    ),
    CRIMSON_GOLD(
        "crimson_gold",
        "العنابي الملكي",
        R.drawable.img_mosque_board_crimson_gold_1796837411752,
        false,
        Color(0xFFF7DC88)
    ),
    MIDNIGHT_BLACK(
        "midnight_black",
        "الأسود الفاخر",
        R.drawable.img_mosque_board_midnight_black_1796837415801,
        false,
        Color(0xFFE6C668)
    ),
    IVORY_GOLD(
        "ivory_gold",
        "الأبيض العاجي",
        R.drawable.img_mosque_board_ivory_gold_1796837415784,
        true,
        Color(0xFF9C7A1F)
    );

    companion object {
        fun forPrayerKey(key: String): MosqueBoardTheme = when (key) {
            "fajr" -> ROYAL_BLUE
            "sunrise", "dhuhr" -> IVORY_GOLD
            "asr" -> EMERALD_TEAL
            "maghrib" -> CRIMSON_GOLD
            else -> MIDNIGHT_BLACK
        }

        fun fromId(id: String): MosqueBoardTheme? = entries.firstOrNull { it.id == id }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun PrayerTimesScreen(
    state: MainAppState,
    onSelectCity: (CityPreset) -> Unit,
    onUpdateCoordinates: (String, Double, Double) -> Unit,
    onUpdateIqamahOffset: (String, Int) -> Unit,
    onSetMosqueThemeMode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var isAudioPlaying by remember { mutableStateOf(PrayerAudioPlayer.isPlaying()) }
    var showCityDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showQiblaDialog by remember { mutableStateOf(false) }
    var editingIqamahPrayer by remember { mutableStateOf<PrayerEntry?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            isAudioPlaying = PrayerAudioPlayer.isPlaying()
            delay(1000L)
        }
    }

    fun fetchGpsLocation() {
        val fused = LocationServices.getFusedLocationProviderClient(context)
        fused.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                val cityLabel = try {
                    @Suppress("DEPRECATION")
                    val list = Geocoder(context, Locale("ar")).getFromLocation(loc.latitude, loc.longitude, 1)
                    list?.firstOrNull()?.locality
                        ?: list?.firstOrNull()?.adminArea
                        ?: "موقعي الحالي"
                } catch (_: Exception) {
                    "موقعي الحالي"
                }
                onUpdateCoordinates(cityLabel, loc.latitude, loc.longitude)
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) fetchGpsLocation()
    }

    val schedule = state.prayerSchedule
    val activeKey = if (schedule != null) PrayerCalculator.currentPrayerKey(schedule, now.toLocalTime()) else "fajr"
    val boardTheme = remember(state.mosqueThemeMode, activeKey) {
        if (state.mosqueThemeMode == "auto") MosqueBoardTheme.forPrayerKey(activeKey)
        else MosqueBoardTheme.fromId(state.mosqueThemeMode) ?: MosqueBoardTheme.forPrayerKey(activeKey)
    }

    val textPrimary = if (boardTheme.isLightSurface) Color(0xFF1A1E2E) else Color.White
    val textSecondary = if (boardTheme.isLightSurface) Color(0xFF475066) else Color(0xFFDDE5F4)
    val panelBg = if (boardTheme.isLightSurface) Color(0xDDFBF7EE) else Color(0xAA081122)
    val rowBg = if (boardTheme.isLightSurface) Color(0xCCFFFFFF) else Color(0x880D1B34)

    val (countdownLabel, countdownSec) = if (schedule != null) {
        PrayerCalculator.determineNextEvent(schedule, now)
    } else {
        "مواقيت الصلاة" to 0L
    }
    val cdHours = countdownSec / 3600
    val cdMins = (countdownSec % 3600) / 60
    val cdSecs = countdownSec % 60
    val countdownFormatted = String.format(Locale.US, "%02d:%02d:%02d", cdHours, cdMins, cdSecs)

    val liveClockText = remember(now) {
        val t = now.toLocalTime()
        val h12 = when {
            t.hour == 0 -> 12
            t.hour > 12 -> t.hour - 12
            else -> t.hour
        }
        String.format(Locale.US, "%02d:%02d:%02d", h12, t.minute, t.second)
    }
    val amPm = if (now.hour < 12) "ص" else "م"

    Box(modifier = modifier.fillMaxSize()) {
        // High-resolution Mosque Board Background
        Image(
            painter = painterResource(id = boardTheme.drawableRes),
            contentDescription = "لوحة مواقيت الصلاة للمسجد",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (boardTheme.isLightSurface) {
                        Brush.verticalGradient(listOf(Color(0x55FFFDF7), Color(0xAAFAF3E3)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0x77050B18), Color(0xCC060D1E)))
                    }
                )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Controls: City + GPS + Qibla + Theme Switcher
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { showCityDialog = true },
                        shape = RoundedCornerShape(50),
                        color = panelBg,
                        border = BorderStroke(1.dp, boardTheme.accentGold.copy(alpha = 0.6f)),
                        modifier = Modifier.testTag("prayer_city_selector")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "المدينة",
                                tint = boardTheme.accentGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = state.cityName,
                                style = MaterialTheme.typography.titleSmall,
                                color = textPrimary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BoardActionCircle(
                            bg = panelBg,
                            border = boardTheme.accentGold,
                            testTag = "prayer_gps_btn",
                            onClick = {
                                val hasFine = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                val hasCoarse = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasFine || hasCoarse) fetchGpsLocation()
                                else locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        ) {
                            Icon(Icons.Default.MyLocation, contentDescription = "تحديد الموقع", tint = boardTheme.accentGold)
                        }

                        BoardActionCircle(
                            bg = panelBg,
                            border = boardTheme.accentGold,
                            testTag = "prayer_qibla_btn",
                            onClick = { showQiblaDialog = true }
                        ) {
                            Icon(Icons.Default.Explore, contentDescription = "القبلة", tint = boardTheme.accentGold)
                        }

                        BoardActionCircle(
                            bg = panelBg,
                            border = boardTheme.accentGold,
                            testTag = "prayer_theme_btn",
                            onClick = { showThemeDialog = true }
                        ) {
                            Icon(Icons.Default.Palette, contentDescription = "ثيم اللوحة", tint = boardTheme.accentGold)
                        }
                    }
                }
            }

            // Mosque Digital Clock & Hijri/Gregorian Hero Plaque
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = panelBg,
                    border = BorderStroke(1.5.dp, boardTheme.accentGold.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (schedule != null) {
                            Text(
                                text = "${schedule.weekdayArabic} • ${schedule.hijriFormatted}",
                                style = MaterialTheme.typography.titleMedium,
                                color = boardTheme.accentGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = schedule.gregorianFormatted,
                                style = MaterialTheme.typography.bodySmall,
                                color = textSecondary
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = liveClockText,
                                style = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp),
                                color = textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = amPm,
                                style = MaterialTheme.typography.titleMedium,
                                color = boardTheme.accentGold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = boardTheme.accentGold.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, boardTheme.accentGold.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "$countdownLabel : $countdownFormatted",
                                style = MaterialTheme.typography.titleSmall,
                                color = textPrimary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Mosque Board Schedule Table: الصلاة | الأذان | الإقامة
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = panelBg,
                    border = BorderStroke(1.2.dp, boardTheme.accentGold.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        // Header Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الصلاة",
                                style = MaterialTheme.typography.titleSmall,
                                color = boardTheme.accentGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1.2f)
                            )
                            Text(
                                text = "الأذان",
                                style = MaterialTheme.typography.titleSmall,
                                color = boardTheme.accentGold,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "الإقامة",
                                style = MaterialTheme.typography.titleSmall,
                                color = boardTheme.accentGold,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1.1f)
                            )
                        }

                        HorizontalDivider(color = boardTheme.accentGold.copy(alpha = 0.35f))
                        Spacer(modifier = Modifier.height(6.dp))

                        schedule?.prayers?.forEach { entry ->
                            val isCurrent = entry.key == activeKey
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isCurrent) boardTheme.accentGold.copy(alpha = 0.24f) else rowBg,
                                border = if (isCurrent) BorderStroke(1.5.dp, boardTheme.accentGold) else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable(enabled = entry.iqamahTime != null) {
                                        editingIqamahPrayer = entry
                                    }
                                    .testTag("prayer_row_${entry.key}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = entry.arabicName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1.2f)
                                    )
                                    Text(
                                        text = PrayerCalculator.formatTime12Ar(entry.adhanTime),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = textPrimary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(
                                        modifier = Modifier.weight(1.1f),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (entry.iqamahTime != null) {
                                            Text(
                                                text = PrayerCalculator.formatTime12Ar(entry.iqamahTime),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = boardTheme.accentGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "تعديل الإقامة",
                                                tint = textSecondary.copy(alpha = 0.7f),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        } else {
                                            Text(
                                                text = "—",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = textSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "انقر على أي صلاة لتعديل فارق الإقامة يدوياً • الطريقة: ${state.calculationMethod.arabicName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Adhan & Iqamah Audio Controls
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = {
                            if (isAudioPlaying) {
                                PrayerAudioPlayer.stop()
                                isAudioPlaying = false
                            } else {
                                isAudioPlaying = true
                                PrayerAudioPlayer.playAdhan(context) { isAudioPlaying = false }
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = panelBg,
                        border = BorderStroke(1.dp, boardTheme.accentGold.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("play_adhan_btn")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isAudioPlaying) Icons.Default.Stop else Icons.Default.VolumeUp,
                                contentDescription = "الأذان",
                                tint = boardTheme.accentGold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isAudioPlaying) "إيقاف الصوت" else "سماع الأذان",
                                style = MaterialTheme.typography.labelLarge,
                                color = textPrimary
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            isAudioPlaying = true
                            PrayerAudioPlayer.playIqamah(context) { isAudioPlaying = false }
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = panelBg,
                        border = BorderStroke(1.dp, boardTheme.accentGold.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("play_iqamah_btn")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "الإقامة",
                                tint = boardTheme.accentGold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "سماع الإقامة",
                                style = MaterialTheme.typography.labelLarge,
                                color = textPrimary
                            )
                        }
                    }
                }
            }
        }
    }

    // Edit Iqamah Offset Dialog
    editingIqamahPrayer?.let { prayer ->
        var minutes by remember(prayer.key) { mutableStateOf(prayer.iqamahOffsetMinutes.toFloat()) }
        AlertDialog(
            onDismissRequest = { editingIqamahPrayer = null },
            title = { Text("تعديل وقت إقامة ${prayer.arabicName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "الفارق بعد الأذان: ${minutes.toInt()} دقيقة",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Slider(
                        value = minutes,
                        onValueChange = { minutes = it },
                        valueRange = 5f..45f,
                        steps = 39
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateIqamahOffset(prayer.key, minutes.toInt())
                    editingIqamahPrayer = null
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { editingIqamahPrayer = null }) { Text("إلغاء") }
            }
        )
    }

    // Mosque Theme Picker Dialog (Auto by prayer time OR manual)
    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("خلفية لوحة مواقيت الصلاة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = {
                            onSetMosqueThemeMode("auto")
                            showThemeDialog = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (state.mosqueThemeMode == "auto") MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "تلقائي حسب وقت الصلاة (موصى به)",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                    MosqueBoardTheme.entries.forEach { t ->
                        Surface(
                            onClick = {
                                onSetMosqueThemeMode(t.id)
                                showThemeDialog = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (state.mosqueThemeMode == t.id) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = t.arabicName,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) { Text("إغلاق") }
            }
        )
    }

    // City Picker Dialog
    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text("اختر المدينة") },
            text = {
                LazyColumn(
                    modifier = Modifier.height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(ARAB_CITIES, key = { it.nameAr }) { city ->
                        Surface(
                            onClick = {
                                onSelectCity(city)
                                showCityDialog = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (city.nameAr == state.cityName) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(city.nameAr, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    city.countryAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityDialog = false }) { Text("إغلاق") }
            }
        )
    }

    // Live Qibla Compass Dialog
    if (showQiblaDialog && schedule != null) {
        QiblaCompassDialog(
            qiblaBearing = schedule.qiblaBearingDegrees,
            cityName = state.cityName,
            onDismiss = { showQiblaDialog = false }
        )
    }
}

@Composable
private fun BoardActionCircle(
    bg: Color,
    border: Color,
    testTag: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.dp, border.copy(alpha = 0.6f)),
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun QiblaCompassDialog(
    qiblaBearing: Double,
    cityName: String,
    onDismiss: () -> Unit
) {
    val azimuth by rememberCompassAzimuth()
    val needleAngle = (qiblaBearing.toFloat() - azimuth + 360f) % 360f

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اتجاه القبلة • $cityName") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = size.minDimension / 2f - 10f
                        val c = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(
                            color = AntiqueGold.copy(alpha = 0.25f),
                            radius = r,
                            center = c,
                            style = Stroke(width = 6f)
                        )
                        rotate(degrees = needleAngle, pivot = c) {
                            drawLine(
                                color = AntiqueGold,
                                start = c,
                                end = Offset(c.x, c.y - r * 0.82f),
                                strokeWidth = 10f,
                                cap = StrokeCap.Round
                            )
                            drawCircle(
                                color = Color(0xFF147A5E),
                                radius = 16f,
                                center = Offset(c.x, c.y - r * 0.82f)
                            )
                        }
                        drawCircle(color = AntiqueGold, radius = 10f, center = c)
                    }
                }
                Text(
                    text = "زاوية القبلة: ${qiblaBearing.toInt()}° من الشمال",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("تم") }
        }
    )
}
