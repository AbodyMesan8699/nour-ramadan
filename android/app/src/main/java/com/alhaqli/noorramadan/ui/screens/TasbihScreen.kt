package com.alhaqli.noorramadan.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alhaqli.noorramadan.data.repository.DefaultData
import com.alhaqli.noorramadan.ui.components.RamadanTopBar
import com.alhaqli.noorramadan.ui.theme.AmiriFont
import com.alhaqli.noorramadan.ui.theme.EmeraldDarker
import com.alhaqli.noorramadan.ui.theme.EmeraldDeep
import com.alhaqli.noorramadan.ui.theme.EmeraldMedium
import com.alhaqli.noorramadan.ui.theme.GoldBright
import com.alhaqli.noorramadan.ui.theme.GoldPrimary
import com.alhaqli.noorramadan.ui.viewmodel.MainViewModel
import com.alhaqli.noorramadan.utils.ArabicUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TasbihScreen(vm: MainViewModel) {
    val selectedId by vm.selectedPhraseId.collectAsState()
    val currentCount by vm.tasbihCurrentCount.collectAsState()
    val target by vm.tasbihTarget.collectAsState()
    val todayTotal by vm.tasbihTodayTotal.collectAsState()
    val lifetime by vm.tasbihLifetime.collectAsState()
    val vibrationEnabled by vm.tasbihVibration.collectAsState()

    val phrase = remember(selectedId) {
        DefaultData.tasbihPhrases.find { it.id == selectedId } ?: DefaultData.tasbihPhrases.first()
    }
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var pressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tasbihPulse"
    )

    val progress = if (target > 0) ((currentCount % target).let { if (it == 0 && currentCount > 0) target else it }).toFloat() / target else 0f
    val cycles = if (target > 0) currentCount / target else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        RamadanTopBar(
            title = "المسبحة والاستغفار",
            subtitle = "ألا بذكر الله تطمئن القلوب",
            actions = {
                IconButton(onClick = { vm.toggleTasbihVibration() }) {
                    Icon(
                        Icons.Rounded.Vibration,
                        contentDescription = "الاهتزاز",
                        tint = if (vibrationEnabled) GoldBright else Color.White.copy(alpha = 0.45f)
                    )
                }
                IconButton(onClick = { vm.resetCurrentTasbih() }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "تصفير", tint = Color.White)
                }
            }
        )

        // Phrase selector chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(DefaultData.tasbihPhrases, key = { it.id }) { item ->
                FilterChip(
                    selected = item.id == selectedId,
                    onClick = { vm.selectTasbihPhrase(item.id, item.defaultTarget) },
                    label = {
                        Text(
                            text = item.text.take(26) + if (item.text.length > 26) "…" else "",
                            maxLines = 1
                        )
                    }
                )
            }
        }

        // Stats strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard("اليوم", ArabicUtils.toArabicDigits(todayTotal), Modifier.weight(1f))
            StatCard("الإجمالي", ArabicUtils.toArabicDigits(lifetime), Modifier.weight(1f))
            StatCard("الدورات", ArabicUtils.toArabicDigits(cycles), Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Active phrase card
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
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = phrase.text,
                    fontFamily = AmiriFont,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 40.sp,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = phrase.virtue,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Main interactive counter orb
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(230.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        pressed = true
                        vm.incrementTasbih()
                        if (vibrationEnabled) {
                            val reachedGoal = target > 0 && (currentCount + 1) % target == 0
                            haptic.performHapticFeedback(
                                if (reachedGoal) HapticFeedbackType.LongPress
                                else HapticFeedbackType.TextHandleMove
                            )
                        }
                        scope.launch {
                            delay(90L)
                            pressed = false
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 14.dp.toPx()
                    drawCircle(
                        color = GoldPrimary.copy(alpha = 0.2f),
                        style = Stroke(width = stroke)
                    )
                    drawArc(
                        color = GoldBright,
                        startAngle = -90f,
                        sweepAngle = if (target > 0) progress * 360f else 360f,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(EmeraldMedium, EmeraldDeep, EmeraldDarker)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = ArabicUtils.toArabicDigits(currentCount),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 54.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                        Text(
                            text = if (target > 0) "الهدف: ${ArabicUtils.toArabicDigits(target)}" else "مفتوح ∞",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldBright
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "اضغط للتسبيح",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                }
            }
        }

        // Target selector row
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("الهدف:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                listOf(33 to "٣٣", 99 to "٩٩", 100 to "١٠٠", 1000 to "١٠٠٠", 0 to "∞").forEach { (value, label) ->
                    FilterChip(
                        selected = target == value,
                        onClick = { vm.setTasbihTarget(value) },
                        label = { Text(label) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}
