package com.example.model

import android.content.Context
import android.content.SharedPreferences
import com.example.ui.theme.AppColorHarmony
import com.example.ui.theme.AppFontOption
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("hisn_settings_v2", Context.MODE_PRIVATE)
    private val gson = Gson()

    var themeMode: String
        get() = prefs.getString("theme_mode", "dark") ?: "dark"
        set(value) = prefs.edit().putString("theme_mode", value).apply()

    var selectedWallpaperId: String
        get() = prefs.getString("wallpaper_id_v3", "wp_01_kaaba") ?: "wp_01_kaaba"
        set(value) = prefs.edit().putString("wallpaper_id_v3", value).apply()

    // "auto" means palette automatically tracks the selected wallpaper; otherwise a specific palette id
    var selectedPaletteId: String
        get() = prefs.getString("palette_id_v3", "auto") ?: "auto"
        set(value) = prefs.edit().putString("palette_id_v3", value).apply()

    var colorHarmonyId: String
        get() = prefs.getString("color_harmony", AppColorHarmony.ROYAL_NAVY_GOLD.id)
            ?: AppColorHarmony.ROYAL_NAVY_GOLD.id
        set(value) = prefs.edit().putString("color_harmony", value).apply()

    var fontOptionId: String
        get() = prefs.getString("font_option_v3", AppFontOption.VESTERBRO.id) ?: AppFontOption.VESTERBRO.id
        set(value) = prefs.edit().putString("font_option_v3", value).apply()

    var fontSizeSp: Float
        get() = prefs.getFloat("font_size_sp", 22f)
        set(value) = prefs.edit().putFloat("font_size_sp", value.coerceIn(16f, 34f)).apply()

    var vibrationEnabled: Boolean
        get() = prefs.getBoolean("vibration_enabled", true)
        set(value) = prefs.edit().putBoolean("vibration_enabled", value).apply()

    var tasbeehSoundEnabled: Boolean
        get() = prefs.getBoolean("tasbeeh_sound_enabled", true)
        set(value) = prefs.edit().putBoolean("tasbeeh_sound_enabled", value).apply()

    var selectedBeadStyleId: String
        get() = prefs.getString("bead_style", BeadStyle.AMBER.id) ?: BeadStyle.AMBER.id
        set(value) = prefs.edit().putString("bead_style", value).apply()

    var selectedTasbeehId: String
        get() = prefs.getString("selected_tasbeeh_id", "tasbih_subhanallah_wabihamdihi")
            ?: "tasbih_subhanallah_wabihamdihi"
        set(value) = prefs.edit().putString("selected_tasbeeh_id", value).apply()

    var tasbeehCount: Int
        get() = prefs.getInt("tasbeeh_count", 0)
        set(value) = prefs.edit().putInt("tasbeeh_count", value.coerceAtLeast(0)).apply()

    var tasbeehTarget: Int
        get() = prefs.getInt("tasbeeh_target", 0) // 0 = open counter by default
        set(value) = prefs.edit().putInt("tasbeeh_target", value.coerceAtLeast(0)).apply()

    var tasbeehTotalLifetime: Long
        get() = prefs.getLong("tasbeeh_lifetime", 0L)
        set(value) = prefs.edit().putLong("tasbeeh_lifetime", value.coerceAtLeast(0L)).apply()

    var mosqueThemeMode: String
        get() = prefs.getString("mosque_theme_mode", "auto") ?: "auto"
        set(value) = prefs.edit().putString("mosque_theme_mode", value).apply()

    // Default Iqamah offsets per user specification: Fajr 20, Dhuhr/Asr/Isha 15, Maghrib 10
    fun getIqamahOffset(prayerKey: String): Int {
        val defaultMinutes = when (prayerKey) {
            "fajr" -> 20
            "maghrib" -> 10
            else -> 15
        }
        return prefs.getInt("iqamah_offset_$prayerKey", defaultMinutes)
    }

    fun setIqamahOffset(prayerKey: String, minutes: Int) {
        prefs.edit().putInt("iqamah_offset_$prayerKey", minutes.coerceIn(1, 60)).apply()
    }

    var cityName: String
        get() = prefs.getString("city_name", "مكة المكرمة") ?: "مكة المكرمة"
        set(value) = prefs.edit().putString("city_name", value).apply()

    var latitude: Double
        get() = java.lang.Double.longBitsToDouble(
            prefs.getLong("city_lat", java.lang.Double.doubleToRawLongBits(21.4225))
        )
        set(value) = prefs.edit().putLong("city_lat", java.lang.Double.doubleToRawLongBits(value)).apply()

    var longitude: Double
        get() = java.lang.Double.longBitsToDouble(
            prefs.getLong("city_lng", java.lang.Double.doubleToRawLongBits(39.8262))
        )
        set(value) = prefs.edit().putLong("city_lng", java.lang.Double.doubleToRawLongBits(value)).apply()

    var calculationMethodId: String
        get() = prefs.getString("calc_method", "UMM_AL_QURA") ?: "UMM_AL_QURA"
        set(value) = prefs.edit().putString("calc_method", value).apply()

    var hanafiAsr: Boolean
        get() = prefs.getBoolean("hanafi_asr", false)
        set(value) = prefs.edit().putBoolean("hanafi_asr", value).apply()

    var adhanAlertsEnabled: Boolean
        get() = prefs.getBoolean("adhan_alerts_enabled", true)
        set(value) = prefs.edit().putBoolean("adhan_alerts_enabled", value).apply()

    fun getFavoriteIds(): Set<Int> {
        val raw = prefs.getString("favorite_ids", null) ?: return emptySet()
        return try {
            val type = object : TypeToken<Set<Int>>() {}.type
            gson.fromJson(raw, type) ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun saveFavoriteIds(ids: Set<Int>) {
        prefs.edit().putString("favorite_ids", gson.toJson(ids)).apply()
    }

    fun getProgressMap(): Map<Int, Int> {
        val raw = prefs.getString("zikr_progress", null) ?: return emptyMap()
        return try {
            val type = object : TypeToken<Map<Int, Int>>() {}.type
            gson.fromJson(raw, type) ?: emptyMap()
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveProgressMap(map: Map<Int, Int>) {
        prefs.edit().putString("zikr_progress", gson.toJson(map)).apply()
    }

    var widgetAzkarIndex: Int
        get() = prefs.getInt("widget_azkar_index", 0)
        set(value) = prefs.edit().putInt("widget_azkar_index", value.coerceAtLeast(0)).apply()

    var widgetAzkarCount: Int
        get() = prefs.getInt("widget_azkar_count", 0)
        set(value) = prefs.edit().putInt("widget_azkar_count", value.coerceAtLeast(0)).apply()
}
