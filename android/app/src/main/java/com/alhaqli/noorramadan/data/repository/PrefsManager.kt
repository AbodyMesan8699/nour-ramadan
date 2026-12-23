package com.alhaqli.noorramadan.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.alhaqli.noorramadan.data.model.AppThemeMode
import com.alhaqli.noorramadan.data.model.AsrJuristic
import com.alhaqli.noorramadan.data.model.AyahBookmark
import com.alhaqli.noorramadan.data.model.CalculationMethod
import com.alhaqli.noorramadan.data.model.CityInfo
import com.alhaqli.noorramadan.data.model.LastReadPosition
import com.alhaqli.noorramadan.data.model.ReaderThemeMode
import com.alhaqli.noorramadan.utils.ArabicUtils
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PrefsManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("noor_ramadan_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // --- App & Reader Theme ---
    var appThemeMode: AppThemeMode
        get() = AppThemeMode.entries.find { it.id == prefs.getString("app_theme", AppThemeMode.LIGHT.id) } ?: AppThemeMode.LIGHT
        set(value) = prefs.edit().putString("app_theme", value.id).apply()

    var readerThemeMode: ReaderThemeMode
        get() = ReaderThemeMode.entries.find { it.id == prefs.getString("reader_theme", ReaderThemeMode.PARCHMENT.id) } ?: ReaderThemeMode.PARCHMENT
        set(value) = prefs.edit().putString("reader_theme", value.id).apply()

    var quranFontSizeSp: Float
        get() = prefs.getFloat("quran_font_size", 24f).coerceIn(16f, 40f)
        set(value) = prefs.edit().putFloat("quran_font_size", value.coerceIn(16f, 40f)).apply()

    var quranContinuousMode: Boolean
        get() = prefs.getBoolean("quran_continuous_mode", true)
        set(value) = prefs.edit().putBoolean("quran_continuous_mode", value).apply()

    // --- Last Read Position ---
    fun getLastRead(): LastReadPosition {
        val json = prefs.getString("last_read", null) ?: return LastReadPosition()
        return runCatching { gson.fromJson(json, LastReadPosition::class.java) }.getOrDefault(LastReadPosition())
    }

    fun setLastRead(pos: LastReadPosition) {
        prefs.edit().putString("last_read", gson.toJson(pos)).apply()
    }

    // --- Bookmarks ---
    fun getBookmarks(): List<AyahBookmark> {
        val json = prefs.getString("bookmarks", null) ?: return emptyList()
        val type = object : TypeToken<List<AyahBookmark>>() {}.type
        return runCatching { gson.fromJson<List<AyahBookmark>>(json, type) }.getOrDefault(emptyList())
    }

    fun saveBookmarks(list: List<AyahBookmark>) {
        prefs.edit().putString("bookmarks", gson.toJson(list)).apply()
    }

    // --- Khatma 30-Juz Progress ---
    fun getKhatmaCompletedJuzs(): Set<Int> {
        val raw = prefs.getStringSet("khatma_juzs", emptySet()) ?: emptySet()
        return raw.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun setKhatmaCompletedJuzs(juzs: Set<Int>) {
        prefs.edit().putStringSet("khatma_juzs", juzs.map { it.toString() }.toSet()).apply()
    }

    // --- Tasbih / Istighfar ---
    var tasbihVibration: Boolean
        get() = prefs.getBoolean("tasbih_vibration", true)
        set(value) = prefs.edit().putBoolean("tasbih_vibration", value).apply()

    var tasbihTotalLifetime: Int
        get() = prefs.getInt("tasbih_lifetime", 0)
        set(value) = prefs.edit().putInt("tasbih_lifetime", value).apply()

    fun getTasbihTodayCount(): Int {
        val today = ArabicUtils.todayKey()
        val storedDate = prefs.getString("tasbih_today_date", "")
        return if (storedDate == today) prefs.getInt("tasbih_today_count", 0) else 0
    }

    fun setTasbihTodayCount(count: Int) {
        prefs.edit()
            .putString("tasbih_today_date", ArabicUtils.todayKey())
            .putInt("tasbih_today_count", count)
            .apply()
    }

    fun getTasbihPhraseCount(phraseId: String): Int =
        prefs.getInt("tasbih_phrase_$phraseId", 0)

    fun setTasbihPhraseCount(phraseId: String, count: Int) {
        prefs.edit().putInt("tasbih_phrase_$phraseId", count).apply()
    }

    // --- Prayer Location & Calculation ---
    fun getSelectedCity(): CityInfo {
        val json = prefs.getString("selected_city", null)
        if (json != null) {
            runCatching { return gson.fromJson(json, CityInfo::class.java) }
        }
        // Default: Sana'a, Yemen
        return CityInfo("sanaa", "صنعاء", "اليمن", 15.3694, 44.1910, 3.0, "UMM_AL_QURA")
    }

    fun setSelectedCity(city: CityInfo) {
        prefs.edit().putString("selected_city", gson.toJson(city)).apply()
    }

    var calculationMethod: CalculationMethod
        get() = CalculationMethod.fromId(prefs.getString("calc_method", CalculationMethod.UMM_AL_QURA.id) ?: CalculationMethod.UMM_AL_QURA.id)
        set(value) = prefs.edit().putString("calc_method", value.id).apply()

    var asrJuristic: AsrJuristic
        get() = AsrJuristic.fromId(prefs.getString("asr_juristic", AsrJuristic.SHAFII.id) ?: AsrJuristic.SHAFII.id)
        set(value) = prefs.edit().putString("asr_juristic", value.id).apply()

    var hijriDayOffset: Int
        get() = prefs.getInt("hijri_offset", 0).coerceIn(-2, 2)
        set(value) = prefs.edit().putInt("hijri_offset", value.coerceIn(-2, 2)).apply()

    // --- Prayer Notifications ---
    fun isPrayerNotifEnabled(prayerId: String): Boolean =
        prefs.getBoolean("notif_prayer_$prayerId", true)

    fun setPrayerNotifEnabled(prayerId: String, enabled: Boolean) {
        prefs.edit().putBoolean("notif_prayer_$prayerId", enabled).apply()
    }

    var adhkarMorningNotif: Boolean
        get() = prefs.getBoolean("notif_adhkar_morning", true)
        set(value) = prefs.edit().putBoolean("notif_adhkar_morning", value).apply()

    var adhkarEveningNotif: Boolean
        get() = prefs.getBoolean("notif_adhkar_evening", true)
        set(value) = prefs.edit().putBoolean("notif_adhkar_evening", value).apply()

    // --- Ramadan Daily Habits ---
    fun getCompletedHabitsToday(): Set<String> {
        val today = ArabicUtils.todayKey()
        val storedDate = prefs.getString("habits_date", "")
        if (storedDate != today) return emptySet()
        return prefs.getStringSet("habits_done", emptySet()) ?: emptySet()
    }

    fun setCompletedHabitsToday(ids: Set<String>) {
        prefs.edit()
            .putString("habits_date", ArabicUtils.todayKey())
            .putStringSet("habits_done", ids)
            .apply()
    }

    // --- Adhkar Progress (per category today) ---
    fun getAdhkarDoneCount(catId: String): Int {
        val today = ArabicUtils.todayKey()
        val keyDate = "adhkar_done_date_$catId"
        return if (prefs.getString(keyDate, "") == today) prefs.getInt("adhkar_done_$catId", 0) else 0
    }

    fun setAdhkarDoneCount(catId: String, count: Int) {
        prefs.edit()
            .putString("adhkar_done_date_$catId", ArabicUtils.todayKey())
            .putInt("adhkar_done_$catId", count)
            .apply()
    }
}
