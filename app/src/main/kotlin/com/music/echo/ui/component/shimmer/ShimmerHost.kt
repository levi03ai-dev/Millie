package echo.music.iad1tya.ui.component.shimmer

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.valentinilk.shimmer.defaultShimmerTheme
import com.valentinilk.shimmer.shimmer
import echo.music.iad1tya.ui.component.SpiderManEmblemCanvas
import echo.music.iad1tya.ui.component.spiderManComicBorder
import echo.music.iad1tya.ui.theme.isSpiderManTheme
import echo.music.iad1tya.ui.theme.spiderMan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Smooth sinusoidal easing so breathing/shimmer loops turn gently with zero snap. */
private val SmoothBreathEasing = CubicBezierEasing(0.37f, 0f, 0.63f, 1f)

/** Precomputed 8-spoke unit vectors (shared across skeletons & indicators, zero per-frame trig). */
private val WebSpokeCos8 = FloatArray(8) { i -> cos(i * (PI / 4.0)).toFloat() }
private val WebSpokeSin8 = FloatArray(8) { i -> sin(i * (PI / 4.0)).toFloat() }

private val DefaultSpiderRed = Color(0xFFE62429)
private val DefaultSpiderCyan = Color(0xFF00B8E6)
private val DefaultSpiderInk = Color(0xFF12131A)

@Composable
fun ShimmerHost(
  modifier: Modifier = Modifier,
  horizontalAlignment: Alignment.Horizontal = Alignment.Start,
  verticalArrangement: Arrangement.Vertical = Arrangement.Top,
  content: @Composable ColumnScope.() -> Unit,
) {
  Column(
    horizontalAlignment = horizontalAlignment,
    verticalArrangement = verticalArrangement,
    modifier = modifier.shimmer(),
    content = content,
  )
}

@Composable
fun getShimmerTheme(): com.valentinilk.shimmer.ShimmerTheme {
  val isSpiderMan = MaterialTheme.isSpiderManTheme
  val spider = MaterialTheme.spiderMan
  val surfaceColor = MaterialTheme.colorScheme.surface
  val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
  val isDark = if (isSpiderMan) spider.isDark else surfaceColor.luminance() < 0.5f
  val accentRed = if (isSpiderMan) spider.accentRed else DefaultSpiderRed
  val base = if (isSpiderMan) spider.surface2 else surfaceVariant
  return remember(isDark, base, accentRed) {
    val edge = base.copy(alpha = 0.28f)
    val mid = accentRed.copy(alpha = if (isDark) 0.16f else 0.11f)
    val peak = accentRed.copy(alpha = if (isDark) 0.30f else 0.21f)
    defaultShimmerTheme.copy(
      animationSpec =
        infiniteRepeatable(
          animation =
            tween(
              durationMillis = 1150,
              easing = SmoothBreathEasing,
              delayMillis = 0,
            ),
          repeatMode = RepeatMode.Restart,
        ),
      shaderColors = listOf(edge, mid, peak, mid, edge),
      shaderColorStops = listOf(0.0f, 0.28f, 0.50f, 0.72f, 1.0f),
    )
  }
}

/**
 * Shared cached radial web + halftone hero panel artwork.
 * Built once per size change via [drawWithCache]; animated purely via GPU [graphicsLayer] alpha.
 */
