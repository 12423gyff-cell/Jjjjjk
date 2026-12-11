package com.example.prayer

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class CalculationMethodOption(
    val id: String,
    val arabicName: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaIntervalMinutes: Int?
) {
    UMM_AL_QURA("UMM_AL_QURA", "أم القرى (مكة المكرمة)", 18.5, null, 90),
    MUSLIM_WORLD_LEAGUE("MWL", "رابطة العالم الإسلامي", 18.0, 17.0, null),
    EGYPTIAN("EGYPTIAN", "الهيئة المصرية العامة", 19.5, 17.5, null),
    KARACHI("KARACHI", "جامعة كراتشي", 18.0, 18.0, null),
    ISNA("ISNA", "أمريكا الشمالية (ISNA)", 15.0, 15.0, null),
    DUBAI("DUBAI", "دبي والإمارات", 18.2, 18.2, null),
    KUWAIT("KUWAIT", "الكويت", 18.0, 17.5, null),
    QATAR("QATAR", "قطر", 18.0, null, 90);

    companion object {
        fun fromId(id: String): CalculationMethodOption =
            entries.firstOrNull { it.id == id } ?: UMM_AL_QURA
    }
}

data class CityPreset(
    val nameAr: String,
    val countryAr: String,
    val lat: Double,
    val lng: Double,
    val defaultMethod: CalculationMethodOption
)

val ARAB_CITIES = listOf(
    CityPreset("مكة المكرمة", "السعودية", 21.4225, 39.8262, CalculationMethodOption.UMM_AL_QURA),
    CityPreset("المدينة المنورة", "السعودية", 24.4672, 39.6112, CalculationMethodOption.UMM_AL_QURA),
    CityPreset("الرياض", "السعودية", 24.7136, 46.6753, CalculationMethodOption.UMM_AL_QURA),
    CityPreset("جدة", "السعودية", 21.5433, 39.1728, CalculationMethodOption.UMM_AL_QURA),
    CityPreset("صنعاء", "اليمن", 15.3694, 44.1910, CalculationMethodOption.UMM_AL_QURA),
    CityPreset("عدن", "اليمن", 12.7855, 45.0187, CalculationMethodOption.UMM_AL_QURA),
    CityPreset("تعز", "اليمن", 13.5779, 44.0170, CalculationMethodOption.UMM_AL_QURA),
    CityPreset("القاهرة", "مصر", 30.0444, 31.2357, CalculationMethodOption.EGYPTIAN),
    CityPreset("دبي", "الإمارات", 25.2048, 55.2708, CalculationMethodOption.DUBAI),
    CityPreset("أبوظبي", "الإمارات", 24.4539, 54.3773, CalculationMethodOption.DUBAI),
    CityPreset("الكويت", "الكويت", 29.3759, 47.9774, CalculationMethodOption.KUWAIT),
    CityPreset("الدوحة", "قطر", 25.2854, 51.5310, CalculationMethodOption.QATAR),
    CityPreset("عمّان", "الأردن", 31.9454, 35.9284, CalculationMethodOption.MUSLIM_WORLD_LEAGUE),
    CityPreset("القدس الشريف", "فلسطين", 31.7683, 35.2137, CalculationMethodOption.MUSLIM_WORLD_LEAGUE),
    CityPreset("دمشق", "سوريا", 33.5138, 36.2765, CalculationMethodOption.MUSLIM_WORLD_LEAGUE),
    CityPreset("بغداد", "العراق", 33.3152, 44.3661, CalculationMethodOption.MUSLIM_WORLD_LEAGUE),
    CityPreset("الرباط", "المغرب", 34.0209, -6.8416, CalculationMethodOption.MUSLIM_WORLD_LEAGUE),
    CityPreset("الجزائر", "الجزائر", 36.7538, 3.0588, CalculationMethodOption.MUSLIM_WORLD_LEAGUE),
    CityPreset("تونس", "تونس", 36.8065, 10.1815, CalculationMethodOption.MUSLIM_WORLD_LEAGUE),
    CityPreset("مسقط", "عُمان", 23.5880, 58.3829, CalculationMethodOption.UMM_AL_QURA),
    CityPreset("إسطنبول", "تركيا", 41.0082, 28.9784, CalculationMethodOption.MUSLIM_WORLD_LEAGUE),
    CityPreset("لندن", "المملكة المتحدة", 51.5072, -0.1276, CalculationMethodOption.MUSLIM_WORLD_LEAGUE)
)

