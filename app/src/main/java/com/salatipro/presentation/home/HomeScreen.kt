package com.salatipro.presentation.home

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salatipro.core.util.DateTimeUtils
import com.salatipro.domain.model.AlertMode
import com.salatipro.domain.model.AppThemeMode
import com.salatipro.domain.model.PrayerAlertConfig
import com.salatipro.domain.model.PrayerType
import com.salatipro.domain.model.V8VerifiedContent
import java.time.LocalDate
import com.salatipro.presentation.MainViewModel
import com.salatipro.presentation.adhan.AdhanActivity
import com.salatipro.presentation.components.*
import com.salatipro.presentation.theme.*

private data class V7HubCard(
    val route: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.homeState.collectAsState()
    val todayTimes = state.todayTimes
    val nextPrayer = state.nextPrayer
    val isDark = state.settings.themeMode == AppThemeMode.DARK

    val countdownStr = nextPrayer?.let { DateTimeUtils.formatCountdown(it.remainingMillis) } ?: "00:00:00"
    val cdParts = countdownStr.split(":")
    val cdHours = cdParts.getOrNull(0) ?: "00"
    val cdMins = cdParts.getOrNull(1) ?: "00"
    val cdSecs = cdParts.getOrNull(2) ?: "00"
    val ringFraction = nextPrayer?.let {
        (1f - (it.remainingMillis.toFloat() / (6f * 3600f * 1000f))).coerceIn(0.12f, 0.96f)
    } ?: 0.35f

    val v7Modules = listOf(
        V7HubCard("tawaf_sai", "رفيق الطواف والسعي", "7 أشواط بدقة ووعي", Icons.Rounded.DirectionsWalk),
        V7HubCard("khatma_planner", "ختمة على مزاجك", "خطة قرآنية مخصصة", Icons.Rounded.EventNote),
        V7HubCard("quran_emotions", "مصحف المشاعر", "آيات وأحاديث موثقة", Icons.Rounded.Favorite),
        V7HubCard("virtual_hajj", "الحج والعمرة 3D", "محاكاة تعليمية تفاعلية", Icons.Rounded.Public),
        V7HubCard("dua_map", "دعائي على الخريطة", "سجل خاص ومحلي", Icons.Rounded.Map),
        V7HubCard("smart_hifz", "صديقي الحافظ", "مراجعة وتسميع ذكي", Icons.Rounded.Mic),
        V7HubCard("day_with_prophet", "يومك مثل النبي ﷺ", "سنن وسيرة موثقة", Icons.Rounded.WbSunny),
        V7HubCard("v7_extras", "المسابقات والتقارير", "اختبارات وصدقات", Icons.Rounded.EmojiEvents)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Airy 3D Header (Brand Emblem + Notification Bell + Dark Mode Toggle)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .shadow(6.dp, RoundedCornerShape(14.dp), ambientColor = IslamicGreenDeep, spotColor = IslamicGreenPrimary),
                        shape = RoundedCornerShape(14.dp),
                        color = IslamicGreenPrimary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Mosque, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                    }
                    Column {
                        Text("صلاتي", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                        Text("SALATI", style = MaterialTheme.typography.labelSmall, letterSpacing = 2.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = { onNavigate("prayer_times") },
                        modifier = Modifier.size(42.dp).shadow(4.dp, CircleShape),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = "التنبيهات", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                    }
                    Surface(
                        onClick = {
                            viewModel.updateSettings {
                                it.copy(themeMode = if (isDark) AppThemeMode.LIGHT else AppThemeMode.DARK)
                            }
                        },
                        modifier = Modifier.size(42.dp).shadow(4.dp, CircleShape),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "المظهر",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Greeting + City Pill + Hijri/Gregorian Date Pills
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("السلام عليكم ورحمة الله", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("أهلاً بك • تقبل الله طاعاتكم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    }
                    Surface(
                        onClick = { onNavigate("qibla") },
                        modifier = Modifier.shadow(4.dp, RoundedCornerShape(50)),
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(state.settings.selectedCity.arabicName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DateChipPill(state.hijriDate.formattedArabic(), Modifier.weight(1.15f))
                    DateChipPill(DateTimeUtils.formatGregorianArabic(state.gregorianDate), Modifier.weight(0.85f))
                }
            }
        }

        // 3. Real 3D Layered Hero Countdown Card (Circular Ring + Mosque Silhouette, Strictly Zero Gold)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = IslamicGreenDeep.copy(alpha = 0.45f),
                        spotColor = IslamicGreenPrimary.copy(alpha = 0.45f)
                    ),
                shape = RoundedCornerShape(28.dp),
                color = Color.Transparent,
                border = BorderStroke(
                    1.4.dp,
                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.08f)))
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(IslamicGreenDarkest, IslamicGreenDeep, IslamicGreenPrimary, Color(0xFF1A8F61))
                            )
                        )
                ) {
                    // Dimensional Mosque Silhouette & Subtle Geometric Glow Background
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val w = size.width
                        val h = size.height
                        // Subtle crescent halo
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White.copy(alpha = 0.14f), Color.Transparent),
                                center = Offset(w * 0.52f, h * 0.25f),
                                radius = w * 0.35f
                            ),
                            radius = w * 0.35f,
                            center = Offset(w * 0.52f, h * 0.25f)
                        )
                        // Subtle layered mosque silhouette along bottom right
                        val silhouetteColor = Color(0xFF042217).copy(alpha = 0.42f)
                        val domePath = Path().apply {
                            moveTo(0f, h)
                            lineTo(0f, h * 0.80f)
                            lineTo(w * 0.14f, h * 0.80f)
                            cubicTo(w * 0.18f, h * 0.58f, w * 0.32f, h * 0.58f, w * 0.36f, h * 0.80f)
                            lineTo(w * 0.56f, h * 0.80f)
                            lineTo(w * 0.58f, h * 0.48f) // minaret
                            lineTo(w * 0.61f, h * 0.48f)
                            lineTo(w * 0.63f, h * 0.80f)
                            lineTo(w, h * 0.80f)
                            lineTo(w, h)
                            close()
                        }
                        drawPath(domePath, color = silhouetteColor)
                    }

                    Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Next Prayer Info
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Color(0xFFC5F2DF), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (nextPrayer?.isTomorrow == true) "الصلاة القادمة (غداً)" else "الصلاة القادمة",
                                        color = Color(0xFFC5F2DF),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = nextPrayer?.prayerType?.arabicName ?: "—",
                                    color = Color.White,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                nextPrayer?.let {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color.White.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "موعدها ${DateTimeUtils.formatTime(it.targetTime)}",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            // Circular 3D Countdown Ring
                            Box(modifier = Modifier.size(128.dp), contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val strokeW = 7.dp.toPx()
                                    val pad = strokeW / 2f
                                    drawArc(
                                        color = Color.White.copy(alpha = 0.18f),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        topLeft = Offset(pad, pad),
                                        size = Size(size.width - strokeW, size.height - strokeW),
                                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        brush = Brush.sweepGradient(listOf(Color.White, Color(0xFFA7F3D0), Color.White)),
                                        startAngle = -90f,
                                        sweepAngle = 360f * ringFraction,
                                        useCenter = false,
                                        topLeft = Offset(pad, pad),
                                        size = Size(size.width - strokeW, size.height - strokeW),
                                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(cdHours, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("ساعة", color = Color(0xFFC5F2DF), fontSize = 10.sp)
                                    Text("$cdMins : $cdSecs", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text("دقيقة : ثانية", color = Color(0xFFC5F2DF), fontSize = 9.sp)
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val sunriseStr = todayTimes?.sunrise?.let { DateTimeUtils.formatTime(it) } ?: "—"
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.WbTwilight, contentDescription = null, tint = Color(0xFFC5F2DF), modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("الشروق $sunriseStr", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            }
                            Surface(
                                onClick = {
                                    context.startActivity(Intent(context, AdhanActivity::class.java).apply {
                                        putExtra(AdhanActivity.EXTRA_PREVIEW_PRAYER, nextPrayer?.prayerType?.arabicName ?: "العصر")
                                    })
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.20f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f))
                            ) {
                                Row(Modifier.padding(horizontal = 11.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("فيديو الأذان", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Prayer Times Elevated Panel (Glowing Emerald Active Row)
        item {
            SalatiSectionHeader(
                title = "مواقيت الصلاة",
                trailing = {
                    TextButton(onClick = { onNavigate("adhan_manager") }) { Text("إعدادات الأذان") }
                }
            )
            SalatiCard(elevationDp = 6.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    todayTimes?.allOrdered()?.forEach { (type, zdt) ->
                        val isNext = nextPrayer?.prayerType == type && !nextPrayer.isTomorrow
                        val alertMode = state.settings.prayerAlerts[type]?.mode ?: AlertMode.OFF
                        val rowIcon = when (type) {
                            PrayerType.FAJR -> Icons.Rounded.NightsStay
                            PrayerType.SUNRISE -> Icons.Rounded.WbTwilight
                            PrayerType.DHUHR -> Icons.Rounded.WbSunny
                            PrayerType.ASR -> Icons.Rounded.LightMode
                            PrayerType.MAGHRIB -> Icons.Rounded.WbCloudy
                            PrayerType.ISHA -> Icons.Rounded.Bedtime
                        }

                        Surface(
                            onClick = { if (type.isObligatory) onNavigate("adhan_manager") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (isNext) Modifier.shadow(8.dp, RoundedCornerShape(16.dp), ambientColor = IslamicGreenPrimary, spotColor = IslamicGreenPrimary) else Modifier),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isNext) IslamicGreenPrimary else Color.Transparent
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isNext) Color.White.copy(alpha = 0.22f) else MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(rowIcon, contentDescription = null, tint = if (isNext) Color.White else MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = type.arabicName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isNext) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (isNext) {
                                        Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.22f)) {
                                            Text(
                                                "القادمة",
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = DateTimeUtils.formatTime(zdt),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isNext) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (type.isObligatory && !isNext) {
                                        IconButton(
                                            onClick = {
                                                val cur = state.settings.prayerAlerts[type] ?: PrayerAlertConfig(type)
                                                val nextMode = if (alertMode == AlertMode.OFF) AlertMode.FULL_ADHAN else AlertMode.OFF
                                                viewModel.updateSettings { s ->
                                                    s.copy(prayerAlerts = s.prayerAlerts + (type to cur.copy(mode = nextMode)))
                                                }
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                if (alertMode != AlertMode.OFF) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                                contentDescription = "تبديل الأذان",
                                                tint = if (alertMode != AlertMode.OFF) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.size(18.dp)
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

        // 5. Four Crisp 3D-Icon Quick Cards (Matching 1000099321.webp in Pure Islamic Green)
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Quick3DIconCard("اتجاه القبلة", Icons.Rounded.Explore, Modifier.weight(1f)) { onNavigate("qibla") }
                Quick3DIconCard("القرآن الكريم", Icons.Rounded.MenuBook, Modifier.weight(1f)) { onNavigate("quran") }
                Quick3DIconCard("المسبحة", Icons.Rounded.TouchApp, Modifier.weight(1f)) { onNavigate("tasbih") }
                Quick3DIconCard("الأذكار", Icons.Rounded.AutoStories, Modifier.weight(1f)) { onNavigate("adhkar") }
            }
        }

        // 6. V7 Advanced Islamic Experiences Carousel (All 7 New Modules + Extras)
        item {
            SalatiSectionHeader(
                title = "تجارب صلاتي المتقدمة V7",
                subtitle = "الطواف والسعي • الختمة • مصحف المشاعر • الحافظ"
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(v7Modules, key = { it.route }) { mod ->
                    Surface(
                        onClick = { onNavigate(mod.route) },
                        modifier = Modifier
                            .width(156.dp)
                            .height(112.dp)
                            .shadow(6.dp, RoundedCornerShape(20.dp), ambientColor = IslamicGreenDeep.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(mod.icon, contentDescription = mod.title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(21.dp))
                                }
                            }
                            Column {
                                Text(mod.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                                Text(mod.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // 7. Ayah of the Day Card
        state.ayahOfTheDay?.let { (ayahText, ayahRef) ->
            item {
                SalatiCard(onClick = { onNavigate("quran") }, containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("آية اليوم", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(ayahText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(4.dp))
                    Text(ayahRef, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun DateChipPill(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.shadow(3.dp, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Text(text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun Quick3DIconCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(92.dp)
            .shadow(6.dp, RoundedCornerShape(20.dp), ambientColor = IslamicGreenDeep.copy(alpha = 0.18f)),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.42f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(42.dp).shadow(3.dp, CircleShape)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.height(7.dp))
            Text(title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, maxLines = 1, textAlign = TextAlign.Center)
        }
    }
}
