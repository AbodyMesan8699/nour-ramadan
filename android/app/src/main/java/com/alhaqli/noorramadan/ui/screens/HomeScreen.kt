package com.alhaqli.noorramadan.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alhaqli.noorramadan.data.model.AppThemeMode
import com.alhaqli.noorramadan.data.repository.DefaultData
import com.alhaqli.noorramadan.ui.components.CircularProgressRing
import com.alhaqli.noorramadan.ui.components.DeveloperFooterBadge
import com.alhaqli.noorramadan.ui.components.SubtleIslamicPatternOverlay
import com.alhaqli.noorramadan.ui.theme.AmiriFont
import com.alhaqli.noorramadan.ui.theme.EmeraldBright
import com.alhaqli.noorramadan.ui.theme.EmeraldDarker
import com.alhaqli.noorramadan.ui.theme.EmeraldDeep
import com.alhaqli.noorramadan.ui.theme.EmeraldMedium
import com.alhaqli.noorramadan.ui.theme.GoldBright
import com.alhaqli.noorramadan.ui.theme.GoldPrimary
import com.alhaqli.noorramadan.ui.viewmodel.MainViewModel
import com.alhaqli.noorramadan.utils.ArabicUtils
import com.alhaqli.noorramadan.utils.HijriDateUtils
import java.util.Calendar

