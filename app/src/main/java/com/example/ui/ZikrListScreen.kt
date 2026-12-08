package com.example.ui

import android.app.Application
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.Category
import com.example.model.Zikr
import com.example.ui.theme.BushraFontFamily
import com.example.ui.theme.HadithFontFamily
import com.example.ui.theme.QuranFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
fun formatQuranicText(zekrText: String): String {
    var result = zekrText.trim()

    // 1. Surah Al-Ikhlas
    if (result.contains("قُلْ هُوَ") && (result.contains("أَحَدٌ") || result.contains("أَحَدٌۢ")) && !result.contains("الفَلَقِ") && !result.contains("ٱلْفَلَقِ") && !result.contains("النَّاسِ") && !result.contains("ٱلنَّاسِ")) {
        return "قُلْ هُوَ اللَّهُ أَحَدٌ ﴿١﴾ اللَّهُ الصَّمَدُ ﴿٢﴾ لَمْ يَلِدْ وَلَمْ يُولَدْ ﴿٣﴾ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ ﴿٤﴾"
    }

    // 2. Surah Al-Falaq
    if (result.contains("قُلْ أَعُوذُ بِرَبِّ") && (result.contains("الْفَلَقِ") || result.contains("ٱلْفَلَقِ")) && !result.contains("أَحَدٌ") && !result.contains("النَّاسِ") && !result.contains("ٱلنَّاسِ")) {
        return "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ﴿١﴾ مِن شَرِّ مَا خَلَقَ ﴿٢﴾ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ﴿٣﴾ وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ﴿٤﴾ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ ﴿٥﴾"
    }

    // 3. Surah An-Nas
    if (result.contains("قُلْ أَعُوذُ بِرَبِّ") && (result.contains("النَّاسِ") || result.contains("ٱلنَّاسِ")) && !result.contains("أَحَدٌ") && !result.contains("الْفَلَقِ") && !result.contains("ٱلْفَلَقِ")) {
        return "قُلْ أَعُوذُ بِرَبِّ النَّاسِ ﴿١﴾ مَلِكِ النَّاسِ ﴿٢﴾ إِلَهِ النَّاسِ ﴿٣﴾ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ﴿٤﴾ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ﴿٥﴾ مِنَ الْجِنَّةِ وَالنَّاسِ ﴿٦﴾"
    }

    // 4. Ayat Al-Kursi
    if (result.contains("اللَّهُ لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ") || result.contains("اللّهُ لاَ إِلَـهَ إِلاَّ هُوَ الْحَيُّ الْقَيُّومُ") || result.contains("اللَّهُ لاَ إِلَهَ إِلاَّ هُوَ الْحَيُّ الْقَيُّومُ")) {
        return "اللَّهُ لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ وَلَا يَئُودُهُ حِفْظُهُمَا وَهُوَ الْعَلِيُّ الْعَظِيمُ ﴿٢٥٥﴾"
    }

    // 5. Khawateem Al-Baqarah
    if (result.contains("آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ") || result.contains("آمَنَ الرَّسُولُ بِمَا أُنْزِلَ إِلَيْهِ")) {
        return "آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِّن رُّسُلِهِ وَقَالُوا سَمِعْنَا وَأَطَعْنَا غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ الْمَصِيرُ ﴿٢٨٥﴾ لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ رَبَّنَا لَا تُؤَاخِذْنَا إِن نَّسِينَا أَوْ أَخْطَأْنَا رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَا إِصْرًا كَمَا حَمَلْتَهُ عَلَى الَّذِينَ مِن قَبْلِنَا رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِ وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا أَنتَ مَوْلَانَا فَانصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ ﴿٢٨٦﴾"
    }

    // 6. Al-Kafirun
    if (result.contains("قُلْ يَا أَيُّهَا الْكَافِرُونَ") || result.contains("قُلْ يَا أَيُّهَا ٱلْكَـٰفِرُونَ")) {
        return "قُلْ يَا أَيُّهَا الْكَافِرُونَ ﴿١﴾ لَا أَعْبُدُ مَا تَعْبُدُونَ ﴿٢﴾ وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ ﴿٣﴾ وَلَا أَنَا عَابِدٌ مَّا عَبَدتُّمْ ﴿٤﴾ وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ ﴿٥﴾ لَكُمْ دِينُكُمْ وَلِيَ دِينِ ﴿٦﴾"
    }

    // 7. Al-Fatihah
    if (result.contains("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ") && (result.contains("إِيَّاكَ نَعْبُدُ") || result.contains("اهْدِنَا الصِّرَاطَ"))) {
        return "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ﴿١﴾ الرَّحْمَٰنِ الرَّحِيمِ ﴿٢﴾ مَالِكِ يَوْمِ الدِّينِ ﴿٣﴾ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ ﴿٤﴾ اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ ﴿٥﴾ صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ ﴿٦﴾"
    }

    // Replacing Surahs in standard Zikrs with correctly formatted and numbered variants
    result = result.replace(
        "﴿قُلْ هُوَ اللَّهُ أَحَدٌ * اللَّهُ الصَّمَدُ* لَمْ يَلِدْ وَلَمْ يُولَدْ* وَلَمْ يَكُن لَّهُ كُفُواً أَحَدٌ﴾",
        "قُلْ هُوَ اللَّهُ أَحَدٌ ﴿١﴾ اللَّهُ الصَّمَدُ ﴿٢﴾ لَمْ يَلِدْ وَلَمْ يُولَدْ ﴿٣﴾ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ ﴿٤﴾"
    )
    result = result.replace(
        "﴿قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ* مِن شَرِّ مَا خَلَقَ* وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ* وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ* وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ﴾",
        "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ﴿١﴾ مِن شَرِّ مَا خَلَقَ ﴿٢﴾ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ﴿٣﴾ وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ﴿٤﴾ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ ﴿٥﴾"
    )
    result = result.replace(
        "﴿قُلْ أَعُوذُ بِرَبِّ النَّاسِ* مَلِكِ النَّاسِ* إِلَهِ النَّاسِ* مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ* الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ* مِنَ الْجِنَّةِ وَ النَّاسِ﴾",
        "قُلْ أَعُوذُ بِرَبِّ النَّاسِ ﴿١﴾ مَلِكِ النَّاسِ ﴿٢﴾ إِلَهِ النَّاسِ ﴿٣﴾ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ﴿٤﴾ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ﴿٥﴾ مِنَ الْجِنَّةِ وَالنَّاسِ ﴿٦﴾"
    )

    // Remove glued Basmalah prefixes because Basmalah is rendered under the Surah Banner
    result = result.replace("بِسْمِ اللهِ الرَّحْمنِ الرَّحِيمقُلْ هُوَ", "قُلْ هُوَ")
    result = result.replace("بِسْمِ اللهِ الرَّحْمنِ الرَّحِيمقُلْ أَعُوذُ", "قُلْ أَعُوذُ")
    result = result.replace("بِسْمِ اللهِ الرَّحْمنِ الرَّحِيمِقُلْ", "قُلْ")

    // Convert any western numbers inside ﴿ ﴾ to Arabic numerals
    val regex = Regex("﴿\\s*(\\d+)\\s*﴾")
    result = regex.replace(result) { matchResult ->
        "﴿${convertToArabicNumerals(matchResult.groupValues[1])}﴾"
    }

    return result
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZikrListScreen(
    category: Category,
    fromAlarm: Boolean = false,
    onBackClick: () -> Unit,
    onQuranClick: (String, String?) -> Unit = { _, _ -> },
    viewModel: ZikrViewModel = viewModel(
        factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(LocalContext.current.applicationContext as Application)
    )
) {
    BackHandler {
        onBackClick()
    }
    val context = LocalContext.current
    val settingsManager = remember { com.example.model.SettingsManager.getInstance(context) }
    val textSizeMultiplier by settingsManager.textSizeMultiplier.collectAsState()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    
    // Auto-scroll states
    var isAutoScrolling by remember { mutableStateOf(false) }
    var scrollSpeed by remember { mutableIntStateOf(2) } // 1: 1x, 2: 2x, 3: 3x, 4: 4x (default natural 2x)
    var isBarExpanded by remember { mutableStateOf(false) }
    
    // Progress state
    val progressList by viewModel.progressFlow.collectAsState()
    val favoritesList by viewModel.favoritesFlow.collectAsState()
    
    // Scroll to first zikr if opened from alarm
    LaunchedEffect(fromAlarm) {
        if (fromAlarm && category.azkar.isNotEmpty()) {
            delay(100) // Small delay to let UI compose
            listState.animateScrollToItem(1)
        }
    }
    
    // Auto-scroll effect with 4 smooth, finely calibrated speeds
    LaunchedEffect(isAutoScrolling, scrollSpeed) {
        if (isAutoScrolling) {
            while (isAutoScrolling) {
                val speed = when(scrollSpeed) {
                    1 -> 1.3f // 1x: قراءة هادئة ومتأنية جداً
                    2 -> 2.4f // 2x: قراءة طبيعية ومريحة ومتوازنة
                    3 -> 4.2f // 3x: قراءة سريعة
                    4 -> 6.5f // 4x: قراءة سريعة جداً لمن يقرأ بحدر
                    else -> 2.4f
                }
                listState.scrollBy(speed)
                delay(16)
            }
        }
    }

    // Pause auto-scroll cleanly when the user manually drags the list
    LaunchedEffect(listState.interactionSource) {
        listState.interactionSource.interactions.collect { interaction ->
            if (interaction is DragInteraction.Start) {
                if (isAutoScrolling) {
                    isAutoScrolling = false
                }
            }
        }
    }

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        val scenicBg = getScenicBgForCategory(category.title)
        val surfaceColor = MaterialTheme.colorScheme.surface
        val isDarkTheme = MaterialTheme.colorScheme.surface.luminance() < 0.5f
        val isQuranCat = isQuranCategory(category.title) || category.azkar.all { it.isQuran }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
        ) {
            if (!isQuranCat) {
                // Scenic illustration header for non-Quran categories
                Image(
                    painter = painterResource(id = scenicBg),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    contentScale = ContentScale.Crop
                )
                
                // Adaptive gradient overlay that softly transitions the header image into the screen background
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    surfaceColor.copy(alpha = if (isDarkTheme) 0.6f else 0.25f),
                                    surfaceColor.copy(alpha = if (isDarkTheme) 0.2f else 0.05f),
                                    surfaceColor.copy(alpha = if (isDarkTheme) 0.85f else 0.45f),
                                    surfaceColor.copy(alpha = if (isDarkTheme) 1.0f else 0.70f)
                                )
                            )
                        )
                )
            }
        }

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = Color.Transparent,
            floatingActionButtonPosition = FabPosition.Center,
            topBar = {
                CenterAlignedTopAppBar(
                    title = { 
                    Text(
                        text = category.displayTitle, 
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            fontFamily = if (isQuranCat) QuranFontFamily else BushraFontFamily
                        ), 
                        color = MaterialTheme.colorScheme.onSurface 
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "الرجوع",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (isDarkTheme) 0.85f else 0.80f),
                    scrolledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (isDarkTheme) 0.95f else 0.90f)
                ),
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = {
            AnimatedContent(
                targetState = isBarExpanded,
                transitionSpec = {
                    if (targetState) {
                        (fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.8f, animationSpec = tween(240)))
                            .togetherWith(fadeOut(animationSpec = tween(180)) + scaleOut(targetScale = 0.8f, animationSpec = tween(200)))
                    } else {
                        (fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.8f, animationSpec = tween(240)))
                            .togetherWith(fadeOut(animationSpec = tween(180)) + scaleOut(targetScale = 0.8f, animationSpec = tween(200)))
                    }
                },
                label = "AutoScrollNotch"
            ) { expanded ->
                if (!expanded) {
                    // 1. Collapsed Notch: A compact, beautiful circular button that doesn't obstruct the Zikr text
                    Surface(
                        onClick = { isBarExpanded = true },
                        shape = CircleShape,
                        color = if (isAutoScrolling) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface.copy(alpha = if (isDarkTheme) 0.95f else 0.92f),
                        shadowElevation = 8.dp,
                        border = BorderStroke(
                            1.5.dp,
                            if (isAutoScrolling) MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier
                            .size(54.dp)
                            .padding(bottom = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isAutoScrolling) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Pause,
                                        contentDescription = "التمرير التلقائي قيد التشغيل - اضغط للفتح أو الإيقاف",
                                        tint = MaterialTheme.colorScheme.onSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "${scrollSpeed}x",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSecondary
                                    )
                                }
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowUp,
                                        contentDescription = "فتح شريط التحكم في حركة الأذكار",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = "تمرير",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // 2. Expanded Strip: Full control bar with arrow collapse, stop/play, 4 speeds, and nudge
                    Card(
                        modifier = Modifier
                            .wrapContentWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (isDarkTheme) 0.97f else 0.93f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Collapse Arrow Button (سهم يرجع يلتف وينطرح على شكل دائرة)
                            IconButton(
                                onClick = { isBarExpanded = false },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                        CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "طي الشريط إلى دائرة",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            // Play / Stop Button (إيقاف وتشغيل فوري ومضمون)
                            Surface(
                                onClick = {
                                    isAutoScrolling = !isAutoScrolling
                                },
                                shape = RoundedCornerShape(20.dp),
                                color = if (isAutoScrolling) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                },
                                modifier = Modifier.height(36.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isAutoScrolling) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isAutoScrolling) "إيقاف التمرير" else "بدء التمرير",
                                        tint = if (isAutoScrolling) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (isAutoScrolling) "إيقاف" else "بدء",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        ),
                                        color = if (isAutoScrolling) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            // 4 Speeds: 1x, 2x, 3x, 4x
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf(1, 2, 3, 4).forEach { speed ->
                                    val isSelected = scrollSpeed == speed
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                            )
                                            .clickable { scrollSpeed = speed },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${speed}x",
                                            color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            // Manual Fast scroll buttons (Up / Down)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            listState.animateScrollBy(-400f)
                                        }
                                    },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowUp,
                                        contentDescription = "تحريك لأعلى",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            listState.animateScrollBy(400f)
                                        }
                                    },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "تحريك لأسفل",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, 
                end = 16.dp, 
                top = paddingValues.calculateTopPadding() + 8.dp, 
                bottom = paddingValues.calculateBottomPadding() + 80.dp
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                CategoryHeroBanner(
                    category = category,
                    scenicBg = scenicBg,
                    isQuranCat = isQuranCat
                )
            }
            itemsIndexed(category.azkar) { index, zikr ->
                val savedProgress = progressList.find { it.zikrId == zikr.id }?.count ?: 0
                ZikrLuxuryCard(
                    zikr = zikr,
                    itemIndex = index + 1,
                    totalItems = category.azkar.size,
                    textSizeMultiplier = textSizeMultiplier,
                    categoryTitle = category.title,
                    savedProgress = savedProgress,
                    isFavorite = favoritesList.any { it.zikrId == zikr.id },
                    onProgressUpdate = { newCount ->
                        viewModel.saveProgress(zikr.id, newCount)
                    },
                    onFavoriteToggle = {
                        viewModel.toggleFavorite(zikr.id)
                    },
                    onQuranClick = onQuranClick
                )
            }
        }
    }
}
}