@Composable
private fun SpiderHeroWebBackdrop(
  webColor: Color,
  dotColor: Color,
  pulseState: State<Float>,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .graphicsLayer { alpha = 0.30f + 0.54f * pulseState.value }
        .drawWithCache {
          val cx = size.width * 0.5f
          val cy = size.height * 0.5f
          val maxR = minOf(size.width, size.height) * 0.46f
          val lineStroke = 1.dp.toPx()
          val ringStroke = Stroke(width = lineStroke)
          val spokeEnds =
            Array(8) { i ->
              Offset(cx + WebSpokeCos8[i] * maxR, cy + WebSpokeSin8[i] * maxR)
            }
          val ringRadii = floatArrayOf(maxR * 0.36f, maxR * 0.65f, maxR * 0.94f)
          val step = 12.dp.toPx()
          val baseX = 10.dp.toPx()
          val baseY = size.height - 10.dp.toPx()
          val baseDotR = 2.4.dp.toPx()
          val dots =
            buildList(30) {
              for (r in 0..4) {
                for (c in 0..5) {
                  val t = 1f - ((r + c) / 10f).coerceIn(0f, 1f)
                  if (t > 0.04f) {
                    add(
                      Triple(
                        Offset(baseX + c * step, baseY - r * step),
                        baseDotR * t,
                        dotColor.copy(alpha = dotColor.alpha * t),
                      ),
                    )
                  }
                }
              }
            }
          val center = Offset(cx, cy)
          onDrawBehind {
            for (end in spokeEnds) {
              drawLine(color = webColor, start = center, end = end, strokeWidth = lineStroke)
            }
            for (radius in ringRadii) {
              drawCircle(color = webColor, radius = radius, center = center, style = ringStroke)
            }
            for ((pos, radius, color) in dots) {
              drawCircle(color = color, radius = radius, center = pos)
            }
          }
        },
  )
}

/**
 * Default app loading skeleton featuring the smooth, zero-recomposition Spider-Man web & pulsing
 * crimson spider crest animation across all themes. Reads animation state strictly in
 * [graphicsLayer] so the skeleton tree composes once and animates smoothly at 120fps on the GPU.
 */