@Composable
fun HomeScreen(
    vm: MainViewModel,
    onOpenQuran: () -> Unit,
    onContinueQuran: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onOpenAdhkarCategory: (catId: String) -> Unit,
    onOpenAllAdhkar: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenPrayer: (tabIndex: Int) -> Unit,
    onOpenTools: (tabIndex: Int) -> Unit,
    onOpenAbout: () -> Unit
) {
    val appTheme by vm.appTheme.collectAsState()
    val hijri by vm.hijriDate.collectAsState()
    val city by vm.selectedCity.collectAsState()
    val todayTimes by vm.todayTimes.collectAsState()
    val nextPrayer by vm.nextPrayer.collectAsState()
    val lastRead by vm.lastRead.collectAsState()
    val khatmaJuzs by vm.khatmaJuzs.collectAsState()
    val tasbihToday by vm.tasbihTodayTotal.collectAsState()
    val completedHabits by vm.completedHabits.collectAsState()
    val hijriOffset by vm.hijriOffset.collectAsState()

    val daysToRamadan = remember(hijri, hijriOffset) {
        HijriDateUtils.daysUntilRamadan(Calendar.getInstance(), hijriOffset)
    }
    val wisdom = remember {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        DefaultData.dailyWisdom[dayOfYear % DefaultData.dailyWisdom.size]
    }
    val habitsProgress = completedHabits.size.toFloat() / DefaultData.ramadanHabits.size.coerceAtLeast(1)
    val khatmaProgress = khatmaJuzs.size / 30f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Hero Header Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(EmeraldDarker, EmeraldDeep, EmeraldMedium)
                        ),
                        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
            ) {
                SubtleIslamicPatternOverlay(modifier = Modifier.matchParentSize())

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "نور رمضان",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Text(
                                text = "${hijri.formattedAr}  •  ${city.name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldBright
                            )
                        }

                        Row {
                            IconButton(
                                onClick = { vm.toggleAppTheme() },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                            ) {
                                Icon(
                                    imageVector = if (appTheme == AppThemeMode.DARK) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = "تبديل الوضع الليلي",
                                    tint = GoldBright
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = onOpenAbout,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "عن المطور",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Next Prayer & Countdown Glass Card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onOpenPrayer(0) },
                        color = Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (nextPrayer.isIftarNext) "المتبقي على الإفطار (المغرب)"
                                    else if (nextPrayer.isFajrNext) "المتبقي على الإمساك والفجر"
                                    else "الصلاة القادمة: ${nextPrayer.nameAr}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GoldBright
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = ArabicUtils.formatCountdown(nextPrayer.secondsLeft),
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "الأذان الساعة ${nextPrayer.targetTimeFormatted}  •  إمساك: ${ArabicUtils.formatMinutesToTime12h(todayTimes.imsak)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }

                            CircularProgressRing(
                                progress = habitsProgress,
                                size = 66.dp,
                                strokeWidth = 6.dp
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${ArabicUtils.toArabicDigits((habitsProgress * 100).toInt())}٪",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "عبادات",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = GoldBright
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Ramadan Status Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val ramadanStatus = when {
                            hijri.isRamadan -> "رمضان كريم • اليوم ${ArabicUtils.toArabicDigits(hijri.day)} من رمضان"
                            daysToRamadan > 0 -> "باقي على رمضان المبارك قرابة ${ArabicUtils.toArabicDigits(daysToRamadan)} يوماً"
                            else -> "شهر الخيرات والقرآن والبركات"
                        }
                        Text(
                            text = ramadanStatus,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Text(
                            text = "المسبحة: ${ArabicUtils.toArabicDigits(tasbihToday)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldBright
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        // Mini Prayer Times Strip
        item {
            val miniPrayers = listOf(
                "الفجر" to todayTimes.fajr,
                "الظهر" to todayTimes.dhuhr,
                "العصر" to todayTimes.asr,
                "المغرب" to todayTimes.maghrib,
                "العشاء" to todayTimes.isha
            )
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onOpenPrayer(0) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    miniPrayers.forEach { (label, min) ->
                        val isNext = nextPrayer.nameAr.startsWith(label)
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isNext) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = ArabicUtils.formatMinutesToTime12h(min).replace(" ص", "").replace(" م", ""),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }

        // Continue Reading Quran & Khatma Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onContinueQuran(lastRead.surahNumber, lastRead.ayahNumber) },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(EmeraldDeep),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "متابعة قراءة القرآن الكريم",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "${lastRead.surahName} • آية ${ArabicUtils.toArabicDigits(lastRead.ayahNumber)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "الجزء ${ArabicUtils.toArabicDigits(lastRead.juz)} • صفحة ${ArabicUtils.toArabicDigits(lastRead.page)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldDeep
                        ) {
                            Text(
                                text = "اقرأ الآن",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "تقدم ختمة رمضان",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${ArabicUtils.toArabicDigits(khatmaJuzs.size)} من ٣٠ جزءاً",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { khatmaProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = GoldPrimary,
                        trackColor = Color.White.copy(alpha = 0.55f)
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(18.dp)) }

        // Section Title
        item {
            Text(
                text = "أقسام التطبيق",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Quick Access 2x4 Grid
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickTile("القرآن كاملاً", "٣٠ جزءاً • ١١٤ سورة", Icons.Rounded.MenuBook, EmeraldDeep, Modifier.weight(1f), onOpenQuran)
                    QuickTile("أذكار الصباح", "حصن المسلم صباحاً", Icons.Rounded.WbSunny, Color(0xFFC98A1A), Modifier.weight(1f)) { onOpenAdhkarCategory("morning") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickTile("أذكار المساء", "سكينة وحفظ مساءً", Icons.Rounded.NightsStay, Color(0xFF2B4C7E), Modifier.weight(1f)) { onOpenAdhkarCategory("evening") }
                    QuickTile("أذكار النوم", "طمأنينة قبل المنام", Icons.Rounded.Bedtime, Color(0xFF513B6F), Modifier.weight(1f)) { onOpenAdhkarCategory("sleep") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickTile("المسبحة والاستغفار", "عداد إلكتروني تفاعلي", Icons.Rounded.Fingerprint, EmeraldBright, Modifier.weight(1f), onOpenTasbih)
                    QuickTile("جميع الأذكار والأدعية", "أدعية رمضان والقرآن", Icons.Rounded.CheckCircle, Color(0xFF1F6E6C), Modifier.weight(1f), onOpenAllAdhkar)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickTile("الإمساكية والمواقيت", "جدول ٣٠ يوماً لرمضان", Icons.Rounded.AccessTime, Color(0xFF8C6816), Modifier.weight(1f)) { onOpenPrayer(1) }
                    QuickTile("القبلة والزكاة", "بوصلة + حاسبة الفطر", Icons.Rounded.Explore, Color(0xFF3E5F4D), Modifier.weight(1f)) { onOpenPrayer(2) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickTile("متابع عبادات رمضان", "${ArabicUtils.toArabicDigits(completedHabits.size)}/${ArabicUtils.toArabicDigits(DefaultData.ramadanHabits.size)} اليوم", Icons.Rounded.CheckCircle, EmeraldMedium, Modifier.weight(1f)) { onOpenTools(0) }
                    QuickTile("حاسبة الزكاة", "الفطر وزكاة المال", Icons.Rounded.Calculate, GoldPrimary, Modifier.weight(1f)) { onOpenTools(1) }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(18.dp)) }

        // Daily Wisdom Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "إشراقة رمضانية",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "«${wisdom.first}»",
                        fontFamily = AmiriFont,
                        fontSize = 20.sp,
                        lineHeight = 32.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = wisdom.second,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(18.dp)) }

        // Developer Credits Footer
        item {
            DeveloperFooterBadge(
                onClick = onOpenAbout,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun QuickTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
