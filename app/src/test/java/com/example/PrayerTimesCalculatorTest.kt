package com.example

import com.example.domain.PrayerName
import com.example.domain.PrayerTimesCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerTimesCalculatorTest {

    @Test
    fun tunisPrayerTimesAreChronologicalAndReasonable() {
        val times = PrayerTimesCalculator.calculateForDate(
            year = 2026,
            month = 11,
            day = 27,
            latitude = 36.8065,
            longitude = 10.1815,
            locationLabel = "تونس العاصمة",
            timezoneOffsetHours = 1.0
        )

        assertTrue("Fajr before Sunrise", times.fajrMinutes < times.sunriseMinutes)
        assertTrue("Sunrise before Dhuhr", times.sunriseMinutes < times.dhuhrMinutes)
        assertTrue("Dhuhr before Asr", times.dhuhrMinutes < times.asrMinutes)
        assertTrue("Asr before Maghrib", times.asrMinutes < times.maghribMinutes)
        assertTrue("Maghrib before Isha", times.maghribMinutes < times.ishaMinutes)
        // Reasonable ranges for Tunis in late November (UTC+1)
        assertTrue(times.fajrMinutes in 300..360)   // 05:00 - 06:00
        assertTrue(times.dhuhrMinutes in 700..750)  // 11:40 - 12:30
        assertTrue(times.maghribMinutes in 990..1050) // 16:30 - 17:30
    }

    @Test
    fun nextPrayerSelectsDhuhrMidMorning() {
        val times = PrayerTimesCalculator.calculateForDate(
            year = 2026,
            month = 11,
            day = 27,
            latitude = 36.8065,
            longitude = 10.1815,
            locationLabel = "تونس العاصمة",
            timezoneOffsetHours = 1.0
        )
        val next = PrayerTimesCalculator.getNextPrayer(times, currentMinuteOfDay = 9 * 60 + 30)
        assertEquals(PrayerName.DHUHR, next.prayer)
    }
}
