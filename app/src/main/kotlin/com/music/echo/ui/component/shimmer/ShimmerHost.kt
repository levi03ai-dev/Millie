package echo.music.iad1tya.ui.component.shimmer

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
  val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
  return defaultShimmerTheme.copy(
    animationSpec =
      infiniteRepeatable(
        animation =
          tween(
            durationMillis = if (isSpiderMan) 950 else 1200,
            easing = FastOutSlowInEasing,
            delayMillis = if (isSpiderMan) 80 else 120,
          ),
        repeatMode = RepeatMode.Restart,
      ),
    shaderColors =
      if (isSpiderMan) {
        listOf(
          spider.surface2.copy(alpha = 0.35f),
          spider.accentRed.copy(alpha = if (spider.isDark) 0.28f else 0.22f),
          spider.surface2.copy(alpha = 0.35f),
        )
      } else {
        listOf(
          surfaceVariant.copy(alpha = 0.22f),
          surfaceVariant.copy(alpha = 0.45f),
          surfaceVariant.copy(alpha = 0.22f),
        )
      },
  )
}

/**
 * Lightweight, zero-saveLayer pulsing skeleton for initial Home load.
 * Uses a single shared InfiniteTransition driving GPU-composited alpha so it stays silky at 120fps.
 * Renders a custom comic-panel Spider-Verse web/emblem skeleton when Spider-Verse theme is active.
 */
@Composable
fun HomeLoadingSkeleton(modifier: Modifier = Modifier) {
  val isSpiderMan = MaterialTheme.isSpiderManTheme
  val spider = MaterialTheme.spiderMan
  val transition = rememberInfiniteTransition(label = "home_skeleton_pulse")
  val pulseAlpha by
    transition.animateFloat(
      initialValue = 0.36f,
      targetValue = 0.80f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_alpha",
    )
  val baseColor = if (isSpiderMan) spider.surface2 else MaterialTheme.colorScheme.surfaceVariant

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
                shadowColorOverride =
                  spider.accentRed.copy(alpha = if (spider.isDark) 0.35f else 0.28f),
              )
            else Modifier,
          )
          .graphicsLayer { alpha = pulseAlpha }
          .clip(shape)
          .background(baseColor),
    )
  }

  Column(
    modifier = modifier.fillMaxWidth().padding(top = 8.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    // Filter chips strip (slim 30.dp pills in Spider-Verse)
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

    // Hero card placeholder (with pulsing Spider-Web & Spider emblem in Spider-Verse!)
    if (isSpiderMan) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(236.dp)
            .spiderManComicBorder(
              shape = spider.cardShape,
              highlighted = false,
              offsetDp = 2.5.dp,
              strokeWidthDp = 1.6.dp,
              shadowColorOverride =
                spider.accentRed.copy(alpha = if (spider.isDark) 0.48f else 0.40f),
            )
            .clip(spider.cardShape)
            .background(spider.surface1),
      ) {
        // Pulsing web rings & subtle halftone dot pattern
        Canvas(
          modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 0.25f + 0.55f * pulseAlpha },
        ) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          val maxR = minOf(size.width, size.height) * 0.46f
          val webColor =
            (if (spider.isDark) spider.accentCyan else spider.inkBorder).copy(alpha = 0.22f)
          for (i in 0 until 8) {
            val a = i * (PI / 4.0)
            drawLine(
              color = webColor,
              start = Offset(cx, cy),
              end = Offset(cx + cos(a).toFloat() * maxR, cy + sin(a).toFloat() * maxR),
              strokeWidth = 1.dp.toPx(),
            )
          }
          listOf(0.36f, 0.65f, 0.94f).forEach { ring ->
            drawCircle(
              color = webColor,
              radius = maxR * ring,
              center = Offset(cx, cy),
              style = Stroke(width = 1.dp.toPx()),
            )
          }
          // Subtle bottom-left halftone accents
          val dotC = spider.accentRed.copy(alpha = 0.16f)
          val step = 12.dp.toPx()
          for (r in 0..4) {
            for (c in 0..5) {
              val t = 1f - ((r + c) / 10f).coerceIn(0f, 1f)
              drawCircle(
                color = dotC.copy(alpha = dotC.alpha * t),
                radius = 2.4.dp.toPx() * t,
                center = Offset(10.dp.toPx() + c * step, size.height - 10.dp.toPx() - r * step),
              )
            }
          }
        }
        // Center pulsing crimson spider crest
        SpiderManEmblemCanvas(
          color = spider.accentRed,
          modifier = Modifier.size(56.dp).graphicsLayer {
            alpha = 0.45f + 0.55f * pulseAlpha
            val s = 0.94f + 0.08f * pulseAlpha
            scaleX = s
            scaleY = s
          },
        )
      }
    } else {
      PulseBlock(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(240.dp),
        RoundedCornerShape(24.dp),
      )
    }

    // Compact 2x2 shortcut tiles placeholder
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      val tileShape = if (isSpiderMan) spider.cardShape else RoundedCornerShape(10.dp)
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
                        shadowColorOverride =
                          spider.accentRed.copy(alpha = if (spider.isDark) 0.35f else 0.28f),
                      )
                    else Modifier,
                  )
                  .graphicsLayer { alpha = pulseAlpha }
                  .clip(tileShape)
                  .background(baseColor.copy(alpha = if (isSpiderMan) 0.9f else 0.5f))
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
                    .background(if (isSpiderMan) spider.border else baseColor),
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
            PulseBlock(
              Modifier.fillMaxWidth().aspectRatio(1f),
              if (isSpiderMan) spider.cardShape else RoundedCornerShape(12.dp),
            )
            PulseBlock(Modifier.fillMaxWidth(0.85f).height(12.dp), RoundedCornerShape(6.dp))
            PulseBlock(Modifier.fillMaxWidth(0.55f).height(10.dp), RoundedCornerShape(5.dp))
          }
        }
      }
    }
  }
}

