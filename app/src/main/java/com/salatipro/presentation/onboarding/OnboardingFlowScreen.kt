package com.salatipro.presentation.onboarding

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.salatipro.core.util.DateTimeUtils
import com.salatipro.presentation.MainViewModel
import com.salatipro.presentation.components.SalatiCard
import com.salatipro.presentation.components.SalatiPrimaryButton
import com.salatipro.presentation.theme.*

private const val ONBOARDING_PREFS = "salati_v8_onboarding"
private const val KEY_DONE = "completed"

fun isOnboardingCompleted(context: Context): Boolean =
    context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE).getBoolean(KEY_DONE, false)

fun markOnboardingCompleted(context: Context) {
    context.getSharedPreferences(ONBOARDING_PREFS, Context.MODE_PRIVATE)
        .edit().putBoolean(KEY_DONE, true).apply()
}

@Composable
fun OnboardingFlowScreen(
    viewModel: MainViewModel,
    onFinishToHome: () -> Unit
) {
    val context = LocalContext.current
    val home by viewModel.homeState.collectAsState()
    var step by remember { mutableIntStateOf(0) } // 0 = Welcome, 1 = 3-Step Tour, 2 = Real Android Permissions
    var locationStatus by remember { mutableStateOf<String?>(null) }
    var notifStatus by remember { mutableStateOf<String?>(null) }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        locationStatus = if (granted) "تم منح إذن الموقع بنجاح" else "يمكنك اختيار مدينتك يدوياً من الإعدادات"
        if (granted) viewModel.detectCurrentLocation()
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifStatus = if (granted) "تم تفعيل إشعارات الأذان والأذكار" else "يمكنك تفعيل الإشعارات لاحقاً من إعدادات الهاتف"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("صلاتي", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = IslamicGreenDeep)
                Text("SALATI", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = IslamicGreenBright)
            }
            TextButton(onClick = {
                markOnboardingCompleted(context)
                onFinishToHome()
            }) {
                Text("تخطي إلى الرئيسية", fontWeight = FontWeight.Bold)
            }
        }

        when (step) {
            0 -> {
                // Welcome Hero Card matching HTML scr-welcome
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(14.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(IslamicGreenDeep, IslamicGreenPrimary, IslamicGreenBright)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("السلام عليكم ورحمة الله وبركاته", color = Color(0xFFDFF2E6), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "أهلاً بك\nتقبّل الله طاعتكم",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            "${home.hijriDate.formattedArabic()} • ${DateTimeUtils.formatGregorianArabic(home.gregorianDate)} • ${home.settings.selectedCity.arabicName}",
                            color = IslamicGreenMint,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    markOnboardingCompleted(context)
                                    onFinishToHome()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = IslamicGreenMint, contentColor = IslamicGreenDeep),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("دخول التطبيق", fontWeight = FontWeight.ExtraBold)
                            }
                            OutlinedButton(
                                onClick = { step = 1 },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("جولة تعريفية", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        Triple(Icons.Rounded.MenuBook, "القرآن", "مصحف مطبوع"),
                        Triple(Icons.Rounded.Explore, "القبلة", "بوصلة 3D"),
                        Triple(Icons.Rounded.AutoStories, "الأذكار", "صباح ومساء")
                    ).forEach { (icon, title, sub) ->
                        SalatiCard(modifier = Modifier.weight(1f)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.height(6.dp))
                                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                SalatiCard {
                    Text("لماذا صلاتي؟", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "مواقيت دقيقة، مصحف يشبه المطبوع، أذان بفيديو المؤذن الذي تختاره، ختمة على مزاجك، ورفيق طواف ذكي.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("بدون ذهبي", "أخضر فاخر", "عربي RTL").forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                SalatiPrimaryButton(
                    text = "متابعة ← إذن الموقع والإشعارات",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { step = 2 }
                )
            }

            1 -> {
                Text("رحلتك في 3 خطوات", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                listOf(
                    Triple("1 • مواقيتك بدقة", "اختر مدينتك وطريقة الحساب، وسيصلك الأذان في وقته مع إمكانية تشغيل فيديو المؤذن الخاص بك.", Icons.Rounded.Schedule),
                    Triple("2 • مصحفك بين يديك", "صفحة مصحف كاملة تشبه المصحف المطبوع مع حفظ آخر قراءة والعلامات المرجعية والتفسير.", Icons.Rounded.MenuBook),
                    Triple("3 • ختمتك على مزاجك", "أخبرنا بوقت عملك ونومك، ونولّد لك خطة ختمة مرنة بناءً على 604 صفحات و6236 آية.", Icons.Rounded.EventNote)
                ).forEach { (title, desc, icon) ->
                    SalatiCard {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(desc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                SalatiPrimaryButton(
                    text = "التالي — الأذونات",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { step = 2 }
                )
            }

            else -> {
                Text("لنبدأ بشكل صحيح", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                SalatiCard {
                    Text("إذن الموقع الجغرافي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "نحتاج موقعك لحساب مواقيت الصلاة واتجاه القبلة والمسافة للكعبة المشرفة بدقة. لا يُشارك موقعك مع أي جهة خارجية.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    SalatiPrimaryButton(
                        text = "السماح بالموقع",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
                    )
                    locationStatus?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }

                SalatiCard {
                    Text("إذن الإشعارات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "لتنبيهات الأذان وأذكار الصباح والمساء والتذكير المتنوع «اذكر الله».",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                notifStatus = "الإشعارات مفعّلة تلقائياً على هذا الإصدار من أندرويد"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IslamicGreenMint, contentColor = IslamicGreenDeep),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("تفعيل الإشعارات", fontWeight = FontWeight.ExtraBold)
                    }
                    notifStatus?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }

                SalatiPrimaryButton(
                    text = "دخول الرئيسية ←",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        markOnboardingCompleted(context)
                        onFinishToHome()
                    }
                )
            }
        }
    }
}
