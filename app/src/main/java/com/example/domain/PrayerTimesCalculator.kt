package com.example.domain

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

data class TunisiaCity(
    val id: String,
    val arabicName: String,
    val latitude: Double,
    val longitude: Double
)

enum class PrayerName(val arabicName: String) {
    FAJR("الفجر"),
    SUNRISE("الشروق"),
    DHUHR("الظهر"),
    ASR("العصر"),
    MAGHRIB("المغرب"),
    ISHA("العشاء")
}

data class DailyPrayerTimes(
    val fajrMinutes: Int,
    val sunriseMinutes: Int,
    val dhuhrMinutes: Int,
    val asrMinutes: Int,
    val maghribMinutes: Int,
    val ishaMinutes: Int,
    val locationLabel: String
) {
    fun listObligatory(): List<Pair<PrayerName, Int>> = listOf(
        PrayerName.FAJR to fajrMinutes,
        PrayerName.DHUHR to dhuhrMinutes,
        PrayerName.ASR to asrMinutes,
        PrayerName.MAGHRIB to maghribMinutes,
        PrayerName.ISHA to ishaMinutes
    )
}

data class NextPrayerInfo(
    val prayer: PrayerName,
    val formattedTime: String,
    val remainingMinutes: Int,
    val isTomorrow: Boolean
)

object PrayerTimesCalculator {

    val tunisiaCities: List<TunisiaCity> = listOf(
        TunisiaCity("tunis", "تونس العاصمة", 36.8065, 10.1815),
        TunisiaCity("ariana", "أريانة", 36.8665, 10.1647),
        TunisiaCity("ben_arous", "بن عروس", 36.7531, 10.2189),
        TunisiaCity("manouba", "منوبة", 36.8101, 10.0956),
        TunisiaCity("sfax", "صفاقس", 34.7406, 10.7603),
        TunisiaCity("sousse", "سوسة", 35.8256, 10.6084),
        TunisiaCity("monastir", "المنستير", 35.7643, 10.8113),
        TunisiaCity("mahdia", "المهدية", 35.5047, 11.0622),
        TunisiaCity("nabeul", "نابل", 36.4561, 10.7376),
        TunisiaCity("bizerte", "بنزرت", 37.2744, 9.8739),
        TunisiaCity("kairouan", "القيروان", 35.6781, 10.0963),
        TunisiaCity("gabes", "قابس", 33.8815, 10.0982),
        TunisiaCity("medenine", "مدنين", 33.3549, 10.5055),
        TunisiaCity("gafsa", "قفصة", 34.4250, 8.7842),
        TunisiaCity("tozeur", "توزر", 33.9197, 8.1335),
        TunisiaCity("jendouba", "جندوبة", 36.5011, 8.7802),
        TunisiaCity("kef", "الكاف", 36.1742, 8.7049),
        TunisiaCity("beja", "باجة", 36.7256, 9.1817),
        TunisiaCity("siliana", "سليانة", 36.0850, 9.3708),
        TunisiaCity("zaghouan", "زغوان", 36.4029, 10.1429),
        TunisiaCity("sidi_bouzid", "سيدي بوزيد", 35.0382, 9.4849),
        TunisiaCity("kasserine", "القصرين", 35.1676, 8.8365),
        TunisiaCity("tataouine", "تطاوين", 32.9297, 10.4518),
        TunisiaCity("kebili", "قبلي", 33.7044, 8.9690)
    )

    fun cityById(id: String): TunisiaCity =
        tunisiaCities.firstOrNull { it.id == id } ?: tunisiaCities.first()

