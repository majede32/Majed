package com.example

import com.example.domain.PrayerTimesCalculator
import com.example.domain.UserSettings
import com.example.notifications.QuietReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class QuietReminderSchedulerTest {

    @Test
    fun defaultUserSettingsKeepMuteDuringWorkDisabled() {
        val defaults = UserSettings()
        assertFalse(defaults.muteDuringWork)
    }

    @Test
    fun dhuhrAndAsrAreScheduledEvenWhenWorkMuteIsEnabled() {
        val now = Calendar.getInstance(TimeZone.getTimeZone("Africa/Tunis")).apply {
            set(2026, Calendar.NOVEMBER, 29, 8, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val settings = UserSettings(
            cityId = "tunis",
            workStartHour = 9,
            workEndHour = 17,
            notificationsEnabled = true,
            muteDuringWork = true,
            morningReminderEnabled = true,
            prayerReminderEnabled = true,
            eveningMuhasabahEnabled = true
        )

        val reminders = QuietReminderScheduler.computeNextReminderTriggers(settings, now)
        val reqCodes = reminders.map { it.requestCode }.toSet()

        assertTrue(reqCodes.contains(QuietReminderScheduler.REQ_MORNING))
        assertTrue(reqCodes.contains(QuietReminderScheduler.REQ_DHUHR))
        assertTrue(reqCodes.contains(QuietReminderScheduler.REQ_ASR))
        assertTrue(reqCodes.contains(QuietReminderScheduler.REQ_MUHASABAH))
    }

    @Test
    fun pastPrayerTimeSchedulesTomorrowWithTomorrowAstronomicalMinutes() {
        val tz = TimeZone.getTimeZone("Africa/Tunis")
        val now = Calendar.getInstance(tz).apply {
            set(2026, Calendar.JUNE, 1, 18, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        val city = PrayerTimesCalculator.cityById("tunis")
        val tomorrowPrayers = PrayerTimesCalculator.calculateForCalendar(
            tomorrow,
            city.latitude,
            city.longitude,
            city.arabicName
        )

        val settings = UserSettings(
            cityId = "tunis",
            notificationsEnabled = true,
            prayerReminderEnabled = true,
            morningReminderEnabled = false,
            eveningMuhasabahEnabled = false
        )

        val reminders = QuietReminderScheduler.computeNextReminderTriggers(settings, now)
        val dhuhr = reminders.first { it.requestCode == QuietReminderScheduler.REQ_DHUHR }
        val dhuhrCal = Calendar.getInstance(tz).apply { timeInMillis = dhuhr.triggerAtMillis }

        assertEquals(tomorrow.get(Calendar.DAY_OF_YEAR), dhuhrCal.get(Calendar.DAY_OF_YEAR))
        assertEquals(tomorrowPrayers.dhuhrMinutes / 60, dhuhrCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(tomorrowPrayers.dhuhrMinutes % 60, dhuhrCal.get(Calendar.MINUTE))
    }
}
