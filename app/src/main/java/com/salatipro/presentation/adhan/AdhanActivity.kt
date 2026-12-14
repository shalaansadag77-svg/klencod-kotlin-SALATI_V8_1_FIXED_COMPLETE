package com.salatipro.presentation.adhan

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.salatipro.SalatiProApplication
import com.salatipro.core.audio.AdhanForegroundService
import com.salatipro.core.audio.AdhanPlaybackState
import com.salatipro.domain.model.AppSettings
import com.salatipro.presentation.theme.*
import kotlinx.coroutines.launch

class AdhanActivity : ComponentActivity() {
    private val overridePrayerState = mutableStateOf<String?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        overridePrayerState.value = intent.getStringExtra(EXTRA_PREVIEW_PRAYER)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }

        val app = applicationContext as? SalatiProApplication
        overridePrayerState.value = intent?.getStringExtra(EXTRA_PREVIEW_PRAYER)

        setContent {
            val scope = rememberCoroutineScope()
            val settings by (app?.container?.settingsRepository?.settings
                ?: kotlinx.coroutines.flow.flowOf(AppSettings())).collectAsState(initial = AppSettings())

            SalatiProTheme(
                themeMode = settings.themeMode,
                accent = settings.colorAccent,
                language = settings.language
            ) {
                AdhanVideoExperienceScreen(
                    settings = settings,
                    overridePrayerName = overridePrayerState.value,
                    onSaveVideoUri = { uri ->
                        runCatching {
                            contentResolver.takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        }
                        scope.launch {
                            app?.container?.settingsRepository?.update {
                                it.copy(customAdhanVideoUri = uri.toString(), adhanVideoEnabled = true)
                            }
                        }
                    },
                    onDeleteVideoUri = {
                        scope.launch {
                            app?.container?.settingsRepository?.update {
                                it.copy(customAdhanVideoUri = null)
                            }
                        }
                    },
                    onStop = {
                        startService(Intent(this, AdhanForegroundService::class.java).apply {
                            action = AdhanForegroundService.ACTION_STOP
                        })
                        finish()
                    },
                    onToggleServiceMute = {
                        startService(Intent(this, AdhanForegroundService::class.java).apply {
                            action = AdhanForegroundService.ACTION_TOGGLE_MUTE
                        })
                    },
                    onDismiss = { finish() }
                )
            }
        }
    }

    companion object {
        const val EXTRA_PREVIEW_PRAYER = "extra_preview_prayer"
    }
}

private fun formatAdhanTitle(prayerName: String): String {
    val clean = prayerName.trim()
    return when {
        clean.isBlank() -> "أذان الصلاة"
        clean.startsWith("أذان") -> clean
        else -> "أذان $clean"
    }
}