    /**
     * Offline astronomical prayer time calculation tuned for Tunisia
     * (Fajr 18.0°, Isha 18.0° — standard Tunisian Ministry of Religious Affairs / MWL,
     * Shafi/Maliki Asr shadow factor = 1, Africa/Tunis UTC+1).
     */
    fun calculateForDate(
        year: Int,
        month: Int, // 1..12
        day: Int,
        latitude: Double,
        longitude: Double,
        locationLabel: String,
        timezoneOffsetHours: Double = 1.0
    ): DailyPrayerTimes {
        val jd = julianDay(year, month, day) - longitude / (15.0 * 24.0)

        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))

        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val eqTime = q / 15.0 - fixHour(ra)
        val decl = asinDeg(sinDeg(e) * sinDeg(l))

        val dhuhrHours = fixHour(12.0 + timezoneOffsetHours - longitude / 15.0 - eqTime)

        val sunriseDiff = sunAngleTimeDiff(latitude, decl, 0.833)
        val fajrDiff = sunAngleTimeDiff(latitude, decl, 18.0)
        val ishaDiff = sunAngleTimeDiff(latitude, decl, 18.0)
        val asrDiff = asrTimeDiff(latitude, decl, shadowFactor = 1.0)

        val fajrMin = ((dhuhrHours - fajrDiff) * 60.0).roundToInt()
        val sunriseMin = ((dhuhrHours - sunriseDiff) * 60.0).roundToInt()
        val dhuhrMin = (dhuhrHours * 60.0).roundToInt() + 2 // +2 min safety احتياط
        val asrMin = ((dhuhrHours + asrDiff) * 60.0).roundToInt()
        val maghribMin = ((dhuhrHours + sunriseDiff) * 60.0).roundToInt() + 2
        val ishaMin = ((dhuhrHours + ishaDiff) * 60.0).roundToInt()

        return DailyPrayerTimes(
            fajrMinutes = fajrMin.coerceIn(0, 1439),
            sunriseMinutes = sunriseMin.coerceIn(0, 1439),
            dhuhrMinutes = dhuhrMin.coerceIn(0, 1439),
            asrMinutes = asrMin.coerceIn(0, 1439),
            maghribMinutes = maghribMin.coerceIn(0, 1439),
            ishaMinutes = ishaMin.coerceIn(0, 1439),
            locationLabel = locationLabel
        )
    }

    fun calculateForCalendar(
        calendar: Calendar,
        latitude: Double,
        longitude: Double,
        locationLabel: String
    ): DailyPrayerTimes {
        // Use Tunisia UTC+1 by default if device is in another timezone, or device offset if in Africa/Tunis
        val tz = TimeZone.getTimeZone("Africa/Tunis")
        val tunisCal = Calendar.getInstance(tz).apply {
            timeInMillis = calendar.timeInMillis
        }
        val offsetHours = tz.getOffset(tunisCal.timeInMillis) / 3_600_000.0
        return calculateForDate(
            year = tunisCal.get(Calendar.YEAR),
            month = tunisCal.get(Calendar.MONTH) + 1,
            day = tunisCal.get(Calendar.DAY_OF_MONTH),
            latitude = latitude,
            longitude = longitude,
            locationLabel = locationLabel,
            timezoneOffsetHours = offsetHours
        )
    }

    fun getNextPrayer(
        times: DailyPrayerTimes,
        currentMinuteOfDay: Int
    ): NextPrayerInfo {
        val obligatory = times.listObligatory()
        val upcoming = obligatory.firstOrNull { (_, min) -> min > currentMinuteOfDay }
        return if (upcoming != null) {
            NextPrayerInfo(
                prayer = upcoming.first,
                formattedTime = formatMinutes(upcoming.second),
                remainingMinutes = upcoming.second - currentMinuteOfDay,
                isTomorrow = false
            )
        } else {
            val fajrMin = times.fajrMinutes
            NextPrayerInfo(
                prayer = PrayerName.FAJR,
                formattedTime = formatMinutes(fajrMin),
                remainingMinutes = (1440 - currentMinuteOfDay) + fajrMin,
                isTomorrow = true
            )
        }
    }

    fun formatMinutes(minutes: Int): String {
        val normalized = ((minutes % 1440) + 1440) % 1440
        val h = normalized / 60
        val m = normalized % 60
        return String.format("%02d:%02d", h, m)
    }

    fun formatRemainingArabic(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            minutes <= 1 -> "بعد دقيقة واحدة"
            h == 0 -> "بعد $m دقيقة"
            m == 0 -> "بعد $h ساعة"
            else -> "بعد $h س و $m د"
        }
    }

    fun formatGregorianArabic(calendar: Calendar): String {
        val days = arrayOf(
            "الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"
        )
        val months = arrayOf(
            "جانفي", "فيفري", "مارس", "أفريل", "ماي", "جوان",
            "جويلية", "أوت", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
        )
        val dayName = days[(calendar.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)]
        val dayNum = calendar.get(Calendar.DAY_OF_MONTH)
        val monthName = months[calendar.get(Calendar.MONTH).coerceIn(0, 11)]
        val year = calendar.get(Calendar.YEAR)
        return "$dayName $dayNum $monthName $year"
    }

    /**
     * Tabular Hijri date conversion (Kuwaiti algorithm) for offline display.
     */
    fun formatHijriArabic(calendar: Calendar): String {
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val month = calendar.get(Calendar.MONTH) + 1
        val year = calendar.get(Calendar.YEAR)

        val jd = julianDay(year, month, day).toInt()
        val l = jd - 1948440 + 10632
        val n = floor((l - 1) / 10631.0).toInt()
        val l2 = l - 10631 * n + 354
        val j = (floor((10985 - l2) / 5316.0) * floor((50 * l2) / 17719.0) +
            floor(l2 / 5670.0) * floor((43 * l2) / 15238.0)).toInt()
        val l3 = l2 - (floor((30 - j) / 15.0) * floor((17719 * j) / 50.0)).toInt() -
            (floor(j / 16.0) * floor((15238 * j) / 43.0)).toInt() + 29
        val hMonth = floor((24 * l3) / 709.0).toInt()
        val hDay = l3 - floor((709 * hMonth) / 24.0).toInt()
        val hYear = 30 * n + j - 30

        val hijriMonths = arrayOf(
            "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
            "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
            "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
        )
        val monthName = hijriMonths[(hMonth - 1).coerceIn(0, 11)]
        return "$hDay $monthName $hYear هـ"
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunAngleTimeDiff(lat: Double, decl: Double, angle: Double): Double {
        val num = -sinDeg(angle) - sinDeg(lat) * sinDeg(decl)
        val den = cosDeg(lat) * cosDeg(decl)
        val cosVal = (num / den).coerceIn(-0.9999, 0.9999)
        return acosDeg(cosVal) / 15.0
    }

    private fun asrTimeDiff(lat: Double, decl: Double, shadowFactor: Double): Double {
        val angle = atan(1.0 / (shadowFactor + tan(degToRad(kotlin.math.abs(lat - decl)))))
        val angleDeg = radToDeg(angle)
        val num = sinDeg(angleDeg) - sinDeg(lat) * sinDeg(decl)
        val den = cosDeg(lat) * cosDeg(decl)
        val cosVal = (num / den).coerceIn(-0.9999, 0.9999)
        return acosDeg(cosVal) / 15.0
    }

    private fun degToRad(d: Double) = d * PI / 180.0
    private fun radToDeg(r: Double) = r * 180.0 / PI
    private fun sinDeg(d: Double) = sin(degToRad(d))
    private fun cosDeg(d: Double) = cos(degToRad(d))
    private fun asinDeg(x: Double) = radToDeg(asin(x.coerceIn(-1.0, 1.0)))
    private fun acosDeg(x: Double) = radToDeg(acos(x.coerceIn(-1.0, 1.0)))
    private fun atan2Deg(y: Double, x: Double) = radToDeg(atan2(y, x))

    private fun fixAngle(a: Double): Double {
        var res = a - 360.0 * floor(a / 360.0)
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHour(h: Double): Double {
        var res = h - 24.0 * floor(h / 24.0)
        if (res < 0) res += 24.0
        return res
    }
}
