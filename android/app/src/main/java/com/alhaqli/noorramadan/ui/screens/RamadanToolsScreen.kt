package com.alhaqli.noorramadan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.alhaqli.noorramadan.data.repository.DefaultData
import com.alhaqli.noorramadan.ui.components.RamadanTopBar
import com.alhaqli.noorramadan.ui.theme.EmeraldDeep
import com.alhaqli.noorramadan.ui.theme.GoldPrimary
import com.alhaqli.noorramadan.ui.viewmodel.MainViewModel
import com.alhaqli.noorramadan.utils.ArabicUtils
import java.util.Locale

@Composable
fun RamadanToolsScreen(
    vm: MainViewModel,
    initialTab: Int = 0,
    onBack: () -> Unit
) {
    val completedHabits by vm.completedHabits.collectAsState()
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }

    // Zakat Calculator state
    var familyCountText by remember { mutableStateOf("1") }
    var fitrPerPersonText by remember { mutableStateOf("1500") }
    var cashAmountText by remember { mutableStateOf("") }
    var goldPricePerGramText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        RamadanTopBar(
            title = "أدوات رمضان",
            subtitle = "متابعة العبادات اليومية وحاسبة زكاة الفطر والمال",
            onBack = onBack
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            listOf("متابع العبادات", "حاسبة الزكاة").forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium) }
                )
            }
        }

        if (selectedTab == 0) {
            val total = DefaultData.ramadanHabits.size
            val doneCount = completedHabits.size
            val progress = doneCount.toFloat() / total.coerceAtLeast(1)

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("إنجازك اليوم في الطاعات", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "أكملت ${ArabicUtils.toArabicDigits(doneCount)} من ${ArabicUtils.toArabicDigits(total)} عبادة (${ArabicUtils.toArabicDigits((progress * 100).toInt())}٪)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = GoldPrimary
                            )
                        }
                    }
                }

                items(DefaultData.ramadanHabits, key = { it.id }) { habit ->
                    val done = completedHabits.contains(habit.id)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { vm.toggleHabit(habit.id) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (done) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (done) EmeraldDeep else GoldPrimary
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(habit.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text(habit.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(habit.category, style = MaterialTheme.typography.labelSmall, color = GoldPrimary)
                        }
                    }
                }
            }
        } else {
            val familyCount = familyCountText.toIntOrNull()?.coerceAtLeast(0) ?: 0
            val fitrPerPerson = fitrPerPersonText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val totalFitr = familyCount * fitrPerPerson

            val cash = cashAmountText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val goldPrice = goldPricePerGramText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val nisab = if (goldPrice > 0) goldPrice * 85.0 else 0.0
            val zakatDue = if (cash > 0 && (nisab == 0.0 || cash >= nisab)) cash * 0.025 else 0.0

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("حاسبة زكاة الفطر", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            Text(
                                "مقدار صاع من غالب قوت البلد (قرابة ٢.٥ إلى ٣ كجم) عن كل فرد من أفراد الأسرة",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = familyCountText,
                                onValueChange = { familyCountText = it.filter(Char::isDigit) },
                                label = { Text("عدد أفراد الأسرة") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = fitrPerPersonText,
                                onValueChange = { fitrPerPersonText = it.filter { c -> c.isDigit() || c == '.' } },
                                label = { Text("قيمة الزكاة للفرد الواحد (بعملتك المحلية)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(12.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("إجمالي زكاة الفطر:", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        String.format(Locale.US, "%,.0f", totalFitr),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("حاسبة زكاة المال (٢.٥٪)", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            Text(
                                "تجب إذا بلغ المال نصاب ٨٥ جراماً من الذهب وحال عليه الحول الهجري",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = cashAmountText,
                                onValueChange = { cashAmountText = it.filter { c -> c.isDigit() || c == '.' } },
                                label = { Text("إجمالي المبلغ المدخر (بعملتك)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = goldPricePerGramText,
                                onValueChange = { goldPricePerGramText = it.filter { c -> c.isDigit() || c == '.' } },
                                label = { Text("سعر جرام الذهب عيار ٢٤ (اختياري لحساب النصاب)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(12.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                    if (nisab > 0) {
                                        Text(
                                            "النصاب التقديري: ${String.format(Locale.US, "%,.0f", nisab)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Spacer(Modifier.height(4.dp))
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("الزكاة الواجبة:", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            String.format(Locale.US, "%,.2f", zakatDue),
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
