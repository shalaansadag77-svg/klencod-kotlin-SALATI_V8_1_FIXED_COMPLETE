package com.salatipro.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salatipro.presentation.theme.IslamicGreenBright
import com.salatipro.presentation.theme.IslamicGreenDarkest
import com.salatipro.presentation.theme.IslamicGreenDeep
import com.salatipro.presentation.theme.IslamicGreenPrimary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var started by remember { mutableStateOf(false) }
    val emblemScale by animateFloatAsState(
        targetValue = if (started) 1f else 0.86f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "splash_scale"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "splash_alpha"
    )

    LaunchedEffect(Unit) {
        started = true
        delay(1250L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(IslamicGreenDarkest, IslamicGreenDeep, IslamicGreenPrimary)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle Islamic geometric corner rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 1.5f)
            val patColor = Color.White.copy(alpha = 0.06f)
            for (r in listOf(95f, 165f, 240f, 320f)) {
                drawCircle(color = patColor, radius = r, center = Offset(0f, 0f), style = stroke)
                drawCircle(color = patColor, radius = r, center = Offset(size.width, size.height), style = stroke)
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(emblemScale)
                .alpha(contentAlpha)
        ) {
            // 3D-Inspired 8-Point Islamic Geometric Star Emblem (Emerald + Pure White)
            Canvas(modifier = Modifier.size(126.dp)) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val sq = size.minDimension * 0.62f
                val tl = Offset(c.x - sq / 2f, c.y - sq / 2f)

                // Soft 3D drop halo behind emblem
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(c.x, c.y + 8f),
                        radius = size.minDimension * 0.56f
                    ),
                    radius = size.minDimension * 0.56f,
                    center = Offset(c.x, c.y + 8f)
                )

                val starBrush = Brush.linearGradient(
                    colors = listOf(IslamicGreenBright, IslamicGreenPrimary, IslamicGreenDeep),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                )

                drawRect(brush = starBrush, topLeft = tl, size = Size(sq, sq))
                drawRect(color = Color.White.copy(alpha = 0.92f), topLeft = tl, size = Size(sq, sq), style = Stroke(width = 6f))
                rotate(45f, pivot = c) {
                    drawRect(brush = starBrush, topLeft = tl, size = Size(sq, sq))
                    drawRect(color = Color.White.copy(alpha = 0.92f), topLeft = tl, size = Size(sq, sq), style = Stroke(width = 6f))
                }

                val inner = sq * 0.50f
                val itl = Offset(c.x - inner / 2f, c.y - inner / 2f)
                drawRect(color = IslamicGreenDeep, topLeft = itl, size = Size(inner, inner))
                drawRect(color = Color.White, topLeft = itl, size = Size(inner, inner), style = Stroke(width = 3.5f))
                rotate(45f, pivot = c) {
                    drawRect(color = IslamicGreenDeep, topLeft = itl, size = Size(inner, inner))
                    drawRect(color = Color.White, topLeft = itl, size = Size(inner, inner), style = Stroke(width = 3.5f))
                }

                // Luminous center jewel dot (pure white)
                drawCircle(color = Color.White, radius = 7.5f, center = c)
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "صلاتي",
                color = Color.White,
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "SALATI",
                color = Color(0xFFC5F2DF),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "مواقيت الصلاة • القرآن الكريم • القبلة والأذكار",
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }

        CircularProgressIndicator(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 52.dp)
                .size(28.dp),
            color = Color(0xFFC5F2DF),
            strokeWidth = 2.8.dp
        )
    }
}
