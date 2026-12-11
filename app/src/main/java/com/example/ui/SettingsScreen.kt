package com.example.ui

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prayer.CalculationMethodOption
import com.example.ui.theme.APP_WALLPAPERS
import com.example.ui.theme.AppFontOption
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.VESTERBRO_FEATURE_SETTINGS
import com.example.ui.theme.resolveFontPair

@Composable
fun SettingsScreen(
    state: MainAppState,
    onSetThemeMode: (String) -> Unit,
    onSelectWallpaper: (String) -> Unit,
    onSelectPalette: (String) -> Unit,
    onSetFontOption: (AppFontOption) -> Unit,
    onSetFontSize: (Float) -> Unit,
    onSetVibration: (Boolean) -> Unit,
    onSetCalcMethod: (CalculationMethodOption) -> Unit,
    onSetHanafiAsr: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val activePalette = LocalAppPalette.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "الإعدادات والمظهر",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "اختر الخلفية الأساسية، لوحة الألوان، وخط التطبيق الموحّد",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 12 Curated 2K Wallpapers Studio
        item {
            SettingsSectionCard(title = "الخلفيات الأساسية للتطبيق (12 خلفية)") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "تظهر الخلفية في الرئيسية والأذكار والقرآن والأدعية مع تكيّف تلقائي لألوان التطبيق والعداد.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(APP_WALLPAPERS, key = { it.id }) { wp ->
                            val isSelected = state.selectedWallpaper.id == wp.id
                            Box(
                                modifier = Modifier
                                    .width(126.dp)
                                    .height(178.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onSelectWallpaper(wp.id) }
                                    .testTag("wallpaper_item_${wp.id}")
                            ) {
                                Image(
                                    painter = painterResource(id = wp.drawableRes),
                                    contentDescription = wp.arabicName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, Color(0xCC0A0E14))
                                            )
                                        )
                                )
                                Surface(
                                    modifier = Modifier.fillMaxSize(),
                                    color = Color.Transparent,
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) wp.palette.accent else Color.White.copy(alpha = 0.25f)
                                    )
                                ) {}

                                if (isSelected) {
                                    Surface(
                                        shape = CircleShape,
                                        color = wp.palette.accent,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .size(28.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "محددة",
                                                tint = Color(0xFF0E1117),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(wp.palette.primaryDark)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(wp.palette.accent)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(wp.palette.secondaryDark)
                                        )
                                    }
                                    Text(
                                        text = wp.arabicName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dynamic Palette Picker (Auto with Wallpaper + Manual Override across all 12 Palettes)
        item {
            SettingsSectionCard(title = "ألوان التطبيق والعداد والأزرار العائمة") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val isAuto = state.selectedPaletteId == "auto"
                    Surface(
                        onClick = { onSelectPalette("auto") },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isAuto) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.2.dp,
                            if (isAuto) activePalette.accent else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("palette_auto_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = activePalette.accent
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "تلقائي حسب الخلفية المختارة",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "اللون النشط: ${state.selectedWallpaper.palette.arabicName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isAuto) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "مفعّل",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Text(
                        text = "أو اختر لوحة ألوان مخصصة يدوياً:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(APP_WALLPAPERS, key = { "pal_${it.id}" }) { wp ->
                            val pal = wp.palette
                            val selected = state.selectedPaletteId == pal.id
                            Surface(
                                onClick = { onSelectPalette(pal.id) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (selected) 1.8.dp else 1.dp,
                                    color = if (selected) pal.accent else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier.testTag("palette_manual_${pal.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(pal.primaryDark)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(pal.accent)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(pal.counterGlow)
                                        )
                                    }
                                    Text(
                                        text = pal.arabicName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Light / Dark / System Mode
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("dark" to "ليلي", "light" to "نهاري", "system" to "تلقائي").forEach { (id, label) ->
                            FilterChip(
                                selected = state.themeMode == id,
                                onClick = { onSetThemeMode(id) },
                                label = { Text(label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Unified App Font Selector (Default: Vesterbro with OpenType salt)
        item {
            SettingsSectionCard(title = "خط التطبيق الموحّد") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppFontOption.entries.forEach { option ->
                        val selected = state.fontOption == option
                        val (_, previewFamily) = resolveFontPair(option)
                        val featureSettings = if (option == AppFontOption.VESTERBRO) {
                            VESTERBRO_FEATURE_SETTINGS
                        } else null
                        Surface(
                            onClick = { onSetFontOption(option) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) activePalette.accent else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("font_option_${option.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selected, onClick = { onSetFontOption(option) })
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = option.arabicName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = option.previewSample,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = previewFamily,
                                            fontSize = 17.sp,
                                            fontFeatureSettings = featureSettings
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Font Size Control
        item {
            SettingsSectionCard(title = "حجم خط القراءة (${state.fontSizeSp.toInt()} نقطة)") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = state.fontSizeSp.sp,
                            lineHeight = (state.fontSizeSp * 1.7f).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Slider(
                        value = state.fontSizeSp,
                        onValueChange = onSetFontSize,
                        valueRange = 16f..34f,
                        modifier = Modifier.testTag("settings_font_size_slider")
                    )
                }
            }
        }

        // Haptics
        item {
            SettingsSectionCard(title = "التفاعل الحسي") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("الاهتزاز عند التسبيح والعدّ", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "تغذية لمسية لطيفة عند نقر الأذكار والخرزات",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state.vibrationEnabled,
                        onCheckedChange = onSetVibration,
                        modifier = Modifier.testTag("settings_vibration_switch")
                    )
                }
            }
        }

        // Prayer Calculation Method
        item {
            SettingsSectionCard(title = "حساب مواقيت الصلاة") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalculationMethodOption.entries.forEach { method ->
                        val selected = state.calculationMethod == method
                        Surface(
                            onClick = { onSetCalcMethod(method) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selected, onClick = { onSetCalcMethod(method) })
                                Text(method.arabicName, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("المذهب الحنفي لصلاة العصر", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "عند التفعيل يُحسب العصر بظل المثلين",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = state.hanafiAsr, onCheckedChange = onSetHanafiAsr)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}
