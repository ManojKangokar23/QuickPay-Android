package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.models.ThemeMode

private val QuickPayLightColorScheme = lightColorScheme(
    primary = BrandDeepPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE9E0FF),
    onPrimaryContainer = Color(0xFF1E0854),
    secondary = BrandIndigo,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E6FF),
    onSecondaryContainer = Color(0xFF130B4D),
    tertiary = BrandElectricBlue,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFDEE9FF),
    onTertiaryContainer = Color(0xFF0A2A66),
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    outlineVariant = Color(0xFFEBE6F8),
    error = BrandError,
    onError = Color.White
)

private val QuickPayDarkColorScheme = darkColorScheme(
    primary = Color(0xFF8C66FF),
    onPrimary = Color(0xFF170742),
    primaryContainer = BrandDeepPurple,
    onPrimaryContainer = DarkTextPrimary,
    secondary = Color(0xFF7D8EFF),
    onSecondary = Color(0xFF0F093D),
    secondaryContainer = BrandIndigo,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = BrandElectricBlue,
    onTertiary = Color(0xFF051A44),
    tertiaryContainer = Color(0xFF1C3872),
    onTertiaryContainer = Color(0xFFDEE9FF),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF2D2A44),
    error = Color(0xFFFF6B6E),
    onError = Color(0xFF3E0407)
)

val QuickPayShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun QuickPayTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = if (useDark) QuickPayDarkColorScheme else QuickPayLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = QuickPayTypography,
        shapes = QuickPayShapes,
        content = content
    )
}
