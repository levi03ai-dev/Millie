package echo.music.iad1tya.ui.theme

import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import echo.music.iad1tya.R

val SpiderRed = Color(0xFFFF2A3C)
val SpiderCyan = Color(0xFF00E5FF)
val SpiderMagenta = Color(0xFFFF2E97)

/** Distinct geometric display & body font family for Spider-Verse (variable Outfit 400..900). */
object SpiderManFonts {
  @OptIn(ExperimentalTextApi::class)
  val Sans: FontFamily =
    FontFamily(
      Font(
        resId = R.font.outfit,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
      ),
      Font(
        resId = R.font.outfit,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
      ),
      Font(
        resId = R.font.outfit,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600)),
      ),
      Font(
        resId = R.font.outfit,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700)),
      ),
      Font(
        resId = R.font.outfit,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(800)),
      ),
      Font(
        resId = R.font.outfit,
        weight = FontWeight.Black,
        variationSettings = FontVariation.Settings(FontVariation.weight(900)),
      ),
    )
}

/**
 * Distinct Miles Morales / Spider-Verse comic-panel design tokens.
 * Unlike Cyberpunk's chamfered CutCornerShape HUD, Spider-Verse uses bold rounded comic panels,
 * full pills, crisp ink outlines, and hard offset chromatic drop shadows.
 */
@Immutable
data class SpiderManTokens(
  val isDark: Boolean,
  val canvas: Color,
  val surface1: Color,
  val surface2: Color,
  val border: Color,
  val inkBorder: Color,
  val glowBorder: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val textMuted: Color,
  val accentRed: Color = SpiderRed,
  val accentCyan: Color = SpiderCyan,
  val accentMagenta: Color = SpiderMagenta,
  val cardRadius: Dp = 20.dp,
  val pillRadius: Dp = 999.dp,
  val borderWidth: Dp = 1.6.dp,
) {
  val cardShape: CornerBasedShape
    get() = RoundedCornerShape(cardRadius)

  val pillShape: CornerBasedShape
    get() = RoundedCornerShape(pillRadius)
}

/** Miles Morales / Spider-Verse dark palette: matte OLED black with crimson neon & cyan/magenta glitch accents. */
val SpiderManDarkTokens =
  SpiderManTokens(
    isDark = true,
    canvas = Color(0xFF09090D),
    surface1 = Color(0xFF13131C),
    surface2 = Color(0xFF1D1D2B),
    border = Color(0xFF2D2A42),
    inkBorder = Color(0xFF3E385C),
    glowBorder = SpiderRed.copy(alpha = 0.78f),
    textPrimary = Color(0xFFF7F7FA),
    textSecondary = Color(0xFFA7A6BE),
    textMuted = Color(0xFF666580),
  )

/** Crisp comic-paper light palette with ink-black outlines and high-contrast crimson/cyan/magenta. */
val SpiderManLightTokens =
  SpiderManTokens(
    isDark = false,
    canvas = Color(0xFFEFEAE4),
    surface1 = Color(0xFFFFFFFF),
    surface2 = Color(0xFFECE8F0),
    border = Color(0xFFC9C1D6),
    inkBorder = Color(0xFF161522),
    glowBorder = Color(0xFFD91628).copy(alpha = 0.85f),
    textPrimary = Color(0xFF101016),
    textSecondary = Color(0xFF4D4B63),
    textMuted = Color(0xFF817E99),
    accentRed = Color(0xFFD91628),
    accentCyan = Color(0xFF0097B2),
    accentMagenta = Color(0xFFC2185B),
  )

object SpiderManTextStyles {
  val displayHeader =
    TextStyle(
      fontFamily = SpiderManFonts.Sans,
      fontWeight = FontWeight.Black,
      fontSize = 27.sp,
      lineHeight = 32.sp,
      letterSpacing = (-0.01).em,
    )

  val screenTitle =
    TextStyle(
      fontFamily = SpiderManFonts.Sans,
      fontWeight = FontWeight.Black,
      fontSize = 20.sp,
      lineHeight = 25.sp,
      letterSpacing = 0.01.em,
    )

