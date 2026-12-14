package com.salatipro.presentation.v7

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.salatipro.domain.model.V7VerifiedIslamicContent
import com.salatipro.presentation.components.SalatiCard
import com.salatipro.presentation.components.StatusPill
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayWithProphetScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val todayKey = "prophet_day_${LocalDate.now()}"
    val prefs = remember { context.getSharedPreferences("salati_prophet_day_v7", Context.MODE_PRIVATE) }
    val lessons = V7VerifiedIslamicContent.PROPHETIC_DAY

    var completedIds by remember {
        mutableStateOf(prefs.getStringSet(todayKey, emptySet())?.toSet() ?: emptySet())
    }

    fun toggleDone(id: String) {
        val next = if (completedIds.contains(id)) completedIds - id else completedIds + id
        completedIds = next
        prefs.edit().putStringSet(todayKey, next).apply()
    }

    val progress = if (lessons.isEmpty()) 0f else completedIds.size.toFloat() / lessons.size.toFloat()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("يومك مثل يوم النبي ﷺ", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SalatiCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)) {
                    Text("هدي النبي ﷺ على مدار فترات اليوم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "مرتبط بأوقات الصلوات وفترات اليوم الشرعية (دون اختلاق ساعات زمنية غير ثابتة تاريخياً)، مع أحاديث صحيحة موثقة وتطبيق عملي يومي.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "أنجزت اليوم ${completedIds.size} من ${lessons.size} سنن عملية",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            items(lessons, key = { it.id }) { lesson ->
                val done = completedIds.contains(lesson.id)
                SalatiCard(
                    containerColor = if (done)
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                    else MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            StatusPill(
                                text = lesson.prayerAnchor,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(lesson.periodTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Checkbox(checked = done, onCheckedChange = { toggleDone(lesson.id) })
                    }
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text("«${lesson.hadith.text}»", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "${lesson.hadith.source} • ${lesson.hadith.grading}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(lesson.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("التطبيق اليومي: ${lesson.practicalSunnah}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
