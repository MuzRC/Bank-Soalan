package com.muz.banksoalan.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val SkyBlue = Color(0xFF29B6F6)
val DeepSkyBlue = Color(0xFF0288D1)
val SunnyYellow = Color(0xFFFFCA28)
val WarmOrange = Color(0xFFFF7043)
val MintGreen = Color(0xFF26A69A)
val SoftPurple = Color(0xFF7E57C2)
val CreamBackground = Color(0xFFFFFBF2)
val CardWhite = Color(0xFFFFFFFF)
val InkDark = Color(0xFF263238)
val InkMuted = Color(0xFF607D8B)

private val KidsCheerfulColorScheme = lightColorScheme(
    primary = SkyBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE1F5FE),
    onPrimaryContainer = DeepSkyBlue,
    secondary = WarmOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE0B2),
    onSecondaryContainer = Color(0xFFBF360C),
    tertiary = MintGreen,
    onTertiary = Color.White,
    background = CreamBackground,
    onBackground = InkDark,
    surface = CardWhite,
    onSurface = InkDark,
    surfaceVariant = Color(0xFFF3EFE6),
    onSurfaceVariant = InkMuted
)

private val KidsTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        color = InkDark
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        color = InkDark
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = InkDark
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = InkDark
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = InkMuted
    )
)

@Composable
fun BankSoalanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KidsCheerfulColorScheme,
        typography = KidsTypography,
        content = content
    )
}
