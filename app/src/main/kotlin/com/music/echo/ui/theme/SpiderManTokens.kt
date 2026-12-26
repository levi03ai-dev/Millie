package echo.music.iad1tya.ui.theme

import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CutCornerShape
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

val SpiderRed = Color(0xFFFF2A3C)
val SpiderCyan = Color(0xFF00E5FF)
val SpiderMagenta = Color(0xFFFF2E97)

@Immutable
data class SpiderManTokens(
  val isDark: Boolean,
  val canvas: Color,
  val surface1: Color,
  val surface2: Color,
  val border: Color,
  val glowBorder: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val textMuted: Color,
  val accentRed: Color = SpiderRed,
  val accentCyan: Color = SpiderCyan,
  val accentMagenta: Color = SpiderMagenta,
  val cornerCut: Dp = 12.dp,
  val smallCornerCut: Dp = 8.dp,
  val borderWidth: Dp = 1.dp,
) {
  val cardShape: CornerBasedShape
    get() =
      CutCornerShape(topStart = cornerCut, bottomEnd = cornerCut, topEnd = 2.dp, bottomStart = 2.dp)

  val pillShape: CornerBasedShape
    get() = CutCornerShape(smallCornerCut)
}

/** Miles Morales / Spider-Verse dark palette: matte OLED black with crimson neon & cyan/magenta glitch accents. */
val SpiderManDarkTokens =
  SpiderManTokens(
    isDark = true,
    canvas = Color(0xFF09090D),
    surface1 = Color(0xFF12121A),
    surface2 = Color(0xFF1B1B28),
    border = Color(0xFF2B283C),
    glowBorder = SpiderRed.copy(alpha = 0.65f),
    textPrimary = Color(0xFFF7F7FA),
    textSecondary = Color(0xFFA0A0B8),
    textMuted = Color(0xFF605F78),
  )

/** Crisp comic-paper light palette with high-contrast crimson, electric cyan, and deep magenta. */
val SpiderManLightTokens =
  SpiderManTokens(
    isDark = false,
    canvas = Color(0xFFF7F5F2),
    surface1 = Color(0xFFFFFFFF),
    surface2 = Color(0xFFECE8F0),
    border = Color(0xFFD0C9DC),
    glowBorder = Color(0xFFD91628).copy(alpha = 0.65f),
    textPrimary = Color(0xFF101016),
    textSecondary = Color(0xFF52506A),
    textMuted = Color(0xFF8884A0),
    accentRed = Color(0xFFD91628),
    accentCyan = Color(0xFF0097B2),
    accentMagenta = Color(0xFFC2185B),
  )

object SpiderManTextStyles {
  val displayHeader =
    TextStyle(
      fontFamily = NothingFonts.Sans,
      fontWeight = FontWeight.Black,
      fontSize = 26.sp,
      lineHeight = 32.sp,
      letterSpacing = 0.06.em,
    )

  val screenTitle =
    TextStyle(
      fontFamily = NothingFonts.Sans,
      fontWeight = FontWeight.ExtraBold,
      fontSize = 20.sp,
      lineHeight = 26.sp,
      letterSpacing = 0.05.em,
    )

  val sectionHeader =
    TextStyle(
      fontFamily = NothingFonts.Sans,
      fontWeight = FontWeight.ExtraBold,
      fontSize = 12.sp,
      lineHeight = 16.sp,
      letterSpacing = 0.14.em,
    )

  val trackTitle =
    TextStyle(
      fontFamily = NothingFonts.Sans,
      fontWeight = FontWeight.Bold,
      fontSize = 15.sp,
      lineHeight = 20.sp,
      letterSpacing = 0.1.sp,
    )

  val monoTimer =
    TextStyle(
      fontFamily = NothingFonts.Mono,
      fontWeight = FontWeight.SemiBold,
      fontSize = 12.sp,
      lineHeight = 16.sp,
      letterSpacing = 0.4.sp,
      fontFeatureSettings = "tnum",
    )

