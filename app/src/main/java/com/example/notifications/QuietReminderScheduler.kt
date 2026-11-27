package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.R
import com.example.domain.DailyPrayerTimes
import com.example.domain.UserSettings
import java.util.Calendar

object QuietReminderScheduler {
    const val CHANNEL_ID = "yawmi_quiet_reminders"
    private const val REQ_MORNING = 201
    private const val REQ_DHUHR = 202
    private const val REQ_ASR = 203
    private const val REQ_MUHASABAH = 204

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
        prayerTimes: DailyPrayerTimes
    ) {
        cancelAll(context)
        if (!settings.notificationsEnabled) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (settings.morningReminderEnabled) {
            scheduleDailyReminder(
                context = context,
                alarmManager = alarmManager,
                requestCode = REQ_MORNING,
                hour = 6,
                minute = 45,
                title = "بداية هادئة ليومك",
                body = "أذكار الصباح ونية صالحة لطلب الرزق الحلال وإتقان العمل."
            )
        }

        if (settings.prayerReminderEnabled) {
            val dhuhrHour = prayerTimes.dhuhrMinutes / 60
            val dhuhrMin = prayerTimes.dhuhrMinutes % 60
            if (!isInsideWorkMute(dhuhrHour, dhuhrMin, settings)) {
                scheduleDailyReminder(
                    context = context,
                    alarmManager = alarmManager,
                    requestCode = REQ_DHUHR,
                    hour = dhuhrHour,
                    minute = dhuhrMin,
                    title = "حان وقت صلاة الظهر",
                    body = "الصلاة في وقتها راحة للقلب وبركة في بقية يومك."
                )
            }

            val asrHour = prayerTimes.asrMinutes / 60
            val asrMin = prayerTimes.asrMinutes % 60
            if (!isInsideWorkMute(asrHour, asrMin, settings)) {
                scheduleDailyReminder(
                    context = context,
                    alarmManager = alarmManager,
                    requestCode = REQ_ASR,
                    hour = asrHour,
                    minute = asrMin,
                    title = "حان وقت صلاة العصر",
                    body = "استراحة قصيرة للصلاة والذكر وتجديد النشاط."
                )
            }
        }

        if (settings.eveningMuhasabahEnabled) {
            scheduleDailyReminder(
                context = context,
                alarmManager = alarmManager,
                requestCode = REQ_MUHASABAH,
                hour = 21,
                minute = 15,
                title = "وقفة محاسبة هادئة",
                body = "خمس دقائق قبل النوم: موقف أحسنت فيه، واستغفار، وأذكار النوم."
            )
        }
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

    private fun isInsideWorkMute(hour: Int, minute: Int, settings: UserSettings): Boolean {
        if (!settings.muteDuringWork) return false
        val targetMin = hour * 60 + minute
        val workStart = settings.workStartHour * 60 + settings.workStartMinute
        val workEnd = settings.workEndHour * 60 + settings.workEndMinute
        return targetMin in workStart..workEnd
    }

    private fun scheduleDailyReminder(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        hour: Int,
        minute: Int,
        title: String,
        body: String
    ) {
        val triggerCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(context, QuietReminderReceiver::class.java).apply {
            putExtra(QuietReminderReceiver.EXTRA_ID, requestCode)
            putExtra(QuietReminderReceiver.EXTRA_TITLE, title)
            putExtra(QuietReminderReceiver.EXTRA_BODY, body)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerCal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }
}
