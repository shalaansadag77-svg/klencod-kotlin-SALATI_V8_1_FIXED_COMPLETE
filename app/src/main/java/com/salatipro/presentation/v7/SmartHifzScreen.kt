package com.salatipro.presentation.v7

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.salatipro.domain.model.Ayah
import com.salatipro.presentation.MainViewModel
import com.salatipro.presentation.components.SalatiCard
import com.salatipro.presentation.components.SalatiPrimaryButton
import com.salatipro.presentation.components.StatusPill
import java.text.Normalizer

data class RecitationComparisonResult(
    val matchPercent: Int,
    val matchedWords: List<String>,
    val missingWords: List<String>,
    val extraOrSubstituted: List<String>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartHifzScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val surahs by viewModel.surahs.collectAsState()
    var selectedSurahNumber by remember { mutableIntStateOf(1) }
    var ayahs by remember { mutableStateOf<List<Ayah>>(emptyList()) }
    var currentAyahIndex by remember { mutableIntStateOf(0) }
    var hideVerseMode by remember { mutableStateOf(true) }
    var firstWordHintMode by remember { mutableStateOf(false) }
    var recitedInput by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var speechStatus by remember { mutableStateOf<String?>(null) }
    var dailyGoalAyahs by remember { mutableIntStateOf(5) }
    var reviewedToday by remember { mutableIntStateOf(0) }
    var comparison by remember { mutableStateOf<RecitationComparisonResult?>(null) }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) SpeechRecognizer.createSpeechRecognizer(context) else null
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { speechRecognizer?.destroy() }
        }
    }

    LaunchedEffect(selectedSurahNumber) {
        val loaded = viewModel.loadSurahAyahs(selectedSurahNumber)
        ayahs = loaded.getOrDefault(emptyList())
        currentAyahIndex = 0
        recitedInput = ""
        comparison = null
    }

    fun startSpeechListening() {
        val recognizer = speechRecognizer
        if (recognizer == null) {
            speechStatus = "التعرّف الصوتي غير متاح على هذا الجهاز — يمكنك الكتابة أو التسميع اليدوي أدناه."
            return
        }
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
                speechStatus = "جاري الاستماع... اقرأ الآية بوضوح"
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) {
                isListening = false
                speechStatus = "تعذر التقاط الصوت (رمز $error). يمكنك المحاولة مرة أخرى أو استخدام الإدخال اليدوي."
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (spoken.isNotBlank()) {
                    recitedInput = spoken
                    speechStatus = "تم التقاط التلاوة بنجاح — اضغط «تحقق من التسميع»."
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (partial.isNotBlank()) recitedInput = partial
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        runCatching { recognizer.startListening(intent) }.onFailure {
            isListening = false
            speechStatus = "تعذر تشغيل الميكروفون. استخدم الإدخال اليدوي أدناه."
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startSpeechListening()
        else speechStatus = "يلزم إذن الميكروفون للتسميع الصوتي، ويمكنك التسميع كتابياً دون إذن."
    }

    val currentAyah = ayahs.getOrNull(currentAyahIndex)
    val currentSurahName = surahs.firstOrNull { it.number == selectedSurahNumber }?.arabicName ?: "الفاتحة"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("صديقي الحافظ", fontWeight = FontWeight.Bold) },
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
                SalatiCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "تنبيه علمي صادق: يقارن «صديقي الحافظ» كلمات تلاوتك نصياً مع النص القرآني الموثق لاكتشاف النسيان أو الاستبدال، ولا يقيّم أحكام التجويد أو المخارج الصوتية (التي تحتاج لمعلم متقن).",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            item {
                SalatiCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("السورة: $currentSurahName", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        StatusPill(
                            text = "الهدف اليومي: $reviewedToday / $dailyGoalAyahs آيات",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1 to "الفاتحة", 112 to "الإخلاص", 113 to "الفلق", 114 to "الناس", 103 to "العصر").forEach { (num, name) ->
                            FilterChip(
                                selected = selectedSurahNumber == num,
                                onClick = { selectedSurahNumber = num },
                                label = { Text(name) }
                            )
                        }
                    }
                }
            }

            if (currentAyah != null) {
                item {
                    SalatiCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "آية ${currentAyah.ayahNumber} من ${ayahs.size}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = hideVerseMode,
                                    onClick = { hideVerseMode = !hideVerseMode },
                                    label = { Text(if (hideVerseMode) "إخفاء الآية" else "إظهار الآية") }
                                )
                                FilterChip(
                                    selected = firstWordHintMode,
                                    onClick = { firstWordHintMode = !firstWordHintMode },
                                    label = { Text("تلميح أول كلمة") }
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val words = currentAyah.text.trim().split(Regex("\\s+"))
                            val displayText = when {
                                !hideVerseMode -> currentAyah.text
                                firstWordHintMode && words.isNotEmpty() -> "${words.first()}  ••••••  (أكمل التسميع)"
                                else -> "الآية مخفية لاختبار الحفظ — اقرأ من حفظك"
                            }
                            Text(
                                text = displayText,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (isListening) {
                                        runCatching { speechRecognizer?.stopListening() }
                                        isListening = false
                                    } else {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context, Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) startSpeechListening()
                                        else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(if (isListening) "إيقاف" else "تسميع بالميكروفون")
                            }
                            OutlinedButton(
                                onClick = {
                                    comparison = compareArabicRecitation(currentAyah.text, recitedInput)
                                    if ((comparison?.matchPercent ?: 0) >= 85) {
                                        reviewedToday += 1
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.FactCheck, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("تحقق من التسميع")
                            }
                        }
                        speechStatus?.let {
                            Spacer(Modifier.height(6.dp))
                            Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = recitedInput,
                            onValueChange = { recitedInput = it },
                            label = { Text("نص التسميع (يمتلئ تلقائياً بالصوت أو يدوياً)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(
                                onClick = {
                                    currentAyahIndex = (currentAyahIndex - 1).coerceAtLeast(0)
                                    recitedInput = ""
                                    comparison = null
                                },
                                enabled = currentAyahIndex > 0
                            ) { Text("الآية السابقة") }
                            SalatiPrimaryButton(
                                text = "الآية التالية",
                                onClick = {
                                    if (currentAyahIndex < ayahs.lastIndex) {
                                        currentAyahIndex += 1
                                        recitedInput = ""
                                        comparison = null
                                    }
                                }
                            )
                        }
                    }
                }
            }

            comparison?.let { res ->
                item {
                    SalatiCard(
                        containerColor = if (res.matchPercent >= 85)
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                    ) {
                        Text(
                            "نتيجة المطابقة النصية: ${res.matchPercent}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        if (res.missingWords.isEmpty() && res.extraOrSubstituted.isEmpty()) {
                            Text("أحسنت! تطابق تام مع النص القرآني الموثق.", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        } else {
                            if (res.missingWords.isNotEmpty()) {
                                Text(
                                    "كلمات منسية أو غير مطابقة: ${res.missingWords.joinToString(" ، ")}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            if (res.extraOrSubstituted.isNotEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "كلمات زائدة أو مستبدلة: ${res.extraOrSubstituted.joinToString(" ، ")}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun normalizeArabicForHifz(input: String): List<String> {
    val stripped = Normalizer.normalize(input, Normalizer.Form.NFKD)
        .replace(Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]"), "")
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace('ٱ', 'ا')
        .replace('ى', 'ي')
        .replace('ة', 'ه')
        .replace(Regex("[^\\u0621-\\u064A\\s]"), " ")
        .trim()
    if (stripped.isBlank()) return emptyList()
    return stripped.split(Regex("\\s+")).filter { it.isNotBlank() }
}

fun compareArabicRecitation(expectedAyah: String, recitedText: String): RecitationComparisonResult {
    val expected = normalizeArabicForHifz(expectedAyah)
    val recited = normalizeArabicForHifz(recitedText)
    if (expected.isEmpty()) {
        return RecitationComparisonResult(0, emptyList(), emptyList(), recited)
    }
    val recitedBag = recited.toMutableList()
    val matched = mutableListOf<String>()
    val missing = mutableListOf<String>()
    for (w in expected) {
        val idx = recitedBag.indexOf(w)
        if (idx >= 0) {
            matched.add(w)
            recitedBag.removeAt(idx)
        } else {
            missing.add(w)
        }
    }
    val percent = ((matched.size.toDouble() / expected.size.toDouble()) * 100.0).toInt().coerceIn(0, 100)
    return RecitationComparisonResult(
        matchPercent = percent,
        matchedWords = matched,
        missingWords = missing,
        extraOrSubstituted = recitedBag
    )
}