data class PrayerEntry(
    val key: String,
    val arabicName: String,
    val adhanTime: LocalTime,
    val iqamahTime: LocalTime?, // null for Sunrise
    val iqamahOffsetMinutes: Int
)

data class DailyPrayerSchedule(
    val date: LocalDate,
    val hijriFormatted: String,
    val gregorianFormatted: String,
    val weekdayArabic: String,
    val prayers: List<PrayerEntry>,
    val qiblaBearingDegrees: Double
)

object PrayerCalculator {
    private val HIJRI_MONTHS = arrayOf(
        "محرّم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوّال", "ذو القعدة", "ذو الحجة"
    )

    private val GREGORIAN_MONTHS = arrayOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val ARABIC_WEEKDAYS = arrayOf(
        "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت", "الأحد"
    )

    fun calculate(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        zoneId: ZoneId,
        method: CalculationMethodOption,
        hanafiAsr: Boolean,
        iqamahOffsets: Map<String, Int>
    ): DailyPrayerSchedule {
        val tzOffsetHours = zoneId.rules.getOffset(date.atTime(12, 0)).totalSeconds / 3600.0
        val jd = julianDate(date.year, date.monthValue, date.dayOfMonth) - longitude / (15.0 * 24.0)
        val (declination, eqTime) = sunPosition(jd + 0.5)

        val dhuhrHours = fixHour(12.0 + tzOffsetHours - longitude / 15.0 - eqTime)
        val sunriseAngle = 0.833
        val sunriseDiff = sunAngleTimeDiff(sunriseAngle, latitude, declination)
        val sunriseHours = dhuhrHours - sunriseDiff
        val maghribHours = dhuhrHours + sunriseDiff

        val fajrDiff = sunAngleTimeDiff(method.fajrAngle, latitude, declination)
        val fajrHours = dhuhrHours - fajrDiff

        val shadowFactor = if (hanafiAsr) 2.0 else 1.0
        val asrAngle = -radToDeg(atan(1.0 / (shadowFactor + tan(degToRad(abs(latitude - declination))))))
        val asrDiff = sunAngleTimeDiff(asrAngle, latitude, declination)
        val asrHours = dhuhrHours + asrDiff

        val ishaHours = if (method.ishaIntervalMinutes != null) {
            maghribHours + method.ishaIntervalMinutes / 60.0
        } else {
            val ishaDiff = sunAngleTimeDiff(method.ishaAngle ?: 17.0, latitude, declination)
            dhuhrHours + ishaDiff
        }

        val fajr = hoursToLocalTime(fajrHours)
        val sunrise = hoursToLocalTime(sunriseHours)
        val dhuhr = hoursToLocalTime(dhuhrHours)
        val asr = hoursToLocalTime(asrHours)
        val maghrib = hoursToLocalTime(maghribHours)
        val isha = hoursToLocalTime(ishaHours)

        fun makeEntry(key: String, name: String, time: LocalTime, hasIqamah: Boolean): PrayerEntry {
            val offset = iqamahOffsets[key] ?: when (key) {
                "fajr" -> 20
                "maghrib" -> 10
                else -> 15
            }
            return PrayerEntry(
                key = key,
                arabicName = name,
                adhanTime = time,
                iqamahTime = if (hasIqamah) time.plusMinutes(offset.toLong()) else null,
                iqamahOffsetMinutes = if (hasIqamah) offset else 0
            )
        }

        val prayers = listOf(
            makeEntry("fajr", "الفجر", fajr, true),
            makeEntry("sunrise", "الشروق", sunrise, false),
            makeEntry("dhuhr", "الظهر", dhuhr, true),
            makeEntry("asr", "العصر", asr, true),
            makeEntry("maghrib", "المغرب", maghrib, true),
            makeEntry("isha", "العشاء", isha, true)
        )

        val hijri = HijrahDate.from(date)
        val hDay = hijri.get(ChronoField.DAY_OF_MONTH)
        val hMonth = (hijri.get(ChronoField.MONTH_OF_YEAR) - 1).coerceIn(0, 11)
        val hYear = hijri.get(ChronoField.YEAR)
        val hijriStr = "$hDay ${HIJRI_MONTHS[hMonth]} $hYear هـ"

        val gregStr = "${date.dayOfMonth} ${GREGORIAN_MONTHS[date.monthValue - 1]} ${date.year} م"
        val weekday = ARABIC_WEEKDAYS[(date.dayOfWeek.value - 1).coerceIn(0, 6)]

        return DailyPrayerSchedule(
            date = date,
            hijriFormatted = hijriStr,
            gregorianFormatted = gregStr,
            weekdayArabic = weekday,
            prayers = prayers,
            qiblaBearingDegrees = computeQiblaBearing(latitude, longitude)
        )
    }

    fun computeQiblaBearing(latDeg: Double, lngDeg: Double): Double {
        val kaabaLat = degToRad(21.422487)
        val kaabaLng = degToRad(39.826206)
        val lat = degToRad(latDeg)
        val lng = degToRad(lngDeg)
        val dLng = kaabaLng - lng
        val y = sin(dLng)
        val x = cos(lat) * tan(kaabaLat) - sin(lat) * cos(dLng)
        var bearing = radToDeg(atan2(y, x))
        if (bearing < 0) bearing += 360.0
        return bearing
    }

    fun formatTime12Ar(time: LocalTime): String {
        val hour24 = time.hour
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val suffix = if (hour24 < 12) "ص" else "م"
        return String.format(Locale.US, "%02d:%02d %s", hour12, time.minute, suffix)
    }

    fun formatTimeShort(time: LocalTime): String {
        val hour24 = time.hour
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%02d:%02d", hour12, time.minute)
    }

    fun determineNextEvent(
        schedule: DailyPrayerSchedule,
        now: LocalDateTime
    ): Pair<String, Long> {
        val today = now.toLocalDate()
        for (p in schedule.prayers) {
            val adhanDt = LocalDateTime.of(today, p.adhanTime)
            if (adhanDt.isAfter(now)) {
                val secs = java.time.Duration.between(now, adhanDt).seconds
                return "المتبقي لأذان ${p.arabicName}" to secs
            }
            if (p.iqamahTime != null) {
                val iqamahDt = LocalDateTime.of(today, p.iqamahTime)
                if (iqamahDt.isAfter(now)) {
                    val secs = java.time.Duration.between(now, iqamahDt).seconds
                    return "المتبقي لإقامة ${p.arabicName}" to secs
                }
            }
        }
        val tomorrowFajr = LocalDateTime.of(today.plusDays(1), schedule.prayers.first().adhanTime)
        val secs = java.time.Duration.between(now, tomorrowFajr).seconds
        return "المتبقي لأذان الفجر" to secs
    }

    fun currentPrayerKey(schedule: DailyPrayerSchedule, now: LocalTime): String {
        var active = "isha"
        for (p in schedule.prayers) {
            if (!now.isBefore(p.adhanTime)) {
                active = p.key
            }
        }
        return active
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = radToDeg(atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))) / 15.0
        val eqTime = q / 15.0 - fixHour(ra)
        val decl = radToDeg(asin(sin(degToRad(e)) * sin(degToRad(l))))
        return decl to eqTime
    }

    private fun sunAngleTimeDiff(angleDeg: Double, latDeg: Double, declDeg: Double): Double {
        val num = -sin(degToRad(angleDeg)) - sin(degToRad(latDeg)) * sin(degToRad(declDeg))
        val den = cos(degToRad(latDeg)) * cos(degToRad(declDeg))
        val ratio = (num / den).coerceIn(-1.0, 1.0)
        return radToDeg(acos(ratio)) / 15.0
    }

    private fun hoursToLocalTime(hoursInput: Double): LocalTime {
        val h = fixHour(hoursInput)
        val totalMinutes = floor(h * 60.0 + 0.5).toInt().coerceIn(0, 23 * 60 + 59)
        return LocalTime.of(totalMinutes / 60, totalMinutes % 60)
    }

    private fun degToRad(d: Double): Double = d * PI / 180.0
    private fun radToDeg(r: Double): Double = r * 180.0 / PI
    private fun fixAngle(a: Double): Double = (a - 360.0 * floor(a / 360.0))
    private fun fixHour(h: Double): Double = (h - 24.0 * floor(h / 24.0))
}
