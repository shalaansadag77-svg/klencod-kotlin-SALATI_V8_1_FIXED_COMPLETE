package com.salatipro.presentation.quran

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salatipro.domain.model.MadaniMushafIndex
import com.salatipro.domain.model.MushafPageAyah
import com.salatipro.domain.model.MushafPageData
import com.salatipro.domain.model.MushafPageSource
import com.salatipro.presentation.MainViewModel
import com.salatipro.presentation.components.SalatiCard
import com.salatipro.presentation.components.StatusPill
import com.salatipro.presentation.theme.*

private const val UTHMANI_BASMALAH = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
private const val SIMPLE_BASMALAH = "بسم الله الرحمن الرحيم"

private data class MushafSurahSegment(
    val surahNumber: Int,
    val surahArabicName: String,
    val startsSurah: Boolean,
    val ayahs: List<MushafPageAyah>
)

private fun groupPageAyahsIntoSegments(ayahs: List<MushafPageAyah>): List<MushafSurahSegment> {
    if (ayahs.isEmpty()) return emptyList()
    val segments = mutableListOf<MushafSurahSegment>()
    var currentSurah = ayahs.first().surahNumber
    var currentName = ayahs.first().surahArabicName
    var bucket = mutableListOf<MushafPageAyah>()

    for (ayah in ayahs) {
        if (ayah.surahNumber != currentSurah) {
            segments.add(
                MushafSurahSegment(
                    surahNumber = currentSurah,
                    surahArabicName = currentName,
                    startsSurah = bucket.firstOrNull()?.ayahNumber == 1,
                    ayahs = bucket
                )
            )
            currentSurah = ayah.surahNumber
            currentName = ayah.surahArabicName
            bucket = mutableListOf(ayah)
        } else {
            bucket.add(ayah)
        }
    }
    if (bucket.isNotEmpty()) {
        segments.add(
            MushafSurahSegment(
                surahNumber = currentSurah,
                surahArabicName = currentName,
                startsSurah = bucket.firstOrNull()?.ayahNumber == 1,
                ayahs = bucket
            )
        )
    }
    return segments
}

private fun stripDuplicateBasmalah(surahNumber: Int, ayahNumber: Int, rawText: String): String {
    if (surahNumber == 1 || surahNumber == 9 || ayahNumber != 1) return rawText.trim()
    val trimmed = rawText.trim()
    return when {
        trimmed.startsWith(UTHMANI_BASMALAH) -> trimmed.removePrefix(UTHMANI_BASMALAH).trim()
        trimmed.startsWith(SIMPLE_BASMALAH) -> trimmed.removePrefix(SIMPLE_BASMALAH).trim()
        else -> trimmed
    }
}

