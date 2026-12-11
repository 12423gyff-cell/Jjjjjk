package com.example.ui

import androidx.annotation.DrawableRes
import com.example.R

object DrawableResolver {
    @DrawableRes
    fun categoryImage(title: String): Int = when {
        title.contains("الصباح") -> R.drawable.img_waking_dawn_1789042652505
        title.contains("المساء") -> R.drawable.img_scenic_night_crescent_1788734869352
        title.contains("الاستيقاظ") -> R.drawable.morning_zikr
        title.contains("النوم") || title.contains("تقلب") || title.contains("الفزع") -> R.drawable.sleep_zikr
        title.contains("الوضوء") -> R.drawable.img_wudu_water_1789042564775
        title.contains("المسجد") -> R.drawable.img_scenic_dawn_mosque_1788734857007
        title.contains("الصلاة") || title.contains("الركوع") || title.contains("السجود") || title.contains("التشهد") ->
            R.drawable.img_prayer_sujood_1789042579676
        title.contains("الثوب") -> R.drawable.img_thobe_clothing_1789042591675
        title.contains("السفر") || title.contains("الركوب") || title.contains("الدابة") ->
            R.drawable.img_travel_journey_1789042602879
        title.contains("الطعام") || title.contains("الإفطار") || title.contains("الصائم") ->
            R.drawable.img_food_iftar_1789042616947
        title.contains("المريض") || title.contains("العيادة") || title.contains("وجع") ->
            R.drawable.img_visiting_sick_1789042628190
        title.contains("السوق") -> R.drawable.img_souq_market_1789042639436
        title.contains("المقابر") || title.contains("الميت") || title.contains("الجنازة") ->
            R.drawable.img_cemetery_grave_1789042663054
        title.contains("الرقية") || title.contains("الكرب") || title.contains("الهم") || title.contains("الحزن") || title.contains("الشيطان") ->
            R.drawable.img_shield_ruqyah_1789042674427
        title.contains("المتزوج") || title.contains("الأهل") || title.contains("المنزل") ->
            R.drawable.img_scenic_home_family_1789041152928
        title.contains("الحج") || title.contains("العمرة") || title.contains("عرفة") || title.contains("الطواف") ->
            R.drawable.img_scenic_hajj_kaaba_1789041083891
        title.contains("المطر") || title.contains("الريح") || title.contains("الرعد") ->
            R.drawable.img_scenic_rain_nature_1789041132513
        title.contains("التسبيح") || title.contains("الاستغفار") ->
            R.drawable.img_tasbeeh_beads_1789042698748
        title.contains("القرآن") -> R.drawable.img_scenic_quran_light_1788734895298
        else -> R.drawable.img_scenic_dua_hands_1789041108258
    }

    @DrawableRes
    fun propheticImage(key: String): Int = when (key) {
        "adam_eden" -> R.drawable.img_prophet_adam_eden_1796719447791
        "ayyub_oasis" -> R.drawable.img_prophet_ayyub_oasis_1796719756316
        "madinah_arch" -> R.drawable.img_prophet_madinah_arch_1796719677180
        "musa_sinai" -> R.drawable.img_prophet_musa_sinai_1796719679005
        "nuh_sea" -> R.drawable.img_prophet_nuh_sea_1796719677659
        "sulayman_palace" -> R.drawable.img_prophet_sulayman_palace_1796719756653
        "yunus_ocean" -> R.drawable.img_prophet_yunus_ocean_1796719676335
        "zakariyya_mihrab" -> R.drawable.img_prophet_zakariyya_mihrab_1796719757919
        "kaaba_lanterns" -> R.drawable.bg_kaaba_lanterns_1789062289146
        "arch_calligraphy" -> R.drawable.bg_arch_calligraphy_1789062262942
        "isfahan_dome" -> R.drawable.bg_isfahan_dome_1789062251088
        "dawn_mosque" -> R.drawable.img_scenic_dawn_mosque_1788734857007
        "garden_fountain" -> R.drawable.img_scenic_garden_fountain_1788734882391
        "bg_prayer_1" -> R.drawable.bg_prayer_1
        "bg_prayer_3" -> R.drawable.bg_prayer_3
        else -> R.drawable.bg_kaaba_lanterns_1789062289146
    }
}