  val sectionHeader =
    TextStyle(
      fontFamily = SpiderManFonts.Sans,
      fontWeight = FontWeight.Black,
      fontSize = 12.sp,
      lineHeight = 16.sp,
      letterSpacing = 0.08.em,
    )

  val trackTitle =
    TextStyle(
      fontFamily = SpiderManFonts.Sans,
      fontWeight = FontWeight.Bold,
      fontSize = 15.sp,
      lineHeight = 20.sp,
      letterSpacing = 0.05.sp,
    )

  val body =
    TextStyle(
      fontFamily = SpiderManFonts.Sans,
      fontWeight = FontWeight.Medium,
      fontSize = 13.sp,
      lineHeight = 18.sp,
      letterSpacing = 0.05.sp,
    )

  val monoTimer =
    TextStyle(
      fontFamily = SpiderManFonts.Sans,
      fontWeight = FontWeight.Bold,
      fontSize = 12.sp,
      lineHeight = 16.sp,
      letterSpacing = 0.2.sp,
      fontFeatureSettings = "tnum",
    )

  val badge =
    TextStyle(
      fontFamily = SpiderManFonts.Sans,
      fontWeight = FontWeight.Black,
      fontSize = 10.sp,
      lineHeight = 13.sp,
      letterSpacing = 0.65.sp,
    )
}

object SpiderManMotion {
  fun <T> snappySpring() = spring<T>(dampingRatio = 0.72f, stiffness = 580f)

  const val FastDurationMs = 140
}

val LocalIsSpiderManTheme = staticCompositionLocalOf { false }
val LocalSpiderManTokens = staticCompositionLocalOf { SpiderManDarkTokens }

val MaterialTheme.isSpiderManTheme: Boolean
  @Composable @ReadOnlyComposable get() = LocalIsSpiderManTheme.current

val MaterialTheme.spiderMan: SpiderManTokens
  @Composable @ReadOnlyComposable get() = LocalSpiderManTokens.current

fun spiderManColorScheme(darkTheme: Boolean): ColorScheme {
  val t = if (darkTheme) SpiderManDarkTokens else SpiderManLightTokens
  return if (darkTheme) {
    darkColorScheme(
      primary = t.accentRed,
      onPrimary = Color.White,
      primaryContainer = t.accentRed.copy(alpha = 0.20f).compositeOver(t.surface1),
      onPrimaryContainer = t.textPrimary,
      inversePrimary = t.canvas,
      secondary = t.accentCyan,
      onSecondary = Color(0xFF041418),
      secondaryContainer = t.accentCyan.copy(alpha = 0.16f).compositeOver(t.surface1),
      onSecondaryContainer = t.textPrimary,
      tertiary = t.accentMagenta,
      onTertiary = Color.White,
      tertiaryContainer = t.accentMagenta.copy(alpha = 0.18f).compositeOver(t.surface1),
      onTertiaryContainer = t.textPrimary,
      background = t.canvas,
      onBackground = t.textPrimary,
      surface = t.canvas,
      onSurface = t.textPrimary,
      surfaceVariant = t.surface2,
      onSurfaceVariant = t.textSecondary,
      surfaceTint = Color.Transparent,
      inverseSurface = t.textPrimary,
      inverseOnSurface = t.canvas,
      error = t.accentMagenta,
      onError = Color.White,
      errorContainer = t.accentMagenta.copy(alpha = 0.2f).compositeOver(t.surface1),
      onErrorContainer = t.textPrimary,
      outline = t.border,
      outlineVariant = t.border,
      scrim = Color.Black.copy(alpha = 0.80f),
      surfaceBright = t.surface2,
      surfaceDim = t.canvas,
      surfaceContainerLowest = t.canvas,
      surfaceContainerLow = t.surface1,
      surfaceContainer = t.surface1,
      surfaceContainerHigh = t.surface2,
      surfaceContainerHighest = t.surface2,
    )
  } else {
    lightColorScheme(
      primary = t.accentRed,
      onPrimary = Color.White,
      primaryContainer = t.accentRed.copy(alpha = 0.14f).compositeOver(t.surface1),
      onPrimaryContainer = t.accentRed,
      inversePrimary = t.surface1,
      secondary = t.accentCyan,
      onSecondary = Color.White,
      secondaryContainer = t.accentCyan.copy(alpha = 0.16f).compositeOver(t.surface1),
      onSecondaryContainer = t.textPrimary,
      tertiary = t.accentMagenta,
      onTertiary = Color.White,
      tertiaryContainer = t.accentMagenta.copy(alpha = 0.14f).compositeOver(t.surface1),
      onTertiaryContainer = t.accentMagenta,
      background = t.canvas,
      onBackground = t.textPrimary,
      surface = t.canvas,
      onSurface = t.textPrimary,
      surfaceVariant = t.surface2,
      onSurfaceVariant = t.textSecondary,
      surfaceTint = Color.Transparent,
      inverseSurface = t.textPrimary,
      inverseOnSurface = t.surface1,
      error = t.accentRed,
      onError = Color.White,
      errorContainer = t.accentRed.copy(alpha = 0.12f).compositeOver(t.surface1),
      onErrorContainer = t.accentRed,
      outline = t.border,
      outlineVariant = t.border,
      scrim = Color.Black.copy(alpha = 0.45f),
      surfaceBright = t.surface1,
      surfaceDim = t.surface2,
      surfaceContainerLowest = t.surface1,
      surfaceContainerLow = t.surface1,
      surfaceContainer = t.surface1,
      surfaceContainerHigh = t.surface2,
      surfaceContainerHighest = t.surface2,
    )
  }
}

