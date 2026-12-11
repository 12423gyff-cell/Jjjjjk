package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.alarm.AlarmItem
import com.example.alarm.AlarmRepository
import com.example.alarm.AlarmScheduler
import com.example.model.BeadStyle
import com.example.model.Category
import com.example.model.HisnRepository
import com.example.model.ParsedTasbeehLibrary
import com.example.model.PropheticDuasRepository
import com.example.model.PropheticEncyclopediaRoot
import com.example.model.QuranRepository
import com.example.model.QuranSurah
import com.example.model.SearchResult
import com.example.model.SettingsManager
import com.example.model.TasbeehItem
import com.example.model.TasbeehRepository
import com.example.prayer.CalculationMethodOption
import com.example.prayer.CityPreset
import com.example.prayer.DailyPrayerSchedule
import com.example.prayer.PrayerCalculator
import com.example.ui.theme.APP_WALLPAPERS
import com.example.ui.theme.AppColorHarmony
import com.example.ui.theme.AppFontOption
import com.example.ui.theme.AppPalette
import com.example.ui.theme.AppWallpaper
import com.example.ui.theme.findWallpaper
import com.example.ui.theme.resolveActivePalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

data class MainAppState(
    val isLoading: Boolean = true,
    val categories: List<Category> = emptyList(),
    val favoriteIds: Set<Int> = emptySet(),
    val progressMap: Map<Int, Int> = emptyMap(),
    val propheticRoot: PropheticEncyclopediaRoot = PropheticEncyclopediaRoot(),
    val quranSurahs: List<QuranSurah> = emptyList(),
    val tasbeehLibrary: ParsedTasbeehLibrary = ParsedTasbeehLibrary("مكتبة التسابيح", emptyList(), emptyList()),
    val selectedTasbeeh: TasbeehItem? = null,
    val tasbeehCount: Int = 0,
    val tasbeehTarget: Int = 0, // 0 = open counter
    val tasbeehLifetime: Long = 0L,
    val beadStyle: BeadStyle = BeadStyle.AMBER,
    val tasbeehSoundEnabled: Boolean = true,
    val targetReachedTrigger: Int = 0,
    val themeMode: String = "dark",
    val selectedWallpaper: AppWallpaper = APP_WALLPAPERS.first(),
    val selectedPaletteId: String = "auto",
    val activePalette: AppPalette = APP_WALLPAPERS.first().palette,
    val colorHarmony: AppColorHarmony = AppColorHarmony.ROYAL_NAVY_GOLD,
    val fontOption: AppFontOption = AppFontOption.VESTERBRO,
    val fontSizeSp: Float = 22f,
    val vibrationEnabled: Boolean = true,
    val cityName: String = "مكة المكرمة",
    val latitude: Double = 21.4225,
    val longitude: Double = 39.8262,
    val calculationMethod: CalculationMethodOption = CalculationMethodOption.UMM_AL_QURA,
    val hanafiAsr: Boolean = false,
    val mosqueThemeMode: String = "auto",
    val iqamahOffsets: Map<String, Int> = mapOf(
        "fajr" to 20, "dhuhr" to 15, "asr" to 15, "maghrib" to 10, "isha" to 15
    ),
    val prayerSchedule: DailyPrayerSchedule? = null,
    val alarms: List<AlarmItem> = emptyList()
)

class HisnViewModel(application: Application) : AndroidViewModel(application) {
    private val settings = SettingsManager(application)
    private val _state = MutableStateFlow(MainAppState())
    val state: StateFlow<MainAppState> = _state.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            val cats = HisnRepository.loadCategories(ctx)
            val prophetic = PropheticDuasRepository.load(ctx)
            val quran = QuranRepository.loadSurahs(ctx)
            val tasbeehLib = TasbeehRepository.loadLibrary(ctx)
            val savedTasbeehId = settings.selectedTasbeehId
            val currentTasbeeh = tasbeehLib.allItems.firstOrNull { it.id == savedTasbeehId }
                ?: tasbeehLib.allItems.firstOrNull()
            val alarms = AlarmRepository.loadAlarms(ctx)

            val offsets = mapOf(
                "fajr" to settings.getIqamahOffset("fajr"),
                "dhuhr" to settings.getIqamahOffset("dhuhr"),
                "asr" to settings.getIqamahOffset("asr"),
                "maghrib" to settings.getIqamahOffset("maghrib"),
                "isha" to settings.getIqamahOffset("isha")
            )
            val lat = settings.latitude
            val lng = settings.longitude
            val method = CalculationMethodOption.fromId(settings.calculationMethodId)
            val hanafi = settings.hanafiAsr
            val schedule = PrayerCalculator.calculate(
                date = LocalDate.now(),
                latitude = lat,
                longitude = lng,
                zoneId = ZoneId.systemDefault(),
                method = method,
                hanafiAsr = hanafi,
                iqamahOffsets = offsets
            )

