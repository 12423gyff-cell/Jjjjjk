package com.example.ui

import android.app.TimePickerDialog
import android.media.MediaPlayer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.alarm.AlarmItem
import com.example.alarm.AlarmRepository
import com.example.alarm.AlarmScheduler
import com.example.alarm.AlarmSoundPlayer
import com.example.alarm.SoundOption
import com.example.model.Category
import kotlinx.coroutines.launch
import java.util.*

val GoldAccent: Color
    @Composable
    get() = MaterialTheme.colorScheme.secondary
val DeepBlue: Color
    @Composable
    get() = MaterialTheme.colorScheme.background
val PlumCard: Color
    @Composable
    get() = MaterialTheme.colorScheme.surface
val WarmWhite: Color
    @Composable
    get() = MaterialTheme.colorScheme.onSurface

val ArabicFont = com.example.ui.theme.BushraFontFamily

fun formatRemainingTime(triggerTime: Long): String {
    val diff = triggerTime - System.currentTimeMillis()
    if (diff <= 0) return "الآن"
    val days = diff / (1000 * 60 * 60 * 24)
    val hours = (diff / (1000 * 60 * 60)) % 24
    val minutes = (diff / (1000 * 60)) % 60
    
    val parts = mutableListOf<String>()
    if (days > 0) parts.add("$days يوم")
    if (hours > 0) parts.add("$hours س")
    if (minutes > 0) parts.add("$minutes د")
    if (parts.isEmpty()) parts.add("أقل من دقيقة")
    
    return "بعد " + parts.joinToString(" و")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AzkarAlarmScreen(categories: List<Category>, onBackClick: () -> Unit) {
    BackHandler(onBack = onBackClick)
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        AlarmRepository.load(context)
    }
    val alarms by AlarmRepository.alarmsFlow.collectAsState()
    
    var showCreateDialog by remember { mutableStateOf(false) }
    var alarmToEdit by remember { mutableStateOf<AlarmItem?>(null) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("منبه الأذكار", fontWeight = FontWeight.Bold, color = GoldAccent, fontSize = 22.sp)
                        Text("مواقيت التذكير اليومية للأذكار", fontSize = 12.sp, color = WarmWhite.copy(alpha = 0.7f))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = WarmWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { 
                    alarmToEdit = null
                    showCreateDialog = true 
                },
                containerColor = GoldAccent,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                shape = CircleShape,
                modifier = Modifier
                    .padding(16.dp)
                    .size(56.dp)
                    .shadow(elevation = 12.dp, shape = CircleShape, spotColor = GoldAccent, ambientColor = GoldAccent)
            ) {
                Icon(Icons.Default.Add, contentDescription = "إضافة منبه", modifier = Modifier.size(28.dp))
            }
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(alarms, key = { it.id }) { alarm ->
                AlarmCard(
                    alarm = alarm,
                    onToggle = { isEnabled ->
                        AlarmRepository.updateAlarm(context, alarm.copy(isEnabled = isEnabled))
                    },
                    onClick = {
                        alarmToEdit = alarm
                        showCreateDialog = true
                    },
                    onDelete = {
                        AlarmRepository.deleteAlarm(context, alarm.id)
                        scope.launch {
                            snackbarHostState.showSnackbar("تم حذف المنبه")
                        }
                    },
                    onDuplicate = {
                        AlarmRepository.addAlarm(context, alarm.copy(id = System.currentTimeMillis().toInt()))
                        scope.launch {
                            snackbarHostState.showSnackbar("تم تكرار المنبه بنجاح")
                        }
                    }
                )
            }
            
            item {
                Button(
                    onClick = {
                        val calendar = Calendar.getInstance().apply {
                            add(Calendar.SECOND, 10)
                        }
                        val testAlarm = AlarmItem(
                            id = System.currentTimeMillis().toInt(),
                            isEnabled = true,
                            hour = calendar.get(Calendar.HOUR_OF_DAY),
                            minute = calendar.get(Calendar.MINUTE),
                            days = setOf(),
                            linkedZikrTitle = "تجربة المنبه",
                            sound = "raw:adhan",
                            vibration = true,
                            volume = 1.0f,
                            repeatMode = "TEST",
                            autoOpen = false
                        )
                        AlarmRepository.addAlarm(context, testAlarm)
                        scope.launch {
                            snackbarHostState.showSnackbar("سيتم تنبيهك وتجربة الصوت بعد 10 ثوانٍ")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PlumCard, contentColor = GoldAccent),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp).padding(end = 6.dp))
                    Text("تجربة المنبه الصوتي (بعد 10 ثوانٍ)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            if (alarms.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Alarm, contentDescription = null, tint = WarmWhite.copy(alpha = 0.3f), modifier = Modifier.size(64.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("لا توجد منبهات حالياً", color = WarmWhite.copy(alpha = 0.6f), fontSize = 16.sp)
                            Text("اضغط على زر (+) بالأسفل لضبط منبه ذكر جديد", color = WarmWhite.copy(alpha = 0.4f), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateAlarmDialog(
            initialAlarm = alarmToEdit,
            categories = categories,
            onDismiss = { showCreateDialog = false },
            onSave = { newAlarm ->
                if (alarmToEdit == null) {
                    AlarmRepository.addAlarm(context, newAlarm)
                    scope.launch {
                        snackbarHostState.showSnackbar("تم حفظ المنبه بنجاح")
                    }
                } else {
                    AlarmRepository.updateAlarm(context, newAlarm)
                    scope.launch {
                        snackbarHostState.showSnackbar("تم تحديث المنبه بنجاح")
                    }
                }
                showCreateDialog = false
            }
        )
    }
}

/**
 * Compact, modern, and beautifully proportioned AlarmCard.
 * Sized slightly smaller than the previous layout for optimal list density.
 */
@Composable
fun AlarmCard(
    alarm: AlarmItem,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onDuplicate: () -> Unit
) {
    val context = LocalContext.current
    val amPm = if (alarm.hour < 12) "ص" else "م"
    val displayHour = if (alarm.hour % 12 == 0) 12 else alarm.hour % 12
    val displayMinute = String.format(Locale.US, "%02d", alarm.minute)
    
    val remainingTime = remember(alarm.hour, alarm.minute, alarm.days, alarm.repeatMode, alarm.isEnabled) {
        if (alarm.isEnabled) {
            val triggerTime = AlarmScheduler.getNextTriggerTime(alarm)
            formatRemainingTime(triggerTime)
        } else ""
    }

    val soundDisplayName = remember(alarm.sound) {
        AlarmSoundPlayer.getDisplayName(context, alarm.sound)
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (alarm.isEnabled) PlumCard else PlumCard.copy(alpha = 0.55f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Row 1: Time, AM/PM, Remaining time, and Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$displayHour:$displayMinute",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (alarm.isEnabled) WarmWhite else WarmWhite.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = amPm,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (alarm.isEnabled) GoldAccent else GoldAccent.copy(alpha = 0.5f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    
                    if (alarm.isEnabled && remainingTime.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GoldAccent.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = remainingTime,
                                color = GoldAccent,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                
                Switch(
                    checked = alarm.isEnabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = DeepBlue,
                        checkedTrackColor = GoldAccent,
                        uncheckedThumbColor = Color.Gray,
                        uncheckedTrackColor = PlumCard.copy(alpha = 0.8f)
                    ),
                    modifier = Modifier.height(28.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = WarmWhite.copy(alpha = 0.08f), thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(6.dp))
            
            // Row 2: Linked Zikr info, repeat/sound details, and action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Book, 
                            contentDescription = null, 
                            tint = if (alarm.isEnabled) GoldAccent else GoldAccent.copy(alpha = 0.5f),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = alarm.linkedZikrTitle,
                            color = if (alarm.isEnabled) WarmWhite else WarmWhite.copy(alpha = 0.6f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${alarm.repeatMode} • $soundDisplayName",
                        color = WarmWhite.copy(alpha = 0.5f),
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDuplicate, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "نسخ", tint = WarmWhite.copy(alpha = 0.6f), modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color(0xFFEF4444).copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateAlarmDialog(
    initialAlarm: AlarmItem?,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (AlarmItem) -> Unit
) {
    val context = LocalContext.current
    
    var hour by remember { mutableStateOf(initialAlarm?.hour ?: 8) }
    var minute by remember { mutableStateOf(initialAlarm?.minute ?: 0) }
    var selectedDays by remember { mutableStateOf(initialAlarm?.days ?: setOf(1, 2, 3, 4, 5, 6, 7)) }
    var linkedZikrTitle by remember { mutableStateOf(initialAlarm?.linkedZikrTitle ?: "أذكار الصباح") }
    var linkedZikrId by remember { mutableStateOf(initialAlarm?.linkedZikrId ?: -1) }
    var sound by remember { mutableStateOf(initialAlarm?.sound ?: "raw:adhan") }
    var vibration by remember { mutableStateOf(initialAlarm?.vibration ?: true) }
    var volume by remember { mutableStateOf(initialAlarm?.volume ?: 0.8f) }
    var repeatMode by remember { mutableStateOf(initialAlarm?.repeatMode ?: "كل يوم") }
    
    var showTimePicker by remember { mutableStateOf(false) }
    var showZikrSelectionDialog by remember { mutableStateOf(false) }
    var showSoundSelectionDialog by remember { mutableStateOf(false) }

    var previewPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var activePreviewKey by remember { mutableStateOf<String?>(null) }

    fun playOrStopPreview(targetKey: String) {
        if (activePreviewKey == targetKey) {
            try {
                previewPlayer?.stop()
                previewPlayer?.release()
            } catch (_: Exception) {}
            previewPlayer = null
            activePreviewKey = null
        } else {
            try {
                previewPlayer?.stop()
                previewPlayer?.release()
            } catch (_: Exception) {}
            previewPlayer = null
            activePreviewKey = null

            val player = AlarmSoundPlayer.createAndStartPlayer(
                context = context,
                soundKey = targetKey,
                volume = volume,
                looping = false
            )
            if (player != null) {
                previewPlayer = player
                activePreviewKey = targetKey
                player.setOnCompletionListener {
                    activePreviewKey = null
                    previewPlayer = null
                    try { it.release() } catch (_: Exception) {}
                }
            } else {
                android.widget.Toast.makeText(context, "تعذر تشغيل الصوت، يرجى التأكد من صلاحيات الصوت", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                previewPlayer?.stop()
                previewPlayer?.release()
            } catch (_: Exception) {}
            previewPlayer = null
            activePreviewKey = null
        }
    }

    // Dynamic sounds list (includes custom files)
    var availableSounds by remember { mutableStateOf(AlarmSoundPlayer.getAvailableSounds(context)) }

    // File picker for custom audio from phone storage
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val copiedSound = AlarmSoundPlayer.copyCustomAudioFile(context, uri)
            if (copiedSound != null) {
                availableSounds = AlarmSoundPlayer.getAvailableSounds(context)
                sound = copiedSound.key
                android.widget.Toast.makeText(
                    context,
                    "تمت إضافة التسجيل الصوتي بنجاح: ${copiedSound.displayName}",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            } else {
                android.widget.Toast.makeText(
                    context,
                    "تعذر قراءة أو نسخ الملف الصوتي، يرجى المحاولة مرة أخرى",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    if (showTimePicker) {
        DisposableEffect(Unit) {
            val dialog = TimePickerDialog(
                context,
                { _, h, m ->
                    hour = h
                    minute = m
                    showTimePicker = false
                },
                hour,
                minute,
                false
            )
            dialog.setOnDismissListener {
                showTimePicker = false
            }
            dialog.show()

            onDispose {
                dialog.dismiss()
            }
        }
    }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.92f),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = DeepBlue),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        if (initialAlarm == null) "إضافة منبه أذكار" else "تعديل المنبه",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                // Time Display & Picker trigger
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showTimePicker = true },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = PlumCard)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val amPm = if (hour < 12) "صباحاً" else "مساءً"
                            val displayHour = if (hour % 12 == 0) 12 else hour % 12
                            val displayMinute = String.format(Locale.US, "%02d", minute)
                            
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "$displayHour:$displayMinute",
                                    fontSize = 52.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccent
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = amPm,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccent.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Repeat Mode
                item {
                    Text("التكرار", color = GoldAccent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    val repeatOptions = listOf("مرة واحدة", "كل يوم", "أيام العمل", "اختيار أيام")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(repeatOptions) { option ->
                            val isSelected = option == repeatMode
                            Surface(
                                modifier = Modifier.clickable {
                                    repeatMode = option
                                    when (option) {
                                        "مرة واحدة" -> selectedDays = setOf(Calendar.getInstance().get(Calendar.DAY_OF_WEEK))
                                        "كل يوم" -> selectedDays = setOf(1, 2, 3, 4, 5, 6, 7)
                                        "أيام العمل" -> selectedDays = setOf(2, 3, 4, 5, 6)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) GoldAccent else PlumCard
                            ) {
                                Text(
                                    text = option,
                                    color = if (isSelected) PlumCard else WarmWhite,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                // Zikr Selection (Expanded with all chapters/categories)
                item {
                    Text("الذكر أو الباب المرتبط", color = GoldAccent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedCard(
                        onClick = { showZikrSelectionDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.outlinedCardColors(containerColor = PlumCard),
                        border = CardDefaults.outlinedCardBorder(false),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Book, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    linkedZikrTitle,
                                    color = WarmWhite,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    maxLines = 1
                                )
                            }
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = GoldAccent)
                        }
                    }
                }

                // Sound Selection (Supports Adhan, Iqamah, app sounds, and Custom files from phone)
                item {
                    Text("صوت المنبه والتنبيه", color = GoldAccent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedCard(
                        onClick = { showSoundSelectionDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.outlinedCardColors(containerColor = PlumCard),
                        border = CardDefaults.outlinedCardBorder(false),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.MusicNote, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        AlarmSoundPlayer.getDisplayName(context, sound),
                                        color = WarmWhite,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        maxLines = 1
                                    )
                                    Text(
                                        "اضغط للتغيير أو الاستماع",
                                        color = WarmWhite.copy(alpha = 0.5f),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { playOrStopPreview(sound) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        if (activePreviewKey == sound) Icons.Default.StopCircle else Icons.Default.PlayCircle,
                                        contentDescription = "تجربة الصوت",
                                        tint = if (activePreviewKey == sound) GoldAccent else WarmWhite.copy(alpha = 0.8f),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = GoldAccent)
                            }
                        }
                    }
                }

                // Extra Settings (Vibration & Volume)
                item {
                    Text("خيارات التنبيه", color = GoldAccent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PlumCard)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Vibration, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("الاهتزاز", color = WarmWhite, fontSize = 14.sp)
                                }
                                Switch(
                                    checked = vibration,
                                    onCheckedChange = { vibration = it },
                                    colors = SwitchDefaults.colors(checkedTrackColor = GoldAccent, checkedThumbColor = DeepBlue),
                                    modifier = Modifier.height(28.dp)
                                )
                            }
                            HorizontalDivider(color = WarmWhite.copy(alpha = 0.08f))
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("شدة الصوت", color = WarmWhite, fontSize = 14.sp)
                                }
                                Slider(
                                    value = volume,
                                    onValueChange = { volume = it },
                                    modifier = Modifier.width(130.dp),
                                    colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = GoldAccent)
                                )
                            }
                        }
                    }
                }

                // Action Buttons
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmWhite)
                        ) {
                            Text("إلغاء", fontSize = 15.sp)
                        }
                        Button(
                            onClick = {
                                val newAlarmItem = AlarmItem(
                                    id = initialAlarm?.id ?: System.currentTimeMillis().toInt(),
                                    isEnabled = true,
                                    hour = hour,
                                    minute = minute,
                                    days = selectedDays,
                                    linkedZikrTitle = linkedZikrTitle,
                                    linkedZikrId = linkedZikrId,
                                    sound = sound,
                                    vibration = vibration,
                                    volume = volume,
                                    repeatMode = repeatMode,
                                    autoOpen = false
                                )
                                onSave(newAlarmItem)
                            },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                        ) {
                            Text("حفظ المنبه", color = PlumCard, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }

    // Comprehensive Zikr Selection Dialog with Search & All Categories
    if (showZikrSelectionDialog) {
        var searchQuery by remember { mutableStateOf("") }
        var isCustomInput by remember { mutableStateOf(false) }
        var customZikrText by remember { mutableStateOf("") }

        val filteredCategories = remember(searchQuery, categories) {
            if (searchQuery.isBlank()) {
                categories
            } else {
                categories.filter { it.title.contains(searchQuery.trim(), ignoreCase = true) }
            }
        }

        Dialog(onDismissRequest = { showZikrSelectionDialog = false }) {
            Card(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = DeepBlue)
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Text(
                        "اختر باب الذكر للمنبه",
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("ابحث في أبواب الأذكار...", color = WarmWhite.copy(alpha = 0.5f), fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccent) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = WarmWhite,
                            unfocusedTextColor = WarmWhite,
                            focusedBorderColor = GoldAccent,
                            unfocusedBorderColor = WarmWhite.copy(alpha = 0.2f),
                            focusedContainerColor = PlumCard,
                            unfocusedContainerColor = PlumCard
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Custom Zikr Option
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isCustomInput = !isCustomInput },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isCustomInput) GoldAccent.copy(alpha = 0.2f) else PlumCard
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("كتابة ذكر أو دعاء مخصص...", color = WarmWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }

                        if (isCustomInput) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = customZikrText,
                                        onValueChange = { customZikrText = it },
                                        modifier = Modifier.weight(1f),
                                        placeholder = { Text("مثال: صلاة الوتر، الاستغفار...", color = WarmWhite.copy(alpha = 0.4f), fontSize = 13.sp) },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = WarmWhite,
                                            unfocusedTextColor = WarmWhite,
                                            focusedBorderColor = GoldAccent,
                                            unfocusedBorderColor = WarmWhite.copy(alpha = 0.3f),
                                            focusedContainerColor = PlumCard,
                                            unfocusedContainerColor = PlumCard
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            if (customZikrText.isNotBlank()) {
                                                linkedZikrTitle = customZikrText.trim()
                                                linkedZikrId = -1
                                                showZikrSelectionDialog = false
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("تأكيد", color = PlumCard, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Category items
                        items(filteredCategories) { category ->
                            val isSelected = linkedZikrTitle == category.title
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        linkedZikrTitle = category.title
                                        linkedZikrId = category.id
                                        showZikrSelectionDialog = false
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) GoldAccent.copy(alpha = 0.25f) else PlumCard
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(
                                            Icons.Default.Bookmark, 
                                            contentDescription = null, 
                                            tint = if (isSelected) GoldAccent else WarmWhite.copy(alpha = 0.4f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = category.title,
                                            color = if (isSelected) GoldAccent else WarmWhite,
                                            fontSize = 14.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                    if (category.azkar.isNotEmpty()) {
                                        Text(
                                            text = "${category.azkar.size} ذكر",
                                            fontSize = 11.sp,
                                            color = WarmWhite.copy(alpha = 0.4f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showZikrSelectionDialog = false },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmWhite)
                    ) {
                        Text("إغلاق")
                    }
                }
            }
        }
    }

    // Sound Selection Dialog (Adhan, Iqamah, built-in sounds, and Custom files from device)
    if (showSoundSelectionDialog) {
        Dialog(onDismissRequest = { 
            try {
                previewPlayer?.stop()
                previewPlayer?.release()
            } catch (_: Exception) {}
            previewPlayer = null
            activePreviewKey = null
            showSoundSelectionDialog = false 
        }) {
            Card(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = DeepBlue)
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Text(
                        "اختر صوت المنبه",
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Text(
                        "يمكنك اختيار صوت الأذان أو الإقامة (القارئ عثمان الحداد)، نغمة الجهاز، أو ملف من هاتفك",
                        color = WarmWhite.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Button to add custom audio from phone
                    Button(
                        onClick = {
                            audioPickerLauncher.launch("audio/*")
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = PlumCard)
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(20.dp).padding(end = 6.dp))
                        Text("اختيار ملف صوتي أو تسجيل من الهاتف 📁", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(availableSounds, key = { it.key }) { soundOpt ->
                            val isSelected = sound == soundOpt.key
                            val isPlaying = activePreviewKey == soundOpt.key

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        sound = soundOpt.key
                                        playOrStopPreview(soundOpt.key)
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) GoldAccent.copy(alpha = 0.22f) else PlumCard
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { 
                                                sound = soundOpt.key
                                                playOrStopPreview(soundOpt.key)
                                            },
                                            colors = RadioButtonDefaults.colors(
                                                selectedColor = GoldAccent,
                                                unselectedColor = WarmWhite.copy(alpha = 0.4f)
                                            ),
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column {
                                            Text(
                                                text = soundOpt.displayName,
                                                color = if (isSelected) GoldAccent else WarmWhite,
                                                fontSize = 13.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                maxLines = 1
                                            )
                                            if (soundOpt.isCustom) {
                                                Text(
                                                    text = "ملف مخصص من ذاكرة الجهاز",
                                                    color = GoldAccent.copy(alpha = 0.7f),
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        // Delete custom file button
                                        if (soundOpt.isCustom) {
                                            IconButton(
                                                onClick = {
                                                    if (isPlaying) {
                                                        try {
                                                            previewPlayer?.stop()
                                                            previewPlayer?.release()
                                                        } catch (_: Exception) {}
                                                        previewPlayer = null
                                                        activePreviewKey = null
                                                    }
                                                    AlarmSoundPlayer.deleteCustomAudioFile(context, soundOpt.key)
                                                    availableSounds = AlarmSoundPlayer.getAvailableSounds(context)
                                                    if (sound == soundOpt.key) {
                                                        sound = "raw:adhan"
                                                    }
                                                },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "حذف التسجيل",
                                                    tint = Color(0xFFEF5350),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }

                                        // Preview play/stop button
                                        IconButton(
                                            onClick = {
                                                playOrStopPreview(soundOpt.key)
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                if (isPlaying) Icons.Default.StopCircle else Icons.Default.PlayCircle,
                                                contentDescription = "استماع",
                                                tint = if (isPlaying) GoldAccent else WarmWhite.copy(alpha = 0.7f),
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            try {
                                previewPlayer?.stop()
                                previewPlayer?.release()
                            } catch (_: Exception) {}
                            previewPlayer = null
                            activePreviewKey = null
                            showSoundSelectionDialog = false
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                    ) {
                        Text("تم واختيار الصوت", color = PlumCard, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
