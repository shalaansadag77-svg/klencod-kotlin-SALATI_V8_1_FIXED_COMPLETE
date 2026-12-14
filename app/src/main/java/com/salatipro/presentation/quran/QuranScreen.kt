package com.salatipro.presentation.quran

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salatipro.core.util.DateTimeUtils
import com.salatipro.domain.model.Ayah
import com.salatipro.domain.model.AyahTafsir
import com.salatipro.domain.model.JuzEntry
import com.salatipro.domain.model.MadaniMushafIndex
import com.salatipro.presentation.MainViewModel
import com.salatipro.presentation.components.SalatiCard
import com.salatipro.presentation.components.SalatiHeroCard
import com.salatipro.presentation.components.SalatiPrimaryButton
import com.salatipro.presentation.components.StatusPill
import com.salatipro.presentation.theme.*
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(
    viewModel: MainViewModel,
    onOpenSurah: (Int) -> Unit,
    onOpenPlayer: (Int) -> Unit = {}
) {
    val home by viewModel.homeState.collectAsState()
    val surahs by viewModel.surahs.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()
    val favorites by viewModel.favoriteSurahs.collectAsState()
    val progress by viewModel.readingProgress.collectAsState()
    val settings = home.settings

    var query by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: المصحف (604 صفحة), 1: السور, 2: الأجزاء, 3: العلامات
    var activeMushafPage by remember { mutableIntStateOf(1) }
    var restoredInitialPage by remember { mutableStateOf(false) }

    LaunchedEffect(progress.lastMushafPage, progress.updatedAtMillis) {
        if (!restoredInitialPage && progress.lastMushafPage in 1..MadaniMushafIndex.TOTAL_PAGES) {
            activeMushafPage = progress.lastMushafPage
            if (progress.updatedAtMillis > 0L) restoredInitialPage = true
        }
    }
    var ayahSearchResults by remember { mutableStateOf<List<Ayah>>(emptyList()) }
    var showGoalDialog by remember { mutableStateOf(false) }

    val todayIso = remember { LocalDate.now().toString() }
    val todayRead = if (settings.quranDailyReadDateIso == todayIso) settings.quranDailyReadAyahs else 0
    val goalAyahs = settings.quranDailyGoalAyahs.coerceAtLeast(5)
    val goalFraction = (todayRead.toFloat() / goalAyahs.toFloat()).coerceIn(0f, 1f)

    LaunchedEffect(query) {
        ayahSearchResults = if (query.trim().length >= 2) viewModel.searchQuranAyahs(query) else emptyList()
    }

    val filteredSurahs = remember(surahs, query) {
        if (query.isBlank()) surahs
        else surahs.filter {
            it.arabicName.contains(query, ignoreCase = true) ||
                it.englishName.contains(query, ignoreCase = true) ||
                it.number.toString() == query.trim()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Header
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column {
                Text("القرآن الكريم", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                Text(home.hijriDate.formattedArabic(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                Text(DateTimeUtils.formatGregorianArabic(home.gregorianDate), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StatusPill(
                text = settings.selectedCity.arabicName,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                icon = Icons.Rounded.LocationOn
            )
        }

        Spacer(Modifier.height(10.dp))

        if (selectedTab != 0) {
        // Search Field
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("ابحث عن سورة أو آية...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { selectedTab = 3 }) {
                    Icon(Icons.Rounded.BookmarkBorder, contentDescription = "العلامات")
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(Modifier.height(12.dp))

        // 3D Islamic Green Continue Reading Hero Card
        SalatiHeroCard {
            Box(modifier = Modifier.fillMaxWidth().clickable { onOpenSurah(progress.lastSurahNumber) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("آخر قراءة", color = Color(0xFFC5F2DF), style = MaterialTheme.typography.labelLarge)
                        Text(progress.lastSurahName, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { onOpenSurah(progress.lastSurahNumber) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = IslamicGreenDeep)
                        ) {
                            Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("متابعة القراءة", fontWeight = FontWeight.Bold)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("الآية ${progress.lastAyahNumber}", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        val jz = surahs.find { it.number == progress.lastSurahNumber }?.juzStart ?: 1
                        Text("الجزء $jz", color = Color(0xFFC5F2DF), style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { (progress.lastSurahNumber / 114f).coerceIn(0.05f, 1f) },
                            modifier = Modifier.width(104.dp).height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.25f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Daily Quran Reading Goal & Progress Bar
        SalatiCard(onClick = { showGoalDialog = true }, elevationDp = 3.dp) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("الورد القرآني اليومي", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "قرأت اليوم $todayRead من $goalAyahs آية",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = "${(goalFraction * 100).toInt()}%",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { goalFraction },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        if (ayahSearchResults.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            LazyColumn(modifier = Modifier.heightIn(max = 150.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ayahSearchResults) { a ->
                    val sName = surahs.find { it.number == a.surahNumber }?.arabicName ?: "${a.surahNumber}"
                    SalatiCard(onClick = { onOpenSurah(a.surahNumber) }) {
                        Text(a.text, maxLines = 2, style = MaterialTheme.typography.bodyMedium)
                        Text("سورة $sName — آية ${a.ayahNumber}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        }

        // 4-Tab Pill Bar: المصحف | السور | الأجزاء | العلامات
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.fillMaxWidth().padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("المصحف", "السور", "الأجزاء", "العلامات").forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    Surface(
                        onClick = { selectedTab = idx },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent
                    ) {
                        Text(
                            text = label,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        when (selectedTab) {
            0 -> {
                MadaniMushafPageReader(
                    viewModel = viewModel,
                    currentPage = activeMushafPage,
                    onPageChange = { activeMushafPage = it.coerceIn(1, MadaniMushafIndex.TOTAL_PAGES) },
                    onOpenSurahDetails = onOpenSurah,
                    modifier = Modifier.weight(1f)
                )
            }
            2 -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(JuzEntry.ALL_30, key = { it.juzNumber }) { juz ->
                        val startPage = MadaniMushafIndex.startPageForJuz(juz.juzNumber)
                        SalatiCard(onClick = {
                            activeMushafPage = startPage
                            selectedTab = 0
                        }) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(juz.arabicLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("الحزب ${juz.hizbStart} و ${juz.hizbStart + 1} • يبدأ من صفحة $startPage", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusPill("ص $startPage", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
            3 -> {
                if (bookmarks.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("لا توجد علامات مرجعية محفوظة بعد", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(bookmarks) { bm ->
                            SalatiCard(onClick = {
                                activeMushafPage = MadaniMushafIndex.startPageForSurah(bm.surahNumber)
                                selectedTab = 0
                            }) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text("سورة ${bm.surahName}", fontWeight = FontWeight.Bold)
                                        Text("الآية رقم ${bm.ayahNumber}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { viewModel.deleteQuranBookmark(bm) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                // Tab 1: السور — opens exact Madani Mushaf start page
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredSurahs, key = { it.number }) { surah ->
                        val isFav = favorites.contains(surah.number)
                        val startPage = MadaniMushafIndex.startPageForSurah(surah.number)
                        SalatiCard(onClick = {
                            activeMushafPage = startPage
                            selectedTab = 0
                        }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val c = Offset(size.width / 2f, size.height / 2f)
                                            val s = size.minDimension * 0.68f
                                            val tl = Offset(c.x - s / 2f, c.y - s / 2f)
                                            drawRect(color = IslamicGreenPrimary, topLeft = tl, size = Size(s, s))
                                            rotate(45f, pivot = c) {
                                                drawRect(color = IslamicGreenPrimary, topLeft = tl, size = Size(s, s))
                                            }
                                        }
                                        Text("${surah.number}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(surah.arabicName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${surah.revelationType} • ${surah.ayahCount} آية • ص $startPage",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onOpenSurah(surah.number) }) {
                                        Icon(Icons.Rounded.Headphones, contentDescription = "الاستماع والتفسير", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { viewModel.toggleFavoriteSurah(surah.number) }) {
                                        Icon(
                                            if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = "مفضلة",
                                            tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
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

    if (showGoalDialog) {
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            title = { Text("الهدف اليومي لقراءة القرآن", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("الهدف الحالي: $goalAyahs آية يومياً")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10, 20, 40, 100).forEach { target ->
                            FilterChip(
                                selected = goalAyahs == target,
                                onClick = {
                                    viewModel.updateSettings { it.copy(quranDailyGoalAyahs = target) }
                                },
                                label = { Text("$target") }
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.updateSettings {
                                val base = if (it.quranDailyReadDateIso == todayIso) it.quranDailyReadAyahs else 0
                                it.copy(quranDailyReadAyahs = base + 5, quranDailyReadDateIso = todayIso)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("+ تسجيل 5 آيات مقروءة الآن")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGoalDialog = false }) { Text("تم") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
    surahNumber: Int,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onNavigateSurah: (Int) -> Unit = {},
    onOpenPlayer: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val surahs by viewModel.surahs.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val audioState by viewModel.quranPlaybackState.collectAsState()
    val surah = surahs.find { it.number == surahNumber }
    val listState = rememberLazyListState()

    var ayahs by remember(surahNumber) { mutableStateOf<List<Ayah>>(emptyList()) }
    var isLoading by remember(surahNumber) { mutableStateOf(true) }
    var errorMessage by remember(surahNumber) { mutableStateOf<String?>(null) }
    var reloadTrigger by remember { mutableIntStateOf(0) }
    var distractionFree by remember { mutableStateOf(false) }
    var activeTafsir by remember { mutableStateOf<AyahTafsir?>(null) }
    var tafsirError by remember { mutableStateOf<String?>(null) }

    val todayIso = remember { LocalDate.now().toString() }

    LaunchedEffect(surahNumber, reloadTrigger) {
        isLoading = true
        errorMessage = null
        val res = viewModel.loadSurahAyahs(surahNumber)
        res.onSuccess { list ->
            ayahs = list
            surah?.let {
                viewModel.saveReadingProgress(it.number, 1, it.arabicName)
                viewModel.updateSettings { s ->
                    val currentToday = if (s.quranDailyReadDateIso == todayIso) s.quranDailyReadAyahs else 0
                    s.copy(
                        quranDailyReadAyahs = currentToday + list.size.coerceAtMost(10),
                        quranDailyReadDateIso = todayIso
                    )
                }
            }
        }.onFailure {
            errorMessage = "تتطلب هذه السورة اتصالاً بالإنترنت في المرة الأولى فقط لجلب النص العثماني الموثّق وحفظه محلياً."
        }
        isLoading = false
    }

    LaunchedEffect(audioState.activeAyahNumber, audioState.surahNumber) {
        if (audioState.surahNumber == surahNumber && audioState.activeAyahNumber > 0) {
            val idx = ayahs.indexOfFirst { it.ayahNumber == audioState.activeAyahNumber }
            if (idx >= 0) listState.animateScrollToItem(idx)
        }
    }

    // Calm Nusuk-inspired paper palette (zero gold)
    val bgColor = if (settings.quranNightMode) QuranPaperDark else QuranPaperLight
    val frameColor = if (settings.quranNightMode) QuranPaperDarkFrame else QuranPaperLightFrame
    val textColor = if (settings.quranNightMode) Color(0xFFEFF6F2) else Color(0xFF0A241A)
    val accentGreen = if (settings.quranNightMode) IslamicGreenSoft else IslamicGreenPrimary

    Scaffold(
        containerColor = bgColor,
        topBar = {
            AnimatedVisibility(visible = !distractionFree, enter = fadeIn(), exit = fadeOut()) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = bgColor,
                        titleContentColor = textColor,
                        navigationIconContentColor = textColor,
                        actionIconContentColor = accentGreen
                    ),
                    title = {
                        Column {
                            Text("سورة ${surah?.arabicName ?: surahNumber}", fontWeight = FontWeight.ExtraBold)
                            Text(
                                "الجزء ${surah?.juzStart ?: 1} • ${surah?.ayahCount ?: ayahs.size} آية",
                                style = MaterialTheme.typography.labelMedium,
                                color = accentGreen
                            )
                        }
                    },
                    navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "رجوع") } },
                    actions = {
                        IconButton(onClick = {
                            viewModel.updateSettings { it.copy(quranMushafContinuousMode = !it.quranMushafContinuousMode) }
                        }) {
                            Icon(
                                if (settings.quranMushafContinuousMode) Icons.Rounded.ViewAgenda else Icons.Rounded.AutoStories,
                                contentDescription = "نمط المصحف"
                            )
                        }
                        IconButton(onClick = { viewModel.updateSettings { it.copy(quranNightMode = !it.quranNightMode) } }) {
                            Icon(
                                if (settings.quranNightMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "وضع القراءة"
                            )
                        }
                        IconButton(onClick = { distractionFree = true }) {
                            Icon(Icons.Rounded.Fullscreen, contentDescription = "ملء الشاشة")
                        }
                    }
                )
            }
        },
        bottomBar = {
            AnimatedVisibility(visible = !distractionFree && ayahs.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                Box(modifier = Modifier.fillMaxWidth().padding(14.dp), contentAlignment = Alignment.Center) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = if (settings.quranNightMode) DarkSurfaceElevated else PureWhite,
                        border = BorderStroke(1.dp, frameColor),
                        shadowElevation = 10.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                onClick = {
                                    val targetAyah = audioState.activeAyahNumber.takeIf { it > 0 } ?: 1
                                    scope.launch {
                                        val res = viewModel.loadAyahTafsir(surahNumber, targetAyah)
                                        res.onSuccess { activeTafsir = it; tafsirError = null }
                                            .onFailure { tafsirError = "يتطلب التفسير الميسر اتصالاً بالإنترنت في المرة الأولى." }
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                color = IslamicGreenPrimary
                            ) {
                                Text("تفسير", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp))
                            }

                            IconButton(onClick = { viewModel.prevQuranAyah() }) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "السابق", tint = accentGreen)
                            }

                            Surface(
                                onClick = {
                                    if (audioState.surahNumber == surahNumber && audioState.isPlaying) {
                                        viewModel.toggleQuranPlayPause()
                                    } else {
                                        viewModel.playQuranSurah(surahNumber, ayahs.size)
                                    }
                                },
                                shape = CircleShape,
                                color = IslamicGreenPrimary,
                                modifier = Modifier.size(50.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        if (audioState.surahNumber == surahNumber && audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "تشغيل",
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }

                            IconButton(onClick = { viewModel.nextQuranAyah() }) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "التالي", tint = accentGreen)
                            }

                            IconButton(onClick = { onOpenPlayer(surahNumber) }) {
                                Icon(Icons.Rounded.QueueMusic, contentDescription = "المشغل", tint = accentGreen)
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .padding(padding)
                .padding(horizontal = 16.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    if (distractionFree) distractionFree = false
                }
        ) {
            if (!distractionFree) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { if (surahNumber > 1) onNavigateSurah(surahNumber - 1) }, enabled = surahNumber > 1) {
                            Text("السابقة", color = accentGreen)
                        }
                        TextButton(onClick = { if (surahNumber < 114) onNavigateSurah(surahNumber + 1) }, enabled = surahNumber < 114) {
                            Text("التالية", color = accentGreen)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { viewModel.updateSettings { it.copy(quranFontSizeSp = (it.quranFontSizeSp - 2f).coerceAtLeast(18f)) } }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "تصغير", tint = textColor)
                        }
                        Text("${settings.quranFontSizeSp.toInt()}", color = textColor, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { viewModel.updateSettings { it.copy(quranFontSizeSp = (it.quranFontSizeSp + 2f).coerceAtMost(40f)) } }) {
                            Icon(Icons.Rounded.Add, contentDescription = "تكبير", tint = textColor)
                        }
                    }
                }
            }

            when {
                isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = accentGreen)
                }
                errorMessage != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Text(errorMessage!!, textAlign = TextAlign.Center, color = textColor)
                        Spacer(Modifier.height(12.dp))
                        SalatiPrimaryButton(text = "إعادة المحاولة", onClick = { reloadTrigger++ })
                    }
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp)
                    ) {
                        // Nusuk-Inspired Ornamental Islamic Green Surah Banner
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = if (settings.quranNightMode) Color(0xFF102A20) else Color(0xFFEAF5EF),
                                border = BorderStroke(1.2.dp, frameColor)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "سورة ${surah?.arabicName ?: surahNumber}",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = accentGreen
                                    )
                                    Text(
                                        text = "${surah?.revelationType ?: ""} • ${surah?.ayahCount ?: ayahs.size} آية • الجزء ${surah?.juzStart ?: 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = textColor.copy(alpha = 0.72f)
                                    )
                                }
                            }
                        }

                        if (surahNumber != 1 && surahNumber != 9) {
                            item {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    textAlign = TextAlign.Center,
                                    fontSize = (settings.quranFontSizeSp + 2).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentGreen
                                )
                            }
                        }

                        if (settings.quranMushafContinuousMode) {
                            // V8 Mandatory Printed Madani Mushaf Page (matching HTML .mushaf design, zero gold)
                            item {
                                val startPage = remember(surahNumber) { MadaniMushafIndex.startPageForSurah(surahNumber) }
                                val currentJuz = remember(startPage) { MadaniMushafIndex.juzNumberForPage(startPage) }
                                var jumpPageInput by remember(surahNumber) { mutableStateOf(startPage.toString()) }
                                val combinedText = remember(ayahs) {
                                    ayahs.joinToString("  ") { "${it.text} ۝${MadaniMushafIndex.toArabicDigits(it.ayahNumber)}" }
                                }
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (settings.quranNightMode) QuranPaperDark else QuranPaperLight,
                                    border = BorderStroke(2.dp, accentGreen),
                                    shadowElevation = 8.dp
                                ) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color.Transparent,
                                        border = BorderStroke(1.dp, frameColor)
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "۞  سُورَةُ ${surah?.arabicName ?: surahNumber}  ۞",
                                                fontSize = 22.sp,
                                                fontWeight = FontWeight.Black,
                                                color = accentGreen,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "${surah?.revelationType ?: ""} • ${surah?.ayahCount ?: ayahs.size} آية • الجزء $currentJuz • صفحة $startPage من 604",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = textColor.copy(alpha = 0.7f),
                                                textAlign = TextAlign.Center
                                            )
                                            HorizontalDivider(
                                                modifier = Modifier.padding(vertical = 10.dp),
                                                color = frameColor
                                            )
                                            Text(
                                                text = combinedText,
                                                fontSize = settings.quranFontSizeSp.sp,
                                                lineHeight = (settings.quranFontSizeSp * 2.15f).sp,
                                                color = textColor,
                                                textAlign = TextAlign.Justify,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            HorizontalDivider(
                                                modifier = Modifier.padding(top = 14.dp, bottom = 8.dp),
                                                color = frameColor
                                            )
                                            Text(
                                                text = "۞ صفحة ${MadaniMushafIndex.toArabicDigits(startPage)} من ٦٠٤ • الجزء ${MadaniMushafIndex.toArabicDigits(currentJuz)} • سورة ${surah?.arabicName ?: surahNumber} ۞",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = accentGreen,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = jumpPageInput,
                                        onValueChange = { v -> jumpPageInput = v.filter { it.isDigit() }.take(3) },
                                        label = { Text("انتقال إلى صفحة (1-604)") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        onClick = {
                                            val page = jumpPageInput.toIntOrNull()?.coerceIn(1, 604) ?: startPage
                                            val targetSurah = MadaniMushafIndex.surahNumberForPage(page)
                                            if (targetSurah != surahNumber) onNavigateSurah(targetSurah)
                                        },
                                        shape = RoundedCornerShape(14.dp)
                                    ) { Text("انتقل") }
                                    FilledTonalIconButton(
                                        onClick = {
                                            viewModel.addQuranBookmark(surahNumber, 1, surah?.arabicName ?: "سورة $surahNumber")
                                        }
                                    ) {
                                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = "حفظ علامة الصفحة")
                                    }
                                }
                            }
                        } else {
                            items(ayahs, key = { it.ayahNumber }) { ayah ->
                                val isReciting = audioState.surahNumber == surahNumber && audioState.activeAyahNumber == ayah.ayahNumber
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (isReciting) IslamicGreenPrimary.copy(alpha = 0.16f) else if (settings.quranNightMode) Color(0xFF0F251C) else Color.White,
                                    border = BorderStroke(1.dp, if (isReciting) accentGreen else frameColor.copy(alpha = 0.7f)),
                                    shadowElevation = if (isReciting) 4.dp else 2.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = accentGreen.copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    text = "سورة ${surah?.arabicName ?: surahNumber} • آية ${ayah.ayahNumber}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = accentGreen,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                            if (isReciting) {
                                                Text("جاري التلاوة", style = MaterialTheme.typography.labelSmall, color = accentGreen, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Text(
                                            text = "${ayah.text}  ﴿${ayah.ayahNumber}﴾",
                                            fontSize = settings.quranFontSizeSp.sp,
                                            lineHeight = (settings.quranFontSizeSp * 1.95f).sp,
                                            color = textColor,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        if (!distractionFree) {
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                IconButton(onClick = { viewModel.playQuranAyah(surahNumber, ayah.ayahNumber, ayahs.size) }) {
                                                    Icon(Icons.Rounded.VolumeUp, contentDescription = "استماع", tint = accentGreen, modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(onClick = {
                                                    scope.launch {
                                                        val res = viewModel.loadAyahTafsir(surahNumber, ayah.ayahNumber)
                                                        res.onSuccess { activeTafsir = it; tafsirError = null }
                                                            .onFailure { tafsirError = "يتطلب التفسير اتصالاً بالإنترنت في المرة الأولى." }
                                                    }
                                                }) {
                                                    Icon(Icons.Rounded.MenuBook, contentDescription = "تفسير", tint = accentGreen, modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(onClick = {
                                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    cm.setPrimaryClip(ClipData.newPlainText("Ayah", "${ayah.text} [${surah?.arabicName}: ${ayah.ayahNumber}]"))
                                                }) {
                                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ", tint = textColor.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(onClick = {
                                                    val send = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_TEXT, "${ayah.text}\n[سورة ${surah?.arabicName} - آية ${ayah.ayahNumber}]")
                                                    }
                                                    context.startActivity(Intent.createChooser(send, "مشاركة الآية"))
                                                }) {
                                                    Icon(Icons.Rounded.Share, contentDescription = "مشاركة", tint = textColor.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(onClick = {
                                                    viewModel.saveReadingProgress(surahNumber, ayah.ayahNumber, surah?.arabicName ?: "")
                                                    viewModel.addQuranBookmark(surahNumber, ayah.ayahNumber, surah?.arabicName ?: "")
                                                }) {
                                                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = "علامة", tint = accentGreen, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                                HorizontalDivider(color = frameColor.copy(alpha = 0.45f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (activeTafsir != null || tafsirError != null) {
        AlertDialog(
            onDismissRequest = { activeTafsir = null; tafsirError = null },
            title = { Text("التفسير الميسر — آية ${activeTafsir?.ayahNumber ?: ""}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(activeTafsir?.text ?: tafsirError ?: "")
                    activeTafsir?.let {
                        Text("المصدر: ${it.sourceArabic}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { activeTafsir = null; tafsirError = null }) { Text("إغلاق") } }
        )
    }
}
