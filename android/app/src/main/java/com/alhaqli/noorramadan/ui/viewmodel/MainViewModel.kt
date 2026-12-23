package com.alhaqli.noorramadan.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.alhaqli.noorramadan.data.model.AdhkarCategory
import com.alhaqli.noorramadan.data.model.AppThemeMode
import com.alhaqli.noorramadan.data.model.AsrJuristic
import com.alhaqli.noorramadan.data.model.AyahBookmark
import com.alhaqli.noorramadan.data.model.CalculationMethod
import com.alhaqli.noorramadan.data.model.CityInfo
import com.alhaqli.noorramadan.data.model.DailyPrayerTimes
import com.alhaqli.noorramadan.data.model.JuzInfo
import com.alhaqli.noorramadan.data.model.LastReadPosition
import com.alhaqli.noorramadan.data.model.NextPrayerState
import com.alhaqli.noorramadan.data.model.QuranSearchResult
import com.alhaqli.noorramadan.data.model.ReaderThemeMode
import com.alhaqli.noorramadan.data.model.Surah
import com.alhaqli.noorramadan.data.repository.AdhkarRepository
import com.alhaqli.noorramadan.data.repository.DefaultData
import com.alhaqli.noorramadan.data.repository.PrefsManager
import com.alhaqli.noorramadan.data.repository.QuranRepository
import com.alhaqli.noorramadan.notifications.NotificationScheduler
import com.alhaqli.noorramadan.utils.HijriDate
import com.alhaqli.noorramadan.utils.HijriDateUtils
import com.alhaqli.noorramadan.utils.PrayerTimesCalculator
import com.alhaqli.noorramadan.utils.QiblaCalculator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = PrefsManager(application)
    val quranRepo = QuranRepository(application)
    private val adhkarRepo = AdhkarRepository(application)

    // --- Theme & Reader Settings ---
    private val _appTheme = MutableStateFlow(prefs.appThemeMode)
    val appTheme: StateFlow<AppThemeMode> = _appTheme.asStateFlow()

    private val _readerTheme = MutableStateFlow(prefs.readerThemeMode)
    val readerTheme: StateFlow<ReaderThemeMode> = _readerTheme.asStateFlow()

    private val _quranFontSize = MutableStateFlow(prefs.quranFontSizeSp)
    val quranFontSize: StateFlow<Float> = _quranFontSize.asStateFlow()

    private val _continuousMode = MutableStateFlow(prefs.quranContinuousMode)
    val continuousMode: StateFlow<Boolean> = _continuousMode.asStateFlow()

    // --- Quran Data ---
    private val _surahs = MutableStateFlow<List<Surah>>(emptyList())
    val surahs: StateFlow<List<Surah>> = _surahs.asStateFlow()

    private val _juzs = MutableStateFlow<List<JuzInfo>>(emptyList())
    val juzs: StateFlow<List<JuzInfo>> = _juzs.asStateFlow()

    private val _quranLoading = MutableStateFlow(true)
    val quranLoading: StateFlow<Boolean> = _quranLoading.asStateFlow()

    private val _lastRead = MutableStateFlow(prefs.getLastRead())
    val lastRead: StateFlow<LastReadPosition> = _lastRead.asStateFlow()

    private val _bookmarks = MutableStateFlow(prefs.getBookmarks())
    val bookmarks: StateFlow<List<AyahBookmark>> = _bookmarks.asStateFlow()

    private val _khatmaJuzs = MutableStateFlow(prefs.getKhatmaCompletedJuzs())
    val khatmaJuzs: StateFlow<Set<Int>> = _khatmaJuzs.asStateFlow()

    private val _searchResults = MutableStateFlow<List<QuranSearchResult>>(emptyList())
    val searchResults: StateFlow<List<QuranSearchResult>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    // --- Adhkar Data ---
    private val _adhkarCategories = MutableStateFlow<List<AdhkarCategory>>(emptyList())
    val adhkarCategories: StateFlow<List<AdhkarCategory>> = _adhkarCategories.asStateFlow()

    // --- Cities & Prayer Times ---
    private val _cities = MutableStateFlow<List<CityInfo>>(emptyList())
    val cities: StateFlow<List<CityInfo>> = _cities.asStateFlow()

    private val _selectedCity = MutableStateFlow(prefs.getSelectedCity())
    val selectedCity: StateFlow<CityInfo> = _selectedCity.asStateFlow()

    private val _calcMethod = MutableStateFlow(prefs.calculationMethod)
    val calcMethod: StateFlow<CalculationMethod> = _calcMethod.asStateFlow()

    private val _asrJuristic = MutableStateFlow(prefs.asrJuristic)
    val asrJuristic: StateFlow<AsrJuristic> = _asrJuristic.asStateFlow()

    private val _hijriOffset = MutableStateFlow(prefs.hijriDayOffset)
    val hijriOffset: StateFlow<Int> = _hijriOffset.asStateFlow()

    private val _todayTimes = MutableStateFlow(computeTodayTimes())
    val todayTimes: StateFlow<DailyPrayerTimes> = _todayTimes.asStateFlow()

    private val _nextPrayer = MutableStateFlow(PrayerTimesCalculator.computeNextPrayer(_todayTimes.value))
    val nextPrayer: StateFlow<NextPrayerState> = _nextPrayer.asStateFlow()

    private val _imsakiyah = MutableStateFlow<List<DailyPrayerTimes>>(emptyList())
    val imsakiyah: StateFlow<List<DailyPrayerTimes>> = _imsakiyah.asStateFlow()

    private val _hijriDate = MutableStateFlow(HijriDateUtils.gregorianToHijri(Calendar.getInstance(), _hijriOffset.value))
    val hijriDate: StateFlow<HijriDate> = _hijriDate.asStateFlow()

    private val _qiblaBearing = MutableStateFlow(QiblaCalculator.bearingToKaaba(_selectedCity.value.latitude, _selectedCity.value.longitude))
    val qiblaBearing: StateFlow<Double> = _qiblaBearing.asStateFlow()

    private val _qiblaDistanceKm = MutableStateFlow(QiblaCalculator.distanceKmToKaaba(_selectedCity.value.latitude, _selectedCity.value.longitude))
    val qiblaDistanceKm: StateFlow<Double> = _qiblaDistanceKm.asStateFlow()

    // --- Tasbih / Istighfar ---
    private val _selectedPhraseId = MutableStateFlow(DefaultData.tasbihPhrases.first().id)
    val selectedPhraseId: StateFlow<String> = _selectedPhraseId.asStateFlow()

    private val _tasbihCurrentCount = MutableStateFlow(prefs.getTasbihPhraseCount(_selectedPhraseId.value))
    val tasbihCurrentCount: StateFlow<Int> = _tasbihCurrentCount.asStateFlow()

    private val _tasbihTarget = MutableStateFlow(DefaultData.tasbihPhrases.first().defaultTarget)
    val tasbihTarget: StateFlow<Int> = _tasbihTarget.asStateFlow()

    private val _tasbihTodayTotal = MutableStateFlow(prefs.getTasbihTodayCount())
    val tasbihTodayTotal: StateFlow<Int> = _tasbihTodayTotal.asStateFlow()

    private val _tasbihLifetime = MutableStateFlow(prefs.tasbihTotalLifetime)
    val tasbihLifetime: StateFlow<Int> = _tasbihLifetime.asStateFlow()

    private val _tasbihVibration = MutableStateFlow(prefs.tasbihVibration)
    val tasbihVibration: StateFlow<Boolean> = _tasbihVibration.asStateFlow()

    // --- Ramadan Daily Habits ---
    private val _completedHabits = MutableStateFlow(prefs.getCompletedHabitsToday())
    val completedHabits: StateFlow<Set<String>> = _completedHabits.asStateFlow()

    // --- Notification toggles ---
    private val _notifFlags = MutableStateFlow(loadNotifFlags())
    val notifFlags: StateFlow<Map<String, Boolean>> = _notifFlags.asStateFlow()

    private val _adhkarMorningNotif = MutableStateFlow(prefs.adhkarMorningNotif)
    val adhkarMorningNotif: StateFlow<Boolean> = _adhkarMorningNotif.asStateFlow()

    private val _adhkarEveningNotif = MutableStateFlow(prefs.adhkarEveningNotif)
    val adhkarEveningNotif: StateFlow<Boolean> = _adhkarEveningNotif.asStateFlow()

    init {
        loadAssets()
        startPrayerTicker()
    }

    private fun loadAssets() {
        viewModelScope.launch {
            _quranLoading.value = true
            runCatching {
                val payload = quranRepo.loadQuran()
                _surahs.value = payload.surahs
                _juzs.value = payload.juzs
            }
            _quranLoading.value = false
        }
        viewModelScope.launch {
            runCatching { _adhkarCategories.value = adhkarRepo.getCategories() }
        }
        viewModelScope.launch {
            runCatching { _cities.value = adhkarRepo.getCities() }
            refreshPrayerData()
        }
    }

    private fun startPrayerTicker() {
        viewModelScope.launch {
            while (true) {
                _nextPrayer.value = PrayerTimesCalculator.computeNextPrayer(_todayTimes.value)
                delay(1000L)
            }
        }
    }

    private fun computeTodayTimes(): DailyPrayerTimes =
        PrayerTimesCalculator.calculate(
            Calendar.getInstance(),
            _selectedCity.value,
            _calcMethod.value,
            _asrJuristic.value,
            _hijriOffset.value
        )

    private fun loadNotifFlags(): Map<String, Boolean> = mapOf(
        "fajr" to prefs.isPrayerNotifEnabled("fajr"),
        "dhuhr" to prefs.isPrayerNotifEnabled("dhuhr"),
        "asr" to prefs.isPrayerNotifEnabled("asr"),
        "maghrib" to prefs.isPrayerNotifEnabled("maghrib"),
        "isha" to prefs.isPrayerNotifEnabled("isha")
    )

    fun refreshPrayerData() {
        val city = _selectedCity.value
        _todayTimes.value = computeTodayTimes()
        _nextPrayer.value = PrayerTimesCalculator.computeNextPrayer(_todayTimes.value)
        _hijriDate.value = HijriDateUtils.gregorianToHijri(Calendar.getInstance(), _hijriOffset.value)
        _qiblaBearing.value = QiblaCalculator.bearingToKaaba(city.latitude, city.longitude)
        _qiblaDistanceKm.value = QiblaCalculator.distanceKmToKaaba(city.latitude, city.longitude)
        viewModelScope.launch {
            _imsakiyah.value = PrayerTimesCalculator.generate30DayImsakiyah(
                city, _calcMethod.value, _asrJuristic.value, _hijriOffset.value
            )
        }
        runCatching { NotificationScheduler.scheduleAll(getApplication()) }
    }

    // --- Actions: Theme & Reader ---
    fun toggleAppTheme() {
        val next = if (_appTheme.value == AppThemeMode.LIGHT) AppThemeMode.DARK else AppThemeMode.LIGHT
        _appTheme.value = next
        prefs.appThemeMode = next
    }

    fun setReaderTheme(mode: ReaderThemeMode) {
        _readerTheme.value = mode
        prefs.readerThemeMode = mode
    }

    fun setQuranFontSize(sizeSp: Float) {
        val clamped = sizeSp.coerceIn(16f, 40f)
        _quranFontSize.value = clamped
        prefs.quranFontSizeSp = clamped
    }

    fun setContinuousMode(enabled: Boolean) {
        _continuousMode.value = enabled
        prefs.quranContinuousMode = enabled
    }

    // --- Actions: Quran ---
    fun saveLastRead(surah: Surah, ayahNumber: Int, page: Int, juz: Int) {
        val pos = LastReadPosition(surah.number, surah.nameUthmani, ayahNumber, page, juz)
        _lastRead.value = pos
        prefs.setLastRead(pos)
    }

    fun toggleBookmark(surah: Surah, ayahNumber: Int, text: String, page: Int, juz: Int): Boolean {
        val current = _bookmarks.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.surahNumber == surah.number && it.ayahNumber == ayahNumber }
        val added = if (existingIdx >= 0) {
            current.removeAt(existingIdx)
            false
        } else {
            current.add(0, AyahBookmark(surah.number, surah.nameUthmani, ayahNumber, text, page, juz))
            true
        }
        _bookmarks.value = current
        prefs.saveBookmarks(current)
        return added
    }

    fun removeBookmark(bookmark: AyahBookmark) {
        val updated = _bookmarks.value.filterNot {
            it.surahNumber == bookmark.surahNumber && it.ayahNumber == bookmark.ayahNumber
        }
        _bookmarks.value = updated
        prefs.saveBookmarks(updated)
    }

    fun isBookmarked(surahNumber: Int, ayahNumber: Int): Boolean =
        _bookmarks.value.any { it.surahNumber == surahNumber && it.ayahNumber == ayahNumber }

    fun toggleKhatmaJuz(juz: Int) {
        val updated = _khatmaJuzs.value.toMutableSet()
        if (!updated.add(juz)) updated.remove(juz)
        _khatmaJuzs.value = updated
        prefs.setKhatmaCompletedJuzs(updated)
    }

    fun resetKhatma() {
        _khatmaJuzs.value = emptySet()
        prefs.setKhatmaCompletedJuzs(emptySet())
    }

    fun searchQuran(query: String) {
        if (query.trim().length < 2) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }
        viewModelScope.launch {
            _isSearching.value = true
            _searchResults.value = quranRepo.searchAyahs(query)
            _isSearching.value = false
        }
    }

    // --- Actions: Adhkar ---
    fun markCategoryCompleted(catId: String, itemCount: Int) {
        prefs.setAdhkarDoneCount(catId, itemCount)
    }

    fun getCategoryDoneCount(catId: String): Int = prefs.getAdhkarDoneCount(catId)

    // --- Actions: Tasbih ---
    fun selectTasbihPhrase(phraseId: String, defaultTarget: Int) {
        _selectedPhraseId.value = phraseId
        _tasbihCurrentCount.value = prefs.getTasbihPhraseCount(phraseId)
        _tasbihTarget.value = defaultTarget
    }

    fun incrementTasbih() {
        val nextPhraseCount = _tasbihCurrentCount.value + 1
        _tasbihCurrentCount.value = nextPhraseCount
        prefs.setTasbihPhraseCount(_selectedPhraseId.value, nextPhraseCount)

        val nextToday = _tasbihTodayTotal.value + 1
        _tasbihTodayTotal.value = nextToday
        prefs.setTasbihTodayCount(nextToday)

        val nextLifetime = _tasbihLifetime.value + 1
        _tasbihLifetime.value = nextLifetime
        prefs.tasbihTotalLifetime = nextLifetime
    }

    fun resetCurrentTasbih() {
        _tasbihCurrentCount.value = 0
        prefs.setTasbihPhraseCount(_selectedPhraseId.value, 0)
    }

    fun setTasbihTarget(target: Int) {
        _tasbihTarget.value = target
    }

    fun toggleTasbihVibration() {
        val next = !_tasbihVibration.value
        _tasbihVibration.value = next
        prefs.tasbihVibration = next
    }

    // --- Actions: Prayer Settings ---
    fun selectCity(city: CityInfo) {
        _selectedCity.value = city
        prefs.setSelectedCity(city)
        val defaultMethod = CalculationMethod.fromId(city.defaultMethod)
        _calcMethod.value = defaultMethod
        prefs.calculationMethod = defaultMethod
        refreshPrayerData()
    }

    fun setGpsLocation(lat: Double, lng: Double) {
        val tzHours = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3600000.0
        val city = CityInfo(
            id = "gps",
            name = "موقعي الحالي (GPS)",
            country = "تحديد تلقائي",
            latitude = lat,
            longitude = lng,
            timezone = tzHours,
            defaultMethod = _calcMethod.value.id
        )
        _selectedCity.value = city
        prefs.setSelectedCity(city)
        refreshPrayerData()
    }

    fun setCalculationMethod(method: CalculationMethod) {
        _calcMethod.value = method
        prefs.calculationMethod = method
        refreshPrayerData()
    }

    fun setAsrJuristic(juristic: AsrJuristic) {
        _asrJuristic.value = juristic
        prefs.asrJuristic = juristic
        refreshPrayerData()
    }

    fun adjustHijriOffset(offset: Int) {
        val clamped = offset.coerceIn(-2, 2)
        _hijriOffset.value = clamped
        prefs.hijriDayOffset = clamped
        refreshPrayerData()
    }

    fun togglePrayerNotification(prayerId: String) {
        val updated = !prefs.isPrayerNotifEnabled(prayerId)
        prefs.setPrayerNotifEnabled(prayerId, updated)
        _notifFlags.value = loadNotifFlags()
        runCatching { NotificationScheduler.scheduleAll(getApplication()) }
    }

    fun toggleMorningAdhkarNotif() {
        val updated = !_adhkarMorningNotif.value
        _adhkarMorningNotif.value = updated
        prefs.adhkarMorningNotif = updated
        runCatching { NotificationScheduler.scheduleAll(getApplication()) }
    }

    fun toggleEveningAdhkarNotif() {
        val updated = !_adhkarEveningNotif.value
        _adhkarEveningNotif.value = updated
        prefs.adhkarEveningNotif = updated
        runCatching { NotificationScheduler.scheduleAll(getApplication()) }
    }

    // --- Actions: Habits ---
    fun toggleHabit(habitId: String) {
        val updated = _completedHabits.value.toMutableSet()
        if (!updated.add(habitId)) updated.remove(habitId)
        _completedHabits.value = updated
        prefs.setCompletedHabitsToday(updated)
    }
}
