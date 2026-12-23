package com.alhaqli.noorramadan.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewStream
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alhaqli.noorramadan.data.model.Ayah
import com.alhaqli.noorramadan.data.model.ReaderThemeMode
import com.alhaqli.noorramadan.ui.components.DecorativeBismillahBanner
import com.alhaqli.noorramadan.ui.theme.AmiriFont
import com.alhaqli.noorramadan.ui.theme.EmeraldDeep
import com.alhaqli.noorramadan.ui.theme.GoldBright
import com.alhaqli.noorramadan.ui.theme.GoldPrimary
import com.alhaqli.noorramadan.ui.theme.MushafDarkBg
import com.alhaqli.noorramadan.ui.theme.MushafDarkText
import com.alhaqli.noorramadan.ui.theme.MushafParchmentBg
import com.alhaqli.noorramadan.ui.theme.MushafParchmentText
import com.alhaqli.noorramadan.ui.theme.MushafWhiteBg
import com.alhaqli.noorramadan.ui.theme.MushafWhiteText
import com.alhaqli.noorramadan.ui.viewmodel.MainViewModel
import com.alhaqli.noorramadan.utils.ArabicUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranReaderScreen(
    vm: MainViewModel,
    surahNumber: Int,
    initialAyah: Int = 1,
    onNavigateSurah: (Int) -> Unit,
    onBack: () -> Unit
) {
    val surahs by vm.surahs.collectAsState()
    val readerTheme by vm.readerTheme.collectAsState()
    val fontSizeSp by vm.quranFontSize.collectAsState()
    val continuousMode by vm.continuousMode.collectAsState()
    val bookmarks by vm.bookmarks.collectAsState()

    val surah = remember(surahs, surahNumber) { surahs.find { it.number == surahNumber } }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var selectedAyah by remember { mutableStateOf<Ayah?>(null) }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val view = LocalView.current

    // Keep screen awake while reading the Holy Quran
    DisposableEffect(Unit) {
        val prev = view.keepScreenOn
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = prev }
    }

    val bgColor = when (readerTheme) {
        ReaderThemeMode.PARCHMENT -> MushafParchmentBg
        ReaderThemeMode.WHITE -> MushafWhiteBg
        ReaderThemeMode.DARK -> MushafDarkBg
    }
    val textColor = when (readerTheme) {
        ReaderThemeMode.PARCHMENT -> MushafParchmentText
        ReaderThemeMode.WHITE -> MushafWhiteText
        ReaderThemeMode.DARK -> MushafDarkText
    }
    val accentColor = if (readerTheme == ReaderThemeMode.DARK) GoldBright else EmeraldDeep

    val listState = rememberLazyListState()

    LaunchedEffect(surah?.number, initialAyah) {
        if (surah != null) {
            val targetAyahObj = surah.ayahs.find { it.numberInSurah == initialAyah } ?: surah.ayahs.firstOrNull()
            if (targetAyahObj != null) {
                vm.saveLastRead(surah, targetAyahObj.numberInSurah, targetAyahObj.page, targetAyahObj.juz)
                if (!continuousMode && initialAyah > 1) {
                    val idx = (initialAyah).coerceAtMost(surah.ayahs.size)
                    listState.scrollToItem(idx)
                }
            }
        }
    }

    if (surah == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Text("جاري تحميل السورة...", color = textColor)
        }
        return
    }

    // Group ayahs by Mushaf page for continuous view
    val pageGroups = remember(surah.number) {
        surah.ayahs.groupBy { it.page }.toSortedMap().entries.toList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        // Reader Top Bar
        Surface(
            color = if (readerTheme == ReaderThemeMode.DARK) Color(0xFF102420) else EmeraldDeep,
            shadowElevation = 3.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = surah.nameUthmani,
                        fontFamily = AmiriFont,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "${surah.revelationType} • ${ArabicUtils.toArabicDigits(surah.ayahs.size)} آية • الجزء ${ArabicUtils.toArabicDigits(surah.ayahs.firstOrNull()?.juz ?: 1)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright
                    )
                }
                IconButton(onClick = { vm.setContinuousMode(!continuousMode) }) {
                    Icon(
                        if (continuousMode) Icons.Rounded.ViewAgenda else Icons.Rounded.ViewStream,
                        contentDescription = "تبديل نمط العرض",
                        tint = Color.White
                    )
                }
                IconButton(onClick = { showSettingsSheet = true }) {
                    Icon(Icons.Rounded.TextFields, contentDescription = "إعدادات القراءة", tint = GoldBright)
                }
            }
        }

        // Content
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Surah Decorative Header & Bismillah
            item(key = "header_${surah.number}") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(accentColor.copy(alpha = 0.08f))
                        .border(1.4.dp, GoldPrimary.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = surah.nameUthmani,
                            fontFamily = AmiriFont,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        Text(
                            text = "سورة رقم ${ArabicUtils.toArabicDigits(surah.number)} • ${surah.revelationType} • آياتها ${ArabicUtils.toArabicDigits(surah.ayahs.size)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = textColor.copy(alpha = 0.7f)
                        )
                    }
                }
                if (surah.showBismillah) {
                    DecorativeBismillahBanner(textColor = accentColor)
                } else {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            if (continuousMode) {
                items(pageGroups, key = { "page_${it.key}" }) { (pageNum, pageAyahs) ->
                    val annotated = buildAnnotatedString {
                        pageAyahs.forEach { ayah ->
                            append(ayah.text)
                            withStyle(
                                SpanStyle(
                                    color = GoldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (fontSizeSp * 0.85f).sp
                                )
                            ) {
                                append(ArabicUtils.formatAyahMarker(ayah.numberInSurah))
                            }
                            if (ayah.sajda) {
                                withStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.Bold)) {
                                    append(" ۩ ")
                                }
                            }
                        }
                    }

                    Text(
                        text = annotated,
                        fontFamily = AmiriFont,
                        fontSize = fontSizeSp.sp,
                        lineHeight = (fontSizeSp * 1.95f).sp,
                        color = textColor,
                        textAlign = TextAlign.Justify,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedAyah = pageAyahs.firstOrNull()
                            }
                            .padding(vertical = 6.dp)
                    )

                    // Subtle Mushaf page divider footer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(Modifier.weight(1f).height(0.7.dp).background(GoldPrimary.copy(alpha = 0.35f)))
                        Text(
                            text = "صفحة ${ArabicUtils.toArabicDigits(pageNum)} • الجزء ${ArabicUtils.toArabicDigits(pageAyahs.first().juz)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        Box(Modifier.weight(1f).height(0.7.dp).background(GoldPrimary.copy(alpha = 0.35f)))
                    }
                }
            } else {
                items(surah.ayahs, key = { it.globalNumber }) { ayah ->
                    val bookmarked = bookmarks.any { it.surahNumber == surah.number && it.ayahNumber == ayah.numberInSurah }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (bookmarked) GoldPrimary.copy(alpha = 0.1f) else Color.Transparent)
                            .clickable { selectedAyah = ayah }
                            .padding(vertical = 10.dp, horizontal = 8.dp)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                append(ayah.text)
                                withStyle(SpanStyle(color = GoldPrimary, fontWeight = FontWeight.Bold)) {
                                    append(ArabicUtils.formatAyahMarker(ayah.numberInSurah))
                                }
                            },
                            fontFamily = AmiriFont,
                            fontSize = fontSizeSp.sp,
                            lineHeight = (fontSizeSp * 1.9f).sp,
                            color = textColor,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الجزء ${ArabicUtils.toArabicDigits(ayah.juz)} • ص ${ArabicUtils.toArabicDigits(ayah.page)}" + if (ayah.sajda) " • سجدة ۩" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = textColor.copy(alpha = 0.5f)
                            )
                            Row {
                                IconButton(
                                    onClick = {
                                        val added = vm.toggleBookmark(surah, ayah.numberInSurah, ayah.text, ayah.page, ayah.juz)
                                        Toast.makeText(context, if (added) "تم حفظ الآية في المرجعيات" else "تمت الإزالة من المرجعيات", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "حفظ",
                                        tint = if (bookmarked) GoldPrimary else textColor.copy(alpha = 0.5f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val txt = "${ayah.text}\n[${surah.nameUthmani} - آية ${ayah.numberInSurah}]"
                                        clipboard.setText(AnnotatedString(txt))
                                        Toast.makeText(context, "تم نسخ الآية", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ", tint = textColor.copy(alpha = 0.5f), modifier = Modifier.size(17.dp))
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .height(0.6.dp)
                                .background(GoldPrimary.copy(alpha = 0.25f))
                        )
                    }
                }
            }
        }

        // Bottom Prev / Next Surah Navigation
        Surface(
            color = if (readerTheme == ReaderThemeMode.DARK) Color(0xFF102420) else Color.White,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    enabled = surah.number > 1,
                    onClick = { onNavigateSurah(surah.number - 1) }
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("السورة السابقة")
                }

                Text(
                    text = "${ArabicUtils.toArabicDigits(surah.number)} / ١١٤",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldPrimary
                )

                TextButton(
                    enabled = surah.number < 114,
                    onClick = { onNavigateSurah(surah.number + 1) }
                ) {
                    Text("السورة التالية")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }

    // Ayah Action Sheet
    selectedAyah?.let { ayah ->
        val bookmarked = bookmarks.any { it.surahNumber == surah.number && it.ayahNumber == ayah.numberInSurah }
        ModalBottomSheet(onDismissRequest = { selectedAyah = null }) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
                Text(
                    "${surah.nameUthmani} • آية ${ArabicUtils.toArabicDigits(ayah.numberInSurah)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    ayah.text,
                    fontFamily = AmiriFont,
                    fontSize = 22.sp,
                    lineHeight = 36.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TextButton(onClick = {
                        vm.saveLastRead(surah, ayah.numberInSurah, ayah.page, ayah.juz)
                        Toast.makeText(context, "تم حفظ موضع آخر قراءة", Toast.LENGTH_SHORT).show()
                        selectedAyah = null
                    }) {
                        Text("تثبيت آخر قراءة")
                    }
                    TextButton(onClick = {
                        val added = vm.toggleBookmark(surah, ayah.numberInSurah, ayah.text, ayah.page, ayah.juz)
                        Toast.makeText(context, if (added) "تم الحفظ بالمرجعيات" else "تم الحذف", Toast.LENGTH_SHORT).show()
                        selectedAyah = null
                    }) {
                        Icon(if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(if (bookmarked) "إزالة العلامة" else "حفظ")
                    }
                    TextButton(onClick = {
                        val txt = "${ayah.text}\n[${surah.nameUthmani} - آية ${ayah.numberInSurah}]\nعبر تطبيق نور رمضان"
                        clipboard.setText(AnnotatedString(txt))
                        Toast.makeText(context, "تم نسخ الآية", Toast.LENGTH_SHORT).show()
                        selectedAyah = null
                    }) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("نسخ")
                    }
                    TextButton(onClick = {
                        val txt = "${ayah.text}\n[${surah.nameUthmani} - آية ${ayah.numberInSurah}]\n— تطبيق نور رمضان (عبدالرحمن الحقلي)"
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, txt)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "مشاركة الآية"))
                        selectedAyah = null
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("مشاركة")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Reader Settings Bottom Sheet
    if (showSettingsSheet) {
        ModalBottomSheet(onDismissRequest = { showSettingsSheet = false }) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text("إعدادات القراءة", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(14.dp))

                Text("حجم الخط: ${ArabicUtils.toArabicDigits(fontSizeSp.toInt())}", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = fontSizeSp,
                    onValueChange = { vm.setQuranFontSize(it) },
                    valueRange = 18f..38f
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text("خلفية المصحف", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReaderThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = readerTheme == mode,
                            onClick = { vm.setReaderTheme(mode) },
                            label = { Text(mode.labelAr) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("وضع القراءة المتصلة (صفحة مصحف)", style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = continuousMode, onCheckedChange = { vm.setContinuousMode(it) })
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
