package com.salatipro.presentation.v7

import android.content.Context
import android.content.Intent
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
import com.salatipro.domain.model.CharityDeedEntry
import com.salatipro.domain.model.V7VerifiedIslamicContent
import com.salatipro.presentation.MainViewModel
import com.salatipro.presentation.components.SalatiCard
import com.salatipro.presentation.components.SalatiPrimaryButton
import com.salatipro.presentation.components.StatusPill
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun V7ExtrasScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("salati_v7_extras", Context.MODE_PRIVATE) }
    val json = remember { Json { ignoreUnknownKeys = true } }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("المسابقة", "حقيبة الحج", "سجل الصدقة", "تقرير العبادة")

    // Quiz state
    val questions = V7VerifiedIslamicContent.QUIZ_QUESTIONS
    var quizIndex by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<Int?>(null) }
    var quizScore by remember { mutableIntStateOf(0) }

    // Checklist state
    var checkedHajj by remember {
        mutableStateOf(prefs.getStringSet("hajj_checked", emptySet())?.toSet() ?: emptySet())
    }

    // Charity state
    var deeds by remember {
        mutableStateOf(
            runCatching {
                val raw = prefs.getString("charity_json", null)
                if (raw.isNullOrBlank()) emptyList() else json.decodeFromString<List<CharityDeedEntry>>(raw)
            }.getOrDefault(emptyList())
        )
    }
    var newDeedTitle by remember { mutableStateOf("") }
    var newDeedCategory by remember { mutableStateOf("صدقة") }

    val prayerLogs by viewModel.recentPrayerLogs.collectAsState()
    val fastingLogs by viewModel.fastingLogs.collectAsState()
    val tasbihCounters by viewModel.tasbihCounters.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("أدوات صلاتي الإضافية", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { i, title ->
                    Tab(
                        selected = selectedTab == i,
                        onClick = { selectedTab = i },
                        text = { Text(title, maxLines = 1) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        val q = questions[quizIndex]
                        item {
                            SalatiCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("سؤال ${quizIndex + 1} من ${questions.size}", fontWeight = FontWeight.Bold)
                                    StatusPill(
                                        text = "النتيجة: $quizScore / ${questions.size}",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(q.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(10.dp))
                                q.options.forEachIndexed { idx, opt ->
                                    val isChosen = selectedAnswer == idx
                                    val isCorrect = idx == q.correctIndex
                                    val container = when {
                                        selectedAnswer == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        isCorrect -> MaterialTheme.colorScheme.primaryContainer
                                        isChosen -> MaterialTheme.colorScheme.errorContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = container,
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        onClick = {
                                            if (selectedAnswer == null) {
                                                selectedAnswer = idx
                                                if (idx == q.correctIndex) quizScore += 1
                                            }
                                        }
                                    ) {
                                        Text(opt, modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Medium)
                                    }
                                }
                                if (selectedAnswer != null) {
                                    Spacer(Modifier.height(8.dp))
                                    Text("المصدر: ${q.reference}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.height(8.dp))
                                    SalatiPrimaryButton(
                                        text = if (quizIndex < questions.lastIndex) "السؤال التالي" else "إعادة المسابقة",
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = {
                                            if (quizIndex < questions.lastIndex) {
                                                quizIndex += 1
                                                selectedAnswer = null
                                            } else {
                                                quizIndex = 0
                                                quizScore = 0
                                                selectedAnswer = null
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        item {
                            SalatiCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                                Text("قائمة تجهيز الحج والعمرة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "تم تجهيز ${checkedHajj.size} من ${V7VerifiedIslamicContent.HAJJ_CHECKLIST_ITEMS.size} عناصر",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        items(V7VerifiedIslamicContent.HAJJ_CHECKLIST_ITEMS) { itemLabel ->
                            val isChecked = checkedHajj.contains(itemLabel)
                            SalatiCard(onClick = {
                                val next = if (isChecked) checkedHajj - itemLabel else checkedHajj + itemLabel
                                checkedHajj = next
                                prefs.edit().putStringSet("hajj_checked", next).apply()
                            }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = isChecked, onCheckedChange = {
                                        val next = if (isChecked) checkedHajj - itemLabel else checkedHajj + itemLabel
                                        checkedHajj = next
                                        prefs.edit().putStringSet("hajj_checked", next).apply()
                                    })
                                    Spacer(Modifier.width(8.dp))
                                    Text(itemLabel, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }

                    2 -> {
                        item {
                            SalatiCard {
                                Text("تسجيل صدقة أو عمل صالح (محلي خاص)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = newDeedTitle,
                                    onValueChange = { newDeedTitle = it },
                                    label = { Text("مثال: إفطار صائم / إماطة أذى / صدقة جارية") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("صدقة", "بر والدين", "إحسان", "تطوع").forEach { cat ->
                                        FilterChip(
                                            selected = newDeedCategory == cat,
                                            onClick = { newDeedCategory = cat },
                                            label = { Text(cat) }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                SalatiPrimaryButton(
                                    text = "إضافة للسجل",
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        if (newDeedTitle.isNotBlank()) {
                                            val updated = listOf(
                                                CharityDeedEntry(
                                                    id = UUID.randomUUID().toString(),
                                                    title = newDeedTitle.trim(),
                                                    category = newDeedCategory,
                                                    dateIso = LocalDate.now().toString()
                                                )
                                            ) + deeds
                                            deeds = updated
                                            prefs.edit().putString("charity_json", json.encodeToString(updated)).apply()
                                            newDeedTitle = ""
                                        }
                                    }
                                )
                            }
                        }
                        items(deeds, key = { it.id }) { deed ->
                            SalatiCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(deed.title, fontWeight = FontWeight.Bold)
                                        Text("${deed.category} • ${deed.dateIso}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = {
                                        val updated = deeds.filterNot { it.id == deed.id }
                                        deeds = updated
                                        prefs.edit().putString("charity_json", json.encodeToString(updated)).apply()
                                    }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف")
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        val loggedPrayers = prayerLogs.sumOf { p ->
                            listOf(p.fajr, p.dhuhr, p.asr, p.maghrib, p.isha).count { it }
                        }
                        val fastedDays = fastingLogs.count { it.fasted }
                        val totalTasbih = tasbihCounters.sumOf { it.totalAllTime }
                        item {
                            SalatiCard {
                                Text("ملخص تقرير العبادة الشهري", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(10.dp))
                                Text("• الصلوات المسجلة مؤخراً: $loggedPrayers صلاة")
                                Text("• أيام الصيام المسجلة: $fastedDays يوم")
                                Text("• إجمالي التسبيح: $totalTasbih تسبيحة")
                                Text("• أعمال الخير والصدقات: ${deeds.size} عمل")
                                Spacer(Modifier.height(12.dp))
                                SalatiPrimaryButton(
                                    text = "تصدير ومشاركة التقرير",
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        val report = """
                                            تقرير العبادة الشخصي — تطبيق صلاتي
                                            التاريخ: ${LocalDate.now()}
                                            - الصلوات المسجلة: $loggedPrayers
                                            - أيام الصيام: $fastedDays
                                            - إجمالي التسبيح: $totalTasbih
                                            - الصدقات والأعمال الصالحة: ${deeds.size}
                                        """.trimIndent()
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, report)
                                        }
                                        context.startActivity(Intent.createChooser(share, "تصدير تقرير العبادة"))
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
