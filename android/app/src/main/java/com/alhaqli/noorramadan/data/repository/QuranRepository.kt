package com.alhaqli.noorramadan.data.repository

import android.content.Context
import com.alhaqli.noorramadan.data.model.JuzInfo
import com.alhaqli.noorramadan.data.model.QuranPayload
import com.alhaqli.noorramadan.data.model.QuranSearchResult
import com.alhaqli.noorramadan.data.model.Surah
import com.alhaqli.noorramadan.utils.ArabicUtils
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class QuranRepository(private val context: Context) {

    @Volatile
    private var cached: QuranPayload? = null

    suspend fun loadQuran(): QuranPayload = withContext(Dispatchers.IO) {
        cached?.let { return@withContext it }
        context.assets.open("quran.json").bufferedReader(Charsets.UTF_8).use { reader ->
            val payload = Gson().fromJson(reader, QuranPayload::class.java)
            cached = payload
            payload
        }
    }

    suspend fun getSurahs(): List<Surah> = loadQuran().surahs

    suspend fun getJuzs(): List<JuzInfo> = loadQuran().juzs

    suspend fun getSurah(number: Int): Surah? =
        loadQuran().surahs.find { it.number == number }

    suspend fun searchAyahs(query: String, maxResults: Int = 80): List<QuranSearchResult> =
        withContext(Dispatchers.Default) {
            val normQuery = ArabicUtils.normalizeForSearch(query)
            if (normQuery.length < 2) return@withContext emptyList()
            val surahs = loadQuran().surahs
            val results = ArrayList<QuranSearchResult>()
            for (surah in surahs) {
                for (ayah in surah.ayahs) {
                    if (ayah.cleanText.contains(normQuery)) {
                        results.add(
                            QuranSearchResult(
                                surahNumber = surah.number,
                                surahName = surah.nameUthmani,
                                ayahNumber = ayah.numberInSurah,
                                text = ayah.text,
                                juz = ayah.juz,
                                page = ayah.page
                            )
                        )
                        if (results.size >= maxResults) return@withContext results
                    }
                }
            }
            results
        }
}
