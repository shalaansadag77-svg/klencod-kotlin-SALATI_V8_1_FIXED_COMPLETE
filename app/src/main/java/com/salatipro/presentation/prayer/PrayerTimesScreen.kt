package com.salatipro.presentation.prayer

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.salatipro.core.audio.AdhanForegroundService
import com.salatipro.core.util.DateTimeUtils
import com.salatipro.domain.model.AlertMode
import com.salatipro.domain.model.CalculationMethod
import com.salatipro.domain.model.PrayerType
import com.salatipro.presentation.MainViewModel
import com.salatipro.presentation.adhan.AdhanActivity
import com.salatipro.presentation.components.SalatiCard
import com.salatipro.presentation.components.SalatiPrimaryButton
import com.salatipro.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val home by viewModel.homeState.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val allSounds by viewModel.allSounds.collectAsState()
    val todayTimes = home.todayTimes
    val nextPrayer = home.nextPrayer

    var methodExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("مواقيت الصلاة", fontWeight = FontWeight.Black)
                        Text(
                            "${settings.selectedCity.arabicName} • ${home.hijriDate.formattedArabic()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigate("settings") }) {
                        Icon(Icons.Rounded.Settings, contentDescription = "الإعدادات")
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
            // Next Prayer Hero matching HTML scr-prayer
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(IslamicGreenDeep, IslamicGreenPrimary, IslamicGreenBright)
                            )
                        )
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("الصلاة القادمة", color = Color(0xFFDFF2E6), style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${nextPrayer?.prayerType?.arabicName ?: "—"} • ${nextPrayer?.let { DateTimeUtils.formatTime(it.targetTime) } ?: "--:--"}",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "المتبقي: ${nextPrayer?.let { DateTimeUtils.formatCountdown(it.remainingMillis) } ?: "--:--:--"}",
                            color = IslamicGreenMint,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Full Prayer Rows
            item {
                val rows = listOf(
                    PrayerType.FAJR to todayTimes?.fajr,
                    PrayerType.SUNRISE to todayTimes?.sunrise,
                    PrayerType.DHUHR to todayTimes?.dhuhr,
                    PrayerType.ASR to todayTimes?.asr,
                    PrayerType.MAGHRIB to todayTimes?.maghrib,
                    PrayerType.ISHA to todayTimes?.isha
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { (prayer, zdt) ->
                        val isActive = nextPrayer?.prayerType == prayer
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isActive) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surface
                                )
                                .border(
                                    width = if (isActive) 2.dp else 1.dp,
                                    color = if (isActive) IslamicGreenBright else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isActive) Icons.Rounded.NotificationsActive else Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = if (isActive) IslamicGreenBright else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(prayer.arabicName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = (zdt?.let { DateTimeUtils.formatTime(it) } ?: "--:--") + if (isActive) " • القادمة" else "",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isActive) IslamicGreenDeep else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Adhan Settings Switches matching HTML scr-prayer
            item {
                Text("إعدادات الأذان", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                SalatiCard {
                    val alertsEnabled = settings.prayerAlerts.values.any { it.mode != AlertMode.OFF }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("تنبيه الأذان للصلوات الخمس", fontWeight = FontWeight.SemiBold)
                        Switch(
                            checked = alertsEnabled,
                            onCheckedChange = { enable ->
                                viewModel.updateSettings { s ->
                                    s.copy(prayerAlerts = s.prayerAlerts.mapValues { (_, cfg) -> cfg.copy(mode = if (enable) AlertMode.FULL_ADHAN else AlertMode.OFF) })
                                }
                            }
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("تفعيل فيديو المؤذن عند الأذان", fontWeight = FontWeight.SemiBold)
                        Switch(
                            checked = settings.adhanVideoEnabled,
                            onCheckedChange = { v -> viewModel.updateSettings { it.copy(adhanVideoEnabled = v) } }
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    val preReminderOn = settings.prayerAlerts.values.any { it.preAdhanEnabled && it.preAdhanMinutes >= 10 }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("تذكير قبل الأذان بـ 10 دقائق", fontWeight = FontWeight.SemiBold)
                        Switch(
                            checked = preReminderOn,
                            onCheckedChange = { enable ->
                                viewModel.updateSettings { s ->
                                    s.copy(prayerAlerts = s.prayerAlerts.mapValues { (_, cfg) ->
                                        cfg.copy(preAdhanEnabled = enable, preAdhanMinutes = if (enable) 10 else 0)
                                    })
                                }
                            }
                        )
                    }
                }
            }

            // Calculation Method Selector
            item {
                SalatiCard {
                    Text("طريقة الحساب الفلكي", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Box {
                        OutlinedButton(
                            onClick = { methodExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(settings.calculationMethod.arabicName, modifier = Modifier.weight(1f))
                            Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(expanded = methodExpanded, onDismissRequest = { methodExpanded = false }) {
                            CalculationMethod.entries.forEach { method ->
                                DropdownMenuItem(
                                    text = { Text(method.arabicName) },
                                    onClick = {
                                        viewModel.updateSettings { it.copy(calculationMethod = method) }
                                        methodExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val currentSound = allSounds.firstOrNull { it.id == settings.prayerAlerts[PrayerType.DHUHR]?.soundId }
                    Text(
                        "صوت المؤذن الحالي: ${currentSound?.arabicName ?: "الأذان الافتراضي"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { onNavigate("adhan_manager") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("إدارة أصوات المؤذنين")
                    }
                }
            }

            // Action Buttons matching HTML scr-prayer
            item {
                SalatiPrimaryButton(
                    text = "فتح شاشة فيديو الأذان",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val intent = Intent(context, AdhanActivity::class.java).apply {
                            putExtra(AdhanForegroundService.EXTRA_PRAYER_NAME, nextPrayer?.prayerType?.arabicName ?: "العصر")
                            putExtra(AdhanForegroundService.EXTRA_PRAYER_TIME, nextPrayer?.let { DateTimeUtils.formatTime(it.targetTime) } ?: "")
                            putExtra(AdhanForegroundService.EXTRA_CITY_NAME, settings.selectedCity.arabicName)
                        }
                        context.startActivity(intent)
                    }
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { onNavigate("calendar") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("التقويم الهجري والشهري")
                }
            }
        }
    }
}
