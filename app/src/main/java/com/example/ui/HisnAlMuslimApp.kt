package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.Category
import com.example.ui.theme.HisnAlMuslimTheme
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.LocalIsDarkTheme

private enum class MainTab(val title: String, val icon: ImageVector) {
    AZKAR("الأذكار", Icons.Default.Book),
    DUAS("الأدعية", Icons.Default.VolunteerActivism),
    QURAN("القرآن", Icons.Default.MenuBook),
    PRAYER("الصلاة", Icons.Default.AccessTime),
    SETTINGS("الإعدادات", Icons.Default.Settings)
}

private enum class FullOverlay {
    NONE,
    TASBEEH,
    ALARM,
    FAVORITES
}

@Composable
fun HisnAlMuslimApp(viewModel: HisnViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val darkTheme = when (state.themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    HisnAlMuslimTheme(
        darkTheme = darkTheme,
        palette = state.activePalette,
        fontOption = state.fontOption
    ) {
        var currentTab by rememberSaveable { mutableStateOf(MainTab.AZKAR) }
        var selectedCategoryId by rememberSaveable { mutableStateOf<Int?>(null) }
        var overlay by rememberSaveable { mutableStateOf(FullOverlay.NONE) }
        var speedDialExpanded by remember { mutableStateOf(false) }

        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@HisnAlMuslimTheme
        }

        // Full-screen overlay destinations
        when (overlay) {
            FullOverlay.TASBEEH -> {
                TasbeehScreen(
                    state = state,
                    onBack = { overlay = FullOverlay.NONE },
                    onIncrement = viewModel::incrementTasbeeh,
                    onReset = viewModel::resetTasbeeh,
                    onSetTarget = viewModel::setTasbeehTarget,
                    onSelectTasbeeh = viewModel::selectTasbeehItem,
                    onCycleBead = viewModel::cycleBeadStyle,
                    onToggleSound = viewModel::toggleTasbeehSound
                )
                return@HisnAlMuslimTheme
            }

            FullOverlay.ALARM -> {
                AzkarAlarmScreen(
                    state = state,
                    onBack = { overlay = FullOverlay.NONE },
                    onAddOrUpdateAlarm = viewModel::addOrUpdateAlarm,
                    onToggleAlarm = viewModel::toggleAlarm,
                    onDeleteAlarm = viewModel::deleteAlarm
                )
                return@HisnAlMuslimTheme
            }

            FullOverlay.FAVORITES -> {
                val favAzkar = remember(state.categories, state.favoriteIds) {
                    state.categories.flatMap { it.azkar }.filter { state.favoriteIds.contains(it.id) }
                }
                ZikrListScreen(
                    title = "الأذكار المفضلة",
                    azkar = favAzkar,
                    state = state,
                    onBack = { overlay = FullOverlay.NONE },
                    onIncrement = viewModel::incrementZikr,
                    onResetOne = viewModel::resetZikr,
                    onResetAll = null,
                    onToggleFavorite = viewModel::toggleFavorite
                )
                return@HisnAlMuslimTheme
            }

            FullOverlay.NONE -> Unit
        }

        val activeCategory: Category? = remember(selectedCategoryId, state.categories) {
            selectedCategoryId?.let { id -> state.categories.firstOrNull { it.id == id } }
        }

        if (activeCategory != null) {
            ZikrListScreen(
                title = activeCategory.title,
                azkar = activeCategory.azkar,
                state = state,
                onBack = { selectedCategoryId = null },
                onIncrement = viewModel::incrementZikr,
                onResetOne = viewModel::resetZikr,
                onResetAll = { viewModel.resetCategoryProgress(activeCategory) },
                onToggleFavorite = viewModel::toggleFavorite
            )
            return@HisnAlMuslimTheme
        }

        val palette = LocalAppPalette.current
        val isDark = LocalIsDarkTheme.current

        Scaffold(
            contentWindowInsets = WindowInsets.navigationBars,
            bottomBar = {
                NavigationBar(
                    containerColor = if (isDark) palette.surfaceDark.copy(alpha = 0.96f)
                    else palette.surfaceLight.copy(alpha = 0.96f),
                    tonalElevation = 4.dp
                ) {
                    MainTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentTab == tab,
                            onClick = {
                                speedDialExpanded = false
                                currentTab = tab
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.title) },
                            label = {
                                Text(
                                    text = tab.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            },
            floatingActionButton = {
                // Cohesive Theme-Matched Floating Speed-Dial '+' FAB
                val fabRotation by animateFloatAsState(
                    targetValue = if (speedDialExpanded) 45f else 0f,
                    label = "fab_rotation"
                )
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AnimatedVisibility(
                        visible = speedDialExpanded,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut()
                    ) {
                        CohesiveSpeedDialAction(
                            label = "المسبحة والتسبيح",
                            subtitle = "تسبيح تفاعلي بالخرز",
                            beadDrawableRes = R.drawable.tasbeeh_bead_amber,
                            icon = null,
                            testTag = "fab_option_tasbeeh",
                            onClick = {
                                speedDialExpanded = false
                                overlay = FullOverlay.TASBEEH
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = speedDialExpanded,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut()
                    ) {
                        CohesiveSpeedDialAction(
                            label = "مؤقت ساعة الأذكار",
                            subtitle = "منبّهات وجلسة ذكر",
                            beadDrawableRes = null,
                            icon = Icons.Default.Alarm,
                            testTag = "fab_option_alarm",
                            onClick = {
                                speedDialExpanded = false
                                overlay = FullOverlay.ALARM
                            }
                        )
                    }

                    FloatingActionButton(
                        onClick = { speedDialExpanded = !speedDialExpanded },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = CircleShape,
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp),
                        modifier = Modifier.testTag("main_speed_dial_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "المسبحة ومؤقت الأذكار",
                            modifier = Modifier.rotate(fabRotation)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    MainTab.AZKAR -> CategoryListScreen(
                        state = state,
                        onSelectCategory = { selectedCategoryId = it.id },
                        onOpenFavorites = { overlay = FullOverlay.FAVORITES },
                        onOpenWallpaperStudio = { currentTab = MainTab.SETTINGS }
                    )

                    MainTab.DUAS -> PropheticDuasScreen(state = state)

                    MainTab.QURAN -> QuranReadingScreen(
                        state = state,
                        onChangeFontSize = viewModel::setFontSize
                    )

                    MainTab.PRAYER -> PrayerTimesScreen(
                        state = state,
                        onSelectCity = viewModel::selectCity,
                        onUpdateCoordinates = viewModel::updateCoordinates,
                        onUpdateIqamahOffset = viewModel::updateIqamahOffset,
                        onSetMosqueThemeMode = viewModel::setMosqueThemeMode
                    )

                    MainTab.SETTINGS -> SettingsScreen(
                        state = state,
                        onSetThemeMode = viewModel::setThemeMode,
                        onSelectWallpaper = viewModel::selectWallpaper,
                        onSelectPalette = viewModel::selectPalette,
                        onSetFontOption = viewModel::setFontOption,
                        onSetFontSize = viewModel::setFontSize,
                        onSetVibration = viewModel::setVibrationEnabled,
                        onSetCalcMethod = viewModel::setCalculationMethod,
                        onSetHanafiAsr = viewModel::setHanafiAsr
                    )
                }
            }
        }
    }
}

@Composable
private fun CohesiveSpeedDialAction(
    label: String,
    subtitle: String,
    beadDrawableRes: Int?,
    icon: ImageVector?,
    testTag: String,
    onClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) palette.surfaceDark.copy(alpha = 0.94f) else palette.cardLight
    val accent = MaterialTheme.colorScheme.primary
    val medallionBg = if (isDark) palette.counterOuterDark else palette.counterOuterLight

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(
            width = 1.3.dp,
            brush = Brush.horizontalGradient(
                listOf(accent, palette.accent.copy(alpha = 0.65f))
            )
        ),
        shadowElevation = 10.dp,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = medallionBg,
                border = BorderStroke(1.2.dp, accent.copy(alpha = 0.7f)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (beadDrawableRes != null) {
                        Image(
                            painter = painterResource(id = beadDrawableRes),
                            contentDescription = label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                        )
                    } else if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