@Composable
fun HomeLoadingSkeleton(modifier: Modifier = Modifier) {
  val isSpiderMan = MaterialTheme.isSpiderManTheme
  val spider = MaterialTheme.spiderMan
  val isDark = if (isSpiderMan) spider.isDark else MaterialTheme.colorScheme.surface.luminance() < 0.5f
  val accentRed = if (isSpiderMan) spider.accentRed else DefaultSpiderRed
  val webBase =
    if (isSpiderMan) (if (spider.isDark) spider.accentCyan else spider.inkBorder)
    else (if (isDark) DefaultSpiderCyan else DefaultSpiderInk)
  val cardSurface = if (isSpiderMan) spider.surface1 else MaterialTheme.colorScheme.surfaceContainerLow
  val baseColor = if (isSpiderMan) spider.surface2 else MaterialTheme.colorScheme.surfaceVariant
  val barColor = if (isSpiderMan) spider.border else MaterialTheme.colorScheme.outlineVariant
  val heroShape = if (isSpiderMan) spider.cardShape else RoundedCornerShape(20.dp)
  val tileShape = if (isSpiderMan) spider.cardShape else RoundedCornerShape(14.dp)
  val cardShape = if (isSpiderMan) spider.cardShape else RoundedCornerShape(12.dp)
  val chipShadowColor =
    if (isSpiderMan) accentRed.copy(alpha = if (isDark) 0.35f else 0.28f) else Color.Transparent
  val heroShadowColor =
    if (isSpiderMan) accentRed.copy(alpha = if (isDark) 0.48f else 0.40f) else Color.Transparent

  val transition = rememberInfiniteTransition(label = "home_skeleton_pulse")
  val pulseAlphaState =
    transition.animateFloat(
      initialValue = 0.42f,
      targetValue = 0.86f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1050, easing = SmoothBreathEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_alpha",
    )

  @Composable
  fun PulseBlock(blockModifier: Modifier, shape: Shape = RoundedCornerShape(12.dp)) {
    Box(
      modifier =
        blockModifier
          .then(
            if (isSpiderMan)
              Modifier.spiderManComicBorder(
                shape = shape,
                highlighted = false,
                offsetDp = 1.8.dp,
                strokeWidthDp = 1.4.dp,
                shadowColorOverride = chipShadowColor,
              )
            else Modifier,
          )
          .graphicsLayer { alpha = pulseAlphaState.value }
          .clip(shape)
          .background(baseColor),
    )
  }

  Column(
    modifier = modifier.fillMaxWidth().padding(top = 8.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    // Filter chips strip
    val chipHeight = if (isSpiderMan) 30.dp else 32.dp
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      PulseBlock(Modifier.size(chipHeight), CircleShape)
      PulseBlock(Modifier.width(74.dp).height(chipHeight), CircleShape)
      PulseBlock(Modifier.width(88.dp).height(chipHeight), CircleShape)
      PulseBlock(Modifier.width(68.dp).height(chipHeight), CircleShape)
      PulseBlock(Modifier.width(82.dp).height(chipHeight), CircleShape)
    }

    // Default Spider-Man hero web & pulsing spider crest panel across all themes
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp)
          .height(236.dp)
          .then(
            if (isSpiderMan)
              Modifier.spiderManComicBorder(
                shape = heroShape,
                highlighted = false,
                offsetDp = 2.5.dp,
                strokeWidthDp = 1.6.dp,
                shadowColorOverride = heroShadowColor,
              )
            else Modifier,
          )
          .clip(heroShape)
          .background(cardSurface),
    ) {
      SpiderHeroWebBackdrop(
        webColor = webBase.copy(alpha = 0.22f),
        dotColor = accentRed.copy(alpha = 0.16f),
        pulseState = pulseAlphaState,
      )
      SpiderManEmblemCanvas(
        color = accentRed,
        modifier = Modifier.size(56.dp).graphicsLayer {
          val p = pulseAlphaState.value
          alpha = 0.50f + 0.50f * p
          val s = 0.94f + 0.08f * p
          scaleX = s
          scaleY = s
        },
      )
    }

    // Compact 2x2 shortcut tiles placeholder
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      repeat(2) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          repeat(2) {
            Row(
              modifier =
                Modifier.weight(1f)
                  .height(56.dp)
                  .then(
                    if (isSpiderMan)
                      Modifier.spiderManComicBorder(
                        shape = tileShape,
                        highlighted = false,
                        offsetDp = 1.8.dp,
                        strokeWidthDp = 1.4.dp,
                        shadowColorOverride = chipShadowColor,
                      )
                    else Modifier,
                  )
                  .graphicsLayer { alpha = pulseAlphaState.value }
                  .clip(tileShape)
                  .background(baseColor.copy(alpha = if (isSpiderMan) 0.9f else 0.55f))
                  .padding(end = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(modifier = Modifier.size(56.dp).background(baseColor))
              Box(
                modifier =
                  Modifier.weight(1f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(barColor),
              )
            }
          }
        }
      }
    }

    // Horizontal album shelf placeholder
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      PulseBlock(
        Modifier.padding(horizontal = 16.dp).width(160.dp).height(22.dp),
        if (isSpiderMan) CircleShape else RoundedCornerShape(8.dp),
      )
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        repeat(3) {
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            PulseBlock(Modifier.fillMaxWidth().aspectRatio(1f), cardShape)
            PulseBlock(Modifier.fillMaxWidth(0.85f).height(12.dp), RoundedCornerShape(6.dp))
            PulseBlock(Modifier.fillMaxWidth(0.55f).height(10.dp), RoundedCornerShape(5.dp))
          }
        }
      }
    }
  }
}

/**
 * Default app loading indicator: radial spider web + pulsing crimson spider crest.
 * Used across all themes; reads animation state strictly in draw/layer phases for 120fps.
 */