@Composable
fun MadaniMushafPageReader(
    viewModel: MainViewModel,
    currentPage: Int,
    onPageChange: (Int) -> Unit,
    onOpenSurahDetails: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val cachedPages by viewModel.cachedMushafPages.collectAsState()
    val downloadProgress by viewModel.mushafDownloadProgress.collectAsState()

    var pageData by remember(currentPage) { mutableStateOf<MushafPageData?>(null) }
    var isLoading by remember(currentPage) { mutableStateOf(true) }
    var errorMessage by remember(currentPage) { mutableStateOf<String?>(null) }
    var reloadNonce by remember { mutableStateOf(0) }
    var showJumpDialog by remember { mutableStateOf(false) }
    var showCacheDialog by remember { mutableStateOf(false) }
    var jumpInput by remember(currentPage) { mutableStateOf(currentPage.toString()) }

    LaunchedEffect(currentPage, reloadNonce) {
        isLoading = true
        errorMessage = null
        val res = viewModel.loadMushafPage(currentPage)
        isLoading = false
        res.onSuccess { data ->
            pageData = data
            val firstSurah = data.ayahs.firstOrNull()?.surahNumber ?: MadaniMushafIndex.surahNumberForPage(currentPage)
            viewModel.saveLastMushafPage(currentPage, firstSurah, data.primarySurahName)
        }.onFailure { err ->
            pageData = null
            errorMessage = err.localizedMessage ?: "تعذر تحميل الصفحة $currentPage. تحقق من اتصال الإنترنت."
        }
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(currentPage) { scrollState.scrollTo(0) }

    val activeJuz = pageData?.juzNumber ?: MadaniMushafIndex.juzNumberForPage(currentPage)
    val activeSurahNumber = pageData?.ayahs?.firstOrNull()?.surahNumber ?: MadaniMushafIndex.surahNumberForPage(currentPage)
    val activeSurahName = pageData?.primarySurahName ?: "صفحة $currentPage"
    val fontSizeSp = settings.quranFontSizeSp.coerceIn(18f, 32f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top Mushaf Control Strip
        SalatiCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "سورة $activeSurahName • الجزء ${MadaniMushafIndex.toArabicDigits(activeJuz)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "صفحة ${MadaniMushafIndex.toArabicDigits(currentPage)} من ٦٠٤ • محفوظ محلياً: ${cachedPages.size}/604",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        viewModel.updateSettings { it.copy(quranFontSizeSp = (it.quranFontSizeSp - 2f).coerceAtLeast(18f)) }
                    }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Remove, contentDescription = "تصغير الخط", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = {
                        viewModel.updateSettings { it.copy(quranFontSizeSp = (it.quranFontSizeSp + 2f).coerceAtMost(32f)) }
                    }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Add, contentDescription = "تكبير الخط", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { showJumpDialog = true }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = "الانتقال إلى صفحة", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = {
                        val firstAyah = pageData?.ayahs?.firstOrNull()?.ayahNumber ?: 1
                        viewModel.addQuranBookmark(activeSurahNumber, firstAyah, "$activeSurahName (ص $currentPage)")
                    }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = "حفظ علامة", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { showCacheDialog = true }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = "تنزيل الصفحات بلا إنترنت", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            if (downloadProgress != null) {
                val (done, total) = downloadProgress!!
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "جاري تنزيل صفحات المصحف: $done / $total",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(onClick = { viewModel.cancelMushafDownload() }, contentPadding = PaddingValues(horizontal = 8.dp)) {
                        Text("إيقاف")
                    }
                }
                LinearProgressIndicator(
                    progress = { (done.toFloat() / total.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Authentic Printed Madani Mushaf Page Frame
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = QuranPaperLight,
            border = BorderStroke(2.dp, IslamicGreenPrimary),
            shadowElevation = 4.dp
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                shape = RoundedCornerShape(13.dp),
                color = QuranPaperLight,
                border = BorderStroke(1.dp, QuranPaperLightFrame)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Page Top Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "الجزء ${MadaniMushafIndex.toArabicDigits(activeJuz)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = IslamicGreenPrimary
                        )
                        pageData?.let { data ->
                            StatusPill(
                                text = data.source.arabicBadge,
                                containerColor = IslamicGreenTint,
                                contentColor = IslamicGreenDeep
                            )
                        }
                        Text(
                            text = "سورة $activeSurahName",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = IslamicGreenPrimary
                        )
                    }

                    HorizontalDivider(color = QuranPaperLightFrame, thickness = 1.dp)

                    when {
                        isLoading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 320.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    CircularProgressIndicator(color = IslamicGreenPrimary)
                                    Text(
                                        "جاري تحميل صفحة ${MadaniMushafIndex.toArabicDigits(currentPage)} من المصحف المدني الموثّق...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LightOnSurfaceVariant
                                    )
                                }
                            }
                        }

                        pageData != null -> {
                            val segments = remember(pageData) { groupPageAyahsIntoSegments(pageData!!.ayahs) }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 340.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                segments.forEach { seg ->
                                    if (seg.startsSurah) {
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            color = IslamicGreenTint,
                                            border = BorderStroke(1.dp, IslamicGreenMint)
                                        ) {
                                            Text(
                                                text = "۞ سُورَةُ ${seg.surahArabicName} ۞",
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 7.dp),
                                                textAlign = TextAlign.Center,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = IslamicGreenDeep,
                                                fontSize = 18.sp
                                            )
                                        }
                                        if (seg.surahNumber != 1 && seg.surahNumber != 9) {
                                            Text(
                                                text = UTHMANI_BASMALAH,
                                                modifier = Modifier.fillMaxWidth(),
                                                textAlign = TextAlign.Center,
                                                fontSize = (fontSizeSp - 2f).sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = IslamicGreenPrimary
                                            )
                                        }
                                    }

                                    val continuousPageText = remember(seg, fontSizeSp) {
                                        buildAnnotatedString {
                                            seg.ayahs.forEach { ayah ->
                                                val cleanText = stripDuplicateBasmalah(seg.surahNumber, ayah.ayahNumber, ayah.text)
                                                append(cleanText)
                                                append(" ")
                                                withStyle(
                                                    SpanStyle(
                                                        color = IslamicGreenPrimary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                ) {
                                                    append("۝${MadaniMushafIndex.toArabicDigits(ayah.ayahNumber)}")
                                                }
                                                append(" ")
                                            }
                                        }
                                    }

                                    Text(
                                        text = continuousPageText,
                                        modifier = Modifier.fillMaxWidth(),
                                        color = LightOnSurface,
                                        fontSize = fontSizeSp.sp,
                                        lineHeight = (fontSizeSp * 1.9f).sp,
                                        textAlign = TextAlign.Justify
                                    )
                                }
                            }
                        }

                        else -> {
                            // Honest offline notice — never fabricate Quran text
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 280.dp)
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = IslamicGreenPrimary, modifier = Modifier.size(40.dp))
                                Text(
                                    text = "الصفحة ${MadaniMushafIndex.toArabicDigits(currentPage)} غير محفوظة محلياً بعد",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = LightOnSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = errorMessage ?: "اتصل بالإنترنت لتنزيل النص العثماني الموثّق لهذه الصفحة وحفظه تلقائياً للقراءة بلا إنترنت.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LightOnSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Button(onClick = { reloadNonce++ }) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("إعادة المحاولة")
                                }
                                Text(
                                    text = "الصفحات المتاحة حالياً بلا إنترنت (${cachedPages.size} صفحة):",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = IslamicGreenDeep,
                                    fontWeight = FontWeight.SemiBold
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(cachedPages.sorted().take(20)) { availPage ->
                                        AssistChip(
                                            onClick = { onPageChange(availPage) },
                                            label = { Text("ص $availPage") }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = QuranPaperLightFrame, thickness = 1.dp)

                    // Page Number Footer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { if (currentPage > 1) onPageChange(currentPage - 1) },
                            enabled = currentPage > 1
                        ) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                            Text("السابقة")
                        }
                        Surface(
                            onClick = { showJumpDialog = true },
                            shape = RoundedCornerShape(50),
                            color = IslamicGreenTint,
                            border = BorderStroke(1.dp, IslamicGreenMint)
                        ) {
                            Text(
                                text = "صفحة ${MadaniMushafIndex.toArabicDigits(currentPage)} من ٦٠٤",
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = IslamicGreenDeep
                            )
                        }
                        TextButton(
                            onClick = { if (currentPage < MadaniMushafIndex.TOTAL_PAGES) onPageChange(currentPage + 1) },
                            enabled = currentPage < MadaniMushafIndex.TOTAL_PAGES
                        ) {
                            Text("التالية")
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                        }
                    }
                }
            }
        }

        // Shortcut to Surah Audio & Tafsir Details
        OutlinedButton(
            onClick = { onOpenSurahDetails(activeSurahNumber) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.Headphones, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("الاستماع والتفسير الميسر لسورة $activeSurahName")
        }

        Spacer(Modifier.height(16.dp))
    }

    if (showJumpDialog) {
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = { Text("الانتقال إلى صفحة بالمصحف (1 - 604)") },
            text = {
                OutlinedTextField(
                    value = jumpInput,
                    onValueChange = { jumpInput = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text("رقم الصفحة") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val target = jumpInput.toIntOrNull()?.coerceIn(1, MadaniMushafIndex.TOTAL_PAGES) ?: currentPage
                    onPageChange(target)
                    showJumpDialog = false
                }) { Text("انتقال") }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) { Text("إلغاء") }
            }
        )
    }

    if (showCacheDialog) {
        val juzStart = MadaniMushafIndex.startPageForJuz(activeJuz)
        val juzEnd = if (activeJuz < 30) MadaniMushafIndex.startPageForJuz(activeJuz + 1) - 1 else MadaniMushafIndex.TOTAL_PAGES
        AlertDialog(
            onDismissRequest = { showCacheDialog = false },
            title = { Text("تخزين صفحات المصحف بلا إنترنت") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "الصفحات المتاحة حالياً بلا إنترنت: ${cachedPages.size} من 604 صفحة (الصفحات 1، 602، 603، 604 مدمجة بالكامل داخل التطبيق، وكل صفحة تفتحها تُحفظ تلقائياً).",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        onClick = {
                            viewModel.downloadMushafRange(juzStart, juzEnd)
                            showCacheDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("تنزيل الجزء الحالي ($juzStart - $juzEnd)")
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.downloadMushafRange(1, MadaniMushafIndex.TOTAL_PAGES)
                            showCacheDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("تنزيل المصحف كاملاً (604 صفحة)")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCacheDialog = false }) { Text("إغلاق") }
            }
        )
    }
}