fun spiderManTypography(): Typography =
  Typography(
    displayLarge =
      TextStyle(
        fontFamily = SpiderManFonts.Sans,
        fontWeight = FontWeight.Black,
        fontSize = 40.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.02).em,
      ),
    displayMedium =
      TextStyle(
        fontFamily = SpiderManFonts.Sans,
        fontWeight = FontWeight.Black,
        fontSize = 32.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.015).em,
      ),
    displaySmall =
      TextStyle(
        fontFamily = SpiderManFonts.Sans,
        fontWeight = FontWeight.Black,
        fontSize = 25.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.01).em,
      ),
    headlineLarge =
      TextStyle(
        fontFamily = SpiderManFonts.Sans,
        fontWeight = FontWeight.Black,
        fontSize = 22.sp,
        lineHeight = 27.sp,
        letterSpacing = 0.em,
      ),
    headlineMedium =
      TextStyle(
        fontFamily = SpiderManFonts.Sans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.em,
      ),
    headlineSmall =
      TextStyle(
        fontFamily = SpiderManFonts.Sans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.01.em,
      ),
    titleLarge =
      TextStyle(
        fontFamily = SpiderManFonts.Sans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.01.em,
      ),
    titleMedium =
      TextStyle(
        fontFamily = SpiderManFonts.Sans,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.sp,
      ),
    titleSmall =
      TextStyle(
        fontFamily = SpiderManFonts.Sans,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.05.sp,
      ),
    bodyLarge =
      TextStyle(
        fontFamily = SpiderManFonts.Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.05.sp,
      ),
    bodyMedium =
      TextStyle(
        fontFamily = SpiderManFonts.Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.05.sp,
      ),
    bodySmall =
      TextStyle(
        fontFamily = SpiderManFonts.Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp,
      ),
    labelLarge =
      TextStyle(
        fontFamily = SpiderManFonts.Sans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.35.sp,
        fontFeatureSettings = "tnum",
      ),
    labelMedium =
      TextStyle(
        fontFamily = SpiderManFonts.Sans,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.4.sp,
        fontFeatureSettings = "tnum",
      ),
    labelSmall =
      TextStyle(
        fontFamily = SpiderManFonts.Sans,
        fontWeight = FontWeight.Black,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.6.sp,
        fontFeatureSettings = "tnum",
      ),
  )

fun spiderManShapes(): Shapes =
  Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )
