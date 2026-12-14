package com.salatipro.presentation.v7

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salatipro.presentation.components.SalatiCard
import com.salatipro.presentation.components.SalatiHeroCard
import com.salatipro.presentation.components.StatusPill
import com.salatipro.presentation.theme.IslamicGreenPrimary
import kotlin.math.sqrt

/**
 * Feature 1: رفيق الطواف والسعي الذكي
 * Honest sensor-assisted + manual-confirmed 7-round Tawaf & 7-circuit Sa'i companion.
 * Distinguishes clearly between suspected sensor-detected rounds and user-confirmed rounds.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TawafSaiScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("salati_v7_tawaf_sai", Context.MODE_PRIVATE) }

    var mode by remember { mutableStateOf(prefs.getString("mode", "tawaf") ?: "tawaf") } // "tawaf" | "sai"
    var completedRounds by remember { mutableIntStateOf(prefs.getInt("completed_rounds", 0)) }
    var isRunning by remember { mutableStateOf(false) }
    var stepsInCurrentRound by remember { mutableIntStateOf(prefs.getInt("steps_in_round", 0)) }
    var suspectedRoundReady by remember { mutableStateOf(false) }
    var sensorStatusText by remember { mutableStateOf("الوضع اليدوي + مستشعر الخطوات") }

    // Typical step threshold to suggest (NOT auto-confirm) a round completion
    val suggestedStepsPerRound = if (mode == "tawaf") 260 else 520

    fun saveProgress(m: String, r: Int, steps: Int) {
        prefs.edit().putString("mode", m).putInt("completed_rounds", r).putInt("steps_in_round", steps).apply()
    }

    // Listen to Step Detector (or Accelerometer peak fallback) only while session is active
    DisposableEffect(isRunning, mode) {
        if (!isRunning) return@DisposableEffect onDispose {}
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val stepSensor = sm.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        val accelSensor = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var lastPeakMs = 0L

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_STEP_DETECTOR -> {
                        stepsInCurrentRound++
                        if (stepsInCurrentRound >= suggestedStepsPerRound) {
                            suspectedRoundReady = true
                        }
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        val mag = sqrt(
                            event.values[0] * event.values[0] +
                                event.values[1] * event.values[1] +
                                event.values[2] * event.values[2]
                        )
                        val now = System.currentTimeMillis()
                        if (mag > 12.6f && now - lastPeakMs > 420L) {
                            lastPeakMs = now
                            stepsInCurrentRound++
                            if (stepsInCurrentRound >= suggestedStepsPerRound) {
                                suspectedRoundReady = true
                            }
                        }
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (stepSensor != null) {
            sensorStatusText = "مستشعر الخطوات نشط (دقة تقديرية — التأكيد اليدوي متاح دائماً)"
            sm.registerListener(listener, stepSensor, SensorManager.SENSOR_DELAY_NORMAL)
        } else if (accelSensor != null) {
            sensorStatusText = "مستشعر الحركة نشط (ثقة متوسطة — يُفضّل التأكيد اليدوي)"
            sm.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            sensorStatusText = "وضع التتبع اليدوي الدقيق (لا يوجد مستشعر خطوات)"
        }

        onDispose { sm.unregisterListener(listener) }
    }

    val remaining = (7 - completedRounds).coerceAtLeast(0)
    val currentRound = (completedRounds + 1).coerceAtMost(7)
    val remainingArabic = when {
        completedRounds >= 7 -> if (mode == "tawaf") "أتممت الطواف السبعة أشواط بحمد الله" else "أتممت السعي السبعة أشواط بحمد الله"
        remaining == 1 -> if (mode == "tawaf") "باقي لك شوط واحد وتكمل الطواف" else "باقي لك شوط واحد وتكمل السعي"
        remaining == 2 -> if (mode == "tawaf") "باقي لك شوطين وتكمل الطواف" else "باقي لك شوطين وتكمل السعي"
        else -> if (mode == "tawaf") "باقي لك $remaining أشواط وتكمل الطواف" else "باقي لك $remaining أشواط وتكمل السعي"
    }

    val saiDirection = if (currentRound % 2 == 1) "من الصفا إلى المروة ⟵" else "من المروة إلى الصفا ⟶"
    val confidenceLabel = when {
        !isRunning -> "متوقف مؤقتاً"
        suspectedRoundReady -> "شوط مُقترَح — يرجى التأكيد"
        stepsInCurrentRound > 20 -> "رصد حركة نشط ($stepsInCurrentRound خطوة)"
        else -> "تتبع يدوي موثوق"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("رفيق الطواف والسعي الذكي", fontWeight = FontWeight.ExtraBold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "رجوع") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Mode Switcher: Tawaf vs Sa'i
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = mode == "tawaf",
                    onClick = {
                        mode = "tawaf"
                        completedRounds = 0
                        stepsInCurrentRound = 0
                        suspectedRoundReady = false
                        isRunning = false
                        saveProgress(mode, 0, 0)
                    },
                    modifier = Modifier.weight(1f),
                    label = { Text("الطواف (7 أشواط)", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
                )
                FilterChip(
                    selected = mode == "sai",
                    onClick = {
                        mode = "sai"
                        completedRounds = 0
                        stepsInCurrentRound = 0
                        suspectedRoundReady = false
                        isRunning = false
                        saveProgress(mode, 0, 0)
                    },
                    modifier = Modifier.weight(1f),
                    label = { Text("السعي (الصفا والمروة)", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
                )
            }

            // 3D Hero Status Card
            SalatiHeroCard {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    StatusPill(
                        text = confidenceLabel,
                        containerColor = Color.White.copy(alpha = 0.18f),
                        contentColor = Color.White,
                        icon = Icons.Rounded.DirectionsWalk
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (completedRounds >= 7) "7 / 7" else "الشوط $currentRound من 7",
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(remainingArabic, color = Color(0xFFD1F5E5), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    if (mode == "sai" && completedRounds < 7) {
                        Spacer(Modifier.height(6.dp))
                        Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.2f)) {
                            Text(saiDirection, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp))
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    // 7 Round Dots Indicator
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (i in 1..7) {
                            val done = i <= completedRounds
                            Surface(
                                shape = CircleShape,
                                color = if (done) Color.White else Color.White.copy(alpha = 0.22f),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        "$i",
                                        color = if (done) IslamicGreenPrimary else Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Suspected Round Manual Confirmation Banner (never auto-claims without confirmation)
            if (suspectedRoundReady && completedRounds < 7) {
                SalatiCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                    Text("تم رصد مسافة شوط مُحتمل ($stepsInCurrentRound خطوة)", fontWeight = FontWeight.Bold)
                    Text("نظراً لأن إشارة GPS والمستشعرات داخل الحرم تقديرية، يرجى تأكيد إتمام الشوط يدوياً عند وصولك للعلامة:", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            completedRounds = (completedRounds + 1).coerceAtMost(7)
                            stepsInCurrentRound = 0
                            suspectedRoundReady = false
                            saveProgress(mode, completedRounds, 0)
                        }) { Text("تأكيد إتمام الشوط") }
                        OutlinedButton(onClick = { suspectedRoundReady = false }) { Text("ليس بعد") }
                    }
                }
            }

            // Primary Controls: Start/Pause + Manual Confirm + Correction
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { isRunning = !isRunning },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (isRunning) "إيقاف مؤقت" else "بدء / متابعة", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        if (completedRounds < 7) {
                            completedRounds++
                            stepsInCurrentRound = 0
                            suspectedRoundReady = false
                            saveProgress(mode, completedRounds, 0)
                        }
                    },
                    enabled = completedRounds < 7,
                    modifier = Modifier.weight(1.1f).height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGreenPrimary)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("تأكيد شوط (+1)", fontWeight = FontWeight.Bold)
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        if (completedRounds > 0) {
                            completedRounds--
                            saveProgress(mode, completedRounds, stepsInCurrentRound)
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("تصحيح (-1)") }
                OutlinedButton(
                    onClick = {
                        completedRounds = 0
                        stepsInCurrentRound = 0
                        suspectedRoundReady = false
                        isRunning = false
                        saveProgress(mode, 0, 0)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("بدء جلسة جديدة") }
            }

            // Verified Guidance & Authentic General Duas (Scholarly Accuracy Note)
            SalatiCard {
                Text("أدعية وأذكار مأثورة (اختيارية)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Text(
                    "تنبيه شرعي: لم يثبت عن النبي ﷺ دعاء خاص واجب لكل شوط من أشواط الطواف أو السعي، بل يدعو المسلم بما شاء من خيري الدنيا والآخرة والأذكار الصحيحة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text("• بين الركن اليماني والحجر الأسود: «رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ» (سنن أبي داود 1892).", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text("• في السعي: «إِنَّ الصَّفَا وَالْمَرْوَةَ مِن شَعَائِرِ اللَّهِ» عند بداية الصفا، والإكثار من التهليل والتكبير والدعاء (صحيح مسلم 1218).", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                Text(sensorStatusText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
