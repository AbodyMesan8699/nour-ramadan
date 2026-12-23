package com.alhaqli.noorramadan.utils

import java.util.Calendar
import kotlin.math.floor

data class HijriDate(
    val day: Int,
    val month: Int,
    val year: Int
) {
    val monthNameAr: String
        get() = MONTH_NAMES_AR.getOrElse(month - 1) { "" }

    val formattedAr: String
        get() = "$day $monthNameAr $year هـ"

    val isRamadan: Boolean
        get() = month == 9

    companion object {
        val MONTH_NAMES_AR = listOf(
            "محرم", "صفر", "ربيع الأول", "ربيع الثاني",
            "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
            "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
        )
    }
}

object HijriDateUtils {
    /**
     * Converts Gregorian Calendar date to approximate Islamic Hijri date
     * using the Kuwaiti / tabular civil algorithm, with adjustable day offset
     * for local moon sighting (e.g., Yemen / Saudi Arabia).
     */
    fun gregorianToHijri(cal: Calendar, dayOffset: Int = 0): HijriDate {
        val adjusted = cal.clone() as Calendar
        adjusted.add(Calendar.DAY_OF_MONTH, dayOffset)

        val d = adjusted.get(Calendar.DAY_OF_MONTH)
        val m = adjusted.get(Calendar.MONTH) + 1
        val y = adjusted.get(Calendar.YEAR)

        var jd: Int
        if (y > 1582 || (y == 1582 && m > 10) || (y == 1582 && m == 10 && d > 14)) {
            jd = ((1461 * (y + 4800 + (m - 14) / 12)) / 4) +
                ((367 * (m - 2 - 12 * ((m - 14) / 12))) / 12) -
                ((3 * ((y + 4900 + (m - 14) / 12) / 100)) / 4) +
                d - 32075
        } else {
            jd = 367 * y - ((7 * (y + 5001 + (m - 9) / 7)) / 4) +
                ((275 * m) / 9) + d + 1729777
        }

        var l = jd - 1948440 + 10632
        val n = floor((l - 1) / 10631.0).toInt()
        l = l - 10631 * n + 354
        val j = (floor((10985 - l) / 5316.0).toInt()) * (floor((50 * l) / 17719.0).toInt()) +
            (floor(l / 5670.0).toInt()) * (floor((43 * l) / 15238.0).toInt())
        l = l - (floor((30 - j) / 15.0).toInt()) * (floor((17719 * j) / 50.0).toInt()) -
            (floor(j / 16.0).toInt()) * (floor((15238 * j) / 43.0).toInt()) + 29
        val hMonth = floor((24 * l) / 709.0).toInt().coerceIn(1, 12)
        val hDay = (l - floor((709 * hMonth) / 24.0).toInt()).coerceIn(1, 30)
        val hYear = 30 * n + j - 30

        return HijriDate(day = hDay, month = hMonth, year = hYear)
    }

    /**
     * Returns approximate days until the next Ramadan 1st (0 if currently in Ramadan).
     */
    fun daysUntilRamadan(cal: Calendar = Calendar.getInstance(), dayOffset: Int = 0): Int {
        val today = gregorianToHijri(cal, dayOffset)
        if (today.isRamadan) return 0
        val probe = cal.clone() as Calendar
        for (i in 1..365) {
            probe.add(Calendar.DAY_OF_MONTH, 1)
            if (gregorianToHijri(probe, dayOffset).isRamadan) return i
        }
        return -1
    }
}
