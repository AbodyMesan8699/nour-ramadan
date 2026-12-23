package com.alhaqli.noorramadan.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alhaqli.noorramadan.ui.components.RamadanTopBar
import com.alhaqli.noorramadan.ui.theme.AmiriFont
import com.alhaqli.noorramadan.ui.theme.EmeraldBright
import com.alhaqli.noorramadan.ui.theme.EmeraldDeep
import com.alhaqli.noorramadan.ui.theme.GoldBright
import com.alhaqli.noorramadan.ui.theme.GoldPrimary
import com.alhaqli.noorramadan.ui.viewmodel.MainViewModel
import com.alhaqli.noorramadan.utils.ArabicUtils

private fun categoryStyle(id: String): Pair<ImageVector, Color> = when (id) {
    "morning" -> Icons.Rounded.WbSunny to Color(0xFFC98A1A)
    "evening" -> Icons.Rounded.NightsStay to Color(0xFF2B4C7E)
    "sleep" -> Icons.Rounded.Bedtime to Color(0xFF513B6F)
    "wakeup" -> Icons.Rounded.WbTwilight to Color(0xFFD16D3A)
    "after_prayer" -> Icons.Rounded.Mosque to EmeraldDeep
    "ramadan_duas" -> Icons.Rounded.AutoAwesome to GoldPrimary
    "istighfar" -> Icons.Rounded.Fingerprint to EmeraldBright
    "tasbeeh" -> Icons.Rounded.Fingerprint to Color(0xFF1F6E6C)
    "quranic_duas" -> Icons.Rounded.MenuBook to Color(0xFF2A5B47)
    else -> Icons.Rounded.AutoAwesome to Color(0xFF6B532C)
}

@Composable
fun AdhkarListScreen(
    vm: MainViewModel,
    onOpenCategory: (catId: String) -> Unit
) {
    val categories by vm.adhkarCategories.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        RamadanTopBar(
            title = "الأذكار والأدعية",
            subtitle = "حصن المسلم اليومي وأدعية رمضان المبارك"
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(categories, key = { it.id }) { cat ->
                val (icon, color) = categoryStyle(cat.id)
                val done = vm.getCategoryDoneCount(cat.id)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenCategory(cat.id) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(color.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(26.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(cat.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                "${ArabicUtils.toArabicDigits(cat.items.size)} ذكر ودعاء" + if (done >= cat.items.size && cat.items.isNotEmpty()) "  •  مكتمل اليوم ✓" else "",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (done >= cat.items.size && cat.items.isNotEmpty()) EmeraldDeep else GoldPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdhkarReaderScreen(
    vm: MainViewModel,
    catId: String,
    onBack: () -> Unit
) {
    val categories by vm.adhkarCategories.collectAsState()
    val category = remember(categories, catId) { categories.find { it.id == catId } }
    val counts = remember(catId) { mutableStateMapOf<Int, Int>() }
    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    if (category == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("جاري تحميل الأذكار...")
        }
        return
    }

    val totalItems = category.items.size
    val completedItems = category.items.indices.count { idx ->
        (counts[idx] ?: 0) >= category.items[idx].count
    }
    val progress = if (totalItems > 0) completedItems.toFloat() / totalItems else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        RamadanTopBar(
            title = category.title,
            subtitle = "أُنجز ${ArabicUtils.toArabicDigits(completedItems)} من ${ArabicUtils.toArabicDigits(totalItems)}",
            onBack = onBack,
            actions = {
                IconButton(onClick = {
                    counts.clear()
                    vm.markCategoryCompleted(category.id, 0)
                    Toast.makeText(context, "تم تصفير العدادات", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "إعادة", tint = Color.White)
                }
            }
        )

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp),
            color = GoldPrimary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(category.items) { index, item ->
                val doneCount = counts[index] ?: 0
                val isDone = doneCount >= item.count
                val remaining = (item.count - doneCount).coerceAtLeast(0)
                val bgAnim by animateColorAsState(
                    if (isDone) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.surface,
                    label = "dhikrCardBg"
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (!isDone) {
                                val next = doneCount + 1
                                counts[index] = next
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val newDoneTotal = category.items.indices.count { i ->
                                    (if (i == index) next else (counts[i] ?: 0)) >= category.items[i].count
                                }
                                vm.markCategoryCompleted(category.id, newDoneTotal)
                                if (next >= item.count) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            }
                        },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = bgAnim),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isDone) 0.dp else 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = item.text,
                            fontFamily = AmiriFont,
                            fontSize = 21.sp,
                            lineHeight = 36.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (item.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                color = GoldPrimary.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = item.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(if (isDone) EmeraldDeep else GoldPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isDone) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "مكتمل", tint = GoldBright, modifier = Modifier.size(26.dp))
                                    } else {
                                        Text(
                                            text = ArabicUtils.toArabicDigits(remaining),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isDone) "تم الذكر بحمد الله" else "اضغط للعد (${ArabicUtils.toArabicDigits(doneCount)} / ${ArabicUtils.toArabicDigits(item.count)})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isDone) EmeraldDeep else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (item.reference.isNotBlank()) {
                                        Text(
                                            text = item.reference,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Row {
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(item.text))
                                        Toast.makeText(context, "تم نسخ الذكر", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "${item.text}\n\n— تطبيق نور رمضان (تطوير: عبدالرحمن الحقلي)")
                                        }
                                        context.startActivity(Intent.createChooser(share, "مشاركة الذكر"))
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = "مشاركة", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
