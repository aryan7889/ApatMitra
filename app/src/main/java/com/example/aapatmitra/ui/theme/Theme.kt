package com.example.aapatmitra.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Primary Brand Colors
val CrimsonRed = Color(0xFFDC2626)
val CrimsonDark = Color(0xFFB91C1C)
val CrimsonGlow = Color(0xFFEF4444)
val CrimsonRedGlow = Color(0xFFEF4444)
val CrimsonSubtle = Color(0xFFFEE2E2)

// Clean Modern Light Theme Surfaces & Backgrounds
val AppLightBg = Color(0xFFF8FAFC)
val CardLightBg = Color(0xFFFFFFFF)
val CardLightElevated = Color(0xFFF1F5F9)
val CardLightBorder = Color(0xFFE2E8F0)

// Semantic Backwards-Compatible Tokens mapped to Bright Crisp Light Theme
val EmergencyDarkBg = Color(0xFFF8FAFC)
val CardDarkBg = Color(0xFFFFFFFF)
val CardSurfaceBorder = Color(0xFFE2E8F0)
val EmergencySurfaceDark = Color(0xFFFFFFFF)
val EmergencySurfaceElevatedDark = Color(0xFFF1F5F9)
val EmergencyBorderDark = Color(0xFFCBD5E1)

// Accent Colors
val AccentAmber = Color(0xFFD97706)
val AmberWarning = Color(0xFFD97706)
val AccentEmerald = Color(0xFF059669)
val EmeraldGreen = Color(0xFF059669)
val AccentCyan = Color(0xFF0284C7)
val EmergencyCyan = Color(0xFF0284C7)
val SlateGray = Color(0xFF64748B)

// Emergency Tokens
val EmergencyRedPrimary = Color(0xFFDC2626)
val EmergencyAmber = Color(0xFFD97706)
val EmergencyGreen = Color(0xFF059669)

// High-Contrast Light Mode Typography Tokens
val TextLightPrimary = Color(0xFF0F172A)
val TextLightSecondary = Color(0xFF64748B)
val TextDarkPrimary = Color(0xFF0F172A)
val TextDarkSecondary = Color(0xFF64748B)

val LightColorScheme = lightColorScheme(
    primary = CrimsonRed,
    onPrimary = Color.White,
    primaryContainer = CrimsonSubtle,
    onPrimaryContainer = CrimsonDark,
    secondary = AccentCyan,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0369A1),
    tertiary = AccentAmber,
    onTertiary = Color.White,
    background = AppLightBg,
    onBackground = Color(0xFF0F172A),
    surface = CardLightBg,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = CardLightElevated,
    onSurfaceVariant = Color(0xFF475569),
    outline = CardLightBorder,
    error = Color(0xFFDC2626),
    onError = Color.White
)

// Consistent rounded-corner scale used across cards, buttons, sheets and dialogs.
// Centralizing this here keeps every screen visually consistent without touching
// data/business logic anywhere else in the app.
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

// A calm, legible type scale. Slightly tighter letter-spacing on headlines and a
// touch of extra weight on titles gives the app a more "designed" feel instead of
// relying on ad-hoc fontSize/fontWeight combinations sprinkled through the screens.
val AppTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, lineHeight = 34.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, lineHeight = 30.sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 24.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 20.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 11.5.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 15.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 9.5.sp, lineHeight = 13.sp)
)

@Composable
fun AapatMitraTheme(
    darkTheme: Boolean = false, // Light Theme by default
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
