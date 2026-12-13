package com.cheikhiyya.tariqa.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.cheikhiyya.tariqa.MainActivity
import com.cheikhiyya.tariqa.R
import com.cheikhiyya.tariqa.data.ISLAMIC_OCCASIONS
import com.cheikhiyya.tariqa.data.MAWASIM
import com.cheikhiyya.tariqa.settings.AppSettings
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * التذكير بالورد (صباحا ومساء) وبالمناسبات القريبة — إشعارات محلية
 * على الهاتف، بدون إنترنت.
 */
object Reminders {
    private const val CHANNEL_ID = "wird_reminders"
    private const val SLOT_MORNING = 1
    private const val SLOT_EVENING = 2
    const val EXTRA_SLOT = "slot"

    /** يعيد جدولة التذكيرين حسب الإعدادات (أو يلغيهما). */
    fun schedule(context: Context) {
        AppSettings.init(context)
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        listOf(SLOT_MORNING, SLOT_EVENING).forEach { am.cancel(pendingFor(context, it)) }
        if (!AppSettings.remindersEnabled) return
        setDaily(context, am, SLOT_MORNING, AppSettings.morningMinutes)
        setDaily(context, am, SLOT_EVENING, AppSettings.eveningMinutes)
    }

    private fun setDaily(context: Context, am: AlarmManager, slot: Int, minutesOfDay: Int) {
        val now = LocalDateTime.now()
        var at = now.toLocalDate().atTime(minutesOfDay / 60, minutesOfDay % 60)
        if (!at.isAfter(now)) at = at.plusDays(1)
        val millis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, millis, AlarmManager.INTERVAL_DAY, pendingFor(context, slot))
    }

    private fun pendingFor(context: Context, slot: Int): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).putExtra(EXTRA_SLOT, slot)
        return PendingIntent.getBroadcast(
            context,
            slot,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "التذكير بالورد والمناسبات", NotificationManager.IMPORTANCE_DEFAULT),
            )
        }
    }

    private fun openAppIntent(context: Context): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun notify(context: Context, id: Int, title: String, text: String) {
        ensureChannel(context)
        val nmc = NotificationManagerCompat.from(context)
        if (!nmc.areNotificationsEnabled()) return
        val n = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .setColor(0xFF0B3D2E.toInt())
            .build()
        try {
            nmc.notify(id, n)
        } catch (_: SecurityException) {
            // لم يُمنح إذن الإشعارات: لا شيء
        }
    }

    /** يُستدعى من المستقبِل عند حلول موعد التذكير. */
    fun fire(context: Context, slot: Int) {
        AppSettings.init(context)
        if (!AppSettings.remindersEnabled) return
        if (slot == SLOT_MORNING) {
            notify(context, 101, "ورد الصباح", "صباح الخير والذكر — حان وقت ورد الصباح: حزب الفلاح والأذكار.")
            notifyOccasions(context)
        } else {
            notify(context, 102, "ورد المساء", "مساء الخير والذكر — لا تنس ورد المساء والمسبحة.")
        }
    }

    /** تنبيه بالمناسبات الهجرية القريبة (اليوم، غدا، بعد 3 أيام) وبالمواسم في أول شهرها. */
    private fun notifyOccasions(context: Context) {
        val today = LocalDate.now()
        var id = 200
        (ISLAMIC_OCCASIONS + MAWASIM).forEach { o ->
            val date = Hijri.nextDate(o, today) ?: return@forEach
            if (o.hijriMonth in 1..12) {
                val days = ChronoUnit.DAYS.between(today, date)
                val whenText = when (days) {
                    0L -> "اليوم"
                    1L -> "غدا"
                    3L -> "بعد 3 أيام"
                    else -> null
                }
                if (whenText != null) notify(context, id++, o.title, "$whenText — ${Hijri.format(date)}")
            } else if (today.dayOfMonth == 1 && today.monthValue == o.gregorianMonth) {
                notify(context, id++, o.title, "هذا الشهر: ${o.approxText}. تابع إعلان الزاوية للتاريخ الدقيق.")
            }
        }
    }
}

/** يستقبل منبّه التذكير اليومي. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Reminders.fire(context, intent.getIntExtra(Reminders.EXTRA_SLOT, 1))
    }
}

/** بعد إعادة تشغيل الهاتف أو تحديث التطبيق تُمسح المنبّهات، فنعيد جدولتها. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Reminders.schedule(context)
    }
}
