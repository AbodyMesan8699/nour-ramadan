package com.alhaqli.noorramadan.utils

import com.alhaqli.noorramadan.data.model.AsrJuristic
import com.alhaqli.noorramadan.data.model.CalculationMethod
import com.alhaqli.noorramadan.data.model.CityInfo
import com.alhaqli.noorramadan.data.model.DailyPrayerTimes
import com.alhaqli.noorramadan.data.model.NextPrayerState
import com.alhaqli.noorramadan.data.model.PrayerEntry
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

/**
 * Offline astronomical prayer times calculator based on Jean Meeus / PrayTimes.org algorithms.
 */
object PrayerTimesCalculator {

    private fun degToRad(d: Double) = d * PI / 180.0
    private fun radToDeg(r: Double) = r * 180.0 / PI
    private fun sinD(d: Double) = sin(degToRad(d))
    private fun cosD(d: Double) = cos(degToRad(d))
    private fun tanD(d: Double) = tan(degToRad(d))
    private fun asinD(x: Double) = radToDeg(asin(x.coerceIn(-1.0, 1.0)))
    private fun acosD(x: Double) = radToDeg(acos(x.coerceIn(-1.0, 1.0)))
    private fun acotD(x: Double) = radToDeg(atan(1.0 / x))
    private fun atan2D(y: Double, x: Double) = radToDeg(atan2(y, x))

    private fun fixAngle(a: Double): Double {
        val v = a - 360.0 * floor(a / 360.0)
        return if (v < 0) v + 360.0 else v
    }