/**
 * Compact Spider-Verse radial web + pulsing crimson spider crest indicator.
 * Falls back to a standard [CircularProgressIndicator] when Spider-Verse theme is inactive.
 */
@Composable
fun SpiderManLoadingIndicator(
  modifier: Modifier = Modifier,
  size: Dp = 44.dp,
  color: Color? = null,
) {
  val isSpiderMan = MaterialTheme.isSpiderManTheme
  if (!isSpiderMan) {
    CircularProgressIndicator(
      modifier = modifier.size(size),
      strokeWidth = if (size <= 24.dp) 2.dp else 3.dp,
      color = color ?: MaterialTheme.colorScheme.primary,
    )
    return
  }
  val spider = MaterialTheme.spiderMan
  val transition = rememberInfiniteTransition(label = "spider_loading_indicator")
  val pulse by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "spider_loading_pulse",
    )
  val webColor = (if (spider.isDark) spider.accentCyan else spider.inkBorder).copy(alpha = 0.30f)
  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier.size(size),
  ) {
    Canvas(modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 0.38f + 0.52f * pulse }) {
      val cx = this.size.width / 2f
      val cy = this.size.height / 2f
      val maxR = this.size.minDimension * 0.48f
      for (i in 0 until 8) {
        val a = i * (PI / 4.0)
        drawLine(
          color = webColor,
          start = Offset(cx, cy),
          end = Offset(cx + cos(a).toFloat() * maxR, cy + sin(a).toFloat() * maxR),
          strokeWidth = 1.dp.toPx(),
        )
      }
      drawCircle(
        color = webColor,
        radius = maxR * (0.58f + 0.10f * pulse),
        center = Offset(cx, cy),
        style = Stroke(width = 1.dp.toPx()),
      )
      drawCircle(
        color = spider.accentRed.copy(alpha = 0.25f + 0.25f * pulse),
        radius = maxR * (0.86f + 0.10f * pulse),
        center = Offset(cx, cy),
        style = Stroke(width = 1.2.dp.toPx()),
      )
    }
    SpiderManEmblemCanvas(
      color = color ?: spider.accentRed,
      modifier = Modifier.size(size * 0.58f).graphicsLayer {
        alpha = 0.65f + 0.35f * pulse
        val s = 0.90f + 0.14f * pulse
        scaleX = s
        scaleY = s
      },
    )
  }
}

