package com.example.ui

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BeadStyle
import com.example.model.TasbeehItem
import com.example.ui.theme.AntiqueGold
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbeehScreen(
    state: MainAppState,
    onBack: () -> Unit,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onSetTarget: (Int) -> Unit,
    onSelectTasbeeh: (TasbeehItem, Boolean) -> Unit,
    onCycleBead: () -> Unit,
    onToggleSound: () -> Unit
) {
    BackHandler(onBack = onBack)
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var showLibrarySheet by remember { mutableStateOf(false) }
    var showTargetDialog by remember { mutableStateOf(false) }
    var showTargetReachedDialog by remember { mutableStateOf(false) }
    var lastHandledTrigger by remember { mutableStateOf(state.targetReachedTrigger) }

    val beadOffsetAnim = remember { Animatable(0f) }

    val toneGen = remember {
        try {
            ToneGenerator(AudioManager.STREAM_MUSIC, 38)
        } catch (_: Exception) {
            null
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            try {
                toneGen?.release()
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(state.targetReachedTrigger) {
        if (state.targetReachedTrigger > lastHandledTrigger) {
            lastHandledTrigger = state.targetReachedTrigger
            if (state.vibrationEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            showTargetReachedDialog = true
        }
    }

    val beadBitmap = when (state.beadStyle) {
        BeadStyle.AMBER -> ImageBitmap.imageResource(R.drawable.tasbeeh_bead_amber)
        BeadStyle.GALAXY_CYAN -> ImageBitmap.imageResource(R.drawable.tasbeeh_bead_galaxy_cyan)
        BeadStyle.GALAXY_GOLD -> ImageBitmap.imageResource(R.drawable.tasbeeh_bead_galaxy_gold)
    }
    val spacerBitmap = ImageBitmap.imageResource(R.drawable.tasbeeh_spacer_gold)
    val tasselBitmap = ImageBitmap.imageResource(R.drawable.tasbeeh_tassel)

    fun triggerCount() {
        if (state.vibrationEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        if (state.tasbeehSoundEnabled) {
            try {
                toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 35)
            } catch (_: Exception) {
            }
        }
        onIncrement()
        scope.launch {
            beadOffsetAnim.snapTo(0f)
            beadOffsetAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            beadOffsetAnim.snapTo(0f)
        }
    }

    val currentItem = state.selectedTasbeeh

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("tasbeeh_tap_surface")
            .pointerInput(Unit) {
                detectTapGestures(onTap = { triggerCount() })
            }
    ) {
        // Full-bleed luxury cosmic background
        Image(
            painter = painterResource(id = R.drawable.img_tasbeeh_cosmic_bg_1796804012721),
            contentDescription = "خلفية المسبحة",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x88060D1E),
                            Color(0x33081228),
                            Color(0xAA050A18)
                        )
                    )
                )
        )

        // Unobstructed Misbaha Canvas Layer in center/lower area
        MisbahaBeadsCanvas(
            beadBitmap = beadBitmap,
            spacerBitmap = spacerBitmap,
            tasselBitmap = tasselBitmap,
            slideProgress = beadOffsetAnim.value,
            count = state.tasbeehCount,
            modifier = Modifier.fillMaxSize()
        )

        // Top translucent utility bar + Zikr Card (clean, no overlap with beads/tassel)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FrostedIconPill(
                    onClick = onBack,
                    testTag = "tasbeeh_back_btn"
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = Color.White
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FrostedIconPill(
                        onClick = onCycleBead,
                        testTag = "tasbeeh_bead_cycle_btn"
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "تغيير الخرزة (${state.beadStyle.arabicName})",
                            tint = AntiqueGold
                        )
                    }
                    FrostedIconPill(
                        onClick = onToggleSound,
                        testTag = "tasbeeh_sound_toggle_btn"
                    ) {
                        Icon(
                            imageVector = if (state.tasbeehSoundEnabled) Icons.AutoMirrored.Filled.VolumeUp
                            else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = "صوت النقر",
                            tint = Color.White
                        )
                    }
                    FrostedIconPill(
                        onClick = { showTargetDialog = true },
                        testTag = "tasbeeh_target_btn"
                    ) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = "تحديد العدد المستهدف",
                            tint = AntiqueGold
                        )
                    }
                    FrostedIconPill(
                        onClick = onReset,
                        testTag = "tasbeeh_reset_btn"
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "تصفير",
                            tint = Color.White
                        )
                    }
                }
            }

            // Frosted Zikr Card — Tapping opens full Tasbeeh Library!
            Surface(
                onClick = { showLibrarySheet = true },
                shape = RoundedCornerShape(22.dp),
                color = Color(0x660B162E),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tasbeeh_zikr_selector_card")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LibraryBooks,
                            contentDescription = null,
                            tint = AntiqueGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = currentItem?.title ?: "اختر الذكر من المكتبة",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFF7DF96)
                        )
                    }

                    Text(
                        text = currentItem?.text ?: "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    val virtue = currentItem?.note?.ifBlank { currentItem.context }.orEmpty()
                    if (virtue.isNotBlank()) {
                        Text(
                            text = virtue,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD2DCF0),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Clean bottom counter readout (positioned safely above navigation bar)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = state.tasbeehCount.toString(),
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 62.sp),
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Surface(
                color = Color(0x550B162E),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f))
            ) {
                val targetLabel = if (state.tasbeehTarget > 0) {
                    "الهدف: ${state.tasbeehTarget}  •  ${state.beadStyle.arabicName}"
                } else {
                    "عداد مفتوح  •  ${state.beadStyle.arabicName}"
                }
                Text(
                    text = targetLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFF4DC92),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }

    // Custom Target Dialog (user can type any number like 1000, choose Sunnah count, or Open)
    if (showTargetDialog) {
        var inputText by remember {
            mutableStateOf(if (state.tasbeehTarget > 0) state.tasbeehTarget.toString() else "")
        }
        AlertDialog(
            onDismissRequest = { showTargetDialog = false },
            title = { Text("تحديد العدد المستهدف") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { s -> inputText = s.filter { it.isDigit() }.take(6) },
                        label = { Text("اكتب العدد المطلوب (مثلاً 1000)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tasbeeh_custom_target_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(33, 100, 1000).forEach { preset ->
                            OutlinedButton(
                                onClick = { inputText = preset.toString() },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) {
                                Text(preset.toString())
                            }
                        }
                    }
                    currentItem?.recommendedCount?.let { sunnah ->
                        TextButton(
                            onClick = {
                                onSetTarget(sunnah)
                                showTargetDialog = false
                            }
                        ) {
                            Text("استخدام العدد المسنون ($sunnah)")
                        }
                    }
                    TextButton(
                        onClick = {
                            onSetTarget(0)
                            showTargetDialog = false
                        }
                    ) {
                        Text("عداد مفتوح (بلا حد)")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetTarget(inputText.toIntOrNull() ?: 0)
                        showTargetDialog = false
                    },
                    modifier = Modifier.testTag("tasbeeh_target_confirm")
                ) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTargetDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // Target Reached Celebration Dialog
    if (showTargetReachedDialog) {
        AlertDialog(
            onDismissRequest = { showTargetReachedDialog = false },
            title = { Text("تقبل الله ذكركم") },
            text = {
                Text(
                    text = "أتممت ${state.tasbeehTarget} من «${currentItem?.title ?: "التسبيح"}» بنجاح.",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showTargetReachedDialog = false
                    }
                ) {
                    Text("استمرار")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        onReset()
                        showTargetReachedDialog = false
                    }
                ) {
                    Text("تصفير العداد")
                }
            }
        )
    }

    // Full Tasbeeh Library Picker Sheet
    if (showLibrarySheet) {
        var selectedCatId by remember { mutableStateOf("all") }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showLibrarySheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = state.tasbeehLibrary.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCatId == "all",
                            onClick = { selectedCatId = "all" },
                            label = { Text("الكل (${state.tasbeehLibrary.allItems.size})") }
                        )
                    }
                    items(state.tasbeehLibrary.categories, key = { it.id }) { cat ->
                        FilterChip(
                            selected = selectedCatId == cat.id,
                            onClick = { selectedCatId = cat.id },
                            label = { Text(cat.name) }
                        )
                    }
                }

                val shownItems = remember(selectedCatId, state.tasbeehLibrary) {
                    if (selectedCatId == "all") state.tasbeehLibrary.allItems
                    else state.tasbeehLibrary.categories
                        .firstOrNull { it.id == selectedCatId }?.items.orEmpty()
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(shownItems, key = { it.id }) { item ->
                        val isSelected = item.id == currentItem?.id
                        Surface(
                            onClick = {
                                onSelectTasbeeh(item, true) // Open counter by default per user answer
                                showLibrarySheet = false
                            },
                            shape = RoundedCornerShape(18.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) AntiqueGold else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tasbeeh_lib_item_${item.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    item.recommendedCount?.let { cnt ->
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = "المسنون: $cnt",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = item.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (item.note.isNotBlank()) {
                                    Text(
                                        text = item.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (item.sourceReferences.isNotEmpty()) {
                                    Text(
                                        text = item.sourceReferences.joinToString(" • "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FrostedIconPill(
    onClick: () -> Unit,
    testTag: String,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color(0x55091428),
        border = BorderStroke(1.dp, Color(0x44FFFFFF)),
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
private fun MisbahaBeadsCanvas(
    beadBitmap: ImageBitmap,
    spacerBitmap: ImageBitmap,
    tasselBitmap: ImageBitmap,
    slideProgress: Float,
    count: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Sweeping diagonal S-curve from upper-right through center to lower-left
        val p0 = Offset(w * 0.88f, h * 0.34f)
        val p1 = Offset(w * 0.50f, h * 0.54f)
        val p2 = Offset(w * 0.14f, h * 0.72f)

        fun pointOnCurve(t: Float): Offset {
            val u = 1f - t
            val x = u * u * p0.x + 2f * u * t * p1.x + t * t * p2.x
            val y = u * u * p0.y + 2f * u * t * p1.y + t * t * p2.y
            return Offset(x, y)
        }

        // Draw golden silk cord
        val cordPath = Path().apply {
            moveTo(p0.x, p0.y)
            quadraticTo(p1.x, p1.y, p2.x, p2.y)
        }
        drawPath(
            path = cordPath,
            color = Color(0xFFD4AF37).copy(alpha = 0.8f),
            style = Stroke(width = 7f, cap = StrokeCap.Round)
        )

        val beadSize = (w * 0.165f).coerceIn(96f, 168f)
        val beadSlots = 9
        val spacing = 1f / (beadSlots + 1)

        // Draw tassel at top-right anchor safely below Zikr card
        val tasselSize = (beadSize * 1.15f).roundToInt()
        drawImage(
            image = tasselBitmap,
            dstOffset = IntOffset(
                (p0.x - tasselSize * 0.45f).roundToInt(),
                (p0.y - tasselSize * 0.35f).roundToInt()
            ),
            dstSize = IntSize(tasselSize, tasselSize)
        )

        // Draw beads with active bead sliding smoothly across the central gap
        for (i in 0 until beadSlots) {
            val isActiveSlidingBead = (i == 4)
            val baseT = when {
                i < 4 -> 0.12f + i * spacing * 0.85f
                isActiveSlidingBead -> 0.42f + slideProgress * 0.18f
                else -> 0.56f + (i - 4) * spacing * 0.85f
            }.coerceIn(0.05f, 0.96f)

            val center = pointOnCurve(baseT)
            val scale = if (isActiveSlidingBead) 1.08f else 0.96f
            val drawPx = (beadSize * scale).roundToInt()

            // Soft glow behind active bead
            if (isActiveSlidingBead) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x66F5D47A), Color.Transparent),
                        center = center,
                        radius = drawPx * 0.85f
                    ),
                    radius = drawPx * 0.85f,
                    center = center
                )
            }

            val useSpacer = ((count + i) % 11 == 0) && !isActiveSlidingBead
            val img = if (useSpacer) spacerBitmap else beadBitmap
            val finalSize = if (useSpacer) (drawPx * 0.72f).roundToInt() else drawPx

            drawImage(
                image = img,
                dstOffset = IntOffset(
                    (center.x - finalSize / 2f).roundToInt(),
                    (center.y - finalSize / 2f).roundToInt()
                ),
                dstSize = IntSize(finalSize, finalSize)
            )
        }
    }
}