    private fun fixHour(a: Double): Double {
        val v = a - 24.0 * floor(a / 24.0)
        return if (v < 0) v + 24.0 else v
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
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

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinD(g) + 0.020 * sinD(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2D(cosD(e) * sinD(l), cosD(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = asinD(sinD(e) * sinD(l))
        return decl to eqt
    }

    private fun midDay(jDate: Double, time: Double): Double {
        val (_, eqt) = sunPosition(jDate + time)
        return fixHour(12.0 - eqt)
    }

    private fun sunAngleTime(jDate: Double, lat: Double, angle: Double, time: Double, ccw: Boolean): Double {
        val (decl, _) = sunPosition(jDate + time)
        val noon = midDay(jDate, time)
        val numerator = -sinD(angle) - sinD(decl) * sinD(lat)
        val denominator = cosD(decl) * cosD(lat)
        val t = acosD((numerator / denominator).coerceIn(-1.0, 1.0)) / 15.0
        return noon + if (ccw) -t else t
    }

    private fun asrTime(jDate: Double, lat: Double, factor: Int, time: Double): Double {
        val (decl, _) = sunPosition(jDate + time)
        val angle = -acotD(factor + tanD(abs(lat - decl)))
        return sunAngleTime(jDate, lat, angle, time, ccw = false)
    }

    private fun toMinutes(hours: Double): Int {
        val h = fixHour(hours)
        return ((h * 60.0).roundToInt() % 1440 + 1440) % 1440
    }

    fun calculate(
        cal: Calendar,
        city: CityInfo,
        method: CalculationMethod,
        asrJuristic: AsrJuristic,
        hijriOffset: Int = 0
    ): DailyPrayerTimes {
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)

        val lat = city.latitude
        val lng = city.longitude
        val tz = city.timezone
        val jd = julianDate(year, month, day) - lng / (15.0 * 24.0)

        // Two-pass refinement for accuracy
        var fajr = 5.0 / 24.0
        var sunrise = 6.0 / 24.0
        var dhuhr = 12.0 / 24.0
        var asr = 13.0 / 24.0
        var sunset = 18.0 / 24.0
        var isha = 19.5 / 24.0

        repeat(2) {
            fajr = sunAngleTime(jd, lat, method.fajrAngle, fajr, ccw = true) / 24.0
            sunrise = sunAngleTime(jd, lat, 0.833, sunrise, ccw = true) / 24.0
            dhuhr = midDay(jd, dhuhr) / 24.0
            asr = asrTime(jd, lat, asrJuristic.factor, asr) / 24.0
            sunset = sunAngleTime(jd, lat, 0.833, sunset, ccw = false) / 24.0
            isha = if (method.ishaMinutes != null) {
                sunset + method.ishaMinutes / (24.0 * 60.0)
            } else {
                sunAngleTime(jd, lat, method.ishaAngle, isha, ccw = false) / 24.0
            }
        }

        val shift = tz - lng / 15.0
        val fajrMin = toMinutes(fajr * 24.0 + shift)
        val imsakMin = (fajrMin - 10 + 1440) % 1440
        val sunriseMin = toMinutes(sunrise * 24.0 + shift)
        val dhuhrMin = toMinutes(dhuhr * 24.0 + shift)
        val asrMin = toMinutes(asr * 24.0 + shift)
        val maghribMin = toMinutes(sunset * 24.0 + shift)
        val ishaMin = if (method.ishaMinutes != null) {
            (maghribMin + method.ishaMinutes) % 1440
        } else {
            toMinutes(isha * 24.0 + shift)
        }

        val nightDuration = ((fajrMin - maghribMin) + 1440) % 1440
        val midnightMin = (maghribMin + nightDuration / 2) % 1440
        val lastThirdMin = (maghribMin + (nightDuration * 2) / 3) % 1440

        val hijri = HijriDateUtils.gregorianToHijri(cal, hijriOffset)
        return DailyPrayerTimes(
            dateLabel = ArabicUtils.gregorianDateArabic(cal),
            hijriLabel = hijri.formattedAr,
            imsak = imsakMin,
            fajr = fajrMin,
            sunrise = sunriseMin,
            dhuhr = dhuhrMin,
            asr = asrMin,
            maghrib = maghribMin,
            isha = ishaMin,
            midnight = midnightMin,
            lastThird = lastThirdMin
        )
    }

    fun toEntries(times: DailyPrayerTimes): List<PrayerEntry> = listOf(
        PrayerEntry("fajr", "الفجر", times.fajr, isFard = true),
        PrayerEntry("sunrise", "الشروق", times.sunrise, isFard = false),
        PrayerEntry("dhuhr", "الظهر", times.dhuhr, isFard = true),
        PrayerEntry("asr", "العصر", times.asr, isFard = true),
        PrayerEntry("maghrib", "المغرب (الإفطار)", times.maghrib, isFard = true),
        PrayerEntry("isha", "العشاء", times.isha, isFard = true)
    )

    fun computeNextPrayer(times: DailyPrayerTimes, now: Calendar = Calendar.getInstance()): NextPrayerState {
        val nowSeconds = now.get(Calendar.HOUR_OF_DAY) * 3600 +
            now.get(Calendar.MINUTE) * 60 +
            now.get(Calendar.SECOND)

        val candidates = listOf(
            Triple("fajr", "الفجر", times.fajr),
            Triple("sunrise", "الشروق", times.sunrise),
            Triple("dhuhr", "الظهر", times.dhuhr),
            Triple("asr", "العصر", times.asr),
            Triple("maghrib", "المغرب (الإفطار)", times.maghrib),
            Triple("isha", "العشاء", times.isha)
        )

        for ((id, name, min) in candidates) {
            val targetSec = min * 60
            if (targetSec > nowSeconds) {
                val diff = targetSec - nowSeconds
                return NextPrayerState(
                    nameAr = name,
                    minutesLeft = diff / 60,
                    secondsLeft = diff,
                    targetTimeFormatted = ArabicUtils.formatMinutesToTime12h(min),
                    isIftarNext = id == "maghrib",
                    isFajrNext = id == "fajr"
                )
            }
        }

        // Next prayer is tomorrow's Fajr
        val diff = (24 * 3600 - nowSeconds) + times.fajr * 60
        return NextPrayerState(
            nameAr = "الفجر",
            minutesLeft = diff / 60,
            secondsLeft = diff,
            targetTimeFormatted = ArabicUtils.formatMinutesToTime12h(times.fajr),
            isIftarNext = false,
            isFajrNext = true
        )
    }

    /**
     * Generates a 30-day Imsakiyah timetable starting from today (or upcoming Ramadan 1st if within 60 days).
     */
    fun generate30DayImsakiyah(
        city: CityInfo,
        method: CalculationMethod,
        asrJuristic: AsrJuristic,
        hijriOffset: Int = 0
    ): List<DailyPrayerTimes> {
        val base = Calendar.getInstance()
        val currentHijri = HijriDateUtils.gregorianToHijri(base, hijriOffset)
        if (currentHijri.isRamadan) {
            base.add(Calendar.DAY_OF_MONTH, -(currentHijri.day - 1))
        } else {
            val daysUntil = HijriDateUtils.daysUntilRamadan(base, hijriOffset)
            if (daysUntil in 1..120) {
                base.add(Calendar.DAY_OF_MONTH, daysUntil)
            }
        }

        val list = ArrayList<DailyPrayerTimes>(30)
        for (i in 0 until 30) {
            val dayCal = base.clone() as Calendar
            dayCal.add(Calendar.DAY_OF_MONTH, i)
            list.add(calculate(dayCal, city, method, asrJuristic, hijriOffset))
        }
        return list
    }
}
