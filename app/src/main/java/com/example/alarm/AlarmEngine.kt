package com.example.alarm

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Calendar

enum class AlarmSoundType(val id: String, val arabicLabel: String) {
    ADHAN("adhan", "الأذان"),
    IQAMAH("iqamah", "الإقامة"),
    GENTLE("gentle", "تنبيه لطيف");

    companion object {
        fun fromId(id: String): AlarmSoundType = entries.firstOrNull { it.id == id } ?: GENTLE
    }
}

data class AlarmItem(
    val id: Int,
    val label: String,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
    val repeatDaily: Boolean = true,
    val soundId: String = AlarmSoundType.GENTLE.id,
    val zikrPrompt: String = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ"
)

object AlarmRepository {
    private const val PREF_NAME = "azkar_alarms_v2"
    private const val KEY_ALARMS = "alarms_json"
    private val gson = Gson()

    fun loadAlarms(context: Context): List<AlarmItem> {
        val prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_ALARMS, null)
        if (raw.isNullOrBlank()) {
            val defaults = listOf(
                AlarmItem(
                    id = 101,
                    label = "أذكار الصباح",
                    hour = 6,
                    minute = 0,
                    enabled = true,
                    repeatDaily = true,
                    soundId = AlarmSoundType.GENTLE.id,
                    zikrPrompt = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ"
                ),
                AlarmItem(
                    id = 102,
                    label = "أذكار المساء",
                    hour = 17,
                    minute = 0,
                    enabled = true,
                    repeatDaily = true,
                    soundId = AlarmSoundType.GENTLE.id,
                    zikrPrompt = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ"
                ),
                AlarmItem(
                    id = 103,
                    label = "أذكار النوم والوتر",
                    hour = 22,
                    minute = 30,
                    enabled = false,
                    repeatDaily = true,
                    soundId = AlarmSoundType.GENTLE.id,
                    zikrPrompt = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي وَبِكَ أَرْفَعُهُ"
                )
            )
            saveAlarms(context, defaults)
            return defaults
        }
        return try {
            val type = object : TypeToken<List<AlarmItem>>() {}.type
            gson.fromJson(raw, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveAlarms(context: Context, alarms: List<AlarmItem>) {
        val prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_ALARMS, gson.toJson(alarms)).apply()
    }
}

object AlarmScheduler {
    fun schedule(context: Context, alarm: AlarmItem) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = buildPendingIntent(context, alarm)
        if (!alarm.enabled) {
            am.cancel(pi)
            return
        }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, alarm.hour)
            set(Calendar.MINUTE, alarm.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            }
        } catch (_: SecurityException) {
            am.set(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
        }
    }

    fun cancel(context: Context, alarm: AlarmItem) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        am.cancel(buildPendingIntent(context, alarm))
    }

    fun rescheduleAll(context: Context) {
        AlarmRepository.loadAlarms(context).forEach { schedule(context, it) }
    }

    private fun buildPendingIntent(context: Context, alarm: AlarmItem): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarm_id", alarm.id)
            putExtra("alarm_label", alarm.label)
            putExtra("alarm_prompt", alarm.zikrPrompt)
            putExtra("alarm_sound", alarm.soundId)
        }
        return PendingIntent.getBroadcast(
            context,
            alarm.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra("alarm_id", 100)
        val label = intent.getStringExtra("alarm_label") ?: "تذكير الأذكار"
        val prompt = intent.getStringExtra("alarm_prompt") ?: "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ"

        val channelId = "azkar_alarm_channel"
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "منبه الأذكار",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات مؤقت ساعة الأذكار اليومية"
            }
            nm.createNotificationChannel(channel)
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context,
            id,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("حصن المسلم • $label")
            .setContentText(prompt)
            .setStyle(NotificationCompat.BigTextStyle().bigText(prompt))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPi)
            .build()

        try {
            nm.notify(id, notif)
        } catch (_: SecurityException) {
            // Notification permission not granted
        }

        // Reschedule if repeatDaily
        val existing = AlarmRepository.loadAlarms(context).firstOrNull { it.id == id }
        if (existing != null && existing.enabled && existing.repeatDaily) {
            AlarmScheduler.schedule(context, existing)
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            AlarmScheduler.rescheduleAll(context)
        }
    }
}
