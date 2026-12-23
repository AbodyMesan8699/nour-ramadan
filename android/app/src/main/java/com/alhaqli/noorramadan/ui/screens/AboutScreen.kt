package com.alhaqli.noorramadan.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alhaqli.noorramadan.BuildConfig
import com.alhaqli.noorramadan.data.model.AppThemeMode
import com.alhaqli.noorramadan.ui.components.RamadanTopBar
import com.alhaqli.noorramadan.ui.theme.EmeraldDarker
import com.alhaqli.noorramadan.ui.theme.EmeraldDeep
import com.alhaqli.noorramadan.ui.theme.EmeraldMedium
import com.alhaqli.noorramadan.ui.theme.GoldBright
import com.alhaqli.noorramadan.ui.theme.GoldPrimary
import com.alhaqli.noorramadan.ui.viewmodel.MainViewModel
import com.alhaqli.noorramadan.utils.ArabicUtils

@Composable
fun AboutScreen(
    vm: MainViewModel,
    onBack: () -> Unit
) {
    val appTheme by vm.appTheme.collectAsState()
    val hijriOffset by vm.hijriOffset.collectAsState()
    val morningNotif by vm.adhkarMorningNotif.collectAsState()
    val eveningNotif by vm.adhkarEveningNotif.collectAsState()

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        RamadanTopBar(
            title = "عن التطبيق والمطور",
            subtitle = "الإعدادات وحقوق الملكية",
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Developer Credits Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.verticalGradient(listOf(EmeraldDarker, EmeraldDeep, EmeraldMedium)))
                        .padding(22.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Code,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "تطوير وبرمجة التطبيق",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldBright
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "عبدالرحمن الحقلي",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "صفحة الفيسبوك الرسمية: newalhaqli",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                val webUri = Uri.parse("https://www.facebook.com/newalhaqli")
                                val fbIntent = Intent(Intent.ACTION_VIEW, Uri.parse("fb://facewebmodal/f?href=https://www.facebook.com/newalhaqli"))
                                try {
                                    context.startActivity(fbIntent)
                                } catch (_: Exception) {
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
                                        .onFailure {
                                            Toast.makeText(context, "رابط الصفحة: facebook.com/newalhaqli", Toast.LENGTH_LONG).show()
                                        }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Public, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("زيارة صفحة فيسبوك (newalhaqli)", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString("https://www.facebook.com/newalhaqli"))
                                    Toast.makeText(context, "تم نسخ رابط الصفحة", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("نسخ الرابط", color = Color.White)
                            }
                            OutlinedButton(
                                onClick = {
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "تطبيق نور رمضان الشامل: القرآن الكريم كاملاً (٣٠ جزءاً)، أذكار الصباح والمساء والنوم، المسبحة والاستغفار، أوقات الصلاة والإمساكية، اتجاه القبلة.\nتطوير: عبدالرحمن الحقلي\nفيسبوك: https://www.facebook.com/newalhaqli"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(share, "مشاركة تطبيق نور رمضان"))
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("مشاركة التطبيق", color = Color.White)
                            }
                        }
                    }
                }
            }

            // App Settings Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("إعدادات التطبيق", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("الوضع الليلي (التراويح)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text("مريح للعين أثناء القراءة في الليل", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = appTheme == AppThemeMode.DARK,
                                onCheckedChange = { vm.toggleAppTheme() }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("تذكير أذكار الصباح", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text("بعد صلاة الفجر يومياً", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = morningNotif, onCheckedChange = { vm.toggleMorningAdhkarNotif() })
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("تذكير أذكار المساء", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text("بعد صلاة العصر يومياً", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = eveningNotif, onCheckedChange = { vm.toggleEveningAdhkarNotif() })
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("تعديل التاريخ الهجري", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text("حسب رؤية الهلال المحلية (± يومين)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { vm.adjustHijriOffset(hijriOffset - 1) }) {
                                    Text("−", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = if (hijriOffset > 0) "+${ArabicUtils.toArabicDigits(hijriOffset)}" else ArabicUtils.toArabicDigits(hijriOffset),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(onClick = { vm.adjustHijriOffset(hijriOffset + 1) }) {
                                    Text("+", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // App Summary Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("نور رمضان • الإصدار ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "صدقة جارية وتطبيق إسلامي مجاني يضم القرآن الكريم كاملاً (٣٠ جزءاً بدون إنترنت)، أذكار الصباح والمساء والنوم، صيغ الاستغفار والمسبحة الإلكترونية، أوقات الصلاة والإمساكية، اتجاه القبلة، متابع العبادات وحاسبة الزكاة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "جميع الحقوق محفوظة للمطور عبدالرحمن الحقلي ©\nفيسبوك: newalhaqli",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = GoldPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