@Composable
fun SpiderManLoadingIndicator(
  modifier: Modifier = Modifier,
  size: Dp = 44.dp,
  color: Color? = null,
) {
  val isSpiderMan = MaterialTheme.isSpiderManTheme
  val spider = MaterialTheme.spiderMan
  val isDark = if (isSpiderMan) spider.isDark else MaterialTheme.colorScheme.surface.luminance() < 0.5f
  val accentRed = if (isSpiderMan) spider.accentRed else DefaultSpiderRed
  val webColor =
    (if (isSpiderMan) {
      if (spider.isDark) spider.accentCyan else spider.inkBorder
    } else {
      if (isDark) DefaultSpiderCyan else DefaultSpiderInk
    }).copy(alpha = 0.30f)

  val transition = rememberInfiniteTransition(label = "spider_loading_indicator")
  val pulseState =
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 950, easing = SmoothBreathEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "spider_loading_pulse",
    )

  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier.size(size),
  ) {
    Canvas(
      modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 0.42f + 0.50f * pulseState.value },
    ) {
      val pulse = pulseState.value
      val cx = this.size.width * 0.5f
      val cy = this.size.height * 0.5f
      val center = Offset(cx, cy)
      val maxR = this.size.minDimension * 0.48f
      val stroke1 = 1.dp.toPx()
      for (i in 0 until 8) {
        drawLine(
          color = webColor,
          start = center,
          end = Offset(cx + WebSpokeCos8[i] * maxR, cy + WebSpokeSin8[i] * maxR),
          strokeWidth = stroke1,
        )
      }
      drawCircle(
        color = webColor,
        radius = maxR * (0.58f + 0.10f * pulse),
        center = center,
        style = Stroke(width = stroke1),
      )
      drawCircle(
        color = accentRed.copy(alpha = 0.25f + 0.25f * pulse),
        radius = maxR * (0.86f + 0.10f * pulse),
        center = center,
        style = Stroke(width = 1.2.dp.toPx()),
      )
    }
    SpiderManEmblemCanvas(
      color = color ?: accentRed,
      modifier = Modifier.size(size * 0.58f).graphicsLayer {
        val pulse = pulseState.value
        alpha = 0.68f + 0.32f * pulse
        val s = 0.91f + 0.12f * pulse
        scaleX = s
        scaleY = s
      },
    )
  }
}

/**
 * Default detail-page loading skeleton for Albums, Mixes, Playlists, and Artists across all themes.
 * Uses the Spider-Man hero web & pulsing crimson spider crest with zero per-frame recomposition.
 */