@Composable
private fun AdhanVideoExperienceScreen(
    settings: AppSettings,
    overridePrayerName: String?,
    onSaveVideoUri: (Uri) -> Unit,
    onDeleteVideoUri: () -> Unit,
    onStop: () -> Unit,
    onToggleServiceMute: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val liveState by AdhanPlaybackState.state.collectAsState()

    val prayerName = (overridePrayerName ?: liveState.prayerName).ifBlank { "العصر" }
    val prayerTitle = remember(prayerName) { formatAdhanTitle(prayerName) }

    // Pending preview URI before saving so user can preview and confirm
    var pendingPreviewUri by remember { mutableStateOf<Uri?>(null) }

    // Active video URI: pending preview > saved user URI > optional bundled res/raw/adhan_muadhin
    val activeVideoUri: Uri? = remember(pendingPreviewUri, settings.customAdhanVideoUri, settings.adhanVideoEnabled) {
        if (pendingPreviewUri != null) return@remember pendingPreviewUri
        if (!settings.adhanVideoEnabled) return@remember null
        val custom = settings.customAdhanVideoUri
        if (!custom.isNullOrBlank()) {
            Uri.parse(custom)
        } else {
            val rawId = context.resources.getIdentifier("adhan_muadhin", "raw", context.packageName)
            if (rawId != 0) Uri.parse("android.resource://${context.packageName}/$rawId") else null
        }
    }

    var isVideoPlaying by remember { mutableStateOf(true) }
    var isVideoMuted by remember(settings.adhanVideoAudioEnabled, liveState.isPlaying) {
        mutableStateOf(!settings.adhanVideoAudioEnabled || liveState.isPlaying)
    }
    var videoPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var videoLoadError by remember(activeVideoUri) { mutableStateOf(false) }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            videoLoadError = false
            pendingPreviewUri = uri
        }
    }

    LaunchedEffect(isVideoMuted, videoPlayerRef) {
        val vol = if (isVideoMuted) 0f else 1f
        runCatching { videoPlayerRef?.setVolume(vol, vol) }
    }

    DisposableEffect(activeVideoUri) {
        onDispose {
            runCatching { videoViewRef?.stopPlayback() }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(IslamicGreenDarkest, IslamicGreenDeep, IslamicGreenPrimary)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // Medium-sized frame occupying ~44% of usable screen height (40–50% spec)
        val targetVideoHeight = (maxHeight * 0.44f).coerceIn(240.dp, 380.dp)

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. TOP SECTION: Synchronized Prayer Name Above Video
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 6.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
                ) {
                    Text(
                        text = if (pendingPreviewUri != null) "معاينة قبل الحفظ" else "صلاتي • حان وقت الصلاة",
                        color = Color(0xFFD1F5E5),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = prayerTitle,
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = liveState.cityName.ifBlank { settings.selectedCity.arabicName },
                    color = Color(0xFFC5F2DF),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            // 2. MIDDLE SECTION: Medium-Sized 3D-Framed User Video Player (~44% Height)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(targetVideoHeight)
                    .shadow(
                        elevation = 20.dp,
                        shape = RoundedCornerShape(26.dp),
                        ambientColor = Color.Black.copy(alpha = 0.5f),
                        spotColor = Color.Black.copy(alpha = 0.5f)
                    ),
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFF041C13),
                border = BorderStroke(
                    width = 1.6.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.42f), IslamicGreenBright.copy(alpha = 0.35f))
                    )
                )
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (activeVideoUri != null && !videoLoadError) {
                        key(activeVideoUri.toString()) {
                            AndroidView(
                                factory = { ctx ->
                                    FrameLayout(ctx).apply {
                                        setBackgroundColor(android.graphics.Color.parseColor("#041C13"))
                                        val vv = VideoView(ctx).apply {
                                            layoutParams = FrameLayout.LayoutParams(
                                                FrameLayout.LayoutParams.MATCH_PARENT,
                                                FrameLayout.LayoutParams.WRAP_CONTENT,
                                                Gravity.CENTER
                                            )
                                            setVideoURI(activeVideoUri)
                                            setOnPreparedListener { mp ->
                                                videoPlayerRef = mp
                                                mp.isLooping = true
                                                val vol = if (isVideoMuted) 0f else 1f
                                                mp.setVolume(vol, vol)
                                                start()
                                                isVideoPlaying = true
                                            }
                                            setOnErrorListener { _, _, _ ->
                                                videoLoadError = true
                                                true
                                            }
                                        }
                                        videoViewRef = vv
                                        addView(vv)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(26.dp))
                            )
                        }

                        // Minimal Play/Pause + Mute Controls
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = {
                                    val vv = videoViewRef
                                    if (vv != null) {
                                        if (isVideoPlaying) {
                                            vv.pause()
                                            isVideoPlaying = false
                                        } else {
                                            vv.start()
                                            isVideoPlaying = true
                                        }
                                    }
                                },
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.58f)
                            ) {
                                Icon(
                                    imageVector = if (isVideoPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isVideoPlaying) "إيقاف مؤقت" else "تشغيل",
                                    tint = Color.White,
                                    modifier = Modifier.padding(10.dp).size(22.dp)
                                )
                            }
                            Surface(
                                onClick = { isVideoMuted = !isVideoMuted },
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.58f)
                            ) {
                                Icon(
                                    imageVector = if (isVideoMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                    contentDescription = "الصوت",
                                    tint = Color.White,
                                    modifier = Modifier.padding(10.dp).size(22.dp)
                                )
                            }
                        }
                    } else {
                        // Elegant Default Fallback Screen (never a broken player or fake video)
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        listOf(IslamicGreenPrimary.copy(alpha = 0.58f), Color(0xFF041C13))
                                    )
                                )
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.size(72.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Mosque, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = if (videoLoadError) "تعذّر تشغيل الفيديو المحدد" else "لم يتم اختيار فيديو للمؤذن بعد",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "اختر فيديو مؤذن من جهازك وسيتم معاينته وحفظه ليظهر تلقائياً عند دخول وقت الصلاة.",
                                color = Color(0xFFC5F2DF),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = { videoPickerLauncher.launch(arrayOf("video/*")) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = IslamicGreenDeep)
                            ) {
                                Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("اختيار فيديو المؤذن", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 3. BOTTOM SECTION: Preview Save Bar OR Video Management + Prayer Controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (pendingPreviewUri != null) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                pendingPreviewUri?.let { onSaveVideoUri(it) }
                                pendingPreviewUri = null
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = IslamicGreenDeep)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("حفظ الفيديو", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { pendingPreviewUri = null },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f))
                        ) {
                            Text("إلغاء المعاينة", color = Color.White)
                        }
                    }
                } else {
                    // Replace / Pick / Delete User Video Row
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { videoPickerLauncher.launch(arrayOf("video/*")) },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(Icons.Rounded.VideoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                if (settings.customAdhanVideoUri.isNullOrBlank()) "اختيار فيديو المؤذن" else "استبدال الفيديو",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        if (!settings.customAdhanVideoUri.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = {
                                    runCatching { videoViewRef?.stopPlayback() }
                                    onDeleteVideoUri()
                                },
                                modifier = Modifier.height(42.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFFF8A90))
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الفيديو", tint = Color(0xFFFFB4B8), modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("حذف", color = Color(0xFFFFB4B8), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                if (liveState.prayerTimeFormatted.isNotBlank()) {
                    Text(liveState.prayerTimeFormatted, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            runCatching { videoViewRef?.stopPlayback() }
                            onStop()
                        },
                        modifier = Modifier.weight(1.2f).height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD6454D), contentColor = Color.White)
                    ) {
                        Icon(Icons.Rounded.StopCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("إيقاف الأذان", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            onToggleServiceMute()
                            isVideoMuted = !isVideoMuted
                        },
                        modifier = Modifier.weight(0.9f).height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                    ) {
                        Icon(if (isVideoMuted) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isVideoMuted) "صوت" else "كتم", color = Color.White)
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching { videoViewRef?.pause() }
                            onDismiss()
                        },
                        modifier = Modifier.weight(0.75f).height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                    ) {
                        Text("إغلاق", color = Color.White)
                    }
                }
            }
        }
    }
}
