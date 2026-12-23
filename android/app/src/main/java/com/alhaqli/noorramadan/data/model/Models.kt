package com.alhaqli.noorramadan.data.model

import com.google.gson.annotations.SerializedName

// --- Quran Models ---
data class QuranPayload(
    @SerializedName("surahs") val surahs: List<Surah>,
    @SerializedName("juzs") val juzs: List<JuzInfo>
)

data class Surah(
    @SerializedName("n") val number: Int,
    @SerializedName("nm") val nameUthmani: String,
    @SerializedName("nc") val nameClean: String,
    @SerializedName("ns") val nameSearch: String,
    @SerializedName("en") val englishName: String,
    @SerializedName("rev") val revelationType: String,
    @SerializedName("b") val showBismillah: Boolean,
    @SerializedName("a") val ayahs: List<Ayah>
)

data class Ayah(
    @SerializedName("i") val numberInSurah: Int,
    @SerializedName("g") val globalNumber: Int,
    @SerializedName("t") val text: String,
    @SerializedName("c") val cleanText: String,
    @SerializedName("j") val juz: Int,
    @SerializedName("p") val page: Int,
    @SerializedName("h") val hizbQuarter: Int,
    @SerializedName("s") val sajda: Boolean = false
)

data class JuzInfo(
    @SerializedName("j") val juzNumber: Int,
    @SerializedName("s") val startSurah: Int,
    @SerializedName("sn") val startSurahName: String,
    @SerializedName("a") val startAyah: Int,
    @SerializedName("p") val startPage: Int,
    @SerializedName("preview") val preview: String
)

data class QuranSearchResult(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val text: String,
    val juz: Int,
    val page: Int
)

data class AyahBookmark(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val text: String,
    val page: Int,
    val juz: Int,
    val savedAt: Long = System.currentTimeMillis()
)

data class LastReadPosition(
    val surahNumber: Int = 1,
    val surahName: String = "سُورَةُ ٱلْفَاتِحَةِ",
    val ayahNumber: Int = 1,
    val page: Int = 1,
    val juz: Int = 1
)

// --- Adhkar Models ---
data class AdhkarPayload(
    @SerializedName("categories") val categories: List<AdhkarCategory>
)

data class AdhkarCategory(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("icon") val icon: String,
    @SerializedName("subtitle") val subtitle: String,
    @SerializedName("items") val items: List<DhikrItem>
)

data class DhikrItem(
    @SerializedName("text") val text: String,
    @SerializedName("count") val count: Int,
    @SerializedName("desc") val description: String,
    @SerializedName("ref") val reference: String
)

// --- City & Prayer Models ---
data class CitiesPayload(
    @SerializedName("cities") val cities: List<CityInfo>
)

data class CityInfo(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("country") val country: String,
    @SerializedName("lat") val latitude: Double,
    @SerializedName("lng") val longitude: Double,
    @SerializedName("tz") val timezone: Double,
    @SerializedName("method") val defaultMethod: String = "UMM_AL_QURA"
)

enum class CalculationMethod(val id: String, val labelAr: String, val fajrAngle: Double, val ishaAngle: Double, val ishaMinutes: Int?) {
    UMM_AL_QURA("UMM_AL_QURA", "أم القرى (مكة / اليمن والخليج)", 18.5, 0.0, 90),
    MWL("MWL", "رابطة العالم الإسلامي", 18.0, 17.0, null),
    EGYPT("EGYPT", "الهيئة المصرية العامة للمساحة", 19.5, 17.5, null),
    KARACHI("KARACHI", "جامعة العلوم الإسلامية بكراتشي", 18.0, 18.0, null),
    ISNA("ISNA", "أمريكا الشمالية (ISNA)", 15.0, 15.0, null);

    companion object {
        fun fromId(id: String): CalculationMethod =
            entries.find { it.id == id } ?: UMM_AL_QURA
    }
}

enum class AsrJuristic(val id: String, val labelAr: String, val factor: Int) {
    SHAFII("SHAFII", "الجمهور (الشافعي / المالكي / الحنبلي)", 1),
    HANAFI("HANAFI", "الحنفي", 2);

    companion object {
        fun fromId(id: String): AsrJuristic =
            entries.find { it.id == id } ?: SHAFII
    }
}

data class DailyPrayerTimes(
    val dateLabel: String,
    val hijriLabel: String,
    val imsak: Int,      // minutes from midnight
    val fajr: Int,
    val sunrise: Int,
    val dhuhr: Int,
    val asr: Int,
    val maghrib: Int,
    val isha: Int,
    val midnight: Int,
    val lastThird: Int
)

data class PrayerEntry(
    val id: String,
    val nameAr: String,
    val minutesFromMidnight: Int,
    val isFard: Boolean = true
)

data class NextPrayerState(
    val nameAr: String,
    val minutesLeft: Int,
    val secondsLeft: Int,
    val targetTimeFormatted: String,
    val isIftarNext: Boolean,
    val isFajrNext: Boolean
)

// --- Tasbih Models ---
data class TasbihPhrase(
    val id: String,
    val text: String,
    val virtue: String,
    val defaultTarget: Int = 33
)

// --- Theme & Reader Settings ---
enum class AppThemeMode(val id: String, val labelAr: String) {
    LIGHT("LIGHT", "نهاري دافئ"),
    DARK("DARK", "ليلي (التراويح)")
}

enum class ReaderThemeMode(val id: String, val labelAr: String) {
    PARCHMENT("PARCHMENT", "ورقي مصحفي"),
    WHITE("WHITE", "أبيض نقي"),
    DARK("DARK", "داكن ليلي")
}

// --- Ramadan Habit ---
data class RamadanHabit(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String
)
