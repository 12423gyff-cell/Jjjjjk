package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.ui.formatArabicRepetitionPhrase
import com.example.ui.resolveCleanCategoryLabel
import org.json.JSONArray
import java.io.InputStreamReader
import kotlin.random.Random

/**
 * Widget 1: Resizable Illustrated Daily Azkar Card Widget.
 * Renders a high-DPI calligraphy card (matching the app's gallery-exported Zikr PNGs),
 * cycles random Azkar from hisn.json on refresh or periodic update, and deep-links to the chapter.
 */
class AzkarDailyWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId, pickNewRandom = false)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateWidget(context, appWidgetManager, appWidgetId, pickNewRandom = false)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_NEXT_RANDOM_ZIKR) {
            val manager = AppWidgetManager.getInstance(context)
            val specificId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            if (specificId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                updateWidget(context, manager, specificId, pickNewRandom = true)
            } else {
                val ids = manager.getAppWidgetIds(ComponentName(context, AzkarDailyWidgetProvider::class.java))
                ids.forEach { updateWidget(context, manager, it, pickNewRandom = true) }
            }
        }
    }

    companion object {
        const val ACTION_NEXT_RANDOM_ZIKR = "com.example.widget.ACTION_NEXT_RANDOM_ZIKR"
        private const val PREFS_NAME = "hisn_azkar_widget_prefs"

        private data class WidgetZikrEntry(
            val categoryId: Int,
            val chapterTitle: String,
            val zikrText: String,
            val count: Int,
            val note: String?
        )

        private fun loadWidgetZikrPool(context: Context): List<WidgetZikrEntry> {
            val result = mutableListOf<WidgetZikrEntry>()
            try {
                context.assets.open("hisn.json").use { stream ->
                    val jsonStr = InputStreamReader(stream, Charsets.UTF_8).readText()
                    val arr = JSONArray(jsonStr)
                    for (c in 0 until arr.length()) {
                        val catObj = arr.getJSONObject(c)
                        val title = resolveCleanCategoryLabel(catObj.optString("title", "أذكار المسلم"))
                        val catId = c + 1
                        val azkar = catObj.optJSONArray("azkar") ?: continue
                        for (z in 0 until azkar.length()) {
                            val item = azkar.getJSONObject(z)
                            val rawText = item.optString("text", "").trim()
                            // Favor concise & readable Azkar that shine visually on home screen cards
                            if (rawText.length in 14..320) {
                                result.add(
                                    WidgetZikrEntry(
                                        categoryId = catId,
                                        chapterTitle = title,
                                        zikrText = rawText,
                                        count = item.optInt("count", 1),
                                        note = item.optString("reference", "").takeIf { it.isNotBlank() }
                                    )
                                )
                            }
                        }
                    }
                }
            } catch (_: Exception) {
            }
            if (result.isEmpty()) {
                result.add(
                    WidgetZikrEntry(
                        categoryId = 1,
                        chapterTitle = "أذكار الصباح والمساء",
                        zikrText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
                        count = 100,
                        note = "كلمتان خفيفتان على اللسان ثقيلتان في الميزان"
                    )
                )
            }
            return result
        }

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            pickNewRandom: Boolean
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val pool = loadWidgetZikrPool(context)
            val savedIdx = prefs.getInt("zikr_idx_$appWidgetId", -1)
            val chosenIdx = if (pickNewRandom || savedIdx !in pool.indices) {
                var nextIdx = Random.nextInt(pool.size)
                if (pool.size > 1 && nextIdx == savedIdx) {
                    nextIdx = (nextIdx + 1) % pool.size
                }
                prefs.edit().putInt("zikr_idx_$appWidgetId", nextIdx).apply()
                nextIdx
            } else {
                savedIdx
            }

            val entry = pool[chosenIdx]
            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val widthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 280).coerceAtLeast(150)
            val heightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 240).coerceAtLeast(150)

            val countLabel = if (entry.count > 1) formatArabicRepetitionPhrase(entry.count) else null
            val cardBitmap = WidgetCardRenderer.renderAzkarCardBitmap(
                context = context,
                widthDp = widthDp,
                heightDp = heightDp,
                chapterTitle = entry.chapterTitle,
                zikrText = entry.zikrText,
                hadithNote = entry.note,
                countLabel = countLabel
            )

            val views = RemoteViews(context.packageName, R.layout.widget_azkar_daily)
            views.setImageViewBitmap(R.id.widget_azkar_card_image, cardBitmap)

            // Tap card -> open exact Hisn Al-Muslim chapter inside app
            val openIntent = Intent(context, MainActivity::class.java).apply {
                data = Uri.parse("hisn://category/${entry.categoryId}?fromAlarm=false")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                context,
                4000 + appWidgetId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_azkar_card_image, openPending)

            // Tap refresh button -> load another random Zikr immediately
            val refreshIntent = Intent(context, AzkarDailyWidgetProvider::class.java).apply {
                action = ACTION_NEXT_RANDOM_ZIKR
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val refreshPending = PendingIntent.getBroadcast(
                context,
                4500 + appWidgetId,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_azkar_refresh_btn, refreshPending)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
