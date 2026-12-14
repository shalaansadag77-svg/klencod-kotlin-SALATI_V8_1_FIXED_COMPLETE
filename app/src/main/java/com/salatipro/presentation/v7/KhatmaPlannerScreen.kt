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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.salatipro.domain.model.KhatmaGoal
import com.salatipro.domain.model.QuranStructure
import com.salatipro.presentation.components.SalatiCard
import com.salatipro.presentation.components.SalatiHeroCard
import com.salatipro.presentation.components.StatusPill
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Feature 2: ختمة على مزاجك (Personalized Quran Khatma Planner)
 * Uses exact verified Quran structure (114 Surahs, 6,236 Ayahs, 604 Madani pages).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KhatmaPlannerScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("salati_v7_khatma", Context.MODE_PRIVATE) }
    val json = remember { Json { ignoreUnknownKeys = true; encodeDefaults = true } }

    var goals by remember {
        val raw = prefs.getString("goals_json", null)
        val loaded = raw?.let { runCatching { json.decodeFromString<List<KhatmaGoal>>(it) }.getOrNull() }
            ?: listOf(
                KhatmaGoal(
                    id = "default_khatma",
                    title = "ختمة التلاوة الشهرية",
                    targetDays = 30,
                    restDaysPerWeek = 0,
                    workScheduleNote = "أعمل من 8 صباحاً إلى 5 مساءً وأفضل القراءة قبل النوم",
                    preferredSlot = "قبل النوم",
                    sessionsPerDay = 2,
                    completedAyahs = 0
                )
            )
        mutableStateOf(loaded)
    }
    var showCreateDialog by remember { mutableStateOf(false) }

    fun persist(updated: List<KhatmaGoal>) {
        goals = updated
        prefs.edit().putString("goals_json", json.encodeToString(updated)).apply()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ختمة على مزاجك", fontWeight = FontWeight.ExtraBold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "رجوع") } },
                actions = {
                    IconButton(onClick = { showCreateDialog = true }) {
                        Icon(Icons.Rounded.AddCircleOutline, contentDescription = "ختمة جديدة")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SalatiHeroCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("مخطط الختمة الذكي", color = Color(0xFFC5F2DF), style = MaterialTheme.typography.labelLarge)
                        Text("خطتك وفق المصحف الشريف", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                        Text(
                            "الحسابات مبنية بدقة على ${QuranStructure.TOTAL_SURAHS} سورة • ${QuranStructure.TOTAL_AYAHS} آية • ${QuranStructure.TOTAL_PAGES} صفحة.",
                            color = Color.White.copy(alpha = 0.88f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            items(goals, key = { it.id }) { goal ->
                val plan = QuranStructure.computePlan(
                    totalDays = goal.targetDays,
                    restDaysPerWeek = goal.restDaysPerWeek,
                    completedAyahs = goal.completedAyahs,
                    sessionsPerDay = goal.sessionsPerDay
                )
                val progress = (goal.completedAyahs.toFloat() / QuranStructure.TOTAL_AYAHS.toFloat()).coerceIn(0f, 1f)

                SalatiCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(goal.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                            Text("${goal.preferredSlot} • ${goal.workScheduleNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill("${(progress * 100).toInt()}%", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
                    }

                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))

                    Text(
                        "الورد اليومي المقترح: ${plan.ayahsPerDay} آية (≈ ${String.format("%.1f", plan.pagesPerDay)} صفحة • ~${plan.estimatedMinutesPerDay} دقيقة)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "التقسيم: ${plan.sessionsPerDay} جلسات × ${plan.ayahsPerSession} آية • المتبقي: ${plan.remainingAyahs} آية (${plan.activeDays} يوم قراءة فعلي)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val next = (goal.completedAyahs + plan.ayahsPerSession.coerceAtLeast(10))
                                    .coerceAtMost(QuranStructure.TOTAL_AYAHS)
                                persist(goals.map { if (it.id == goal.id) it.copy(completedAyahs = next) else it })
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("أنهيت جلسة اليوم") }

                        // Compassionate catch-up reschedule if user missed a day (no shaming!)
                        OutlinedButton(
                            onClick = {
                                persist(goals.map {
                                    if (it.id == goal.id) it.copy(
                                        targetDays = it.targetDays + 1,
                                        missedDaysCount = it.missedDaysCount + 1
                                    ) else it
                                })
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("تمديد يوم بلطف") }
                    }

                    if (goal.missedDaysCount > 0) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "تم إعادة توزيع المتبقي بهدوء دون ضغط — الاستمرارية الهادئة أحب الأعمال إلى الله.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("ختمة مخصصة جديدة") }
        var daysStr by remember { mutableStateOf("45") }
        var restDays by remember { mutableIntStateOf(1) }
        var scheduleNote by remember { mutableStateOf("أعمل من 8 صباحاً إلى 5 مساءً وأفضل القراءة قبل النوم") }
        var slot by remember { mutableStateOf("قبل النوم") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("إنشاء خطة ختمة جديدة", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("اسم الختمة") }, singleLine = true)
                    OutlinedTextField(value = daysStr, onValueChange = { daysStr = it }, label = { Text("عدد الأيام المستهدف (مثلاً 30 أو 60)") }, singleLine = true)
                    OutlinedTextField(value = scheduleNote, onValueChange = { scheduleNote = it }, label = { Text("جدول عملك أو دراستك") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("بعد الفجر", "بعد العصر", "قبل النوم").forEach { s ->
                            FilterChip(selected = slot == s, onClick = { slot = s }, label = { Text(s) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("أيام الراحة أسبوعياً: $restDays")
                        OutlinedButton(onClick = { restDays = (restDays + 1) % 4 }) { Text("تغيير") }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val d = daysStr.toIntOrNull()?.coerceIn(7, 365) ?: 30
                    val newGoal = KhatmaGoal(
                        id = "khatma_${System.currentTimeMillis()}",
                        title = title.trim().ifBlank { "ختمة جديدة" },
                        targetDays = d,
                        restDaysPerWeek = restDays,
                        workScheduleNote = scheduleNote.trim(),
                        preferredSlot = slot,
                        sessionsPerDay = 2
                    )
                    persist(goals + newGoal)
                    showCreateDialog = false
                }) { Text("إنشاء الخطة") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("إلغاء") } }
        )
    }
}