/**
 * Unified detail-page loading skeleton for Albums, Mixes, Playlists, and Artists.
 * In Spider-Verse theme it matches [HomeLoadingSkeleton] with a comic hero web/emblem panel,
 * pill action placeholders, and separated rounded song cards with soft red drop shadows.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DetailLoadingSkeleton(modifier: Modifier = Modifier) {
  val isSpiderMan = MaterialTheme.isSpiderManTheme
  if (!isSpiderMan) {
    Box(
      modifier = modifier.fillMaxWidth().padding(32.dp),
      contentAlignment = Alignment.Center,
    ) {
      ContainedLoadingIndicator()
    }
    return
  }
  val spider = MaterialTheme.spiderMan
  val transition = rememberInfiniteTransition(label = "detail_skeleton_pulse")
  val pulseAlpha by
    transition.animateFloat(
      initialValue = 0.36f,
      targetValue = 0.80f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "detail_pulse_alpha",
    )

  Column(
    modifier = modifier.fillMaxWidth().padding(top = 12.dp, bottom = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Hero comic-panel artwork placeholder with pulsing web rings & crimson spider crest
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.size(210.dp)
          .spiderManComicBorder(
            shape = spider.cardShape,
            highlighted = false,
            offsetDp = 2.5.dp,
            strokeWidthDp = 1.6.dp,
            shadowColorOverride =
              spider.accentRed.copy(alpha = if (spider.isDark) 0.48f else 0.40f),
          )
          .clip(spider.cardShape)
          .background(spider.surface1),
    ) {
      Canvas(
        modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 0.25f + 0.55f * pulseAlpha },
      ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = minOf(size.width, size.height) * 0.46f
        val webColor =
          (if (spider.isDark) spider.accentCyan else spider.inkBorder).copy(alpha = 0.22f)
        for (i in 0 until 8) {
          val a = i * (PI / 4.0)
          drawLine(
            color = webColor,
            start = Offset(cx, cy),
            end = Offset(cx + cos(a).toFloat() * maxR, cy + sin(a).toFloat() * maxR),
            strokeWidth = 1.dp.toPx(),
          )
        }
        listOf(0.36f, 0.65f, 0.94f).forEach { ring ->
          drawCircle(
            color = webColor,
            radius = maxR * ring,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx()),
          )
        }
        val dotC = spider.accentRed.copy(alpha = 0.16f)
        val step = 12.dp.toPx()
        for (r in 0..4) {
          for (c in 0..5) {
            val t = 1f - ((r + c) / 10f).coerceIn(0f, 1f)
            drawCircle(
              color = dotC.copy(alpha = dotC.alpha * t),
              radius = 2.4.dp.toPx() * t,
              center = Offset(10.dp.toPx() + c * step, size.height - 10.dp.toPx() - r * step),
            )
          }
        }
      }
      SpiderManEmblemCanvas(
        color = spider.accentRed,
        modifier = Modifier.size(56.dp).graphicsLayer {
          alpha = 0.45f + 0.55f * pulseAlpha
          val s = 0.94f + 0.08f * pulseAlpha
          scaleX = s
          scaleY = s
        },
      )
    }

    // Title & subtitle lines
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier =
          Modifier.width(196.dp)
            .height(22.dp)
            .graphicsLayer { alpha = pulseAlpha }
            .clip(RoundedCornerShape(8.dp))
            .background(spider.surface2),
      )
      Box(
        modifier =
          Modifier.width(128.dp)
            .height(14.dp)
            .graphicsLayer { alpha = pulseAlpha }
            .clip(RoundedCornerShape(6.dp))
            .background(spider.surface2),
      )
    }

    // Action row placeholder (play + shuffle + secondary pills)
    Row(
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(44.dp)
            .spiderManComicBorder(
              shape = CircleShape,
              highlighted = false,
              offsetDp = 1.8.dp,
              strokeWidthDp = 1.2.dp,
              shadowColorOverride =
                spider.accentRed.copy(alpha = if (spider.isDark) 0.35f else 0.28f),
            )
            .graphicsLayer { alpha = pulseAlpha }
            .clip(CircleShape)
            .background(spider.surface2),
      )
      Box(
        modifier =
          Modifier.width(124.dp)
            .height(48.dp)
            .spiderManComicBorder(
              shape = CircleShape,
              highlighted = false,
              offsetDp = 2.dp,
              strokeWidthDp = 1.4.dp,
              shadowColorOverride =
                spider.accentRed.copy(alpha = if (spider.isDark) 0.44f else 0.36f),
            )
            .graphicsLayer { alpha = pulseAlpha }
            .clip(CircleShape)
            .background(spider.accentRed.copy(alpha = 0.72f)),
      )
      Box(
        modifier =
          Modifier.size(44.dp)
            .spiderManComicBorder(
              shape = CircleShape,
              highlighted = false,
              offsetDp = 1.8.dp,
              strokeWidthDp = 1.2.dp,
              shadowColorOverride =
                spider.accentRed.copy(alpha = if (spider.isDark) 0.35f else 0.28f),
            )
            .graphicsLayer { alpha = pulseAlpha }
            .clip(CircleShape)
            .background(spider.surface2),
      )
    }

    // Separated song-card placeholders
    Column(
      modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
    ) {
      repeat(5) {
        ListItemPlaceHolder(modifier = Modifier.graphicsLayer { alpha = pulseAlpha })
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
        SpiderManLoadingIndicator(size = if (isSpiderMan) 20.dp else 16.dp)
        Text(
          text = "Loading more…",
          style = MaterialTheme.typography.labelMedium,
          color = if (isSpiderMan) spider.textPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
