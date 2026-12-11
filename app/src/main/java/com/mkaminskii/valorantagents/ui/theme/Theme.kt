package com.mkaminskii.valorantagents.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

val ValorantRed = Color(0xFFFF4655)
val ValorantNavy = Color(0xFF0F1923)
val ValorantSurface = Color(0xFF1F2731)
val ValorantSurfaceVariant = Color(0xFF2C3540)
val ValorantOffWhite = Color(0xFFECE8E1)
val ValorantMuted = Color(0xFFB7BEC6)
val ValorantOutline = Color(0xFF5B6670)

private val ValorantColors = darkColorScheme(
    primary = ValorantRed,
    onPrimary = ValorantNavy,
    primaryContainer = ValorantSurfaceVariant,
    onPrimaryContainer = ValorantOffWhite,
    secondaryContainer = ValorantSurfaceVariant,
    onSecondaryContainer = ValorantOffWhite,
    background = ValorantNavy,
    onBackground = ValorantOffWhite,
    surface = ValorantNavy,
    onSurface = ValorantOffWhite,
    surfaceVariant = ValorantSurfaceVariant,
    onSurfaceVariant = ValorantMuted,
    surfaceContainer = ValorantSurface,
    surfaceContainerHigh = ValorantSurface,
    surfaceContainerHighest = ValorantSurfaceVariant,
    outline = ValorantOutline,
    error = ValorantRed,
)

private val defaultTypography = Typography()

private val ValorantTypography = Typography(
    headlineLarge = defaultTypography.headlineLarge.copy(fontWeight = FontWeight.Black),
    headlineMedium = defaultTypography.headlineMedium.copy(fontWeight = FontWeight.Black),
    titleLarge = defaultTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = defaultTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
    labelLarge = defaultTypography.labelLarge.copy(fontWeight = FontWeight.Bold),
)

@Composable
fun ValorantTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ValorantColors,
        typography = ValorantTypography,
        content = content,
    )
}
