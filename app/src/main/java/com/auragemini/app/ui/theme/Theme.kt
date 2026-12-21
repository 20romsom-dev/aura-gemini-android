package com.auragemini.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auragemini.app.data.ThemeMode

// Aurora Expressive Palette (UI UX Pro Max + Material 3 Expressive)
val AuroraViolet = Color(0xFF7C83FF)
val AuroraCyan = Color(0xFF38BDF8)
val AuroraMagenta = Color(0xFFE879F9)
val AuroraIndigo = Color(0xFF4F46E5)

val DeepObsidian = Color(0xFF090B14)
val DeepSurface = Color(0xFF111526)
val DeepSurfaceElevated = Color(0xFF1A2038)
val DeepOutline = Color(0xFF2B3455)

val PearlBackground = Color(0xFFF6F7FC)
val PearlSurface = Color(0xFFFFFFFF)
val PearlSurfaceVariant = Color(0xFFEBEEF9)
val PearlOutline = Color(0xFFD0D7EC)

private val AuraDarkColorScheme = darkColorScheme(
    primary = AuroraViolet,
    onPrimary = Color(0xFF0B0E22),
    primaryContainer = Color(0xFF242B5C),
    onPrimaryContainer = Color(0xFFE0E4FF),
    secondary = AuroraCyan,
    onSecondary = Color(0xFF042230),
    secondaryContainer = Color(0xFF0E3347),
    onSecondaryContainer = Color(0xFFC9EEFF),
    tertiary = AuroraMagenta,
    onTertiary = Color(0xFF2F0835),
    background = DeepObsidian,
    onBackground = Color(0xFFF1F5F9),
    surface = DeepSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = DeepSurfaceElevated,
    onSurfaceVariant = Color(0xFFA7B3D1),
    outline = DeepOutline,
    error = Color(0xFFFF6B81),
    onError = Color(0xFF310710),
    errorContainer = Color(0xFF4A101E),
    onErrorContainer = Color(0xFFFFD9DF)
)

private val AuraLightColorScheme = lightColorScheme(
    primary = AuroraIndigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E3FF),
    onPrimaryContainer = Color(0xFF111859),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9F2FF),
    onSecondaryContainer = Color(0xFF062C42),
    tertiary = Color(0xFFA21CAF),
    onTertiary = Color.White,
    background = PearlBackground,
    onBackground = Color(0xFF0F172A),
    surface = PearlSurface,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = PearlSurfaceVariant,
    onSurfaceVariant = Color(0xFF475569),
    outline = PearlOutline,
    error = Color(0xFFDC2626),
    onError = Color.White
)

// Expressive Material 3 Shapes
val AuraShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

val AuraTypography = Typography(
    displaySmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.5.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun AuraGeminiTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) AuraDarkColorScheme else AuraLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AuraTypography,
        shapes = AuraShapes,
        content = content
    )
}
