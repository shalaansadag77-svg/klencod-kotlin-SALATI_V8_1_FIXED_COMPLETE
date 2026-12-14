package com.salatipro.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.salatipro.domain.model.AppColorAccent
import com.salatipro.domain.model.AppLanguage
import com.salatipro.domain.model.AppThemeMode

@Composable
fun SalatiProTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    accent: AppColorAccent = AppColorAccent.EMERALD,
    language: AppLanguage = AppLanguage.ARABIC,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val accentPrimary = Color(accent.primaryHex)
    val accentDeep = Color(accent.deepHex)

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = IslamicGreenSoft,
            onPrimary = Color(0xFF042619),
            primaryContainer = Color(0xFF103B2A),
            onPrimaryContainer = Color(0xFFD7F5E8),
            secondary = IslamicGreenBright,
            onSecondary = PureWhite,
            secondaryContainer = Color(0xFF14382A),
            onSecondaryContainer = Color(0xFFCFECE0),
            tertiary = Color(0xFF4CC99A),
            onTertiary = Color(0xFF042619),
            error = SoftRedAccent,
            onError = PureWhite,
            background = DarkBackground,
            onBackground = DarkOnSurface,
            surface = DarkSurface,
            onSurface = DarkOnSurface,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkOnSurfaceVariant,
            outline = DarkOutline
        )
    } else {
        lightColorScheme(
            primary = accentPrimary,
            onPrimary = PureWhite,
            primaryContainer = IslamicGreenTint,
            onPrimaryContainer = accentDeep,
            secondary = IslamicGreenDeep,
            onSecondary = PureWhite,
            secondaryContainer = LightSurfaceVariant,
            onSecondaryContainer = LightOnSurface,
            tertiary = IslamicGreenBright,
            onTertiary = PureWhite,
            error = SoftRedAccent,
            onError = PureWhite,
            background = LightBackground,
            onBackground = LightOnSurface,
            surface = LightSurface,
            onSurface = LightOnSurface,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightOnSurfaceVariant,
            outline = LightOutline
        )
    }

    val layoutDir = if (language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SalatiTypography,
            content = content
        )
    }
}