@Composable
fun CategoryHeroBanner(
    category: Category,
    scenicBg: Int,
    isQuranCat: Boolean
) {
    val (engSub, arSub) = getCategorySubtext(category.title)
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = if (isDark) 0.45f else 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (isQuranCat) {
                Image(
                    painter = painterResource(id = R.drawable.quran_surah_banner_ornate),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(id = scenicBg),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            // High-contrast atmospheric gradient to make texts pop vibrantly
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.20f),
                                Color.Black.copy(alpha = 0.50f),
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            // Content on top of banner
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top row: Category icon badge & hadith count chip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0F172A).copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ZikrCategoryIcon(title = category.title, modifier = Modifier.size(20.dp))
                            Text(
                                text = engSub,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                color = Color(0xFFF1F5F9)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f)
                    ) {
                        Text(
                            text = "${category.azkar.size} أذكار",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Bottom: Title and Arabic subtext
                Column {
                    Text(
                        text = category.displayTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = if (isQuranCategory(category.title)) QuranFontFamily else BushraFontFamily,
                            fontSize = 22.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = arSub,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        color = Color(0xFFCBD5E1),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun ZikrLuxuryCard(
    zikr: Zikr,
    itemIndex: Int = 0,
    totalItems: Int = 0,
    textSizeMultiplier: Float = 1.0f, 
    categoryTitle: String,
    savedProgress: Int, 
    isFavorite: Boolean,
    onProgressUpdate: (Int) -> Unit,
    onFavoriteToggle: () -> Unit,
    onQuranClick: (String, String?) -> Unit = { _, _ -> }
) {
    var currentCount by remember(savedProgress) { mutableIntStateOf(savedProgress) }
    val isCompleted = currentCount >= zikr.count
    val view = LocalView.current
    val isDarkCard = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("zikr_card_${zikr.id}"),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) 
                MaterialTheme.colorScheme.surface.copy(alpha = if (isDarkCard) 0.85f else 0.78f)
            else 
                if (isDarkCard) MaterialTheme.colorScheme.surface.copy(alpha = 0.92f) else Color(0xFFFFFDF8).copy(alpha = 0.88f)
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp, 
            if (isCompleted) MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f) 
            else MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCompleted) 0.dp else 8.dp)
    ) {
        Column(
            modifier = Modifier
                .clickable(enabled = !isCompleted) {
                    if (currentCount < zikr.count) {
                        currentCount++
                        onProgressUpdate(currentCount)
                        view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                    }
                }
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .animateContentSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Actions/Info Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (itemIndex > 0 && totalItems > 0) {
                    val indexText = "${convertToArabicNumerals(itemIndex.toString())} من ${convertToArabicNumerals(totalItems.toString())}"
                    Surface(
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = indexText,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
                    val context = androidx.compose.ui.platform.LocalContext.current
                    IconButton(onClick = {
                        clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(zikr.text))
                        android.widget.Toast.makeText(context, "تم النسخ", android.widget.Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "نسخ",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                    IconButton(onClick = {
                        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_TEXT, zikr.text)
                        }
                        context.startActivity(android.content.Intent.createChooser(intent, "مشاركة الذكر"))
                    }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "مشاركة",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                    IconButton(onClick = onFavoriteToggle) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "حفظ",
                            tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val formattedZekrText = remember(zikr.text) { formatQuranicText(zikr.text ?: "") }
            val isQuran = zikr.isQuran
            val isTripleMuawwidhat = zikr.surahName == "المُعَوِّذَاتُ الثَّلَاثُ" || 
                (formattedZekrText.contains("قُلْ هُوَ اللَّهُ أَحَدٌ") && formattedZekrText.contains("قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ") && formattedZekrText.contains("قُلْ أَعُوذُ بِرَبِّ النَّاسِ"))

            if (isQuran) {
                if (isTripleMuawwidhat) {
                    // Render the 3 short Surahs individually with individual ornate banners and basmalahs!
                    val ikhlasText = "قُلْ هُوَ اللَّهُ أَحَدٌ ﴿١﴾ اللَّهُ الصَّمَدُ ﴿٢﴾ لَمْ يَلِدْ وَلَمْ يُولَدْ ﴿٣﴾ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ ﴿٤﴾"
                    val falaqText = "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ﴿١﴾ مِن شَرِّ مَا خَلَقَ ﴿٢﴾ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ﴿٣﴾ وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ﴿٤﴾ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ ﴿٥﴾"
                    val nasText = "قُلْ أَعُوذُ بِرَبِّ النَّاسِ ﴿١﴾ مَلِكِ النَّاسِ ﴿٢﴾ إِلَهِ النَّاسِ ﴿٣﴾ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ﴿٤﴾ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ﴿٥﴾ مِنَ الْجِنَّةِ وَالنَّاسِ ﴿٦﴾"

                    // 1. Surah Al-Ikhlas
                    QuranSurahBanner(
                        title = "سُورَةُ الإِخْلَاصِ",
                        subtitle = "مَكِّيَّةٌ - ٤ آيَاتٍ",
                        modifier = Modifier.padding(bottom = 6.dp),
                        onClick = { onQuranClick("سُورَةُ الإِخْلَاصِ", ikhlasText) }
                    )
                    QuranBasmalah(modifier = Modifier.padding(bottom = 4.dp))
                    QuranicTextRenderer(
                        text = ikhlasText,
                        fontSize = 28f * textSizeMultiplier,
                        baseColor = if (isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.70f) else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // 2. Surah Al-Falaq
                    QuranSurahBanner(
                        title = "سُورَةُ الفَلَقِ",
                        subtitle = "مَكِّيَّةٌ - ٥ آيَاتٍ",
                        modifier = Modifier.padding(bottom = 6.dp),
                        onClick = { onQuranClick("سُورَةُ الفَلَقِ", falaqText) }
                    )
                    QuranBasmalah(modifier = Modifier.padding(bottom = 4.dp))
                    QuranicTextRenderer(
                        text = falaqText,
                        fontSize = 28f * textSizeMultiplier,
                        baseColor = if (isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.70f) else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // 3. Surah An-Nas
                    QuranSurahBanner(
                        title = "سُورَةُ النَّاسِ",
                        subtitle = "مَكِّيَّةٌ - ٦ آيَاتٍ",
                        modifier = Modifier.padding(bottom = 6.dp),
                        onClick = { onQuranClick("سُورَةُ النَّاسِ", nasText) }
                    )
                    QuranBasmalah(modifier = Modifier.padding(bottom = 4.dp))
                    QuranicTextRenderer(
                        text = nasText,
                        fontSize = 28f * textSizeMultiplier,
                        baseColor = if (isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.70f) else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                    )
                } else {
                    val surahTitle = zikr.surahName ?: "آيَةٌ قُرْآنِيَّةٌ كَرِيمَةٌ"
                    val surahSubtitle = zikr.surahSubtitle

                    QuranSurahBanner(
                        title = surahTitle,
                        subtitle = surahSubtitle,
                        modifier = Modifier.padding(bottom = 8.dp),
                        onClick = { onQuranClick(surahTitle, formattedZekrText) }
                    )

                    val isSurahWithBasmalah = (surahTitle.contains("الإخلاص") || surahTitle.contains("الإِخْلَاصِ") ||
                                              surahTitle.contains("الفلق") || surahTitle.contains("الفَلَقِ") ||
                                              surahTitle.contains("الناس") || surahTitle.contains("النَّاسِ") ||
                                              surahTitle.contains("الملك") || surahTitle.contains("المُلْكِ") ||
                                              surahTitle.contains("الكافرون") || surahTitle.contains("الكَافِرُونَ") ||
                                              surahTitle.contains("الفاتحة") || surahTitle.contains("الفَاتِحَةِ")) &&
                                              !surahTitle.contains("البَقَرَةِ") && !surahTitle.contains("آلِ عِمْرَانَ")

                    if (isSurahWithBasmalah) {
                        QuranBasmalah(modifier = Modifier.padding(bottom = 6.dp))
                    }

                    QuranicTextRenderer(
                        text = formattedZekrText,
                        fontSize = 28f * textSizeMultiplier,
                        baseColor = if (isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.70f) else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                    )
                }
            } else {
                // Show Hadith preamble card if present (narrative taught by Prophet ﷺ)
                if (!zikr.hadithPreamble.isNullOrBlank() && zikr.hadithPreamble != zikr.hadithContext) {
                    HadithPreambleCard(
                        preamble = zikr.hadithPreamble,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                // Show Hadith narrative / context card ABOVE the Dhikr text
                // exactly fulfilling the user request: "وضع هذه الميزة فوق كل ذكر"
                if (!zikr.hadithContext.isNullOrBlank()) {
                    HadithContextCard(
                        contextText = zikr.hadithContext,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp).padding(bottom = 16.dp)
                    )
                }

                Text(
                    text = formattedZekrText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = HadithFontFamily,
                        textAlign = TextAlign.Center,
                        fontSize = MaterialTheme.typography.headlineMedium.fontSize,
                        lineHeight = MaterialTheme.typography.headlineMedium.lineHeight
                    ),
                    color = if (isCompleted) 
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.70f) 
                    else 
                        MaterialTheme.colorScheme.onSurface
                )
            }

            // For Quranic verses, show Hadith virtue / context card below the Quranic text
            if (isQuran && !zikr.hadithContext.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                HadithContextCard(
                    contextText = zikr.hadithContext,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                )
            }

            // Show Hadith Source Citation & Verification Grading Badge
            if (!zikr.hadithSource.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                HadithSourceCard(
                    sourceText = zikr.hadithSource,
                    grading = zikr.hadithGrading,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                )
            }

            if (!zikr.instructions.isNullOrBlank() && zikr.instructions != zikr.hadithContext && zikr.instructions != zikr.hadithSource) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = zikr.instructions,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Clean Counter & Reset Row (Pure tactile counter, NO audio controls)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                // Reset Button
                IconButton(
                    onClick = {
                        currentCount = 0
                        onProgressUpdate(0)
                    }, 
                    enabled = currentCount > 0,
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            if (currentCount > 0) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f) else Color.Transparent,
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "إعادة التعيين",
                        tint = if (currentCount > 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Interactive Main Counter
                Box(
                    modifier = Modifier.size(92.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (zikr.count > 0) {
                        val progress by animateFloatAsState(
                            targetValue = if (zikr.count > 0) currentCount.toFloat() / zikr.count.toFloat() else 1f,
                            label = "progress"
                        )
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f),
                            strokeWidth = 6.dp,
                            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .background(
                                if (isCompleted) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)
                                else MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                            )
                            .border(1.5.dp, if (isCompleted) Color.Transparent else MaterialTheme.colorScheme.secondary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(targetState = currentCount, label = "counter") { count ->
                            if (count >= zikr.count && zikr.count > 0) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "تم",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(38.dp)
                                )
                            } else {
                                val remaining = if (zikr.count > 0) zikr.count - count else 1
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = convertToArabicNumerals("$remaining"),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 24.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (zikr.count > 1) {
                                        Text(
                                            text = "من ${convertToArabicNumerals("${zikr.count}")}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                
                // Empty balancing box for symmetrical aesthetic centering
                Box(modifier = Modifier.size(44.dp))
            }
        }
    }
}