            _state.value = MainAppState(
                isLoading = false,
                categories = cats,
                favoriteIds = settings.getFavoriteIds(),
                progressMap = settings.getProgressMap(),
                propheticRoot = prophetic,
                quranSurahs = quran,
                tasbeehLibrary = tasbeehLib,
                selectedTasbeeh = currentTasbeeh,
                tasbeehCount = settings.tasbeehCount,
                tasbeehTarget = settings.tasbeehTarget,
                tasbeehLifetime = settings.tasbeehTotalLifetime,
                beadStyle = BeadStyle.fromId(settings.selectedBeadStyleId),
                tasbeehSoundEnabled = settings.tasbeehSoundEnabled,
                themeMode = settings.themeMode,
                selectedWallpaper = findWallpaper(settings.selectedWallpaperId),
                selectedPaletteId = settings.selectedPaletteId,
                activePalette = resolveActivePalette(
                    settings.selectedWallpaperId,
                    settings.selectedPaletteId
                ),
                colorHarmony = AppColorHarmony.entries.firstOrNull { it.id == settings.colorHarmonyId }
                    ?: AppColorHarmony.ROYAL_NAVY_GOLD,
                fontOption = AppFontOption.fromId(settings.fontOptionId),
                fontSizeSp = settings.fontSizeSp,
                vibrationEnabled = settings.vibrationEnabled,
                cityName = settings.cityName,
                latitude = lat,
                longitude = lng,
                calculationMethod = method,
                hanafiAsr = hanafi,
                mosqueThemeMode = settings.mosqueThemeMode,
                iqamahOffsets = offsets,
                prayerSchedule = schedule,
                alarms = alarms
            )
        }
    }

    fun searchAzkar(query: String): List<SearchResult> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        val results = mutableListOf<SearchResult>()
        for (cat in _state.value.categories) {
            cat.azkar.forEachIndexed { idx, z ->
                if (cat.title.contains(q, ignoreCase = true) || z.text.contains(q, ignoreCase = true)) {
                    results.add(SearchResult(cat, z, idx))
                }
            }
        }
        return results.take(80)
    }

    fun incrementZikr(zikrId: Int, target: Int) {
        val current = _state.value.progressMap[zikrId] ?: 0
        if (current < target) {
            val updated = _state.value.progressMap.toMutableMap()
            updated[zikrId] = current + 1
            settings.saveProgressMap(updated)
            _state.update { it.copy(progressMap = updated) }
        }
    }

    fun resetZikr(zikrId: Int) {
        val updated = _state.value.progressMap.toMutableMap()
        updated.remove(zikrId)
        settings.saveProgressMap(updated)
        _state.update { it.copy(progressMap = updated) }
    }

    fun resetCategoryProgress(category: Category) {
        val updated = _state.value.progressMap.toMutableMap()
        category.azkar.forEach { updated.remove(it.id) }
        settings.saveProgressMap(updated)
        _state.update { it.copy(progressMap = updated) }
    }

    fun toggleFavorite(zikrId: Int) {
        val updated = _state.value.favoriteIds.toMutableSet()
        if (!updated.add(zikrId)) updated.remove(zikrId)
        settings.saveFavoriteIds(updated)
        _state.update { it.copy(favoriteIds = updated) }
    }

    // --- Tasbeeh Actions ---
    fun incrementTasbeeh() {
        val s = _state.value
        val next = s.tasbeehCount + 1
        val nextLife = s.tasbeehLifetime + 1
        settings.tasbeehCount = next
        settings.tasbeehTotalLifetime = nextLife
        val hitTarget = s.tasbeehTarget > 0 && next == s.tasbeehTarget
        _state.update {
            it.copy(
                tasbeehCount = next,
                tasbeehLifetime = nextLife,
                targetReachedTrigger = if (hitTarget) it.targetReachedTrigger + 1 else it.targetReachedTrigger
            )
        }
    }

    fun resetTasbeeh() {
        settings.tasbeehCount = 0
        _state.update { it.copy(tasbeehCount = 0) }
    }

    fun setTasbeehTarget(target: Int) {
        val clean = target.coerceIn(0, 100000)
        settings.tasbeehTarget = clean
        _state.update { it.copy(tasbeehTarget = clean) }
    }

    fun selectTasbeehItem(item: TasbeehItem, keepOpenCounter: Boolean = true) {
        settings.selectedTasbeehId = item.id
        settings.tasbeehCount = 0
        val newTarget = if (keepOpenCounter) 0 else (item.recommendedCount ?: 0)
        settings.tasbeehTarget = newTarget
        _state.update {
            it.copy(
                selectedTasbeeh = item,
                tasbeehCount = 0,
                tasbeehTarget = newTarget
            )
        }
    }

    fun cycleBeadStyle() {
        val list = BeadStyle.entries
        val next = list[(list.indexOf(_state.value.beadStyle) + 1) % list.size]
        settings.selectedBeadStyleId = next.id
        _state.update { it.copy(beadStyle = next) }
    }

    fun setBeadStyle(style: BeadStyle) {
        settings.selectedBeadStyleId = style.id
        _state.update { it.copy(beadStyle = style) }
    }

    fun toggleTasbeehSound() {
        val next = !_state.value.tasbeehSoundEnabled
        settings.tasbeehSoundEnabled = next
        _state.update { it.copy(tasbeehSoundEnabled = next) }
    }

    // --- Prayer Actions ---
    fun selectCity(city: CityPreset) {
        settings.cityName = city.nameAr
        settings.latitude = city.lat
        settings.longitude = city.lng
        settings.calculationMethodId = city.defaultMethod.id
        recalculatePrayers(
            cityName = city.nameAr,
            lat = city.lat,
            lng = city.lng,
            method = city.defaultMethod
        )
    }

    fun updateCoordinates(cityLabel: String, lat: Double, lng: Double) {
        settings.cityName = cityLabel
        settings.latitude = lat
        settings.longitude = lng
        recalculatePrayers(cityName = cityLabel, lat = lat, lng = lng)
    }

    fun setCalculationMethod(method: CalculationMethodOption) {
        settings.calculationMethodId = method.id
        recalculatePrayers(method = method)
    }

    fun setHanafiAsr(hanafi: Boolean) {
        settings.hanafiAsr = hanafi
        recalculatePrayers(hanafi = hanafi)
    }

    fun updateIqamahOffset(prayerKey: String, minutes: Int) {
        val clean = minutes.coerceIn(1, 60)
        settings.setIqamahOffset(prayerKey, clean)
        val updated = _state.value.iqamahOffsets.toMutableMap()
        updated[prayerKey] = clean
        recalculatePrayers(offsets = updated)
    }

    fun setMosqueThemeMode(mode: String) {
        settings.mosqueThemeMode = mode
        _state.update { it.copy(mosqueThemeMode = mode) }
    }

    private fun recalculatePrayers(
        cityName: String = _state.value.cityName,
        lat: Double = _state.value.latitude,
        lng: Double = _state.value.longitude,
        method: CalculationMethodOption = _state.value.calculationMethod,
        hanafi: Boolean = _state.value.hanafiAsr,
        offsets: Map<String, Int> = _state.value.iqamahOffsets
    ) {
        val schedule = PrayerCalculator.calculate(
            date = LocalDate.now(),
            latitude = lat,
            longitude = lng,
            zoneId = ZoneId.systemDefault(),
            method = method,
            hanafiAsr = hanafi,
            iqamahOffsets = offsets
        )
        _state.update {
            it.copy(
                cityName = cityName,
                latitude = lat,
                longitude = lng,
                calculationMethod = method,
                hanafiAsr = hanafi,
                iqamahOffsets = offsets,
                prayerSchedule = schedule
            )
        }
    }

    // --- Settings Actions ---
    fun setThemeMode(mode: String) {
        settings.themeMode = mode
        _state.update { it.copy(themeMode = mode) }
    }

    fun selectWallpaper(wallpaperId: String) {
        settings.selectedWallpaperId = wallpaperId
        val wp = findWallpaper(wallpaperId)
        val palette = resolveActivePalette(wallpaperId, _state.value.selectedPaletteId)
        _state.update {
            it.copy(
                selectedWallpaper = wp,
                activePalette = palette
            )
        }
    }

    fun selectPalette(paletteId: String) {
        settings.selectedPaletteId = paletteId
        val palette = resolveActivePalette(_state.value.selectedWallpaper.id, paletteId)
        _state.update {
            it.copy(
                selectedPaletteId = paletteId,
                activePalette = palette
            )
        }
    }

    fun setColorHarmony(harmony: AppColorHarmony) {
        settings.colorHarmonyId = harmony.id
        _state.update { it.copy(colorHarmony = harmony) }
    }

    fun setFontOption(option: AppFontOption) {
        settings.fontOptionId = option.id
        _state.update { it.copy(fontOption = option) }
    }

    fun setFontSize(size: Float) {
        val clean = size.coerceIn(16f, 34f)
        settings.fontSizeSp = clean
        _state.update { it.copy(fontSizeSp = clean) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        settings.vibrationEnabled = enabled
        _state.update { it.copy(vibrationEnabled = enabled) }
    }

    // --- Alarms ---
    fun addOrUpdateAlarm(alarm: AlarmItem) {
        val ctx = getApplication<Application>()
        val current = _state.value.alarms.toMutableList()
        val idx = current.indexOfFirst { it.id == alarm.id }
        if (idx >= 0) current[idx] = alarm else current.add(alarm)
        AlarmRepository.saveAlarms(ctx, current)
        AlarmScheduler.schedule(ctx, alarm)
        _state.update { it.copy(alarms = current) }
    }

    fun toggleAlarm(id: Int, enabled: Boolean) {
        val item = _state.value.alarms.firstOrNull { it.id == id } ?: return
        addOrUpdateAlarm(item.copy(enabled = enabled))
    }

    fun deleteAlarm(id: Int) {
        val ctx = getApplication<Application>()
        val existing = _state.value.alarms.firstOrNull { it.id == id }
        if (existing != null) AlarmScheduler.cancel(ctx, existing)
        val remaining = _state.value.alarms.filterNot { it.id == id }
        AlarmRepository.saveAlarms(ctx, remaining)
        _state.update { it.copy(alarms = remaining) }
    }
}
