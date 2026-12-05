package com.kashef.aldurar.core

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.kashef.aldurar.MainActivity
import com.kashef.aldurar.R
import java.util.Calendar

/** Fires at prayer time: shows a notification and plays the adhan when enabled. */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayer = intent.getStringExtra(EXTRA_PRAYER) ?: return
        val name = PRAYER_NAMES[prayer] ?: prayer
        Notifier.showPrayer(context, name)
        if (intent.getBooleanExtra(EXTRA_ADHAN, false)) {
            AdhanPlayer.play(context)
        }
        Scheduler.scheduleUpcoming(context)
    }

    companion object {
        const val EXTRA_PRAYER = "prayer"
        const val EXTRA_ADHAN = "adhan"
    }
}

/** Re-arms the alarms after a reboot or an app update. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Scheduler.scheduleUpcoming(context)
    }
}

object Notifier {
    private const val CHANNEL_ID = "prayer_times"
    private const val CHANNEL_NAME = "مواقيت الصلاة"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH)
        channel.description = "تنبيه بوقت كل صلاة"
        manager.createNotificationChannel(channel)
    }

    fun showPrayer(context: Context, prayerName: String) {
        ensureChannel(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            pendingFlags()
        )
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("حان الآن وقت صلاة $prayerName")
            .setContentText("كاشف الدرر — تقبل الله")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(open)
        manager.notify(prayerName.hashCode(), builder.build())
    }

    fun pendingFlags(): Int {
        val base = PendingIntent.FLAG_UPDATE_CURRENT
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) base or PendingIntent.FLAG_IMMUTABLE else base
    }
}

object Scheduler {
    private val PRAYERS = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")

    /** Schedules today's remaining prayers and tomorrow's fajr. */
    fun scheduleUpcoming(context: Context) {
        Notifier.ensureChannel(context)
        val store = SettingsStore.get(context)
        val city = store.city
        val method = store.method
        val now = Calendar.getInstance()
        val today = PrayerCalc.times(
            city,
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH) + 1,
            now.get(Calendar.DAY_OF_MONTH),
            method,
            store.asrHanafi
        )
        for (key in PRAYERS) {
            val at = timeToday(today.hourOf(key), now)
            if (at > System.currentTimeMillis() + 5000L) {
                schedule(context, at, key, store.adhanEnabled)
            }
        }
        val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 1) }
        val next = PrayerCalc.times(
            city,
            tomorrow.get(Calendar.YEAR),
            tomorrow.get(Calendar.MONTH) + 1,
            tomorrow.get(Calendar.DAY_OF_MONTH),
            method,
            store.asrHanafi
        )
        schedule(context, timeToday(next.fajr, tomorrow), "fajr", store.adhanEnabled)
    }

    fun cancelAll(context: Context) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (key in PRAYERS) {
            manager.cancel(pendingIntent(context, key, false))
        }
    }

    private fun timeToday(decimalHour: Double, base: Calendar): Long {
        val hour = decimalHour.toInt()
        val minute = ((decimalHour - hour) * 60.0).toInt()
        val cal = Calendar.getInstance()
        cal.timeInMillis = base.timeInMillis
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun schedule(context: Context, atMillis: Long, prayer: String, adhan: Boolean) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pendingIntent(context, prayer, adhan)
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || manager.canScheduleExactAlarms()
        if (canExact) {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
        } else {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
        }
    }

    private fun pendingIntent(context: Context, prayer: String, adhan: Boolean): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_PRAYER, prayer)
            putExtra(AlarmReceiver.EXTRA_ADHAN, adhan)
        }
        return PendingIntent.getBroadcast(context, prayer.hashCode(), intent, Notifier.pendingFlags())
    }
}
