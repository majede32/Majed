package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.R
import com.example.domain.DailyPrayerTimes
import com.example.domain.PrayerTimesCalculator
import com.example.domain.UserSettings
import java.util.Calendar

data class ScheduledReminder(
    val requestCode: Int,
    val triggerAtMillis: Long,
    val title: String,
    val body: String
)

object QuietReminderScheduler {
    const val CHANNEL_ID = "yawmi_quiet_reminders"
    const val REQ_MORNING = 201
    const val REQ_DHUHR = 202
    const val REQ_ASR = 203
    const val REQ_MUHASABAH = 204

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = context.getString(R.string.notification_channel_name)
            val descriptionText = context.getString(R.string.notification_channel_desc)
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                setSound(null, null)
                enableVibration(false)
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun rescheduleReminders(
        context: Context,
        settings: UserSettings,
        nowCalendar: Calendar = Calendar.getInstance()
    ) {
        cancelAll(context)
        if (!settings.notificationsEnabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val reminders = computeNextReminderTriggers(settings, nowCalendar)

        reminders.forEach { reminder ->
            val intent = Intent(context, QuietReminderReceiver::class.java).apply {
                putExtra(QuietReminderReceiver.EXTRA_ID, reminder.requestCode)
                putExtra(QuietReminderReceiver.EXTRA_TITLE, reminder.title)
                putExtra(QuietReminderReceiver.EXTRA_BODY, reminder.body)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                reminder.requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                reminder.triggerAtMillis,
                pendingIntent
            )
        }
    }

    fun computeNextReminderTriggers(
        settings: UserSettings,
        nowCalendar: Calendar = Calendar.getInstance()
    ): List<ScheduledReminder> {
        if (!settings.notificationsEnabled) return emptyList()

        val nowMillis = nowCalendar.timeInMillis
        val tomorrowCal = (nowCalendar.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 1)
        }
        val todayPrayers = prayersForCalendar(settings, nowCalendar)
        val tomorrowPrayers = prayersForCalendar(settings, tomorrowCal)

        val result = mutableListOf<ScheduledReminder>()

        if (settings.morningReminderEnabled) {
            val morningMin = 6 * 60 + 45
            if (!isInsideWorkMute(morningMin, settings)) {
                result += ScheduledReminder(
                    requestCode = REQ_MORNING,
                    triggerAtMillis = nextFixedTriggerMillis(nowCalendar, nowMillis, 6, 45),
                    title = "بداية هادئة ليومك",
                    body = "أذكار الصباح ونية صالحة لطلب الرزق الحلال وإتقان العمل."
                )
            }
        }

        // Prayer reminders are never muted by muteDuringWork because prayer takes priority over work.
        if (settings.prayerReminderEnabled) {
            result += ScheduledReminder(
                requestCode = REQ_DHUHR,
                triggerAtMillis = nextPrayerTriggerMillis(
                    nowCalendar = nowCalendar,
                    nowMillis = nowMillis,
                    todayMinutes = todayPrayers.dhuhrMinutes,
                    tomorrowMinutes = tomorrowPrayers.dhuhrMinutes
                ),
                title = "حان وقت صلاة الظهر",
                body = "الصلاة في وقتها راحة للقلب وبركة في بقية يومك."
            )

            result += ScheduledReminder(
                requestCode = REQ_ASR,
                triggerAtMillis = nextPrayerTriggerMillis(
                    nowCalendar = nowCalendar,
                    nowMillis = nowMillis,
                    todayMinutes = todayPrayers.asrMinutes,
                    tomorrowMinutes = tomorrowPrayers.asrMinutes
                ),
                title = "حان وقت صلاة العصر",
                body = "استراحة قصيرة للصلاة والذكر وتجديد النشاط."
            )
        }

        if (settings.eveningMuhasabahEnabled) {
            val eveningMin = 21 * 60 + 15
            if (!isInsideWorkMute(eveningMin, settings)) {
                result += ScheduledReminder(
                    requestCode = REQ_MUHASABAH,
                    triggerAtMillis = nextFixedTriggerMillis(nowCalendar, nowMillis, 21, 15),
                    title = "وقفة محاسبة هادئة",
                    body = "خمس دقائق قبل النوم: موقف أحسنت فيه، واستغفار، وأذكار النوم."
                )
            }
        }

        return result
    }

    fun cancelAll(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        listOf(REQ_MORNING, REQ_DHUHR, REQ_ASR, REQ_MUHASABAH).forEach { reqCode ->
            val intent = Intent(context, QuietReminderReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pending != null) {
                alarmManager.cancel(pending)
                pending.cancel()
            }
        }
    }

    private fun prayersForCalendar(settings: UserSettings, calendar: Calendar): DailyPrayerTimes {
        return if (settings.useDeviceLocation && settings.customLatitude != null && settings.customLongitude != null) {
            PrayerTimesCalculator.calculateForCalendar(
                calendar = calendar,
                latitude = settings.customLatitude,
                longitude = settings.customLongitude,
                locationLabel = settings.customLocationName ?: "موقعي في تونس"
            )
        } else {
            val city = PrayerTimesCalculator.cityById(settings.cityId)
            PrayerTimesCalculator.calculateForCalendar(
                calendar = calendar,
                latitude = city.latitude,
                longitude = city.longitude,
                locationLabel = city.arabicName
            )
        }
    }

    private fun nextPrayerTriggerMillis(
        nowCalendar: Calendar,
        nowMillis: Long,
        todayMinutes: Int,
        tomorrowMinutes: Int
    ): Long {
        val todayTrigger = (nowCalendar.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, todayMinutes / 60)
            set(Calendar.MINUTE, todayMinutes % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (todayTrigger.timeInMillis > nowMillis) {
            return todayTrigger.timeInMillis
        }
        return (nowCalendar.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, tomorrowMinutes / 60)
            set(Calendar.MINUTE, tomorrowMinutes % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun nextFixedTriggerMillis(
        nowCalendar: Calendar,
        nowMillis: Long,
        hour: Int,
        minute: Int
    ): Long {
        val triggerCal = (nowCalendar.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (triggerCal.timeInMillis <= nowMillis) {
            triggerCal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return triggerCal.timeInMillis
    }

    private fun isInsideWorkMute(targetMin: Int, settings: UserSettings): Boolean {
        if (!settings.muteDuringWork) return false
        val workStart = settings.workStartHour * 60 + settings.workStartMinute
        val workEnd = settings.workEndHour * 60 + settings.workEndMinute
        return targetMin in workStart..workEnd
    }
}
