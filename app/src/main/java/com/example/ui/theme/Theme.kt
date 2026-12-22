package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val QasimLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavySurface,
    onPrimaryContainer = GoldLight,
    secondary = GoldPrimary,
    onSecondary = NavyDeep,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = NavyDeep,
    tertiary = EmeraldSuccess,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldSuccessBg,
    onTertiaryContainer = EmeraldSuccess,
    background = PaperWhite,
    onBackground = TextPrimary,
    surface = CardWhite,
    onSurface = TextPrimary,
    surfaceVariant = WarmSurface,
    onSurfaceVariant = TextSecondary,
    outline = SoftBorder,
    outlineVariant = Color(0xFFEEECE4),
    error = DiscountRed,
    onError = Color.White,
    errorContainer = DiscountRedBg,
    onErrorContainer = DiscountRed
)

private val QasimDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = NavyDeep,
    primaryContainer = NavySurface,
    onPrimaryContainer = GoldLight,
    secondary = GoldLight,
    onSecondary = NavyDeep,
    secondaryContainer = NavyMuted,
    onSecondaryContainer = GoldLight,
    tertiary = Color(0xFF4CC393),
    onTertiary = DarkBg,
    background = DarkBg,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    error = Color(0xFFF97066),
    onError = DarkBg
)

val QasimShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun QasimBookCenterTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) QasimDarkColorScheme else QasimLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = QasimTypography,
        shapes = QasimShapes,
        content = content
    )
}