@Composable
fun DetailLoadingSkeleton(modifier: Modifier = Modifier) {
  val isSpiderMan = MaterialTheme.isSpiderManTheme
  val spider = MaterialTheme.spiderMan
  val isDark = if (isSpiderMan) spider.isDark else MaterialTheme.colorScheme.surface.luminance() < 0.5f
  val accentRed = if (isSpiderMan) spider.accentRed else DefaultSpiderRed
  val webBase =
    if (isSpiderMan) (if (spider.isDark) spider.accentCyan else spider.inkBorder)
    else (if (isDark) DefaultSpiderCyan else DefaultSpiderInk)
  val cardSurface = if (isSpiderMan) spider.surface1 else MaterialTheme.colorScheme.surfaceContainerLow
  val baseColor = if (isSpiderMan) spider.surface2 else MaterialTheme.colorScheme.surfaceVariant
  val heroShape = if (isSpiderMan) spider.cardShape else RoundedCornerShape(20.dp)
  val softShadow =
    if (isSpiderMan) accentRed.copy(alpha = if (isDark) 0.35f else 0.28f) else Color.Transparent

  val transition = rememberInfiniteTransition(label = "detail_skeleton_pulse")
  val pulseAlphaState =
    transition.animateFloat(
      initialValue = 0.42f,
      targetValue = 0.86f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1050, easing = SmoothBreathEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "detail_pulse_alpha",
    )

  Column(
    modifier = modifier.fillMaxWidth().padding(top = 12.dp, bottom = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Hero artwork placeholder with cached web rings & pulsing crimson spider crest
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.size(210.dp)
          .then(
            if (isSpiderMan)
              Modifier.spiderManComicBorder(
                shape = heroShape,
                highlighted = false,
                offsetDp = 2.5.dp,
                strokeWidthDp = 1.6.dp,
                shadowColorOverride = accentRed.copy(alpha = if (isDark) 0.48f else 0.40f),
              )
            else Modifier,
          )
          .clip(heroShape)
          .background(cardSurface),
    ) {
      SpiderHeroWebBackdrop(
        webColor = webBase.copy(alpha = 0.22f),
        dotColor = accentRed.copy(alpha = 0.16f),
        pulseState = pulseAlphaState,
      )
      SpiderManEmblemCanvas(
        color = accentRed,
        modifier = Modifier.size(56.dp).graphicsLayer {
          val p = pulseAlphaState.value
          alpha = 0.50f + 0.50f * p
          val s = 0.94f + 0.08f * p
          scaleX = s
          scaleY = s
        },
      )
    }

    // Single GPU alpha layer for title, subtitle, action pills, and song rows
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
      modifier = Modifier.fillMaxWidth().graphicsLayer { alpha = pulseAlphaState.value },
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier =
            Modifier.width(196.dp)
              .height(22.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(baseColor),
        )
        Box(
          modifier =
            Modifier.width(128.dp)
              .height(14.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(baseColor),
        )
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(44.dp)
              .then(
                if (isSpiderMan)
                  Modifier.spiderManComicBorder(
                    shape = CircleShape,
                    highlighted = false,
                    offsetDp = 1.8.dp,
                    strokeWidthDp = 1.2.dp,
                    shadowColorOverride = softShadow,
                  )
                else Modifier,
              )
              .clip(CircleShape)
              .background(baseColor),
        )
        Box(
          modifier =
            Modifier.width(124.dp)
              .height(48.dp)
              .then(
                if (isSpiderMan)
                  Modifier.spiderManComicBorder(
                    shape = CircleShape,
                    highlighted = false,
                    offsetDp = 2.dp,
                    strokeWidthDp = 1.4.dp,
                    shadowColorOverride = accentRed.copy(alpha = if (isDark) 0.44f else 0.36f),
                  )
                else Modifier,
              )
              .clip(CircleShape)
              .background(accentRed.copy(alpha = 0.72f)),
        )
        Box(
          modifier =
            Modifier.size(44.dp)
              .then(
                if (isSpiderMan)
                  Modifier.spiderManComicBorder(
                    shape = CircleShape,
                    highlighted = false,
                    offsetDp = 1.8.dp,
                    strokeWidthDp = 1.2.dp,
                    shadowColorOverride = softShadow,
                  )
                else Modifier,
              )
              .clip(CircleShape)
              .background(baseColor),
        )
      }

      Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
        repeat(5) {
          ListItemPlaceHolder()
        }
      }
    }
  }
}

/**
 * Compact footer indicator shown ONLY while actively paginating more Home sections.
 */
@Composable
fun HomePaginationSkeleton(modifier: Modifier = Modifier) {
  val isSpiderMan = MaterialTheme.isSpiderManTheme
  val spider = MaterialTheme.spiderMan
  Box(
    modifier = modifier.fillMaxWidth().padding(vertical = 20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = if (isSpiderMan) spider.surface1 else MaterialTheme.colorScheme.surfaceContainerHigh,
      tonalElevation = if (isSpiderMan) 0.dp else 2.dp,
      modifier =
        if (isSpiderMan) {
          Modifier.spiderManComicBorder(
            shape = RoundedCornerShape(20.dp),
            highlighted = false,
            offsetDp = 1.8.dp,
            strokeWidthDp = 1.2.dp,
          )
        } else Modifier,
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        SpiderManLoadingIndicator(size = 20.dp)
        Text(
          text = "Loading more…",
          style = MaterialTheme.typography.labelMedium,
          color = if (isSpiderMan) spider.textPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
