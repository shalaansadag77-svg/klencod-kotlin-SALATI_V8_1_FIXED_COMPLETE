package com.salatipro.presentation.v7

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salatipro.domain.model.V7VerifiedIslamicContent
import com.salatipro.presentation.components.SalatiCard
import com.salatipro.presentation.components.SalatiHeroCard
import com.salatipro.presentation.theme.IslamicGreenPrimary

/**
 * Feature 3: مصحف المشاعر (Quran of Emotions)
 * Displays 3 verified Quranic verses, 1 authentic Hadith with source & grading,
 * an appropriate Dua, and a respectful explanation for each selected emotional state.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranEmotionsScreen(onBack: () -> Unit) {
    val emotions = V7VerifiedIslamicContent.EMOTIONS
    var selectedId by remember { mutableStateOf(emotions.first().id) }
    val active = emotions.first { it.id == selectedId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("مصحف المشاعر", fontWeight = FontWeight.ExtraBold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "رجوع") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SalatiHeroCard {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("اختر ما تشعر به الآن", color = Color(0xFFC5F2DF), style = MaterialTheme.typography.labelLarge)
                        Text("آيات بيّنات وأحاديث صحيحة لقلبك", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(emotions, key = { it.id }) { em ->
                        val isSel = em.id == selectedId
                        Surface(
                            onClick = { selectedId = em.id },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSel) IslamicGreenPrimary else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = em.labelArabic,
                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            // 3 Verified Quranic Verses
            item {
                Text("ثلاث آيات قرآنية موثّقة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            }
            items(active.verses) { v ->
                SalatiCard {
                    Text(
                        text = "﴿ ${v.text} ﴾",
                        fontSize = 20.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "سورة ${v.surahArabic} — آية ${v.ayahNumber}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // 1 Authentic Hadith with Source & Grading
            item {
                SalatiCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)) {
                    Text("حديث نبوي موثّق", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("«${active.hadith.text}»", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(6.dp))
                    Text("المصدر: ${active.hadith.source} • الدرجة: ${active.hadith.grading}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Appropriate Dua + Brief Explanation
            item {
                SalatiCard {
                    Text("دعاء مناسب", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(active.dua, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(10.dp))
                    Text("تأمل وإيضاح", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(active.explanation, style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Compassionate Mental-Health & Religious Accuracy Note
            item {
                Text(
                    "ملاحظة: هذه الآيات والأحاديث للتأمل والطمأنينة الروحية ولا تُغني عن استشارة المختصين في الدعم النفسي أو الطبي عند الحاجة.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
