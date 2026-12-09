package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.model.TasbeehRepository

/**
 * Widget 3: Resizable Quick Tasbeeh Home Screen Widget.
 * Stays 100% synced with TasbeehRepository (open-count or target mode), supports direct +1 tapping
 * and reset right from the home screen, and deep-links into the full TasbeehScreen.
 */
class TasbeehQuickWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        TasbeehRepository.loadIfNeeded(context)
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_TASBEEH_INCREMENT -> {
                TasbeehRepository.loadIfNeeded(context)
                TasbeehRepository.increment(context)
                refreshAll(context)
            }
            ACTION_TASBEEH_RESET -> {
                TasbeehRepository.loadIfNeeded(context)
                TasbeehRepository.resetCurrentCount(context)
                refreshAll(context)
            }
            ACTION_TASBEEH_SYNC -> {
                TasbeehRepository.loadIfNeeded(context)
                refreshAll(context)
            }
        }
    }

    companion object {
        const val ACTION_TASBEEH_INCREMENT = "com.example.widget.ACTION_TASBEEH_INCREMENT"
        const val ACTION_TASBEEH_RESET = "com.example.widget.ACTION_TASBEEH_RESET"
        const val ACTION_TASBEEH_SYNC = "com.example.widget.ACTION_TASBEEH_SYNC"

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, TasbeehQuickWidgetProvider::class.java))
            ids.forEach { updateWidget(context, manager, it) }
        }

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            TasbeehRepository.loadIfNeeded(context)
            val state = TasbeehRepository.state.value
            val active = state.selectedItem
            val count = state.currentCount
            val target = state.targetCount

            val views = RemoteViews(context.packageName, R.layout.widget_tasbeeh_quick)
            views.setTextViewText(R.id.widget_tasbeeh_title, active.title.ifBlank { "مسبحة حصن المسلم" })
            views.setTextViewText(R.id.widget_tasbeeh_dhikr, active.text)
            views.setTextViewText(R.id.widget_tasbeeh_count, count.toString())

            val modeText = if (target != null && target > 0) {
                "الهدف: $count من $target • انقر للتسبيح"
            } else {
                "عداد مفتوح • انقر للتسبيح +1"
            }
            views.setTextViewText(R.id.widget_tasbeeh_mode, modeText)

            // Direct +1 increment on both counter box and gold button
            val incIntent = Intent(context, TasbeehQuickWidgetProvider::class.java).apply {
                action = ACTION_TASBEEH_INCREMENT
            }
            val incPending = PendingIntent.getBroadcast(
                context,
                6000 + appWidgetId,
                incIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_tasbeeh_tap_area, incPending)
            views.setOnClickPendingIntent(R.id.widget_tasbeeh_plus_btn, incPending)

            // Direct Reset button
            val resetIntent = Intent(context, TasbeehQuickWidgetProvider::class.java).apply {
                action = ACTION_TASBEEH_RESET
            }
            val resetPending = PendingIntent.getBroadcast(
                context,
                6200 + appWidgetId,
                resetIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_tasbeeh_reset_btn, resetPending)

            // Open full Tasbeeh screen on title / dhikr tap
            val openIntent = Intent(context, MainActivity::class.java).apply {
                data = Uri.parse("hisn://tasbeeh")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                context,
                6400 + appWidgetId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_tasbeeh_title, openPending)
            views.setOnClickPendingIntent(R.id.widget_tasbeeh_dhikr, openPending)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
