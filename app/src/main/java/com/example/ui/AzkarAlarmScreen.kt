package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alarm.AlarmItem
import com.example.alarm.AlarmSoundType
import com.example.ui.theme.AntiqueGold
import kotlinx.coroutines.delay
import java.util.Locale

private val IosCharcoalBg = Color(0xFF0B0E17)
private val IosCardBg = Color(0xFF161B2B)
private val IosAmber = Color(0xFFFF9F0A)
private val IosGold = Color(0xFFE6C668)
private val IosEmerald = Color(0xFF30D158)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AzkarAlarmScreen(
    state: MainAppState,
    onBack: () -> Unit,
    onAddOrUpdateAlarm: (AlarmItem) -> Unit,
    onToggleAlarm: (Int, Boolean) -> Unit,
    onDeleteAlarm: (Int) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedPresetMinutes by remember { mutableIntStateOf(15) }
    var remainingSeconds by remember { mutableLongStateOf(15L * 60L) }
    var totalSeconds by remember { mutableLongStateOf(15L * 60L) }
    var isTimerRunning by remember { mutableStateOf(false) }
    var showAddAlarmDialog by remember { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(isTimerRunning) {
        while (isTimerRunning && remainingSeconds > 0L) {
            delay(1000L)
            remainingSeconds = (remainingSeconds - 1L).coerceAtLeast(0L)
            if (remainingSeconds == 0L) {
                isTimerRunning = false
            }
        }
    }

    val progress = if (totalSeconds > 0L) remainingSeconds.toFloat() / totalSeconds.toFloat() else 0f
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formattedTimer = String.format(Locale.US, "%02d:%02d", mins, secs)

    Scaffold(
        containerColor = IosCharcoalBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "ساعة ومؤقت الأذكار",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("alarm_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = IosAmber
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = IosCharcoalBg
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddAlarmDialog = true },
                containerColor = IosAmber,
                contentColor = Color.Black,
                shape = CircleShape,
                modifier = Modifier.testTag("alarm_add_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "إضافة منبه أذكار")
            }
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // iOS-Style Precision Glowing Countdown Ring
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = IosCardBg,
                    border = BorderStroke(1.dp, IosGold.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(216.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 14.dp.toPx()
                                val inset = stroke / 2f + 4f
                                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                                drawArc(
                                    color = Color(0xFF283047),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    brush = Brush.sweepGradient(
                                        listOf(IosAmber, IosGold, IosAmber)
                                    ),
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = formattedTimer,
                                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isTimerRunning) "جلسة ذكر نشطة" else "مؤقت الذكر والتسبيح",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = IosGold
                                )
                            }
                        }

                        // Preset Duration Pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(5, 10, 15, 30).forEach { m ->
                                val active = selectedPresetMinutes == m
                                Surface(
                                    onClick = {
                                        selectedPresetMinutes = m
                                        totalSeconds = m * 60L
                                        remainingSeconds = m * 60L
                                        isTimerRunning = false
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) IosAmber.copy(alpha = 0.22f) else Color(0xFF20273C),
                                    border = BorderStroke(
                                        1.dp,
                                        if (active) IosAmber else Color(0xFF313B57)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$m د",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (active) IosAmber else Color.White
                                        )
                                    }
                                }
                            }
                        }

                        // iOS Circular Start / Reset Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = {
                                    isTimerRunning = false
                                    remainingSeconds = totalSeconds
                                },
                                shape = CircleShape,
                                color = Color(0xFF252D44),
                                modifier = Modifier
                                    .size(62.dp)
                                    .testTag("timer_reset_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "إعادة",
                                        tint = Color.White
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    if (remainingSeconds == 0L) remainingSeconds = totalSeconds
                                    isTimerRunning = !isTimerRunning
                                },
                                shape = CircleShape,
                                color = if (isTimerRunning) IosAmber.copy(alpha = 0.25f) else IosEmerald.copy(alpha = 0.25f),
                                border = BorderStroke(2.dp, if (isTimerRunning) IosAmber else IosEmerald),
                                modifier = Modifier
                                    .size(74.dp)
                                    .testTag("timer_play_pause_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isTimerRunning) "إيقاف مؤقت" else "بدء",
                                        tint = if (isTimerRunning) IosAmber else IosEmerald,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recurring Azkar Alarms Section
            item {
                Text(
                    text = "منبّهات الأذكار اليومية",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            items(state.alarms, key = { it.id }) { alarm ->
                val h12 = when {
                    alarm.hour == 0 -> 12
                    alarm.hour > 12 -> alarm.hour - 12
                    else -> alarm.hour
                }
                val period = if (alarm.hour < 12) "ص" else "م"
                val timeStr = String.format(Locale.US, "%02d:%02d", h12, alarm.minute)

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = IosCardBg,
                    border = BorderStroke(
                        1.dp,
                        if (alarm.enabled) IosAmber.copy(alpha = 0.45f) else Color(0xFF252D42)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = timeStr,
                                    style = MaterialTheme.typography.displaySmall,
                                    color = if (alarm.enabled) Color.White else Color(0xFF7B849B),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = period,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (alarm.enabled) IosAmber else Color(0xFF7B849B),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                            Text(
                                text = "${alarm.label} • ${if (alarm.repeatDaily) "يومياً" else "مرة واحدة"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFB5C0D8)
                            )
                        }

                        IconButton(onClick = { onDeleteAlarm(alarm.id) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "حذف المنبه",
                                tint = Color(0xFF8C96AE)
                            )
                        }
                        Switch(
                            checked = alarm.enabled,
                            onCheckedChange = { onToggleAlarm(alarm.id, it) },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = IosEmerald,
                                checkedThumbColor = Color.White
                            )
                        )
                    }
                }
            }
        }
    }

    if (showAddAlarmDialog) {
        var label by remember { mutableStateOf("تذكير بالذكر") }
        var hour by remember { mutableStateOf(8f) }
        var minute by remember { mutableStateOf(0f) }

        AlertDialog(
            onDismissRequest = { showAddAlarmDialog = false },
            title = { Text("إضافة منبه أذكار جديد") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text("اسم التذكير") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            "الوقت: %02d:%02d",
                            hour.toInt(),
                            minute.toInt()
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("الساعة", style = MaterialTheme.typography.labelMedium)
                    Slider(value = hour, onValueChange = { hour = it }, valueRange = 0f..23f)
                    Text("الدقيقة", style = MaterialTheme.typography.labelMedium)
                    Slider(value = minute, onValueChange = { minute = it }, valueRange = 0f..59f)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val newId = (state.alarms.maxOfOrNull { it.id } ?: 100) + 1
                    onAddOrUpdateAlarm(
                        AlarmItem(
                            id = newId,
                            label = label.ifBlank { "تذكير بالأذكار" },
                            hour = hour.toInt(),
                            minute = minute.toInt(),
                            enabled = true,
                            repeatDaily = true,
                            soundId = AlarmSoundType.GENTLE.id
                        )
                    )
                    showAddAlarmDialog = false
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showAddAlarmDialog = false }) { Text("إلغاء") }
            }
        )
    }
}
