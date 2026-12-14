package com.salatipro.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.salatipro.presentation.theme.IslamicGreenBright
import com.salatipro.presentation.theme.IslamicGreenDarkest
import com.salatipro.presentation.theme.IslamicGreenDeep
import com.salatipro.presentation.theme.IslamicGreenPrimary
import java.time.LocalTime

/**
 * 3D-inspired layered surface card with subtle top-edge light sheen,
 * crisp neutral border, and controlled elevation for depth without clutter.
 */
@Composable
fun SalatiCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    elevationDp: Dp = 4.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    val border = BorderStroke(
        width = 1.dp,
        brush = Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            )
        )
    )
    val shadowModifier = modifier
        .fillMaxWidth()
        .shadow(
            elevation = elevationDp,
            shape = shape,
            ambientColor = IslamicGreenDeep.copy(alpha = 0.14f),
            spotColor = IslamicGreenDeep.copy(alpha = 0.18f)
        )

    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = shadowModifier,
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    } else {
        Card(
            modifier = shadowModifier,
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    }
}

/**
 * 3D-inspired Islamic green hero container with layered depth shadow and soft bevel border.
 */
@Composable
fun SalatiHeroCard(
    modifier: Modifier = Modifier,
    brush: Brush = timeOfDayHeroBrush(),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(26.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = IslamicGreenDeep.copy(alpha = 0.35f),
                spotColor = IslamicGreenPrimary.copy(alpha = 0.35f)
            ),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.32f), Color.White.copy(alpha = 0.06f))
            )
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(brush)
                .padding(20.dp),
            content = content
        )
    }
}

@Composable
fun SalatiPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(52.dp)
            .shadow(
                elevation = if (enabled) 6.dp else 0.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = IslamicGreenPrimary.copy(alpha = 0.28f),
                spotColor = IslamicGreenPrimary.copy(alpha = 0.32f)
            ),
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SalatiSectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector? = null
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(0.8.dp, contentColor.copy(alpha = 0.14f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(5.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Signature SALATI (صلاتي) Premium Islamic Green 3D gradient (zero gold).
 */
fun timeOfDayHeroBrush(now: LocalTime = LocalTime.now()): Brush {
    val colors = when (now.hour) {
        in 4..6 -> listOf(IslamicGreenDarkest, IslamicGreenDeep, IslamicGreenPrimary)
        in 7..16 -> listOf(IslamicGreenDeep, IslamicGreenPrimary, IslamicGreenBright)
        else -> listOf(IslamicGreenDarkest, Color(0xFF08422B), IslamicGreenPrimary)
    }
    return Brush.linearGradient(colors = colors)
}
