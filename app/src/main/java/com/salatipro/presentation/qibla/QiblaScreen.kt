package com.salatipro.presentation.qibla

import android.Manifest
import android.graphics.Paint
import android.hardware.SensorManager
import android.view.HapticFeedbackConstants
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salatipro.core.calculation.QiblaCalculator
import com.salatipro.core.permissions.PermissionHelper
import com.salatipro.domain.model.CityInfo
import com.salatipro.presentation.MainViewModel
import com.salatipro.presentation.theme.*
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private fun arabicDirectionLabel(deg: Double): String {
    val d = ((deg % 360.0) + 360.0) % 360.0
    return when {
        d < 22.5 || d >= 337.5 -> "الشمال"
        d < 67.5 -> "الشمال الشرقي"
        d < 112.5 -> "الشرق"
        d < 157.5 -> "الجنوب الشرقي"
        d < 202.5 -> "الجنوب"
        d < 247.5 -> "الجنوب الغربي"
        d < 292.5 -> "الغرب"
        else -> "الشمال الغربي"
    }
}

@Composable
fun QiblaScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val reading by viewModel.compassReading.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val cities by viewModel.worldCities.collectAsState()
    val view = LocalView.current

    var showCalibrationDialog by remember { mutableStateOf(false) }
    var showCityDialog by remember { mutableStateOf(false) }
    var showManualCoordsDialog by remember { mutableStateOf(false) }
    var permissionNotice by remember { mutableStateOf<String?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            permissionNotice = null
            viewModel.detectCurrentLocation()
        } else {
            permissionNotice = "لم يتم منح إذن الموقع؛ اختر المدينة أو أدخل الإحداثيات يدوياً."
        }
    }

    val requestGpsUpdate = {
        if (PermissionHelper.checkReadiness(context).hasLocationPermission) {
            permissionNotice = null
            viewModel.detectCurrentLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    // 4 clearly distinguished angular quantities:
    // 1. Qibla true bearing from user's coordinates to Kaaba
    val qiblaBearing = remember(settings.selectedCity) { viewModel.qiblaBearing() }
    val distanceKm = remember(settings.selectedCity) { viewModel.distanceToKaabaKm() }
    // 2. Magnetic heading & 3. True geographic heading (with GeomagneticField declination)
    val magneticHeading = reading.magneticAzimuthDegrees.toDouble()
    val trueHeading = reading.trueAzimuthDegrees.toDouble()
    // 4. Signed shortest relative rotation (-180..+180 deg) required to face Qibla
    val signedTurn = QiblaCalculator.relativeRotationToQibla(qiblaBearing, trueHeading)
    val angularError = abs(signedTurn)
    val isSensorReliable = reading.sensorAvailable && !reading.hasMagneticInterference &&
        reading.accuracy >= SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
    val isAligned = isSensorReliable && angularError <= 4.0

    LaunchedEffect(isAligned) {
        if (isAligned && settings.vibrationEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }
    }

    // Continuous unwrapped angles so the compass NEVER spins 358° backwards across 0°/360°!
    var unwrappedDial by remember { mutableFloatStateOf(-reading.trueAzimuthDegrees) }
    var unwrappedNeedle by remember { mutableFloatStateOf(signedTurn.toFloat()) }

    LaunchedEffect(reading.trueAzimuthDegrees, signedTurn) {
        val targetDial = -reading.trueAzimuthDegrees
        val dialDelta = ((targetDial - unwrappedDial + 540f) % 360f) - 180f
        unwrappedDial += dialDelta

        val targetNeedle = signedTurn.toFloat()
        val needleDelta = ((targetNeedle - unwrappedNeedle + 540f) % 360f) - 180f
        unwrappedNeedle += needleDelta
    }

    val animatedDial by animateFloatAsState(targetValue = unwrappedDial, animationSpec = tween(90), label = "dial")
    val animatedNeedle by animateFloatAsState(targetValue = unwrappedNeedle, animationSpec = tween(90), label = "needle")

    val accuracyLabel = when (reading.accuracy) {
        SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "دقة عالية"
        SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "دقة متوسطة"
        SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "دقة منخفضة — يُنصح بالمعايرة"
        else -> "غير موثوق — يتطلب معايرة"
    }

    val turnGuidance = when {
        !reading.sensorAvailable -> "المستشعر غير متوفر"
        !isSensorReliable -> "دقة المستشعر منخفضة — حرّك الهاتف بشكل 8 للمعايرة"
        isAligned -> "أنت متجه نحو القبلة تماماً"
        signedTurn > 0 -> "أدر الهاتف يميناً ${angularError.roundToInt()}°"
        else -> "أدر الهاتف يساراً ${angularError.roundToInt()}°"
    }

    val degPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            textSize = 21f
            color = android.graphics.Color.argb(235, 232, 248, 240)
            isFakeBoldText = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(IslamicGreenDarkest, IslamicGreenDeep, Color(0xFF0A4730))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text("صلاتي", color = Color(0xFFBDF2DC), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("بوصلة القبلة 3D", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = { showCityDialog = true },
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                ) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color(0xFFBDF2DC), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(settings.selectedCity.arabicName, color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
                IconButton(onClick = requestGpsUpdate) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = "تحديث GPS", tint = Color(0xFFBDF2DC))
                }
                IconButton(onClick = { showManualCoordsDialog = true }) {
                    Icon(Icons.Rounded.EditLocationAlt, contentDescription = "إحداثيات يدوية", tint = Color.White)
                }
            }
        }

        permissionNotice?.let {
            Spacer(Modifier.height(6.dp))
            Text(it, color = Color(0xFFFFB4B8), style = MaterialTheme.typography.labelMedium)
        }

        // Unreliable Sensor / Magnetic Interference Warning Banner
        if (reading.sensorAvailable && !isSensorReliable) {
            Spacer(Modifier.height(8.dp))
            Surface(
                onClick = { showCalibrationDialog = true },
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFD6454D).copy(alpha = 0.24f),
                border = BorderStroke(1.dp, Color(0xFFFF8A90))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (reading.hasMagneticInterference)
                            "تداخل مغناطيسي (${reading.magneticFieldMicroTesla.roundToInt()} µT) — الاتجاه غير مؤكد، اضغط للمعايرة"
                        else
                            "مستشعر البوصلة غير معاير ($accuracyLabel) — اضغط للمعايرة",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        if (reading.sensorAvailable && !reading.isPhoneFlat) {
            Spacer(Modifier.height(6.dp))
            Text(
                "لأفضل دقة، اجعل الهاتف أفقياً قدر الإمكان.",
                color = Color(0xFFBDF2DC),
                style = MaterialTheme.typography.labelSmall
            )
        }

        Spacer(Modifier.height(12.dp))

        // Turn Guidance Pill
        Surface(
            shape = RoundedCornerShape(50),
            color = when {
                isAligned -> IslamicGreenSoft
                !isSensorReliable -> Color(0xFFD6454D).copy(alpha = 0.35f)
                else -> Color.White.copy(alpha = 0.14f)
            },
            border = BorderStroke(1.dp, if (isAligned) Color.White else Color.White.copy(alpha = 0.28f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isAligned) Icons.Rounded.Verified else Icons.Rounded.Explore,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(turnGuidance, color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(16.dp))

        if (!reading.sensorAvailable) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f))
            ) {
                Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Explore, contentDescription = null, tint = Color(0xFFBDF2DC), modifier = Modifier.size(52.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("مستشعر البوصلة غير متوفر في هذا الجهاز", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "زاوية القبلة الجغرافية المحسوبة: ${qiblaBearing.roundToInt()}° (${arabicDirectionLabel(qiblaBearing)})",
                        color = Color(0xFFD1F5E5),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            val tiltX = (reading.pitchDegrees * 0.28f).coerceIn(-14f, 14f)
            val tiltY = (-reading.rollDegrees * 0.28f).coerceIn(-14f, 14f)

            Box(
                modifier = Modifier
                    .size(316.dp)
                    .shadow(
                        elevation = 26.dp,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = 0.55f),
                        spotColor = if (isAligned) IslamicGreenSoft else Color.Black
                    )
                    .graphicsLayer {
                        rotationX = tiltX
                        rotationY = tiltY
                        cameraDistance = 16f * density
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2f - 10f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Outer 3D Beveled Emerald Metallic Ring
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF28B57C), IslamicGreenPrimary, IslamicGreenDarkest),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height)
                        ),
                        radius = radius,
                        center = center
                    )

                    // Specular Alignment Halo
                    drawCircle(
                        color = if (isAligned) Color.White else Color.White.copy(alpha = 0.30f),
                        radius = radius - 3f,
                        center = center,
                        style = Stroke(width = if (isAligned) 7f else 3f)
                    )

                    // Inner Recessed 3D Dish
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF10593D), Color(0xFF073624), Color(0xFF042015)),
                            center = Offset(center.x, center.y - 18f),
                            radius = radius - 18f
                        ),
                        radius = radius - 18f,
                        center = center
                    )

                    // Fixed Top Heading Index Triangle
                    val topMarker = Path().apply {
                        moveTo(center.x, center.y - radius + 6f)
                        lineTo(center.x - 10f, center.y - radius + 22f)
                        lineTo(center.x + 10f, center.y - radius + 22f)
                        close()
                    }
                    drawPath(topMarker, color = if (isAligned) Color.White else Color(0xFFBDF2DC))

                    // Rotating True-North Degree Ring
                    rotate(degrees = animatedDial, pivot = center) {
                        for (deg in 0 until 360 step 5) {
                            val rad = Math.toRadians(deg.toDouble() - 90.0)
                            val isMajor = deg % 30 == 0
                            val startR = radius - 26f
                            val endR = startR - (if (isMajor) 14f else 7f)
                            drawLine(
                                color = if (deg == 0) Color(0xFFFF6B72) else Color.White.copy(alpha = if (isMajor) 0.90f else 0.32f),
                                start = Offset(center.x + (startR * cos(rad)).toFloat(), center.y + (startR * sin(rad)).toFloat()),
                                end = Offset(center.x + (endR * cos(rad)).toFloat(), center.y + (endR * sin(rad)).toFloat()),
                                strokeWidth = if (isMajor) 3.5f else 1.5f,
                                cap = StrokeCap.Round
                            )
                            if (isMajor) {
                                val textR = radius - 56f
                                val label = when (deg) {
                                    0 -> "N"
                                    90 -> "E"
                                    180 -> "S"
                                    270 -> "W"
                                    else -> deg.toString()
                                }
                                drawContext.canvas.nativeCanvas.drawText(
                                    label,
                                    center.x + (textR * cos(rad)).toFloat(),
                                    center.y + (textR * sin(rad)).toFloat() + 7f,
                                    degPaint
                                )
                            }
                        }
                    }

                    // Inner Geometric Ring
                    drawCircle(
                        color = Color.White.copy(alpha = 0.14f),
                        radius = radius * 0.44f,
                        center = center,
                        style = Stroke(width = 2f)
                    )

                    // Rotating Qibla Pointer + Kaaba Emblem
                    rotate(degrees = animatedNeedle, pivot = center) {
                        val needleTipY = center.y - (radius * 0.68f)
                        val needleTailY = center.y + (radius * 0.36f)

                        val pointerPath = Path().apply {
                            moveTo(center.x, needleTipY)
                            lineTo(center.x - 14f, center.y)
                            lineTo(center.x + 14f, center.y)
                            close()
                        }
                        drawPath(
                            path = pointerPath,
                            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFBDF2DC)))
                        )

                        val tailPath = Path().apply {
                            moveTo(center.x, needleTailY)
                            lineTo(center.x - 10f, center.y)
                            lineTo(center.x + 10f, center.y)
                            close()
                        }
                        drawPath(path = tailPath, color = Color.White.copy(alpha = 0.28f))

                        val kaabaSize = 26f
                        val kaabaTopLeft = Offset(center.x - kaabaSize / 2f, needleTipY - kaabaSize - 6f)
                        drawRoundRect(
                            color = Color(0xFF0A1410),
                            topLeft = kaabaTopLeft,
                            size = Size(kaabaSize, kaabaSize),
                            cornerRadius = CornerRadius(5f, 5f)
                        )
                        drawRoundRect(
                            color = Color.White,
                            topLeft = kaabaTopLeft,
                            size = Size(kaabaSize, kaabaSize),
                            cornerRadius = CornerRadius(5f, 5f),
                            style = Stroke(width = 2.4f)
                        )
                        drawLine(
                            color = Color(0xFFBDF2DC),
                            start = Offset(kaabaTopLeft.x + 2f, kaabaTopLeft.y + 8f),
                            end = Offset(kaabaTopLeft.x + kaabaSize - 2f, kaabaTopLeft.y + 8f),
                            strokeWidth = 3f
                        )
                    }

                    // 3D Center Cap
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White, Color(0xFFC8EBD9), IslamicGreenPrimary),
                            center = Offset(center.x - 3f, center.y - 3f),
                            radius = 18f
                        ),
                        radius = 15f,
                        center = center
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Clear Separation of All 4 Angular Readings
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = Color.White.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    QiblaMetricItem("زاوية القبلة", "${qiblaBearing.roundToInt()}°", arabicDirectionLabel(qiblaBearing))
                    QiblaMetricItem("الاتجاه الحقيقي", "${trueHeading.roundToInt()}°", "انحراف ${String.format("%.1f°", reading.declinationDegrees)}")
                    QiblaMetricItem("المغناطيسي", "${magneticHeading.roundToInt()}°", "${reading.magneticFieldMicroTesla.roundToInt()} µT")
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "المسافة للكعبة: ${distanceKm.roundToInt()} كم • $accuracyLabel",
                        color = Color(0xFFD1F5E5),
                        style = MaterialTheme.typography.labelMedium
                    )
                    OutlinedButton(
                        onClick = { showCalibrationDialog = true },
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("إعادة المعايرة", color = Color.White, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    if (showCalibrationDialog) {
        AlertDialog(
            onDismissRequest = { showCalibrationDialog = false },
            title = { Text("معايرة بوصلة القبلة", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "1. ابتعد عن المعادن والأغطية المغناطيسية والأجهزة الإلكترونية.\n" +
                        "2. حرّك الهاتف في الهواء على شكل رقم 8 ثلاث مرات بهدوء.\n" +
                        "3. اجعل الهاتف أفقياً وتأكد من تحديث موقعك عبر GPS أو اختيار مدينتك بدقة.\n\n" +
                        "المصدر: ${reading.sensorSource.ifBlank { "غير متوفر" }}\n" +
                        "شدة المجال المغناطيسي: ${reading.magneticFieldMicroTesla.roundToInt()} µT (الطبيعي 25–65 µT)"
                )
            },
            confirmButton = {
                TextButton(onClick = { showCalibrationDialog = false }) { Text("تمت المعايرة") }
            }
        )
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text("اختيار المدينة", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(cities) { city ->
                        TextButton(
                            onClick = {
                                viewModel.selectManualCity(city)
                                showCityDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${city.arabicName} — ${city.countryArabic}", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCityDialog = false }) { Text("إغلاق") } }
        )
    }

    if (showManualCoordsDialog) {
        var latStr by remember { mutableStateOf(settings.selectedCity.latitude.toString()) }
        var lonStr by remember { mutableStateOf(settings.selectedCity.longitude.toString()) }
        var nameStr by remember { mutableStateOf(settings.selectedCity.arabicName) }
        AlertDialog(
            onDismissRequest = { showManualCoordsDialog = false },
            title = { Text("إدخال الإحداثيات يدوياً", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nameStr, onValueChange = { nameStr = it }, label = { Text("اسم الموقع") }, singleLine = true)
                    OutlinedTextField(value = latStr, onValueChange = { latStr = it }, label = { Text("خط العرض (Latitude)") }, singleLine = true)
                    OutlinedTextField(value = lonStr, onValueChange = { lonStr = it }, label = { Text("خط الطول (Longitude)") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val lat = latStr.toDoubleOrNull()
                    val lon = lonStr.toDoubleOrNull()
                    if (lat != null && lon != null && lat in -90.0..90.0 && lon in -180.0..180.0) {
                        viewModel.selectManualCity(
                            CityInfo(
                                id = "manual_${lat}_${lon}",
                                arabicName = nameStr.trim().ifBlank { "موقع يدوي" },
                                englishName = nameStr.trim().ifBlank { "Custom" },
                                countryArabic = "إحداثيات يدوية",
                                countryEnglish = "Manual",
                                latitude = lat,
                                longitude = lon,
                                timeZoneId = settings.selectedCity.timeZoneId
                            )
                        )
                        showManualCoordsDialog = false
                    }
                }) { Text("حفظ الموقع") }
            },
            dismissButton = { TextButton(onClick = { showManualCoordsDialog = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun QiblaMetricItem(label: String, value: String, sub: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color(0xFFBDF2DC), style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.height(3.dp))
        Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(sub, color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.labelSmall)
    }
}
