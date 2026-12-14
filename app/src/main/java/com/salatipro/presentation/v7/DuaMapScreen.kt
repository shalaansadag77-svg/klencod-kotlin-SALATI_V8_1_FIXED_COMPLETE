package com.salatipro.presentation.v7

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.salatipro.domain.model.PersonalDuaPin
import com.salatipro.presentation.MainViewModel
import com.salatipro.presentation.components.SalatiCard
import com.salatipro.presentation.components.SalatiPrimaryButton
import com.salatipro.presentation.components.StatusPill
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.util.UUID

private const val DUA_MAP_PREFS = "salati_dua_map_v7"
private const val DUA_MAP_KEY = "pins_json"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuaMapScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val prefs = remember { context.getSharedPreferences(DUA_MAP_PREFS, Context.MODE_PRIVATE) }
    val json = remember { Json { ignoreUnknownKeys = true } }

    var pins by remember {
        mutableStateOf(loadPins(prefs, json))
    }
    var selectedPin by remember { mutableStateOf<PersonalDuaPin?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingPin by remember { mutableStateOf<PersonalDuaPin?>(null) }
    var showDeleteAllConfirm by remember { mutableStateOf(false) }

    fun persist(updated: List<PersonalDuaPin>) {
        pins = updated
        prefs.edit().putString(DUA_MAP_KEY, json.encodeToString(updated)).apply()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("دعائي على الخريطة", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                },
                actions = {
                    if (pins.isNotEmpty()) {
                        IconButton(onClick = {
                            val exportText = buildString {
                                appendLine("سجل دعائي الخاص — تطبيق صلاتي")
                                appendLine("=================================")
                                pins.forEach { p ->
                                    appendLine("• ${p.title} (${p.locationLabel}) — ${p.dateIso}")
                                    appendLine("  الدعاء: ${p.duaText}")
                                    if (p.note.isNotBlank()) appendLine("  ملاحظة: ${p.note}")
                                    appendLine("  الإحداثيات: ${"%.4f".format(p.latitude)}, ${"%.4f".format(p.longitude)}")
                                    appendLine()
                                }
                            }
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, exportText)
                            }
                            context.startActivity(Intent.createChooser(share, "تصدير أدعيتي"))
                        }) {
                            Icon(Icons.Rounded.IosShare, contentDescription = "تصدير")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingPin = null
                    showAddDialog = true
                },
                icon = { Icon(Icons.Rounded.AddLocationAlt, contentDescription = null) },
                text = { Text("إضافة دعاء وموقع") }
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "خصوصية كاملة 100%: جميع مواقعك وأدعيتك محفوظة محلياً على جهازك فقط، بدون أي تتبع في الخلفية وبدون أي نشر عام.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            item {
                PersonalDuaMapCanvas(
                    pins = pins,
                    selectedId = selectedPin?.id,
                    onSelect = { selectedPin = it }
                )
            }

            if (pins.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "أماكن الدعاء المحفوظة (${pins.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(
                            onClick = { showDeleteAllConfirm = true },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("حذف جميع المواقع")
                        }
                    }
                }
            } else {
                item {
                    SalatiCard {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Rounded.PinDrop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("لم تحفظ أي موقع دعاء بعد", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "احفظ الأماكن المباركة أو اللحظات التي دعوت الله فيها للعودة إليها لاحقاً.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            items(pins, key = { it.id }) { pin ->
                SalatiCard(
                    onClick = { selectedPin = pin },
                    containerColor = if (selectedPin?.id == pin.id)
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(pin.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${pin.locationLabel} • ${pin.dateIso}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row {
                            IconButton(onClick = {
                                editingPin = pin
                                showAddDialog = true
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "تعديل")
                            }
                            IconButton(onClick = {
                                persist(pins.filterNot { it.id == pin.id })
                                if (selectedPin?.id == pin.id) selectedPin = null
                            }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(pin.duaText, style = MaterialTheme.typography.bodyLarge)
                    if (pin.note.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(pin.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showAddDialog) {
        DuaPinEditorDialog(
            initial = editingPin,
            defaultCity = settings.selectedCity.arabicName,
            defaultLat = settings.selectedCity.latitude,
            defaultLon = settings.selectedCity.longitude,
            onDismiss = { showAddDialog = false },
            onSave = { saved ->
                val updated = if (editingPin == null) {
                    listOf(saved) + pins
                } else {
                    pins.map { if (it.id == saved.id) saved else it }
                }
                persist(updated)
                selectedPin = saved
                showAddDialog = false
            }
        )
    }

    if (showDeleteAllConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteAllConfirm = false },
            title = { Text("حذف جميع المواقع؟", fontWeight = FontWeight.Bold) },
            text = { Text("سيتم حذف جميع مواقع الدعاء المحفوظة محلياً بشكل نهائي.") },
            confirmButton = {
                Button(
                    onClick = {
                        persist(emptyList())
                        selectedPin = null
                        showDeleteAllConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("نعم، حذف الكل") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllConfirm = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun PersonalDuaMapCanvas(
    pins: List<PersonalDuaPin>,
    selectedId: String?,
    onSelect: (PersonalDuaPin) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF0A4730), Color(0xFF0E6B47), Color(0xFF158559))
                )
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle latitude/longitude grid lines
            for (i in 1..4) {
                val y = size.height * i / 5f
                drawLine(Color.White.copy(alpha = 0.12f), Offset(0f, y), Offset(size.width, y), 1.5f)
            }
            for (i in 1..5) {
                val x = size.width * i / 6f
                drawLine(Color.White.copy(alpha = 0.12f), Offset(x, 0f), Offset(x, size.height), 1.5f)
            }

            // Kaaba reference marker (21.4225, 39.8262)
            val kaabaX = ((39.8262 + 180.0) / 360.0 * size.width).toFloat()
            val kaabaY = ((90.0 - 21.4225) / 180.0 * size.height).toFloat()
            drawCircle(Color(0xFFA7F3D0).copy(alpha = 0.35f), radius = 14f, center = Offset(kaabaX, kaabaY))
            drawCircle(Color.White, radius = 5f, center = Offset(kaabaX, kaabaY))

            // User saved personal pins
            pins.forEach { p ->
                val x = (((p.longitude + 180.0) / 360.0) * size.width).toFloat().coerceIn(18f, size.width - 18f)
                val y = (((90.0 - p.latitude) / 180.0) * size.height).toFloat().coerceIn(18f, size.height - 18f)
                val isSel = p.id == selectedId
                drawCircle(
                    color = if (isSel) Color.White else Color(0xFF6EE7B7),
                    radius = if (isSel) 11f else 7.5f,
                    center = Offset(x, y)
                )
                drawCircle(
                    color = Color(0xFF063222),
                    radius = if (isSel) 4.5f else 3f,
                    center = Offset(x, y)
                )
            }
        }

        Box(modifier = Modifier.align(Alignment.TopStart).padding(12.dp)) {
            StatusPill(
                text = "خريطة خاصة غير متصلة بالإنترنت • ${pins.size} نقطة",
                containerColor = Color.Black.copy(alpha = 0.35f),
                contentColor = Color.White
            )
        }

        val active = pins.firstOrNull { it.id == selectedId } ?: pins.firstOrNull()
        if (active != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.Black.copy(alpha = 0.42f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(10.dp)
                    .clickable { onSelect(active) }
            ) {
                Text(
                    "${active.title} — ${active.locationLabel}",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun DuaPinEditorDialog(
    initial: PersonalDuaPin?,
    defaultCity: String,
    defaultLat: Double,
    defaultLon: Double,
    onDismiss: () -> Unit,
    onSave: (PersonalDuaPin) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var duaText by remember { mutableStateOf(initial?.duaText ?: "") }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var locationLabel by remember { mutableStateOf(initial?.locationLabel ?: defaultCity) }
    var latStr by remember { mutableStateOf((initial?.latitude ?: defaultLat).toString()) }
    var lonStr by remember { mutableStateOf((initial?.longitude ?: defaultLon).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "إضافة دعاء على الخريطة" else "تعديل الدعاء", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان المكان أو اللحظة") }, singleLine = true)
                OutlinedTextField(value = duaText, onValueChange = { duaText = it }, label = { Text("نص الدعاء") }, minLines = 2)
                OutlinedTextField(value = locationLabel, onValueChange = { locationLabel = it }, label = { Text("اسم الموقع (مثل: المسجد الحرام / منزلي)") }, singleLine = true)
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("ملاحظة شخصية (اختياري)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = latStr, onValueChange = { latStr = it }, label = { Text("خط العرض") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = lonStr, onValueChange = { lonStr = it }, label = { Text("خط الطول") }, modifier = Modifier.weight(1f), singleLine = true)
                }
            }
        },
        confirmButton = {
            SalatiPrimaryButton(
                text = "حفظ",
                onClick = {
                    val safeTitle = title.trim().ifBlank { "دعاء خاص" }
                    val safeDua = duaText.trim().ifBlank { "ربنا آتنا في الدنيا حسنة وفي الآخرة حسنة وقنا عذاب النار" }
                    onSave(
                        PersonalDuaPin(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            title = safeTitle,
                            duaText = safeDua,
                            note = note.trim(),
                            dateIso = initial?.dateIso ?: LocalDate.now().toString(),
                            locationLabel = locationLabel.trim().ifBlank { defaultCity },
                            latitude = latStr.toDoubleOrNull()?.coerceIn(-90.0, 90.0) ?: defaultLat,
                            longitude = lonStr.toDoubleOrNull()?.coerceIn(-180.0, 180.0) ?: defaultLon
                        )
                    )
                }
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

private fun loadPins(prefs: android.content.SharedPreferences, json: Json): List<PersonalDuaPin> {
    val raw = prefs.getString(DUA_MAP_KEY, null) ?: return emptyList()
    return runCatching { json.decodeFromString<List<PersonalDuaPin>>(raw) }.getOrDefault(emptyList())
}
