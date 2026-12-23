package com.alhaqli.noorramadan.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.alhaqli.noorramadan.R
import com.alhaqli.noorramadan.data.repository.PrefsManager
import com.alhaqli.noorramadan.utils.PrayerTimesCalculator
import java.util.Calendar

object NotificationScheduler {
    const val CHANNEL_PRAYERS = "noor_ramadan_prayers"
    const val CHANNEL_ADHKAR = "noor_ramadan_adhkar"

    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_CHANNEL = "extra_channel"
    const val EXTRA_ID = "extra_id"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val prayerChannel = NotificationChannel(
                CHANNEL_PRAYERS,
                context.getString(R.string.notification_channel_prayers),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_prayers_desc)
                enableVibration(true)
            }

            val adhkarChannel = NotificationChannel(
                CHANNEL_ADHKAR,
                context.getString(R.string.notification_channel_adhkar),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_adhkar_desc)
            }

            manager.createNotificationChannel(prayerChannel)
            manager.createNotificationChannel(adhkarChannel)
        }
    }

    fun scheduleAll(context: Context) {
        val prefs = PrefsManager(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val city = prefs.getSelectedCity()
        val times = PrayerTimesCalculator.calculate(
            Calendar.getInstance(),
            city,
            prefs.calculationMethod,
            prefs.asrJuristic,
            prefs.hijriDayOffset
        )

        val prayerItems = listOf(
            Triple(101, "fajr", Pair("حان الآن وقت صلاة الفجر", times.fajr)),
            Triple(102, "dhuhr", Pair("حان الآن وقت صلاة الظهر", times.dhuhr)),
            Triple(103, "asr", Pair("حان الآن وقت صلاة العصر", times.asr)),
            Triple(104, "maghrib", Pair("حان الآن وقت أذان المغرب والإفطار", times.maghrib)),
            Triple(105, "isha", Pair("حان الآن وقت صلاة العشاء والتراويح", times.isha))
        )

        for ((reqCode, id, info) in prayerItems) {
            cancelAlarm(context, alarmManager, reqCode)
            if (prefs.isPrayerNotifEnabled(id)) {
                val trigger = nextOccurrenceMillis(info.second / 60, info.second % 60)
                val body = if (id == "maghrib") {
                    "تقبل الله صيامكم وقيامكم • ${city.name}"
                } else {
                    "حي على الصلاة، حي على الفلاح • ${city.name}"
                }
                setAlarm(context, alarmManager, reqCode, trigger, info.first, body, CHANNEL_PRAYERS)
            }
        }

        // Morning adhkar reminder (after Fajr + 25 min)
        cancelAlarm(context, alarmManager, 201)
        if (prefs.adhkarMorningNotif) {
            val mMin = (times.fajr + 25) % 1440
            setAlarm(
                context,
                alarmManager,
                201,
                nextOccurrenceMillis(mMin / 60, mMin % 60),
                "أذكار الصباح",
                "ابدأ يومك بذكر الله وطمأنينة القلب",
                CHANNEL_ADHKAR
            )
        }

        // Evening adhkar reminder (after Asr + 20 min)
        cancelAlarm(context, alarmManager, 202)
        if (prefs.adhkarEveningNotif) {
            val eMin = (times.asr + 20) % 1440
            setAlarm(
                context,
                alarmManager,
                202,
                nextOccurrenceMillis(eMin / 60, eMin % 60),
                "أذكار المساء",
                "لا تنس قراءة أذكار المساء والاستغفار",
                CHANNEL_ADHKAR
            )
        }
    }

    private fun nextOccurrenceMillis(hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= System.currentTimeMillis() + 5000L) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    private fun setAlarm(
        context: Context,
        alarmManager: AlarmManager,
        reqCode: Int,
        triggerAtMillis: Long,
        title: String,
        body: String,
        channel: String
    ) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_CHANNEL, channel)
            putExtra(EXTRA_ID, reqCode)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        } catch (_: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }

    private fun cancelAlarm(context: Context, alarmManager: AlarmManager, reqCode: Int) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }
}
