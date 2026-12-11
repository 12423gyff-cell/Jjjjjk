package com.example.ui

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.QuranRepository
import com.example.model.Zikr
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.QuranOrnamentFontFamily
import com.example.ui.theme.QuranGlyphs
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZikrListScreen(
    title: String,
    azkar: List<Zikr>,
    state: MainAppState,
    onBack: () -> Unit,
    onIncrement: (Int, Int) -> Unit,
    onResetOne: (Int) -> Unit,
    onResetAll: (() -> Unit)? = null,
    onToggleFavorite: (Int) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val palette = LocalAppPalette.current
    val isDark = LocalIsDarkTheme.current

    WallpaperBackdrop(wallpaper = state.selectedWallpaper) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("zikr_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    actions = {
                        if (onResetAll != null) {
                            IconButton(
                                onClick = onResetAll,
                                modifier = Modifier.testTag("zikr_reset_all_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "إعادة ضبط الباب",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = if (isDark) palette.surfaceDark.copy(alpha = 0.94f)
                        else palette.surfaceLight.copy(alpha = 0.94f),
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        ) { innerPadding ->
            if (azkar.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = "لا توجد أذكار محفوظة في هذه القائمة بعد",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 14.dp,
                        bottom = 32.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    itemsIndexed(azkar, key = { idx, z -> "${z.id}_$idx" }) { index, zikr ->
                        val currentCount = state.progressMap[zikr.id] ?: 0
                        val isDone = currentCount >= zikr.count
                        val isFav = state.favoriteIds.contains(zikr.id)

                        ZikrLuxuryCard(
                            orderNumber = index + 1,
                            totalInChapter = azkar.size,
                            zikr = zikr,
                            currentCount = currentCount,
                            isDone = isDone,
                            isFavorite = isFav,
                            fontSizeSp = state.fontSizeSp,
                            onTapCount = {
                                if (state.vibrationEnabled) {
                                    haptic.performHapticFeedback(
                                        if (currentCount + 1 >= zikr.count) HapticFeedbackType.LongPress
                                        else HapticFeedbackType.TextHandleMove
                                    )
                                }
                                onIncrement(zikr.id, zikr.count)
                            },
                            onReset = { onResetOne(zikr.id) },
                            onToggleFavorite = { onToggleFavorite(zikr.id) },
                            onShare = {
                                val shareBody = buildString {
                                    appendLine(zikr.category)
                                    appendLine()
                                    appendLine(zikr.text)
                                    if (zikr.hadithSource.isNotBlank()) {
                                        appendLine()
                                        appendLine("التخريج: ${zikr.hadithSource}")
                                    }
                                }
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareBody)
                                }
                                context.startActivity(Intent.createChooser(intent, "مشاركة الذكر"))
                            },
                            onSaveCard = {
                                val sub = zikr.hadithSource.ifBlank { zikr.description }
                                val ok = ZikrCardImageExporter.saveCardToGallery(
                                    context = context,
                                    title = zikr.category.ifBlank { title },
                                    zikrText = zikr.text,
                                    subtitle = sub,
                                    isDark = isDark
                                )
                                Toast.makeText(
                                    context,
                                    if (ok) R.string.card_saved_success else R.string.card_saved_error,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ZikrLuxuryCard(
    orderNumber: Int,
    totalInChapter: Int,
    zikr: Zikr,
    currentCount: Int,
    isDone: Boolean,
    isFavorite: Boolean,
    fontSizeSp: Float,
    onTapCount: () -> Unit,
    onReset: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onSaveCard: () -> Unit
) {
    val palette = LocalAppPalette.current
    val isDark = LocalIsDarkTheme.current
    val accent = palette.accent
    val primary = MaterialTheme.colorScheme.primary
    val remaining = (zikr.count - currentCount).coerceAtLeast(0)
    val progress = (currentCount.toFloat() / zikr.count.coerceAtLeast(1)).coerceIn(0f, 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("zikr_card_${zikr.id}"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) palette.cardDark else palette.cardLight
        ),
        border = BorderStroke(
            width = if (isDone) 1.8.dp else 1.2.dp,
            color = if (isDone) palette.secondaryDark else accent.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Utility Bar (Order Pill + Action Buttons)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = primary.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, primary.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "الذكر ${QuranRepository.toArabicDigits(orderNumber)} من ${QuranRepository.toArabicDigits(totalInChapter)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onSaveCard,
                        modifier = Modifier.testTag("zikr_save_card_${zikr.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "حفظ كبطاقة في المعرض",
                            tint = primary
                        )
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("zikr_share_${zikr.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "مشاركة",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("zikr_fav_${zikr.id}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "المفضلة",
                            tint = if (isFavorite) accent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Subtle Islamic ornament divider
            Text(
                text = QuranGlyphs.ROSETTE_DIVIDER,
                fontFamily = QuranOrnamentFontFamily,
                fontSize = 20.sp,
                color = accent.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
            )

            // Main Zikr Text (tappable to count)
            Text(
                text = zikr.text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.85f).sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onTapCount)
                    .padding(vertical = 8.dp, horizontal = 6.dp)
            )

            // Fixed Full-Width Hadith Grading / Takhrij Box (Zero vertical squeezing!)
            val hasDetails = zikr.description.isNotBlank() ||
                zikr.hadithSource.isNotBlank() ||
                zikr.hadithGrading.isNotBlank() ||
                zikr.hadithContext.isNotBlank()

            if (hasDetails) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isDark) palette.surfaceDark.copy(alpha = 0.65f)
                    else palette.surfaceLight.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (zikr.hadithGrading.isNotBlank() || zikr.hadithSource.isNotBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                if (zikr.hadithGrading.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = accent.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                                    ) {
                                        Text(
                                            text = zikr.hadithGrading,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (zikr.hadithSource.isNotBlank()) {
                            Text(
                                text = zikr.hadithSource,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (zikr.description.isNotBlank()) {
                            Text(
                                text = zikr.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (zikr.hadithContext.isNotBlank()) {
                            Text(
                                text = zikr.hadithContext,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Adaptive Wallpaper-Colored Luxury Squircle + Circular Ring Counter & Reset Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Spacer placeholder on the right to keep counter centered visually
                Spacer(modifier = Modifier.size(52.dp))
                Spacer(modifier = Modifier.width(16.dp))

                AdaptiveZikrCounterButton(
                    remaining = remaining,
                    progress = progress,
                    isDone = isDone,
                    zikrId = zikr.id,
                    onTap = onTapCount
                )

                Spacer(modifier = Modifier.width(16.dp))

                // Matching Wallpaper-Adapted Reset Button
                Surface(
                    onClick = onReset,
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDark) palette.counterOuterDark.copy(alpha = 0.9f)
                    else palette.counterOuterLight,
                    border = BorderStroke(1.2.dp, palette.counterGlow.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("zikr_reset_${zikr.id}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "إعادة العداد",
                            tint = primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Clean Completion Status Pill (Zero overlap!)
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isDone) palette.counterGlow.copy(alpha = 0.22f)
                else primary.copy(alpha = 0.14f),
                border = BorderStroke(
                    1.dp,
                    if (isDone) palette.counterGlow else primary.copy(alpha = 0.4f)
                )
            ) {
                Text(
                    text = if (isDone) {
                        "تم إتمام الذكر (${QuranRepository.toArabicDigits(currentCount)} من ${QuranRepository.toArabicDigits(zikr.count)})"
                    } else {
                        "المنجز: ${QuranRepository.toArabicDigits(currentCount)} من ${QuranRepository.toArabicDigits(zikr.count)}"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isDone) palette.counterGlow else primary,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun AdaptiveZikrCounterButton(
    remaining: Int,
    progress: Float,
    isDone: Boolean,
    zikrId: Int,
    onTap: () -> Unit
) {
    val palette = LocalAppPalette.current
    val isDark = LocalIsDarkTheme.current
    val ringColor = if (isDone) palette.secondaryDark else palette.counterGlow
    val outerBg = if (isDark) palette.counterOuterDark else palette.counterOuterLight
    val innerBg = if (isDark) palette.surfaceDark else palette.cardLight

    var pressedPulse by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressedPulse) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "counter_scale"
    )
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "counter_arc"
    )

    LaunchedEffect(pressedPulse) {
        if (pressedPulse) {
            delay(90L)
            pressedPulse = false
        }
    }

    Surface(
        onClick = {
            pressedPulse = true
            onTap()
        },
        shape = RoundedCornerShape(24.dp),
        color = outerBg,
        border = BorderStroke(
            width = 1.8.dp,
            brush = Brush.linearGradient(
                listOf(ringColor, palette.accent.copy(alpha = 0.55f), ringColor)
            )
        ),
        shadowElevation = 8.dp,
        modifier = Modifier
            .size(104.dp)
            .scale(scale)
            .testTag("zikr_count_btn_$zikrId")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(
                            ringColor.copy(alpha = if (isDark) 0.24f else 0.16f),
                            Color.Transparent
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(82.dp)) {
                val strokeWidth = 5.5.dp.toPx()
                val inset = strokeWidth / 2f + 2f
                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)

                // Soft inner circle dial fill
                drawCircle(
                    color = innerBg,
                    radius = (size.minDimension / 2f) - strokeWidth - 2f
                )

                // Track ring
                drawArc(
                    color = ringColor.copy(alpha = 0.24f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Dynamic progress ring
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(ringColor, palette.accent, ringColor)
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            if (isDone) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "مكتمل",
                    tint = ringColor,
                    modifier = Modifier.size(34.dp)
                )
            } else {
                Text(
                    text = QuranRepository.toArabicDigits(remaining),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
