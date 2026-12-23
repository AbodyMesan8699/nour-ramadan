package com.alhaqli.noorramadan.data.repository

import android.content.Context
import com.alhaqli.noorramadan.data.model.AdhkarCategory
import com.alhaqli.noorramadan.data.model.AdhkarPayload
import com.alhaqli.noorramadan.data.model.CitiesPayload
import com.alhaqli.noorramadan.data.model.CityInfo
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AdhkarRepository(private val context: Context) {

    @Volatile
    private var cachedCategories: List<AdhkarCategory>? = null

    @Volatile
    private var cachedCities: List<CityInfo>? = null

    suspend fun getCategories(): List<AdhkarCategory> = withContext(Dispatchers.IO) {
        cachedCategories?.let { return@withContext it }
        context.assets.open("adhkar.json").bufferedReader(Charsets.UTF_8).use { reader ->
            val payload = Gson().fromJson(reader, AdhkarPayload::class.java)
            cachedCategories = payload.categories
            payload.categories
        }
    }

    suspend fun getCategory(id: String): AdhkarCategory? =
        getCategories().find { it.id == id }

    suspend fun getCities(): List<CityInfo> = withContext(Dispatchers.IO) {
        cachedCities?.let { return@withContext it }
        context.assets.open("cities.json").bufferedReader(Charsets.UTF_8).use { reader ->
            val payload = Gson().fromJson(reader, CitiesPayload::class.java)
            cachedCities = payload.cities
            payload.cities
        }
    }
}
