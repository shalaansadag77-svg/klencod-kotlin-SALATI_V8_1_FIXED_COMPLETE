package com.salatipro.presentation.v7

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.salatipro.domain.model.HajjGuideTopic
import com.salatipro.domain.model.V8VerifiedContent
import com.salatipro.presentation.components.SalatiCard
import com.salatipro.presentation.components.SalatiPrimaryButton
import com.salatipro.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HajjUmrahHubScreen(
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    var activeGuide by remember { mutableStateOf<HajjGuideTopic?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الحج والعمرة", fontWeight = FontWeight.Black) },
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
                        Text("رحلتك إلى بيت الله", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                        Text(
                            "دليل كامل موثق • قائمة تجهيز • رفيق طواف وسعي ذكي • رحلة افتراضية تعليمية ثلاثية الأبعاد",
                            color = Color(0xFFDFF2E6),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = { onNavigate("tawaf_sai") },
                            colors = ButtonDefaults.buttonColors(containerColor = IslamicGreenMint, contentColor = IslamicGreenDeep),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.DirectionsWalk, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("فتح رفيق الطواف والسعي الذكي", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            item {
                val umrah = V8VerifiedContent.HAJJ_GUIDE_TOPICS[0]
                val hajj = V8VerifiedContent.HAJJ_GUIDE_TOPICS[1]
                val ihram = V8VerifiedContent.HAJJ_GUIDE_TOPICS[2]
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SalatiCard(modifier = Modifier.weight(1f), onClick = { activeGuide = umrah }) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Rounded.Mosque, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                                Spacer(Modifier.height(6.dp))
                                Text("دليل العمرة", fontWeight = FontWeight.Bold)
                                Text("خطوة بخطوة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        SalatiCard(modifier = Modifier.weight(1f), onClick = { activeGuide = hajj }) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                                Spacer(Modifier.height(6.dp))
                                Text("دليل الحج", fontWeight = FontWeight.Bold)
                                Text("المناسك كاملة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SalatiCard(modifier = Modifier.weight(1f), onClick = { activeGuide = ihram }) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                                Spacer(Modifier.height(6.dp))
                                Text("الإحرام", fontWeight = FontWeight.Bold)
                                Text("أحكام ومحظورات", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        SalatiCard(modifier = Modifier.weight(1f), onClick = { onNavigate("v7_extras") }) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Rounded.Checklist, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                                Spacer(Modifier.height(6.dp))
                                Text("قائمة التجهيز", fontWeight = FontWeight.Bold)
                                Text("حقيبة السفر", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item {
                SalatiCard {
                    Text("الحج والعمرة الافتراضية — تعلّم 3D", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "المطار ← الميقات والإحرام ← الفندق ← المسجد الحرام ← الطواف ← الصفا والمروة ← التحلل. تجربة تعليمية تفاعلية على هاتفك، وليست بديلاً عن المناسك الحقيقية.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SalatiPrimaryButton(
                            text = "ابدأ الرحلة الافتراضية",
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate("virtual_hajj") }
                        )
                        OutlinedButton(
                            onClick = { onNavigate("tawaf_sai") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("رفيق الطواف")
                        }
                    }
                }
            }
        }
    }

    activeGuide?.let { guide ->
        AlertDialog(
            onDismissRequest = { activeGuide = null },
            title = { Text(guide.title, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    guide.points.forEach { pt ->
                        Text(pt, style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("المصدر: ${guide.reference}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            },
            confirmButton = {
                TextButton(onClick = { activeGuide = null }) { Text("تم") }
            }
        )
    }
}
