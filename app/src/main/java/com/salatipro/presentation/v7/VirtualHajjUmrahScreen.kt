package com.salatipro.presentation.v7

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.salatipro.domain.model.V7VerifiedIslamicContent
import com.salatipro.domain.model.VirtualRitualStage
import com.salatipro.presentation.components.SalatiCard
import com.salatipro.presentation.components.StatusPill
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VirtualHajjUmrahScreen(onBack: () -> Unit) {
    val stages = V7VerifiedIslamicContent.VIRTUAL_RITUAL_STAGES
    var selectedStage by remember { mutableStateOf(stages.first()) }
    var orbitYawDeg by remember { mutableFloatStateOf(24f) }
    var zoomFactor by remember { mutableFloatStateOf(1.0f) }
    var showGuideOverlay by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الحج والعمرة الافتراضية", fontWeight = FontWeight.Bold) },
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
                SalatiCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "محاكاة تعليمية ثلاثية الأبعاد تعمل باللمس على هواتف أندرويد العادية (ليست نظارة VR ولا تُغني عن أداء المناسك الفعلية في مكة المكرمة).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(stages) { stage ->
                        FilterChip(
                            selected = selectedStage.index == stage.index,
                            onClick = { selectedStage = stage },
                            label = { Text("${stage.index}. ${stage.title}") }
                        )
                    }
                }
            }

            item {
                Interactive3DRitualCanvas(
                    stage = selectedStage,
                    orbitYawDeg = orbitYawDeg,
                    zoomFactor = zoomFactor,
                    showGuideOverlay = showGuideOverlay,
                    onTransform = { deltaYaw, zoomChange ->
                        orbitYawDeg = (orbitYawDeg + deltaYaw) % 360f
                        zoomFactor = (zoomFactor * zoomChange).coerceIn(0.75f, 1.85f)
                    },
                    onResetView = {
                        orbitYawDeg = 24f
                        zoomFactor = 1.0f
                    },
                    onToggleOverlay = { showGuideOverlay = !showGuideOverlay }
                )
            }

            item {
                SalatiCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${selectedStage.index}. ${selectedStage.title}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                selectedStage.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(
                            text = selectedStage.category,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("الخطوات التعليمية الموثقة:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    selectedStage.steps.forEachIndexed { idx, step ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        "${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(step, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "المصدر: ${selectedStage.sourceNote}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(
                            onClick = {
                                val prevIdx = (selectedStage.index - 2).coerceAtLeast(0)
                                selectedStage = stages[prevIdx]
                            },
                            enabled = selectedStage.index > 1
                        ) {
                            Icon(Icons.Rounded.ArrowForward, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("المرحلة السابقة")
                        }
                        Button(
                            onClick = {
                                val nextIdx = selectedStage.index.coerceAtMost(stages.lastIndex)
                                selectedStage = stages[nextIdx]
                            },
                            enabled = selectedStage.index < stages.size
                        ) {
                            Text("المرحلة التالية")
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Rounded.ArrowBack, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Interactive3DRitualCanvas(
    stage: VirtualRitualStage,
    orbitYawDeg: Float,
    zoomFactor: Float,
    showGuideOverlay: Boolean,
    onTransform: (Float, Float) -> Unit,
    onResetView: () -> Unit,
    onToggleOverlay: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(290.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF063222), Color(0xFF0E5A3E), Color(0xFF147451))
                )
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
            .pointerInput(stage.index) {
                detectTransformGestures { _, pan, zoom, _ ->
                    onTransform(pan.x * 0.35f, zoom)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.56f
            val yawRad = orbitYawDeg * PI.toFloat() / 180f
            val scale = zoomFactor * (size.minDimension / 270f)

            // Perspective courtyard floor grid
            val rx = 115f * scale
            val ry = 46f * scale
            drawOval(
                color = Color.White.copy(alpha = 0.14f),
                topLeft = Offset(cx - rx, cy - ry),
                size = Size(rx * 2f, ry * 2f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.32f),
                topLeft = Offset(cx - rx, cy - ry),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(width = 2.2f)
            )
            drawOval(
                color = Color(0xFFA7F3D0).copy(alpha = 0.35f),
                topLeft = Offset(cx - rx * 0.68f, cy - ry * 0.68f),
                size = Size(rx * 1.36f, ry * 1.36f),
                style = Stroke(width = 2.5f)
            )

            when (stage.index) {
                5, 4 -> {
                    // 3D isometric Kaaba projection + Tawaf orbit path
                    val side = 38f * scale
                    val height = 46f * scale
                    val dx1 = cos(yawRad) * side
                    val dy1 = sin(yawRad) * side * 0.42f
                    val dx2 = -sin(yawRad) * side
                    val dy2 = cos(yawRad) * side * 0.42f

                    val baseCenter = Offset(cx, cy + 6f * scale)
                    val b1 = Offset(baseCenter.x - dx1 - dx2, baseCenter.y - dy1 - dy2)
                    val b2 = Offset(baseCenter.x + dx1 - dx2, baseCenter.y + dy1 - dy2)
                    val b3 = Offset(baseCenter.x + dx1 + dx2, baseCenter.y + dy1 + dy2)
                    val b4 = Offset(baseCenter.x - dx1 + dx2, baseCenter.y - dy1 + dy2)

                    val t1 = Offset(b1.x, b1.y - height)
                    val t2 = Offset(b2.x, b2.y - height)
                    val t3 = Offset(b3.x, b3.y - height)
                    val t4 = Offset(b4.x, b4.y - height)

                    // Left visible face
                    val faceA = Path().apply {
                        moveTo(b1.x, b1.y); lineTo(b4.x, b4.y); lineTo(t4.x, t4.y); lineTo(t1.x, t1.y); close()
                    }
                    drawPath(faceA, color = Color(0xFF17211D))
                    // Front-right visible face
                    val faceB = Path().apply {
                        moveTo(b4.x, b4.y); lineTo(b3.x, b3.y); lineTo(t3.x, t3.y); lineTo(t4.x, t4.y); close()
                    }
                    drawPath(faceB, color = Color(0xFF23322C))
                    // Roof face
                    val roof = Path().apply {
                        moveTo(t1.x, t1.y); lineTo(t2.x, t2.y); lineTo(t3.x, t3.y); lineTo(t4.x, t4.y); close()
                    }
                    drawPath(roof, color = Color(0xFF2F453C))
                    drawPath(roof, color = Color.White.copy(alpha = 0.45f), style = Stroke(1.5f))

                    // Subtle emerald-silver Kiswah band (zero gold)
                    val bandY = height * 0.28f
                    drawLine(
                        color = Color(0xFF6EE7B7),
                        start = Offset(t1.x, t1.y + bandY),
                        end = Offset(t4.x, t4.y + bandY),
                        strokeWidth = 3f
                    )
                    drawLine(
                        color = Color(0xFF6EE7B7),
                        start = Offset(t4.x, t4.y + bandY),
                        end = Offset(t3.x, t3.y + bandY),
                        strokeWidth = 3f
                    )

                    // Counter-clockwise Tawaf direction dots
                    for (i in 0 until 7) {
                        val a = yawRad + i * (2f * PI.toFloat() / 7f)
                        val px = cx + cos(a) * rx * 0.84f
                        val py = cy + sin(a) * ry * 0.84f
                        drawCircle(Color(0xFFA7F3D0), radius = 4.5f * scale.coerceAtMost(1.3f), center = Offset(px, py))
                    }
                }
                6 -> {
                    // Sa'i Mas'a corridor between Safa and Marwa
                    val corridorW = 190f * scale
                    val corridorH = 38f * scale
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.16f),
                        topLeft = Offset(cx - corridorW / 2f, cy - corridorH / 2f),
                        size = Size(corridorW, corridorH),
                        cornerRadius = CornerRadius(20f, 20f)
                    )
                    drawCircle(Color(0xFF6EE7B7), radius = 16f * scale, center = Offset(cx - corridorW / 2f + 16f, cy))
                    drawCircle(Color(0xFFA7F3D0), radius = 16f * scale, center = Offset(cx + corridorW / 2f - 16f, cy))
                    drawLine(
                        color = Color.White,
                        start = Offset(cx - corridorW / 2f + 34f, cy - 6f),
                        end = Offset(cx + corridorW / 2f - 34f, cy - 6f),
                        strokeWidth = 3f
                    )
                    drawLine(
                        color = Color(0xFF6EE7B7),
                        start = Offset(cx + corridorW / 2f - 34f, cy + 6f),
                        end = Offset(cx - corridorW / 2f + 34f, cy + 6f),
                        strokeWidth = 3f
                    )
                }
                else -> {
                    // Architectural Mosque dome & minarets silhouette rotated subtly with yaw
                    val shift = sin(yawRad) * 18f * scale
                    drawCircle(
                        color = Color.White.copy(alpha = 0.24f),
                        radius = 44f * scale,
                        center = Offset(cx + shift, cy - 20f * scale)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.28f),
                        topLeft = Offset(cx - 58f * scale + shift, cy - 16f * scale),
                        size = Size(116f * scale, 40f * scale),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    // Left & right minarets
                    drawRoundRect(
                        color = Color(0xFFA7F3D0).copy(alpha = 0.65f),
                        topLeft = Offset(cx - 84f * scale + shift * 0.7f, cy - 64f * scale),
                        size = Size(14f * scale, 88f * scale),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = Color(0xFFA7F3D0).copy(alpha = 0.65f),
                        topLeft = Offset(cx + 70f * scale + shift * 0.7f, cy - 64f * scale),
                        size = Size(14f * scale, 88f * scale),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
        }

        if (showGuideOverlay) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = RoundedCornerShape(12.dp), color = Color.Black.copy(alpha = 0.35f)) {
                    Text(
                        "اسحب للتدوير • قرّب بإصبعين",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilledTonalIconButton(onClick = onToggleOverlay) {
                Icon(
                    if (showGuideOverlay) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    contentDescription = "إظهار التوجيه"
                )
            }
            FilledTonalIconButton(onClick = onResetView) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = "إعادة ضبط الكاميرا")
            }
        }
    }
}
