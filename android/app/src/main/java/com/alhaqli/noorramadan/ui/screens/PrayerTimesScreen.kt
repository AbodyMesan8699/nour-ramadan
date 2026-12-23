package com.alhaqli.noorramadan.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.LocationManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.alhaqli.noorramadan.data.model.AsrJuristic
import com.alhaqli.noorramadan.data.model.CalculationMethod
import com.alhaqli.noorramadan.ui.components.RamadanTopBar
import com.alhaqli.noorramadan.ui.theme.EmeraldDarker
import com.alhaqli.noorramadan.ui.theme.EmeraldDeep
import com.alhaqli.noorramadan.ui.theme.EmeraldMedium
import com.alhaqli.noorramadan.ui.theme.GoldBright
import com.alhaqli.noorramadan.ui.theme.GoldPrimary
import com.alhaqli.noorramadan.ui.viewmodel.MainViewModel
import com.alhaqli.noorramadan.utils.ArabicUtils
import com.alhaqli.noorramadan.utils.PrayerTimesCalculator
import com.alhaqli.noorramadan.utils.QiblaCalculator
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesScreen(
    vm: MainViewModel,
    initialTab: Int = 0
) {
    val city by vm.selectedCity.collectAsState()
    val cities by vm.cities.collectAsState()
    val todayTimes by vm.todayTimes.collectAsState()
    val nextPrayer by vm.nextPrayer.collectAsState()
    val imsakiyah by vm.imsakiyah.collectAsState()
    val calcMethod by vm.calcMethod.collectAsState()
    val asrJuristic by vm.asrJuristic.collectAsState()
    val notifFlags by vm.notifFlags.collectAsState()
    val qiblaBearing by vm.qiblaBearing.collectAsState()
    val qiblaDistance by vm.qiblaDistanceKm.collectAsState()

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var showCitySheet by remember { mutableStateOf(false) }
    var showMethodSheet by remember { mutableStateOf(false) }
    var cityFilter by remember { mutableStateOf("") }

    val context = LocalContext.current

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchLastKnownLocation(context)?.let { (lat, lng) ->
                vm.setGpsLocation(lat, lng)
                Toast.makeText(context, "تم تحديث الموقع بنجاح", Toast.LENGTH_SHORT).show()
            } ?: Toast.makeText(context, "تعذر الحصول على الموقع حالياً، يمكنك اختيار مدينتك يدوياً", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "تم رفض إذن الموقع، يمكنك اختيار مدينتك من القائمة", Toast.LENGTH_SHORT).show()
        }
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* handled silently */ }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        RamadanTopBar(
            title = "أوقات الصلاة والقبلة",
            subtitle = "${city.name} • ${todayTimes.hijriLabel}",
            actions = {
                IconButton(onClick = { showCitySheet = true }) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = "تغيير المدينة", tint = GoldBright)
                }
                IconButton(onClick = { showMethodSheet = true }) {
                    Icon(Icons.Rounded.Settings, contentDescription = "إعدادات الحساب", tint = Color.White)
                }
            }
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            listOf("المواقيت", "إمساكية رمضان", "اتجاه القبلة").forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(label, fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium)
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> {
                val entries = PrayerTimesCalculator.toEntries(todayTimes)
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(Brush.horizontalGradient(listOf(EmeraldDarker, EmeraldDeep, EmeraldMedium)))
                                .padding(18.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (nextPrayer.isIftarNext) "المتبقي على أذان المغرب والإفطار" else "المتبقي على صلاة ${nextPrayer.nameAr}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GoldBright
                                )
                                Text(
                                    text = ArabicUtils.formatCountdown(nextPrayer.secondsLeft),
                                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp),
                                    color = Color.White
                                )
                                Text(
                                    text = "${todayTimes.dateLabel}  •  ${city.name}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    MiniInfoChip("الإمساك", ArabicUtils.formatMinutesToTime12h(todayTimes.imsak))
                                    MiniInfoChip("منتصف الليل", ArabicUtils.formatMinutesToTime12h(todayTimes.midnight))
                                    MiniInfoChip("الثلث الأخير", ArabicUtils.formatMinutesToTime12h(todayTimes.lastThird))
                                }
                            }
                        }
                    }

                    items(entries) { entry ->
                        val isNext = nextPrayer.nameAr == entry.nameAr
                        val enabled = notifFlags[entry.id] ?: false
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isNext) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        entry.nameAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isNext) {
                                        Spacer(Modifier.width(8.dp))
                                        Surface(color = GoldPrimary, shape = RoundedCornerShape(8.dp)) {
                                            Text(
                                                "القادمة",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        ArabicUtils.formatMinutesToTime12h(entry.minutesFromMidnight),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (entry.isFard) {
                                        IconButton(onClick = {
                                            if (android.os.Build.VERSION.SDK_INT >= 33) {
                                                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                            vm.togglePrayerNotification(entry.id)
                                        }) {
                                            Icon(
                                                if (enabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                                contentDescription = "تبديل التنبيه",
                                                tint = if (enabled) GoldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    } else {
                                        Spacer(Modifier.width(48.dp))
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "طريقة الحساب: ${calcMethod.labelAr} • العصر: ${asrJuristic.labelAr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                        )
                    }
                }
            }

            1 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header row
                    Surface(color = EmeraldDeep) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TableCell("اليوم / الهجري", Color.White, Modifier.weight(1.7f), true)
                            TableCell("إمساك", GoldBright, Modifier.weight(1f), true)
                            TableCell("فجر", Color.White, Modifier.weight(1f), true)
                            TableCell("ظهر", Color.White, Modifier.weight(1f), true)
                            TableCell("عصر", Color.White, Modifier.weight(1f), true)
                            TableCell("مغرب", GoldBright, Modifier.weight(1f), true)
                            TableCell("عشاء", Color.White, Modifier.weight(1f), true)
                        }
                    }

                    LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
                        items(imsakiyah.withIndex().toList()) { (idx, day) ->
                            val rowBg = if (idx % 2 == 0) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(rowBg)
                                    .padding(vertical = 9.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1.7f)) {
                                    Text(
                                        "يوم ${ArabicUtils.toArabicDigits(idx + 1)}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        day.hijriLabel.replace(" هـ", ""),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                TableCell(shortTime(day.imsak), GoldPrimary, Modifier.weight(1f), false)
                                TableCell(shortTime(day.fajr), MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), false)
                                TableCell(shortTime(day.dhuhr), MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), false)
                                TableCell(shortTime(day.asr), MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), false)
                                TableCell(shortTime(day.maghrib), EmeraldDeep, Modifier.weight(1f), true)
                                TableCell(shortTime(day.isha), MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), false)
                            }
                        }
                    }
                }
            }

            2 -> {
                QiblaCompassView(
                    cityName = city.name,
                    bearingDeg = qiblaBearing,
                    distanceKm = qiblaDistance
                )
            }
        }
    }

    // City Picker Sheet
    if (showCitySheet) {
        ModalBottomSheet(onDismissRequest = { showCitySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("اختر المدينة لحساب المواقيت", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        locationLauncher.launch(
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                        )
                        showCitySheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("تحديد موقعي تلقائياً عبر GPS")
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = cityFilter,
                    onValueChange = { cityFilter = it },
                    placeholder = { Text("ابحث عن مدينة (صنعاء، عدن، مكة...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                val filteredCities = remember(cities, cityFilter) {
                    val q = ArabicUtils.normalizeForSearch(cityFilter)
                    if (q.isEmpty()) cities
                    else cities.filter {
                        ArabicUtils.normalizeForSearch(it.name).contains(q) ||
                            ArabicUtils.normalizeForSearch(it.country).contains(q)
                    }
                }
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    items(filteredCities, key = { it.id }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    vm.selectCity(item)
                                    showCitySheet = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                            Text(item.country, style = MaterialTheme.typography.bodySmall, color = GoldPrimary)
                        }
                    }
                }
            }
        }
    }

    // Calculation Method Sheet
    if (showMethodSheet) {
        ModalBottomSheet(onDismissRequest = { showMethodSheet = false }) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text("إعدادات حساب المواقيت", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(12.dp))
                Text("طريقة الحساب", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                CalculationMethod.entries.forEach { method ->
                    FilterChip(
                        selected = calcMethod == method,
                        onClick = { vm.setCalculationMethod(method) },
                        label = { Text(method.labelAr) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("المذهب الفقهي لصلاة العصر", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsrJuristic.entries.forEach { j ->
                        FilterChip(
                            selected = asrJuristic == j,
                            onClick = { vm.setAsrJuristic(j) },
                            label = { Text(j.labelAr.split(" ").first()) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun QiblaCompassView(
    cityName: String,
    bearingDeg: Double,
    distanceKm: Double
) {
    val context = LocalContext.current
    var azimuth by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnet = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        if (accel == null || magnet == null) {
            hasSensor = false
            onDispose {}
        } else {
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                    } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                    }
                    val r = FloatArray(9)
                    val i = FloatArray(9)
                    if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                        val orient = FloatArray(3)
                        SensorManager.getOrientation(r, orient)
                        val deg = Math.toDegrees(orient[0].toDouble()).toFloat()
                        azimuth = ((deg + 360f) % 360f)
                    }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
            sm.registerListener(listener, magnet, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm.unregisterListener(listener) }
        }
    }

    val needleRotation = if (hasSensor) (bearingDeg.toFloat() - azimuth) else bearingDeg.toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("اتجاه القبلة الشريفة", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(
            "$cityName • ${QiblaCalculator.directionLabelAr(bearingDeg)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(260.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(color = GoldPrimary.copy(alpha = 0.3f), style = Stroke(width = 6f))
                drawCircle(color = EmeraldDeep.copy(alpha = 0.1f))

                // Tick marks
                for (deg in 0 until 360 step 15) {
                    rotate(deg.toFloat(), pivot = center) {
                        val len = if (deg % 90 == 0) 20f else if (deg % 45 == 0) 14f else 8f
                        drawLine(
                            color = if (deg == 0) GoldPrimary else Color.Gray.copy(alpha = 0.45f),
                            start = Offset(center.x, center.y - radius + 6f),
                            end = Offset(center.x, center.y - radius + 6f + len),
                            strokeWidth = if (deg % 90 == 0) 5f else 2.5f
                        )
                    }
                }

                // Qibla needle pointing to Kaaba
                rotate(needleRotation, pivot = center) {
                    val path = Path().apply {
                        moveTo(center.x, center.y - radius + 28f)
                        lineTo(center.x - 16f, center.y + 12f)
                        lineTo(center.x + 16f, center.y + 12f)
                        close()
                    }
                    drawPath(path, color = EmeraldDeep)
                    drawCircle(color = GoldBright, radius = 14f, center = center)
                    drawCircle(color = EmeraldDarker, radius = 7f, center = center)
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${ArabicUtils.toArabicDigits(bearingDeg.roundToInt())}°", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Text("الزاوية من الشمال", style = MaterialTheme.typography.labelSmall)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${ArabicUtils.toArabicDigits(distanceKm.roundToInt())} كم", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Text("المسافة لمكة المكرمة", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            if (hasSensor) "ضع الهاتف أفقياً وأدر جسمك حتى يشير السهم الأخضر للأعلى"
            else "جهازك لا يحتوي على حساس بوصلة، اعتمد على الزاوية ${bearingDeg.roundToInt()}° من الشمال",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MiniInfoChip(label: String, time: String) {
    Surface(color = Color.White.copy(alpha = 0.14f), shape = RoundedCornerShape(10.dp)) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = GoldBright)
            Text(time, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
        }
    }
}

@Composable
private fun TableCell(text: String, color: Color, modifier: Modifier = Modifier, bold: Boolean = false) {
    Text(
        text = text,
        color = color,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            fontSize = 11.sp
        ),
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

private fun shortTime(minutes: Int): String {
    val wrapped = ((minutes % 1440) + 1440) % 1440
    val h24 = wrapped / 60
    val m = wrapped % 60
    val h12 = when {
        h24 == 0 -> 12
        h24 > 12 -> h24 - 12
        else -> h24
    }
    return String.format("%d:%02d", h12, m)
}

@SuppressLint("MissingPermission")
private fun fetchLastKnownLocation(context: Context): Pair<Double, Double>? {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    if (!hasFine && !hasCoarse) return null

    val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
    for (p in providers) {
        val loc = runCatching { lm.getLastKnownLocation(p) }.getOrNull()
        if (loc != null) return loc.latitude to loc.longitude
    }
    return null
}