  val badge =
    TextStyle(
      fontFamily = NothingFonts.Mono,
      fontWeight = FontWeight.Bold,
      fontSize = 10.sp,
      lineHeight = 14.sp,
      letterSpacing = 0.9.sp,
      fontFeatureSettings = "tnum",
    )
}

object SpiderManMotion {
  fun <T> snappySpring() = spring<T>(dampingRatio = 0.76f, stiffness = 640f)

  const val FastDurationMs = 135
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
      primaryContainer = t.accentRed.copy(alpha = 0.18f),
      onPrimaryContainer = t.accentRed,
      inversePrimary = t.canvas,
      secondary = t.accentCyan,
      onSecondary = Color(0xFF041418),
      secondaryContainer = t.accentCyan.copy(alpha = 0.16f),
      onSecondaryContainer = t.accentCyan,
      tertiary = t.accentMagenta,
      onTertiary = Color.White,
      tertiaryContainer = t.accentMagenta.copy(alpha = 0.18f),
      onTertiaryContainer = t.accentMagenta,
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
      errorContainer = t.accentMagenta.copy(alpha = 0.2f),
      onErrorContainer = t.accentMagenta,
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
      primaryContainer = t.accentRed.copy(alpha = 0.12f),
      onPrimaryContainer = t.accentRed,
      inversePrimary = t.surface1,
      secondary = t.accentCyan,
      onSecondary = Color.White,
      secondaryContainer = t.accentCyan.copy(alpha = 0.14f),
      onSecondaryContainer = t.accentCyan,
      tertiary = t.accentMagenta,
      onTertiary = Color.White,
      tertiaryContainer = t.accentMagenta.copy(alpha = 0.12f),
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
      errorContainer = t.accentRed.copy(alpha = 0.12f),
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
        fontFamily = NothingFonts.Sans,
        fontWeight = FontWeight.Black,
        fontSize = 40.sp,
        lineHeight = 46.sp,
        letterSpacing = 0.04.em,
      ),
    displayMedium =
      TextStyle(
        fontFamily = NothingFonts.Sans,
        fontWeight = FontWeight.Black,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = 0.04.em,
      ),
    displaySmall =
      TextStyle(
        fontFamily = NothingFonts.Sans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.05.em,
      ),
    headlineLarge =
      TextStyle(
        fontFamily = NothingFonts.Sans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.04.em,
      ),
    headlineMedium =
      TextStyle(
        fontFamily = NothingFonts.Sans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.04.em,
      ),
    headlineSmall =
      TextStyle(
        fontFamily = NothingFonts.Sans,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.03.em,
      ),
    titleLarge =
      TextStyle(
        fontFamily = NothingFonts.Sans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.03.em,
      ),
    titleMedium =
      TextStyle(
        fontFamily = NothingFonts.Sans,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp,
      ),
    titleSmall =
      TextStyle(
        fontFamily = NothingFonts.Sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.15.sp,
      ),
    bodyLarge =
      TextStyle(
        fontFamily = NothingFonts.Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp,
      ),
    bodyMedium =
      TextStyle(
        fontFamily = NothingFonts.Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
      ),
    bodySmall =
      TextStyle(
        fontFamily = NothingFonts.Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.15.sp,
      ),
    labelLarge =
      TextStyle(
        fontFamily = NothingFonts.Mono,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp,
        fontFeatureSettings = "tnum",
      ),
    labelMedium =
      TextStyle(
        fontFamily = NothingFonts.Mono,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.5.sp,
        fontFeatureSettings = "tnum",
      ),
    labelSmall =
      TextStyle(
        fontFamily = NothingFonts.Mono,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp,
        fontFeatureSettings = "tnum",
      ),
  )

fun spiderManShapes(): Shapes =
  Shapes(
    extraSmall = CutCornerShape(6.dp),
    small = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp, topEnd = 2.dp, bottomStart = 2.dp),
    medium = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 2.dp, bottomStart = 2.dp),
    large = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp, topEnd = 3.dp, bottomStart = 3.dp),
    extraLarge = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 4.dp, bottomStart = 4.dp),
  )
