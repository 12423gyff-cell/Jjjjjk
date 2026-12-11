package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.alarm.AlarmRepository
import com.example.model.HisnRepository
import com.example.model.SettingsManager
import com.example.model.TasbeehRepository
import com.example.prayer.CalculationMethodOption
import com.example.prayer.PrayerCalculator
import com.example.ui.ZikrCardImageExporter
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Locale

class AzkarDailyWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateWidget(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val settings = SettingsManager(context)
        val allAzkar = HisnRepository.loadCategories(context).flatMap { it.azkar }
        if (allAzkar.isEmpty()) return

        when (intent.action) {
            ACTION_NEXT -> {
                settings.widgetAzkarIndex = (settings.widgetAzkarIndex + 1) % allAzkar.size
                settings.widgetAzkarCount = 0
                refreshAll(context)
            }
            ACTION_PREV -> {
                settings.widgetAzkarIndex = (settings.widgetAzkarIndex - 1 + allAzkar.size) % allAzkar.size
                settings.widgetAzkarCount = 0
                refreshAll(context)
            }
            ACTION_COUNT -> {
                val zikr = allAzkar[settings.widgetAzkarIndex % allAzkar.size]
                val next = settings.widgetAzkarCount + 1
                if (next >= zikr.count) {
                    settings.widgetAzkarIndex = (settings.widgetAzkarIndex + 1) % allAzkar.size
                    settings.widgetAzkarCount = 0
                } else {
                    settings.widgetAzkarCount = next
                }
                refreshAll(context)
            }
        }
    }

    companion object {
        const val ACTION_NEXT = "com.example.widget.ACTION_AZKAR_NEXT"
        const val ACTION_PREV = "com.example.widget.ACTION_AZKAR_PREV"
        const val ACTION_COUNT = "com.example.widget.ACTION_AZKAR_COUNT"

        fun refreshAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, AzkarDailyWidgetProvider::class.java))
            ids.forEach { updateWidget(context, mgr, it) }
        }

        private fun updateWidget(context: Context, mgr: AppWidgetManager, widgetId: Int) {
            val settings = SettingsManager(context)
            val allAzkar = HisnRepository.loadCategories(context).flatMap { it.azkar }
            val zikr = allAzkar.getOrNull(settings.widgetAzkarIndex % allAzkar.size.coerceAtLeast(1))
            val isDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES

            val views = RemoteViews(context.packageName, R.layout.widget_azkar_daily)
            val bmp = ZikrCardImageExporter.renderZikrCardBitmap(
                context = context,
                title = zikr?.category ?: "حصن المسلم",
                zikrText = zikr?.text ?: "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
                subtitle = zikr?.hadithSource.orEmpty(),
                isDark = isDark,
                width = 800,
                height = 600
            )
            views.setImageViewBitmap(R.id.widget_azkar_card_image, bmp)
            views.setTextViewText(
                R.id.widget_azkar_counter,
                "${settings.widgetAzkarCount} / ${zikr?.count ?: 1}"
            )
            views.setOnClickPendingIntent(R.id.widget_azkar_next, actionPi(context, ACTION_NEXT, 11))
            views.setOnClickPendingIntent(R.id.widget_azkar_prev, actionPi(context, ACTION_PREV, 12))
            views.setOnClickPendingIntent(R.id.widget_azkar_counter, actionPi(context, ACTION_COUNT, 13))
            views.setOnClickPendingIntent(R.id.widget_azkar_card_image, openAppPi(context, 14))
            mgr.updateAppWidget(widgetId, views)
        }

        private fun actionPi(context: Context, action: String, req: Int): PendingIntent {
            val i = Intent(context, AzkarDailyWidgetProvider::class.java).apply { this.action = action }
            return PendingIntent.getBroadcast(
                context, req, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}

class PrayerBoardWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val settings = SettingsManager(context)
        val offsets = mapOf(
            "fajr" to settings.getIqamahOffset("fajr"),
            "dhuhr" to settings.getIqamahOffset("dhuhr"),
            "asr" to settings.getIqamahOffset("asr"),
            "maghrib" to settings.getIqamahOffset("maghrib"),
            "isha" to settings.getIqamahOffset("isha")
        )
        val schedule = PrayerCalculator.calculate(
            date = LocalDate.now(),
            latitude = settings.latitude,
            longitude = settings.longitude,
            zoneId = ZoneId.systemDefault(),
            method = CalculationMethodOption.fromId(settings.calculationMethodId),
            hanafiAsr = settings.hanafiAsr,
            iqamahOffsets = offsets
        )
        val (nextLabel, secs) = PrayerCalculator.determineNextEvent(schedule, LocalDateTime.now())
        val hrs = secs / 3600
        val mins = (secs % 3600) / 60

        val tableText = schedule.prayers.filter { it.iqamahTime != null }.joinToString("\n") { p ->
            "${p.arabicName}:  أذان ${PrayerCalculator.formatTime12Ar(p.adhanTime)}  |  إقامة ${PrayerCalculator.formatTime12Ar(p.iqamahTime!!)}"
        }

        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_prayer_board)
            views.setTextViewText(R.id.widget_prayer_city, settings.cityName)
            views.setTextViewText(R.id.widget_prayer_hijri, schedule.hijriFormatted)
            views.setTextViewText(R.id.widget_prayer_next, "$nextLabel (${hrs}س ${mins}د)")
            views.setTextViewText(R.id.widget_prayer_table, tableText)
            views.setOnClickPendingIntent(R.id.widget_prayer_root, openAppPi(context, 21))
            manager.updateAppWidget(id, views)
        }
    }
}

class TasbeehQuickWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateWidget(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val settings = SettingsManager(context)
        when (intent.action) {
            ACTION_INC -> {
                settings.tasbeehCount += 1
                settings.tasbeehTotalLifetime += 1
                refreshAll(context)
            }
            ACTION_RESET -> {
                settings.tasbeehCount = 0
                refreshAll(context)
            }
        }
    }

    companion object {
        const val ACTION_INC = "com.example.widget.ACTION_TASBEEH_INCREMENT"
        const val ACTION_RESET = "com.example.widget.ACTION_TASBEEH_RESET"

        fun refreshAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, TasbeehQuickWidgetProvider::class.java))
            ids.forEach { updateWidget(context, mgr, it) }
        }

        private fun updateWidget(context: Context, mgr: AppWidgetManager, id: Int) {
            val settings = SettingsManager(context)
            val lib = TasbeehRepository.loadLibrary(context)
            val item = lib.allItems.firstOrNull { it.id == settings.selectedTasbeehId }
                ?: lib.allItems.firstOrNull()

            val views = RemoteViews(context.packageName, R.layout.widget_tasbeeh_quick)
            views.setTextViewText(R.id.widget_tasbeeh_phrase, item?.text ?: "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ")
            views.setTextViewText(R.id.widget_tasbeeh_count, settings.tasbeehCount.toString())
            views.setOnClickPendingIntent(R.id.widget_tasbeeh_tap_btn, actionPi(context, ACTION_INC, 31))
            views.setOnClickPendingIntent(R.id.widget_tasbeeh_reset_btn, actionPi(context, ACTION_RESET, 32))
            views.setOnClickPendingIntent(R.id.widget_tasbeeh_phrase, openAppPi(context, 33))
            mgr.updateAppWidget(id, views)
        }

        private fun actionPi(context: Context, action: String, req: Int): PendingIntent {
            val i = Intent(context, TasbeehQuickWidgetProvider::class.java).apply { this.action = action }
            return PendingIntent.getBroadcast(
                context, req, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}

class AzkarAlarmWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val alarms = AlarmRepository.loadAlarms(context).filter { it.enabled }
        val next = alarms.firstOrNull()
        val timeText = if (next != null) {
            val h12 = when {
                next.hour == 0 -> 12
                next.hour > 12 -> next.hour - 12
                else -> next.hour
            }
            val period = if (next.hour < 12) "ص" else "م"
            String.format(Locale.US, "%02d:%02d %s", h12, next.minute, period)
        } else {
            "--:--"
        }
        val labelText = next?.label ?: "لا يوجد منبه مفعّل"

        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_azkar_alarm)
            views.setTextViewText(R.id.widget_alarm_next_time, timeText)
            views.setTextViewText(R.id.widget_alarm_next_label, labelText)
            views.setOnClickPendingIntent(R.id.widget_alarm_root, openAppPi(context, 41))
            manager.updateAppWidget(id, views)
        }
    }
}

private fun openAppPi(context: Context, req: Int): PendingIntent {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    return PendingIntent.getActivity(
        context, req, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}
