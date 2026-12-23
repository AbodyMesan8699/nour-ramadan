package com.alhaqli.noorramadan.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object ArabicUtils {
    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun toArabicDigits(input: Int): String = toArabicDigits(input.toString())

    fun toArabicDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') sb.append(arabicDigits[ch - '0']) else sb.append(ch)
        }
        return sb.toString()
    }

    fun normalizeForSearch(text: String): String {
        if (text.isBlank()) return ""
        val sb = StringBuilder(text.length)
        for (ch in text) {
            val code = ch.code
            // Skip diacritics, tatweel, superscript alef, Quranic marks, BOM
            if (code == 0xFEFF || code == 0x0640 || code == 0x0670 ||
                code in 0x0610..0x061A || code in 0x064B..0x065F || code in 0x06D6..0x06ED
            ) continue
            when (ch) {
                'ٱ', 'أ', 'إ', 'آ' -> sb.append('ا')
                'ى' -> sb.append('ي')
                'ة' -> sb.append('ه')
                'ؤ' -> sb.append('و')
                'ئ' -> sb.append('ي')
                else -> sb.append(ch)
            }
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }

    fun formatMinutesToTime12h(totalMinutes: Int): String {
        val wrapped = ((totalMinutes % 1440) + 1440) % 1440
        val h24 = wrapped / 60
        val m = wrapped % 60
        val period = if (h24 < 12) "ص" else "م"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%d:%02d %s", h12, m, period)
    }

    fun formatCountdown(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val h = safe / 3600
        val m = (safe % 3600) / 60
        val s = safe % 60
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    fun todayKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Calendar.getInstance().time)
    }

    fun gregorianDateArabic(cal: Calendar = Calendar.getInstance()): String {
        val days = arrayOf(
            "", "الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"
        )
        val months = arrayOf(
            "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
        )
        val dow = days[cal.get(Calendar.DAY_OF_WEEK)]
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = months[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        return "$dow، $day $month $year م"
    }

    fun formatAyahMarker(number: Int): String = " ﴿${toArabicDigits(number)}﴾ "
}
