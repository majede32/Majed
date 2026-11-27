package com.example

import com.example.domain.PrayerName
import com.example.domain.PrayerTimesCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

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
        assertTrue(times.fajrMinutes in 300..360)
        assertTrue(times.dhuhrMinutes in 700..750)
        assertTrue(times.maghribMinutes in 990..1050)
    }

    @Test
    fun southernTunisiaCitiesHaveValidTimes() {
        val sfax = PrayerTimesCalculator.cityById("sfax")
        val tataouine = PrayerTimesCalculator.cityById("tataouine")

        val sfaxTimes = PrayerTimesCalculator.calculateForDate(
            2026, 6, 15, sfax.latitude, sfax.longitude, sfax.arabicName
        )
        val tataouineTimes = PrayerTimesCalculator.calculateForDate(
            2026, 6, 15, tataouine.latitude, tataouine.longitude, tataouine.arabicName
        )

        assertEquals("صفاقس", sfaxTimes.locationLabel)
        assertEquals("تطاوين", tataouineTimes.locationLabel)
        assertTrue(sfaxTimes.fajrMinutes < sfaxTimes.dhuhrMinutes)
        assertTrue(tataouineTimes.asrMinutes < tataouineTimes.maghribMinutes)
    }

    @Test
    fun nextPrayerRollsOverToTomorrowFajrAfterIsha() {
        val times = PrayerTimesCalculator.calculateForDate(
            2026, 11, 27, 36.8065, 10.1815, "تونس العاصمة", 1.0
        )
        val nextMidMorning = PrayerTimesCalculator.getNextPrayer(times, currentMinuteOfDay = 9 * 60 + 30)
        assertEquals(PrayerName.DHUHR, nextMidMorning.prayer)
        assertFalse(nextMidMorning.isTomorrow)

        val nextLateNight = PrayerTimesCalculator.getNextPrayer(times, currentMinuteOfDay = 23 * 60)
        assertEquals(PrayerName.FAJR, nextLateNight.prayer)
        assertTrue(nextLateNight.isTomorrow)
        assertTrue(nextLateNight.remainingMinutes > 60)
    }

    @Test
    fun gregorianAndHijriFormattingContainExpectedYearMarkers() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 27, 10, 0, 0)
        }
        val greg = PrayerTimesCalculator.formatGregorianArabic(cal)
        val hijri = PrayerTimesCalculator.formatHijriArabic(cal)

        assertTrue(greg.contains("2026"))
        assertTrue(greg.contains("نوفمبر"))
        assertTrue(hijri.endsWith("هـ"))
    }
}
