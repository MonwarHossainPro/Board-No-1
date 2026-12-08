package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SemanticColors(
    val redText: Color,
    val redBg: Color,
    val yellowText: Color,
    val yellowBg: Color,
    val greenText: Color,
    val greenBg: Color,
    val goldText: Color,
    val goldBg: Color,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val terracotta: Color,
    val terracottaBg: Color,
    val borderAccentA: Color,
    val borderAccentB: Color,
    val borderAccentC: Color
)

private val LightSemantic = SemanticColors(
    redText = RedTagLight,
    redBg = RedTagBgLight,
    yellowText = YellowTagLight,
    yellowBg = YellowTagBgLight,
    greenText = GreenTagLight,
    greenBg = GreenTagBgLight,
    goldText = GoldAccentLight,
    goldBg = GoldBgLight,
    heroStart = Color(0xFF14382E),
    heroMid = Color(0xFF1D4F40),
    heroEnd = Color(0xFF286653),
    terracotta = TerracottaWarm,
    terracottaBg = TerracottaSoft,
    borderAccentA = PinePrimary,
    borderAccentB = TerracottaWarm,
    borderAccentC = SageSoft
)

private val DarkSemantic = SemanticColors(
    redText = RedTagDark,
    redBg = RedTagBgDark,
    yellowText = YellowTagDark,
    yellowBg = YellowTagBgDark,
    greenText = GreenTagDark,
    greenBg = GreenTagBgDark,
    goldText = GoldAccentDark,
    goldBg = GoldBgDark,
    heroStart = Color(0xFF13241E),
    heroMid = Color(0xFF183229),
    heroEnd = Color(0xFF1E4035),
    terracotta = LuminousAmber,
    terracottaBg = Color(0xFF332013),
    borderAccentA = LuminousMint,
    borderAccentB = LuminousAmber,
    borderAccentC = Color(0xFF2DD4BF)
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemantic }

private val EditorialLightColorScheme = lightColorScheme(
    primary = PinePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCECE6),
    onPrimaryContainer = PineDeep,
    secondary = TerracottaWarm,
    onSecondary = Color.White,
    secondaryContainer = TerracottaSoft,
    onSecondaryContainer = Color(0xFF7C321C),
    tertiary = SageSoft,
    onTertiary = Color.White,
    background = AlabasterBg,
    onBackground = EspressoInk,
    surface = PorcelainCard,
    onSurface = EspressoInk,
    surfaceVariant = WarmLinenSurface,
    onSurfaceVariant = WarmStoneMuted,
    surfaceContainerLow = WarmLinenSurface,
    surfaceContainer = PorcelainCard,
    surfaceContainerHigh = PorcelainElevated,
    outline = WarmBorder,
    outlineVariant = WarmHairline,
    error = RedTagLight,
    onError = Color.White,
    errorContainer = RedTagBgLight,
    onErrorContainer = RedTagLight
)

private val ObsidianDarkColorScheme = darkColorScheme(
    primary = LuminousMint,
    onPrimary = Color(0xFF062618),
    primaryContainer = Color(0xFF16382A),
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = LuminousAmber,
    onSecondary = Color(0xFF2D1605),
    secondaryContainer = Color(0xFF332013),
    onSecondaryContainer = Color(0xFFFFEDD5),
    tertiary = Color(0xFF5EEAD4),
    onTertiary = Color(0xFF042F2E),
    background = ObsidianBg,
    onBackground = AlabasterInk,
    surface = CharcoalCard,
    onSurface = AlabasterInk,
    surfaceVariant = CharcoalSurface,
    onSurfaceVariant = CoolStoneMuted,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = CharcoalCard,
    surfaceContainerHigh = CharcoalElevated,
    outline = GlassBorderDark,
    outlineVariant = HairlineDark,
    error = RedTagDark,
    onError = Color(0xFF450A0A),
    errorContainer = RedTagBgDark,
    onErrorContainer = RedTagDark
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BoardQuranTrackerTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ObsidianDarkColorScheme else EditorialLightColorScheme
    val semantics = if (darkTheme) DarkSemantic else LightSemantic

    CompositionLocalProvider(LocalSemanticColors provides semantics) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
