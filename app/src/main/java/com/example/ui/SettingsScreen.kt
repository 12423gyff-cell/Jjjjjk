package com.example.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.SettingsManager
import com.example.prayer.PrayerViewModel
import com.example.ui.theme.BushraFontFamily
import com.example.ui.theme.QuranFontFamily

private data class AccentSwatch(
    val index: Int,
    val nameAr: String,
    val previewColor: Color
)

private data class WallpaperItem(
    val titleAr: String,
    val drawableRes: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    viewModel: ZikrViewModel = viewModel(),
    prayerViewModel: PrayerViewModel = viewModel()
) {
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager.getInstance(context) }

    val themeMode by settingsManager.themeMode.collectAsState()
    val textSizeMultiplier by settingsManager.textSizeMultiplier.collectAsState()
    val appBackgroundId by settingsManager.appBackgroundId.collectAsState()
    val accentColorIndex by settingsManager.appAccentColorIndex.collectAsState()
    val autoTurkishAdhanEnabled by settingsManager.autoTurkishAdhanEnabled.collectAsState()
    val autoIqamahEnabled by settingsManager.autoIqamahEnabled.collectAsState()
    val playingAudio by prayerViewModel.currentPlayingAudio.collectAsState()

    var showPrayerAdjustmentsDialog by remember { mutableStateOf(false) }

    val colors = MaterialTheme.colorScheme

    if (showPrayerAdjustmentsDialog) {
        PrayerAdjustmentsSettingsDialog(
            viewModel = prayerViewModel,
            onDismiss = { showPrayerAdjustmentsDialog = false }
        )
    }

    BackHandler(onBack = onBackClick)

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "الإعدادات",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = colors.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = colors.surface.copy(alpha = 0.90f),
                    titleContentColor = colors.onSurface,
                    navigationIconContentColor = colors.onSurface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. App Identity Hero Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = colors.surface.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, colors.secondary.copy(alpha = 0.35f)),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        border = BorderStroke(2.dp, colors.secondary),
                        modifier = Modifier.size(68.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo_1782755246317),
                            contentDescription = "شعار تطبيق حصن المسلم",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "حِصْنُ المُسْلِمِ",
                            fontFamily = QuranFontFamily,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.secondary
                        )
                        Text(
                            text = "أدعية وأذكار من الكتاب والسنة • ومواقيت الصلاة",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.secondaryContainer
                        ) {
                            Text(
                                text = "الإصدار 2.0 • محرك Adhan الفلكي",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // 2. Locked Theme Mode Selector (Dark / Light — independent of System Force Dark)
            SettingsCardContainer(
                title = "المظهر والسمة الثابتة",
                icon = Icons.Default.Contrast
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ThemePreviewOptionCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_dark_button"),
                        title = "الوضع الليلي",
                        subtitle = "داكن مريح للعين",
                        isSelected = themeMode == 2,
                        previewSurface = Color(0xFF0E1924),
                        previewCard = Color(0xFF1A2C3E),
                        previewAccent = Color(0xFFF3CA6C),
                        previewText = Color(0xFFF4F7FA),
                        onClick = { settingsManager.setThemeMode(2) }
                    )

                    ThemePreviewOptionCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_light_button"),
                        title = "الوضع النهاري",
                        subtitle = "فاتح عالي التباين",
                        isSelected = themeMode == 1,
                        previewSurface = Color(0xFFF8F4EC),
                        previewCard = Color(0xFFFFFFFF),
                        previewAccent = Color(0xFF9A6B00),
                        previewText = Color(0xFF14212E),
                        onClick = { settingsManager.setThemeMode(1) }
                    )
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.tertiaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = colors.onTertiaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "حماية التباين مفعلة: ألوان التطبيق ثابتة ولا تتأثر بالوضع الليلي التلقائي للجهاز",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onTertiaryContainer,
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            // 3. Prayer Times, Adhan & Iqamah Section
            SettingsCardContainer(
                title = "مواقيت الصلاة والأذان والإقامة",
                icon = Icons.Default.NotificationsActive
            ) {
                SettingsToggleRow(
                    title = "صوت الأذان التلقائي",
                    subtitle = "يؤذن تلقائياً بصوت القارئ عثمان بن مشعل الحداد عند دخول وقت الصلاة بدقة",
                    statusTag = if (autoTurkishAdhanEnabled) "مفعل" else "معطل",
                    isStatusPositive = autoTurkishAdhanEnabled,
                    isChecked = autoTurkishAdhanEnabled,
                    testTag = "toggle_auto_adhan",
                    onCheckedChange = { enabled ->
                        settingsManager.setAutoTurkishAdhanEnabled(enabled)
                        prayerViewModel.toggleAutoTurkishAdhan(enabled)
                    }
                )

                HorizontalDivider(
                    color = colors.outlineVariant,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )

                SettingsToggleRow(
                    title = "صوت الإقامة التلقائي",
                    subtitle = "تنبيه الإقامة تلقائياً بعد انتهاء المدة المحددة لكل فريضة",
                    statusTag = if (autoIqamahEnabled) "مفعل" else "معطل",
                    isStatusPositive = autoIqamahEnabled,
                    isChecked = autoIqamahEnabled,
                    testTag = "toggle_auto_iqamah",
                    onCheckedChange = { enabled ->
                        settingsManager.setAutoIqamahEnabled(enabled)
                        prayerViewModel.toggleAutoIqamah(enabled)
                    }
                )

                HorizontalDivider(
                    color = colors.outlineVariant,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )

                // Open Prayer Adjustments Dialog
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPrayerAdjustmentsDialog = true }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .testTag("open_prayer_adjustments_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            text = "طريقة الحساب وتعديل الدقائق والإقامة",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.secondary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "اختيار الهيئة الفلكية، مذهب العصر، تعديل دقائق الأذان، ومدة الإقامة",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.secondaryContainer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "فتح الإعدادات",
                                tint = colors.onSecondaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = colors.outlineVariant,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )

                // Audio Test Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (playingAudio?.isAdhan == true) {
                        Button(
                            onClick = { prayerViewModel.stopAudio() },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_stop_adhan_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.error,
                                contentColor = colors.onError
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إيقاف الأذان", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { prayerViewModel.playAdhanPreview() },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_preview_adhan_button"),
                            border = BorderStroke(1.2.dp, colors.secondary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.secondary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تجربة الأذان", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (playingAudio != null && playingAudio?.isAdhan == false) {
                        Button(
                            onClick = { prayerViewModel.stopAudio() },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_stop_iqamah_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.error,
                                contentColor = colors.onError
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إيقاف الإقامة", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { prayerViewModel.playIqamahPreview() },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_preview_iqamah_button"),
                            border = BorderStroke(1.2.dp, colors.tertiary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.tertiary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تجربة الإقامة", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 4. Accent Color Swatches
            SettingsCardContainer(
                title = "ألوان اللمسات والأزرار",
                icon = Icons.Default.Palette
            ) {
                val swatches = remember {
                    listOf(
                        AccentSwatch(0, "ذهبي", Color(0xFFD4A024)),
                        AccentSwatch(1, "أزرق ملكي", Color(0xFF2563EB)),
                        AccentSwatch(2, "سماوي", Color(0xFF0284C7)),
                        AccentSwatch(3, "قرمزي", Color(0xFFDC2626)),
                        AccentSwatch(4, "زمردي", Color(0xFF16A34A)),
                        AccentSwatch(5, "رمادي", Color(0xFF64748B))
                    )
                }

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(swatches) { swatch ->
                        val selected = accentColorIndex == swatch.index
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { settingsManager.setAppAccentColorIndex(swatch.index) }
                                .padding(4.dp)
                                .testTag("accent_color_${swatch.index}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(swatch.previewColor)
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) colors.onSurface else colors.outlineVariant,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = swatch.nameAr,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Text(
                                text = swatch.nameAr,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) colors.secondary else colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 5. Wallpaper Gallery Carousel
            SettingsCardContainer(
                title = "خلفية التطبيق",
                icon = Icons.Default.Wallpaper
            ) {
                val wallpapers = remember {
                    listOf(
                        WallpaperItem("الأساسية الذهبية", R.drawable.home_bg_1782755258565),
                        WallpaperItem("المخصصة 1", R.drawable.custom_bg_1),
                        WallpaperItem("المخصصة 2", R.drawable.custom_bg_2),
                        WallpaperItem("المخصصة 3", R.drawable.custom_bg_3),
                        WallpaperItem("المخصصة 4", R.drawable.custom_bg_4),
                        WallpaperItem("المخصصة 5", R.drawable.custom_bg_5),
                        WallpaperItem("الخط الأخضر", R.drawable.bg_green_calligraphy_1783794161261),
                        WallpaperItem("الحجر العتيق", R.drawable.bg_vintage_gray_1783794178923),
                        WallpaperItem("الخط الدافئ", R.drawable.bg_brown_brush_1783794190746),
                        WallpaperItem("السجاد الإسلامي", R.drawable.bg_blue_carpet_1783794200379),
                        WallpaperItem("الزخرفة الحمراء", R.drawable.bg_red_mandala_1783794216804),
                        WallpaperItem("الذهبي الدائري", R.drawable.bg_dark_gold_1783794238721),
                        WallpaperItem("البلاط الأندلسي", R.drawable.bg_blue_gold_tiles_1783794980161)
                    )
                }

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(wallpapers) { item ->
                        val isSelected = appBackgroundId == item.drawableRes
                        Box(
                            modifier = Modifier
                                .size(width = 96.dp, height = 132.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) colors.secondary else colors.outlineVariant,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { settingsManager.setAppBackgroundId(item.drawableRes) }
                        ) {
                            Image(
                                painter = painterResource(id = item.drawableRes),
                                contentDescription = item.titleAr,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0xCC060E16))
                                        )
                                    )
                                    .padding(horizontal = 6.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = item.titleAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (isSelected) {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.secondary,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(24.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "محدد",
                                            tint = colors.onSecondary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. Font Size & Dual-Font Live Preview
            SettingsCardContainer(
                title = "حجم الخط ومعاينة الخطوط",
                icon = Icons.Default.FormatSize
            ) {
                val sizes = listOf(
                    1.0f to "عادي 100%",
                    1.2f to "كبير 120%",
                    1.4f to "كبير جداً 140%"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sizes.forEach { (multiplier, label) ->
                        val isSelected = textSizeMultiplier == multiplier
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { settingsManager.setTextSizeMultiplier(multiplier) }
                                .testTag("font_size_${(multiplier * 100).toInt()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) colors.secondary else colors.surfaceContainerLow,
                            contentColor = if (isSelected) colors.onSecondary else colors.onSurface,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) colors.secondary else colors.outlineVariant
                            )
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Live Preview Box
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "﴿ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ ﴾",
                            fontFamily = QuranFontFamily,
                            fontSize = (20f * textSizeMultiplier).sp,
                            lineHeight = (32f * textSizeMultiplier).sp,
                            color = colors.secondary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "معاينة خط واجهة التطبيق والأذكار بالحجم المختار",
                            fontFamily = BushraFontFamily,
                            fontSize = (14f * textSizeMultiplier).sp,
                            color = colors.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // 7. Data Management
            SettingsCardContainer(
                title = "إدارة البيانات والعدادات",
                icon = Icons.Default.Storage
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.resetCounters()
                            Toast.makeText(context, "تم تصفير جميع عدادات الأذكار بنجاح", Toast.LENGTH_SHORT).show()
                        }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .testTag("reset_azkar_counters_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "تصفير جميع عدادات الأذكار",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        Text(
                            text = "إعادة تعيين عداد التسبيح والأذكار اليومية إلى الصفر",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = colors.errorContainer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = "تصفير العدادات",
                                tint = colors.onErrorContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // 8. Acknowledgment Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, colors.secondary.copy(alpha = 0.30f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = colors.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "كلمة شكر وتقدير",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                    }
                    Text(
                        text = "تسجيلات الأذان والإقامة في التطبيق بصوت القارئ عثمان بن مشعل الحداد حفظه الله وبارك فيه وفي والديه، سائلين الله تعالى أن يجعله في ميزان حسناتهم ونفعاً للمسلمين.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        lineHeight = 22.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

@Composable
private fun SettingsCardContainer(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.secondary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground
            )
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = colors.surface.copy(alpha = 0.95f),
            border = BorderStroke(1.dp, colors.outlineVariant),
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(vertical = 8.dp),
                content = content
            )
        }
    }
}

@Composable
private fun ThemePreviewOptionCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    previewSurface: Color,
    previewCard: Color,
    previewAccent: Color,
    previewText: Color,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) colors.secondaryContainer else colors.surfaceContainerLow,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) colors.secondary else colors.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Mini UI preview swatch
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(previewSurface)
                    .border(1.dp, previewAccent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(previewAccent)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(previewCard)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(previewText.copy(alpha = 0.7f))
                        )
                    }
                }
                if (isSelected) {
                    Surface(
                        shape = CircleShape,
                        color = colors.secondary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(20.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "محدد",
                                tint = colors.onSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) colors.secondary else colors.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String? = null,
    statusTag: String? = null,
    isStatusPositive: Boolean = true,
    isChecked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!isChecked) }
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
                if (statusTag != null) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isStatusPositive) colors.tertiaryContainer else colors.surfaceContainerHighest
                    ) {
                        Text(
                            text = statusTag,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isStatusPositive) colors.onTertiaryContainer else colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    lineHeight = 20.sp
                )
            }
        }

        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onSecondary,
                checkedTrackColor = colors.secondary,
                uncheckedThumbColor = colors.onSurfaceVariant,
                uncheckedTrackColor = colors.surfaceContainerHighest,
                uncheckedBorderColor = colors.outline
            )
        )
    }
}
