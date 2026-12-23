package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class AlmanacExtendedColors(
    val forestDeep: Color = ForestDeep,
    val greenDark: Color = GreenDark,
    val antiqueGold: Color = AntiqueGold,
    val antiqueGoldMuted: Color = AntiqueGoldMuted,
    val hairline: Color = HairlineLinen,
    val vellum: Color = VellumTint,
    val terracotta: Color = TerracottaWarm,
    val amberDawn: Color = AmberDawn,
    val inkTertiary: Color = InkTertiary,
)

val LocalAlmanacColors = staticCompositionLocalOf { AlmanacExtendedColors() }

private val SalahLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = FolioWhite,
    primaryContainer = ForestDeep,
    onPrimaryContainer = WarmIvory,
    secondary = AntiqueGold,
    onSecondary = GreenDark,
    secondaryContainer = SoftCream,
    onSecondaryContainer = ForestDeep,
    tertiary = TerracottaWarm,
    onTertiary = FolioWhite,
    background = WarmIvory,
    onBackground = InkPrimary,
    surface = FolioWhite,
    onSurface = InkPrimary,
    surfaceVariant = SoftCream,
    onSurfaceVariant = InkSecondary,
    outline = HairlineLinen,
    outlineVariant = VellumTint,
    error = ErrorClay,
    onError = FolioWhite,
    errorContainer = ErrorCreamContainer,
    onErrorContainer = ErrorClay,
)

private val SalahShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(12.dp),
)

@Composable
fun SalahTimesTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalAlmanacColors provides AlmanacExtendedColors(),
    ) {
        MaterialTheme(
            colorScheme = SalahLightColorScheme,
            typography = SalahTypography,
            shapes = SalahShapes,
            content = content,
        )
    }
}

object AlmanacTheme {
    val extended: AlmanacExtendedColors
        @Composable get() = LocalAlmanacColors.current
}
