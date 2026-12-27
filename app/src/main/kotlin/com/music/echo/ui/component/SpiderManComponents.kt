package echo.music.iad1tya.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import echo.music.iad1tya.R
import echo.music.iad1tya.ui.theme.SpiderManMotion
import echo.music.iad1tya.ui.theme.SpiderManTextStyles
import echo.music.iad1tya.ui.theme.spiderMan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Animated rounded-capsule equalizer in Spider-Verse crimson, cyan, and magenta. */
@Composable
fun SpiderManEqualizer(
  isPlaying: Boolean,
  modifier: Modifier = Modifier,
  bars: Int = 4,
  barWidth: Dp = 3.5.dp,
  barSpacing: Dp = 2.5.dp,
) {
  val tokens = MaterialTheme.spiderMan
  val levels = remember(bars) { List(bars) { Animatable(if (isPlaying) 0.55f else 0.25f) } }

  LaunchedEffect(isPlaying, bars) {
    if (!isPlaying) {
      levels.forEachIndexed { idx, anim ->
        launch {
          anim.animateTo(
            targetValue = if (idx % 2 == 0) 0.30f else 0.18f,
            animationSpec = tween(SpiderManMotion.FastDurationMs),
          )
        }
      }
      return@LaunchedEffect
    }
    levels.forEachIndexed { idx, anim ->
      launch {
        delay(idx * 45L)
        while (true) {
          anim.animateTo(
            targetValue = Random.nextFloat().coerceIn(0.28f, 1f),
            animationSpec = tween(durationMillis = 160 + idx * 35),
          )
          delay(45L)
        }
      }
    }
  }

  val totalWidth = barWidth * bars + barSpacing * (bars - 1)
  Canvas(modifier = modifier.size(width = totalWidth, height = 18.dp)) {
    val w = barWidth.toPx()
    val gap = barSpacing.toPx()
    val h = size.height
    val radius = CornerRadius(w / 2f, w / 2f)
    levels.forEachIndexed { idx, anim ->
      val level = anim.value.coerceIn(0.18f, 1f)
      val barH = h * level
      val x = idx * (w + gap)
      val color =
        when {
          level > 0.80f -> tokens.accentMagenta
          idx % 2 == 0 -> tokens.accentRed
          else -> tokens.accentCyan
        }
      drawRoundRect(
        color = color.copy(alpha = 0.20f),
        topLeft = Offset(x, 0f),
        size = Size(w, h),
        cornerRadius = radius,
      )
      drawRoundRect(
        color = color,
        topLeft = Offset(x, h - barH),
        size = Size(w, barH),
        cornerRadius = radius,
      )
    }
  }
}

/**
 * Spider-Verse capsule seekbar featuring a bare floating animated spider emblem (no outer circle
 * or medallion background) with a crisp die-cut cutout over the track, plus a smooth flowing silk
 * shimmer along the active progress bar and a sweeping web wave while buffering.
 */
@Composable
fun SpiderManSeekbar(
  value: Float,
  onValueChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
  valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
  onValueChangeFinished: (() -> Unit)? = null,
  enabled: Boolean = true,
  isPlaying: Boolean = true,
  isBuffering: Boolean = false,
) {
  val tokens = MaterialTheme.spiderMan
  val span = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: 1f
  val normalized = ((value - valueRange.start) / span).coerceIn(0f, 1f)

  var isDragging by remember { mutableStateOf(false) }
  var dragFraction by remember { mutableFloatStateOf(normalized) }
  val activeFraction = if (isDragging) dragFraction else normalized

  val currentOnValueChange by rememberUpdatedState(onValueChange)
  val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
  val currentRange by rememberUpdatedState(valueRange)

  val spiderSize by
    animateDpAsState(
      targetValue = if (isDragging) 25.dp else 21.dp,
      animationSpec = SpiderManMotion.snappySpring(),
      label = "spiderSeekSize",
    )

  val shouldAnimate = isPlaying || isBuffering
  val pulsePhase: Float
  val shimmerPhase: Float
  if (shouldAnimate) {
    val transition = rememberInfiniteTransition(label = "spiderSeekbarAnim")
    val pPhase by
      transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec =
          infiniteRepeatable(
            animation =
              tween(
                durationMillis = if (isBuffering) 850 else 1550,
                easing = LinearEasing,
              ),
            repeatMode = RepeatMode.Restart,
          ),
        label = "spiderSeekPulse",
      )
    val shPhase by
      transition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec =
          infiniteRepeatable(
            animation =
              tween(
                durationMillis = if (isBuffering) 1150 else 2200,
                easing = LinearEasing,
              ),
            repeatMode = RepeatMode.Restart,
          ),
        label = "spiderSeekShimmer",
      )
    pulsePhase = pPhase
    shimmerPhase = shPhase
  } else {
    pulsePhase = 0f
    shimmerPhase = -1f
  }

  val edgePad = 12.dp
  val updateFraction: (Float) -> Unit = { f ->
    val clamped = f.coerceIn(0f, 1f)
    dragFraction = clamped
    val mapped = currentRange.start + clamped * (currentRange.endInclusive - currentRange.start)
    currentOnValueChange(mapped)
  }

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(40.dp)
        .then(
          if (enabled) {
            Modifier.pointerInput(Unit) {
                detectTapGestures { offset ->
                  val padPx = edgePad.toPx()
                  val usable = (size.width - padPx * 2f).coerceAtLeast(1f)
                  updateFraction((offset.x - padPx) / usable)
                  currentOnFinished?.invoke()
                }
              }
              .pointerInput(Unit) {
                detectHorizontalDragGestures(
                  onDragStart = { offset ->
                    isDragging = true
                    val padPx = edgePad.toPx()
                    val usable = (size.width - padPx * 2f).coerceAtLeast(1f)
                    updateFraction((offset.x - padPx) / usable)
                  },
                  onDragEnd = {
                    isDragging = false
                    currentOnFinished?.invoke()
                  },
                  onDragCancel = {
                    isDragging = false
                    currentOnFinished?.invoke()
                  },
                  onHorizontalDrag = { change, _ ->
                    change.consume()
                    val padPx = edgePad.toPx()
                    val usable = (size.width - padPx * 2f).coerceAtLeast(1f)
                    updateFraction((change.position.x - padPx) / usable)
                  },
                )
              }
          } else {
            Modifier
          }
        ),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cy = size.height / 2f
      val padPx = edgePad.toPx()
      val usableW = (size.width - padPx * 2f).coerceAtLeast(1f)
      val activeX = padPx + usableW * activeFraction
      val trackH = 6.dp.toPx()
      val trackR = CornerRadius(trackH / 2f, trackH / 2f)

      // Smooth rounded inactive capsule track
      drawRoundRect(
        color = tokens.border.copy(alpha = if (tokens.isDark) 0.72f else 0.88f),
        topLeft = Offset(padPx, cy - trackH / 2f),
        size = Size(usableW, trackH),
        cornerRadius = trackR,
      )

      // Sweeping silk loading wave across the whole track while buffering
      if (isBuffering && shimmerPhase > -0.5f) {
        val waveCenter = padPx + usableW * shimmerPhase
        val waveHalf = usableW * 0.22f
        drawRoundRect(
          brush =
            Brush.linearGradient(
              colors =
                listOf(
                  Color.Transparent,
                  tokens.accentCyan.copy(alpha = if (tokens.isDark) 0.50f else 0.38f),
                  tokens.accentRed.copy(alpha = if (tokens.isDark) 0.55f else 0.42f),
                  Color.Transparent,
                ),
              start = Offset(waveCenter - waveHalf, cy),
              end = Offset(waveCenter + waveHalf, cy),
            ),
          topLeft = Offset(padPx, cy - trackH / 2f),
          size = Size(usableW, trackH),
          cornerRadius = trackR,
        )
      }

      // Vibrant crimson -> magenta -> cyan active fill with flowing silk shimmer
      val activeW = activeX - padPx
      if (activeW > 0f) {
        drawRoundRect(
          brush =
            Brush.horizontalGradient(
              colors = listOf(tokens.accentRed, tokens.accentMagenta, tokens.accentCyan),
              startX = padPx,
              endX = padPx + usableW,
            ),
          topLeft = Offset(padPx, cy - trackH / 2f),
          size = Size(activeW, trackH),
          cornerRadius = trackR,
        )
        if (shouldAnimate && shimmerPhase > -0.5f) {
          val sheenCenter = padPx + activeW * shimmerPhase
          val sheenHalf = (activeW * 0.24f).coerceAtLeast(18.dp.toPx())
          drawRoundRect(
            brush =
              Brush.linearGradient(
                colors =
                  listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = if (isBuffering) 0.62f else 0.42f),
                    Color.Transparent,
                  ),
                start = Offset(sheenCenter - sheenHalf, cy),
                end = Offset(sheenCenter + sheenHalf, cy),
              ),
            topLeft = Offset(padPx, cy - trackH / 2f),
            size = Size(activeW, trackH),
            cornerRadius = trackR,
          )
        }
      }
    }

    // Bare floating Spider emblem (no outer circle/medallion background) with subtle die-cut cutout
    val breathScale =
      if (shouldAnimate) {
        val wave = kotlin.math.sin(pulsePhase * 2.0 * PI).toFloat()
        1f + (if (isBuffering) 0.12f else 0.06f) * wave
      } else 1f
    val swayDegrees =
      if (shouldAnimate) {
        val wave = kotlin.math.sin(pulsePhase * 2.0 * PI).toFloat()
        (if (isBuffering) 9f else 4f) * wave
      } else 0f
    Box(
      modifier =
        Modifier.fillMaxSize().graphicsLayer {
          val padPx = edgePad.toPx()
          val usableW = (size.width - padPx * 2f).coerceAtLeast(1f)
          val cx = padPx + usableW * activeFraction
          translationX = cx - size.width / 2f
        },
      contentAlignment = Alignment.Center,
    ) {
      SpiderManEmblemCanvas(
        color = tokens.accentRed,
        knockoutColor = tokens.canvas,
        knockoutWidth = 2.0.dp,
        modifier =
          Modifier.size(spiderSize).graphicsLayer {
            scaleX = breathScale
            scaleY = breathScale
            rotationZ = swayDegrees
          },
      )
    }
  }
}

/** Rounded capsule progress line for MiniPlayer in Spider-Verse theme. */
@Composable
fun SpiderManMiniProgressLine(
  progress: Float,
  modifier: Modifier = Modifier,
) {
  val tokens = MaterialTheme.spiderMan
  val clamped = progress.coerceIn(0f, 1f)
  Canvas(modifier = modifier.fillMaxWidth().height(3.dp)) {
    drawRect(color = tokens.border.copy(alpha = 0.45f), size = size)
    if (clamped > 0f) {
      val w = size.width * clamped
      drawRoundRect(
        brush =
          Brush.horizontalGradient(
            listOf(tokens.accentRed, tokens.accentMagenta, tokens.accentCyan),
          ),
        size = Size(w, size.height),
        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
      )
    }
  }
}

/** Full-pill comic-book toggle switch with ink outline and crisp round thumb. */
@Composable
fun SpiderManSwitch(
  checked: Boolean,
  onCheckedChange: ((Boolean) -> Unit)?,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  val tokens = MaterialTheme.spiderMan
  val thumbOffset by
    animateDpAsState(
      targetValue = if (checked) 24.dp else 4.dp,
      animationSpec = SpiderManMotion.snappySpring(),
      label = "spiderSwitchThumb",
    )
  val trackColor by
    animateColorAsState(
      targetValue = if (checked) tokens.accentRed else tokens.surface2,
      animationSpec = tween(SpiderManMotion.FastDurationMs),
      label = "spiderSwitchTrack",
    )
  val borderColor by
    animateColorAsState(
      targetValue =
        when {
          checked && tokens.isDark -> tokens.accentCyan.copy(alpha = 0.85f)
          checked -> tokens.accentRed
          else -> tokens.border
        },
      animationSpec = tween(SpiderManMotion.FastDurationMs),
      label = "spiderSwitchBorder",
    )

  Box(
    modifier =
      modifier
        .size(width = 50.dp, height = 28.dp)
        .clip(CircleShape)
        .background(trackColor)
        .border(1.5.dp, borderColor, CircleShape)
        .semantics { stateDescription = if (checked) "On" else "Off" }
        .then(
          if (enabled && onCheckedChange != null) {
            Modifier.clickable(
              role = Role.Switch,
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
            ) {
              onCheckedChange(!checked)
            }
          } else {
            Modifier
          }
        )
        .graphicsLayer { alpha = if (enabled) 1f else 0.45f },
    contentAlignment = Alignment.CenterStart,
  ) {
    Box(
      modifier =
        Modifier.offset { IntOffset(thumbOffset.roundToPx(), 0) }
          .size(20.dp)
          .clip(CircleShape)
          .background(if (checked) Color.White else tokens.textSecondary),
    )
  }
}

/** Tapered comic ink swoosh divider with subtle halftone dots (distinct from Cyberpunk dashes). */
@Composable
fun SpiderManDivider(
  modifier: Modifier = Modifier,
  color: Color = MaterialTheme.spiderMan.border,
) {
  val tokens = MaterialTheme.spiderMan
  Canvas(modifier = modifier.fillMaxWidth().height(4.dp)) {
    val cy = size.height / 2f
    // Leading halftone dot cluster in crimson -> magenta -> cyan
    val dotColors = listOf(tokens.accentRed, tokens.accentMagenta, tokens.accentCyan)
    dotColors.forEachIndexed { idx, c ->
      val r = (2.0f - idx * 0.35f).dp.toPx()
      drawCircle(
        color = c,
        radius = r,
        center = Offset((idx * 8 + 2).dp.toPx(), cy),
      )
    }
    // Smooth tapered gradient hairline
    val startX = 28.dp.toPx()
    if (size.width > startX) {
      drawLine(
        brush =
          Brush.horizontalGradient(
            colors = listOf(tokens.accentRed.copy(alpha = 0.7f), color.copy(alpha = 0.55f), Color.Transparent),
            startX = startX,
            endX = size.width,
          ),
        start = Offset(startX, cy),
        end = Offset(size.width, cy),
        strokeWidth = 1.4.dp.toPx(),
      )
    }
  }
}

/** Bold comic-panel section header with crimson pill accent (no terminal `//` slashes). */
@Composable
fun SpiderManSectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  showLiveDot: Boolean = false,
) {
  val tokens = MaterialTheme.spiderMan
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier =
          Modifier.clip(CircleShape)
            .background(tokens.accentRed)
            .padding(horizontal = 8.dp, vertical = 2.dp),
      ) {
        Text(
          text = title.uppercase(),
          style = SpiderManTextStyles.sectionHeader,
          color = Color.White,
          maxLines = 1,
        )
      }
      Spacer(modifier = Modifier.weight(1f))
      if (showLiveDot) {
        Box(
          modifier =
            Modifier.clip(CircleShape)
              .background(tokens.surface2)
              .border(1.dp, tokens.accentCyan.copy(alpha = 0.7f), CircleShape)
              .padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
          Text(
            text = "1610",
            style = SpiderManTextStyles.badge,
            color = if (tokens.isDark) tokens.accentCyan else tokens.textPrimary,
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    SpiderManDivider()
  }
}

/** Bold rounded comic-panel card with crisp ink outline and hard offset chromatic drop shadow. */
@Composable
fun SpiderManCard(
  modifier: Modifier = Modifier,
  highlighted: Boolean = false,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val tokens = MaterialTheme.spiderMan
  val shape = tokens.cardShape
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && onClick != null) 0.985f else 1f,
      animationSpec = SpiderManMotion.snappySpring(),
      label = "spiderCardScale",
    )

  Surface(
    modifier =
      modifier
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .spiderManComicBorder(shape = shape, highlighted = highlighted)
        .then(
          if (onClick != null) {
            Modifier.clickable(
              interactionSource = interactionSource,
              indication = null,
              onClick = onClick,
            )
          } else {
            Modifier
          }
        ),
    shape = shape,
    color = if (highlighted) tokens.surface2 else tokens.surface1,
    shadowElevation = 0.dp,
    tonalElevation = 0.dp,
  ) {
    Column(content = content)
  }
}

/** Full-pill comic status badge. */
@Composable
fun SpiderManStatusPill(
  text: String,
  modifier: Modifier = Modifier,
  accentColor: Color = MaterialTheme.spiderMan.accentRed,
) {
  val tokens = MaterialTheme.spiderMan
  Box(
    modifier =
      modifier
        .clip(CircleShape)
        .background(accentColor.copy(alpha = 0.14f))
        .border(1.2.dp, accentColor.copy(alpha = 0.78f), CircleShape)
        .padding(horizontal = 10.dp, vertical = 3.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text.uppercase(),
      style = SpiderManTextStyles.badge,
      color = if (tokens.isDark) accentColor else tokens.textPrimary,
      maxLines = 1,
    )
  }
}

/**
 * Iconic Spider-Verse comic-panel offset border:
 * - Draws a solid chromatic drop shadow behind the element (`drawBehind`) — always place BEFORE `.clip()`.
 * - Draws a razor-sharp ink/crimson outline on top (`drawWithContent`) so `Card`/`Surface` fills never hide it.
 * Zero blur, pure native vector draw for 120fps.
 */
@Composable
fun Modifier.spiderManComicBorder(
  shape: Shape = MaterialTheme.spiderMan.cardShape,
  highlighted: Boolean = false,
  offsetDp: Dp = 2.5.dp,
  strokeWidthDp: Dp = if (highlighted) 2.dp else 1.6.dp,
  shadowColorOverride: Color? = null,
  outlineColorOverride: Color? = null,
): Modifier {
  val tokens = MaterialTheme.spiderMan
  val shadowColor =
    shadowColorOverride
      ?: when {
        highlighted -> tokens.accentRed.copy(alpha = if (tokens.isDark) 0.80f else 0.72f)
        else -> tokens.accentRed.copy(alpha = if (tokens.isDark) 0.52f else 0.55f)
      }
  val outlineColor =
    outlineColorOverride
      ?: when {
        highlighted && tokens.isDark -> tokens.accentRed
        else -> tokens.inkBorder
      }
  return this
    .drawBehind {
      val d = offsetDp.toPx()
      if (d > 0f) {
        val outline = shape.createOutline(size, layoutDirection, this)
        translate(left = d, top = d) {
          drawOutline(outline = outline, color = shadowColor)
        }
      }
    }
    .drawWithContent {
      drawContent()
      val fullStrokePx = strokeWidthDp.toPx()
      if (fullStrokePx > 0f && outlineColor.alpha > 0f) {
        val outline = shape.createOutline(size, layoutDirection, this)
        val thinStrokePx = (fullStrokePx * 0.40f).coerceAtLeast(0.65.dp.toPx())
        // Thin sleek outline all around (visible on the lower-right side meeting the red shadow)
        drawOutline(
          outline = outline,
          color = outlineColor,
          style = Stroke(width = thinStrokePx),
        )
        // Bold crisp ink outline on the upper-left diagonal half (top & left edges)
        val pad = fullStrokePx * 2f
        val upperLeftClip =
          Path().apply {
            moveTo(-pad, -pad)
            lineTo(size.width + pad, -pad)
            lineTo(-pad, size.height + pad)
            close()
          }
        clipPath(upperLeftClip) {
          drawOutline(
            outline = outline,
            color = outlineColor,
            style = Stroke(width = fullStrokePx),
          )
        }
      }
    }
}

/** Backwards-compatible alias delegating to the distinct comic-panel border. */
@Composable
fun Modifier.spiderManGlitchBorder(
  shape: Shape = MaterialTheme.spiderMan.cardShape,
  highlighted: Boolean = false,
  offsetDp: Dp = 2.5.dp,
): Modifier = spiderManComicBorder(shape = shape, highlighted = highlighted, offsetDp = offsetDp)

/** Lightweight subtle geometric spider-web accent drawn in the top-right corner. */
@Composable
fun Modifier.spiderManWebCorner(
  alpha: Float = 0.08f,
): Modifier {
  val tokens = MaterialTheme.spiderMan
  val lineColor = (if (tokens.isDark) tokens.accentCyan else tokens.inkBorder).copy(alpha = alpha)
  return this.drawWithContent {
    drawContent()
    val origin = Offset(size.width, 0f)
    val maxR = minOf(size.width, size.height) * 0.42f
    val rays = 6
    val angles = (0..rays).map { PI * 0.5 + (PI * 0.5) * (it.toFloat() / rays) }
    angles.forEach { a ->
      val end = Offset(origin.x + cos(a).toFloat() * maxR, origin.y + sin(a).toFloat() * maxR)
      drawLine(color = lineColor, start = origin, end = end, strokeWidth = 1.dp.toPx())
    }
    listOf(0.32f, 0.60f, 0.88f).forEach { ring ->
      val r = maxR * ring
      for (i in 0 until angles.lastIndex) {
        val a1 = angles[i]
        val a2 = angles[i + 1]
        val p1 = Offset(origin.x + cos(a1).toFloat() * r, origin.y + sin(a1).toFloat() * r)
        val p2 = Offset(origin.x + cos(a2).toFloat() * r, origin.y + sin(a2).toFloat() * r)
        drawLine(color = lineColor, start = p1, end = p2, strokeWidth = 0.9.dp.toPx())
      }
    }
  }
}

/**
 * Animated circular Spider-Web Play/Pause button (replaces Material's star/cookie wavy blob).
 * Features 8 fine radial silk spokes, 2 scalloped concentric web rings that slowly spin & breathe
 * while playing, a crisp dark ink rim, a bold red comic offset shadow, and a centered Play/Pause glyph.
 */
@Composable
fun SpiderManPlayPauseButton(
  isPlaying: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  size: Dp = 64.dp,
  iconSize: Dp = size * 0.46f,
  containerColor: Color = MaterialTheme.spiderMan.accentRed,
  contentColor: Color = Color.White,
  webColor: Color = Color.White.copy(alpha = 0.34f),
  shadowColor: Color = MaterialTheme.spiderMan.accentRed.copy(alpha = 0.52f),
  outlineColor: Color = MaterialTheme.spiderMan.inkBorder,
  offsetDp: Dp = 2.5.dp,
  iconResOverride: Int? = null,
  contentDescription: String? = null,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "spiderWebPlayPause")
  val rawRotation by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 12000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "spiderWebRotation",
    )
  val webPulse by
    infiniteTransition.animateFloat(
      initialValue = 0.92f,
      targetValue = 1.04f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1400),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "spiderWebPulse",
    )
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.93f else 1f,
      animationSpec = SpiderManMotion.snappySpring(),
      label = "spiderPlayPress",
    )
  val activeAlpha by
    animateFloatAsState(
      targetValue = if (isPlaying) 1f else 0.58f,
      animationSpec = tween(220),
      label = "spiderWebAlpha",
    )

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .size(size)
        .graphicsLayer {
          scaleX = pressScale
          scaleY = pressScale
        }
        .spiderManComicBorder(
          shape = CircleShape,
          highlighted = true,
          offsetDp = offsetDp,
          strokeWidthDp = if (size >= 56.dp) 2.dp else 1.5.dp,
          shadowColorOverride = shadowColor,
          outlineColorOverride = outlineColor,
        )
        .clip(CircleShape)
        .background(containerColor)
        .clickable(
          interactionSource = interactionSource,
          indication = null,
          role = Role.Button,
          onClick = onClick,
        ),
  ) {
    // Rotating geometric spider-web overlay inside the circular button
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = this.size.width / 2f
      val cy = this.size.height / 2f
      val baseR = (this.size.minDimension / 2f) * (if (isPlaying) webPulse else 0.95f)
      val strokeW = (if (this.size.minDimension >= 120f) 1.5.dp else 1.dp).toPx()
      val spokes = 8
      val angleStep = (2.0 * PI) / spokes
      val tint = webColor.copy(alpha = webColor.alpha * activeAlpha)

      rotate(degrees = if (isPlaying) rawRotation else 15f, pivot = Offset(cx, cy)) {
        // Radial silk spokes
        for (i in 0 until spokes) {
          val a = i * angleStep
          drawLine(
            color = tint,
            start = Offset(cx, cy),
            end =
              Offset(
                cx + cos(a).toFloat() * baseR * 1.05f,
                cy + sin(a).toFloat() * baseR * 1.05f,
              ),
            strokeWidth = strokeW,
          )
        }
        // 2 concentric scalloped web rings
        val path = Path()
        listOf(0.56f, 0.86f).forEach { factor ->
          path.reset()
          val r = baseR * factor
          val dip = r * 0.84f
          for (i in 0 until spokes) {
            val a1 = i * angleStep
            val a2 = (i + 1) * angleStep
            val aMid = (a1 + a2) / 2.0
            val p1 = Offset(cx + cos(a1).toFloat() * r, cy + sin(a1).toFloat() * r)
            val p2 = Offset(cx + cos(a2).toFloat() * r, cy + sin(a2).toFloat() * r)
            val ctrl = Offset(cx + cos(aMid).toFloat() * dip, cy + sin(aMid).toFloat() * dip)
            if (i == 0) path.moveTo(p1.x, p1.y)
            path.quadraticTo(ctrl.x, ctrl.y, p2.x, p2.y)
          }
          path.close()
          drawPath(path = path, color = tint, style = Stroke(width = strokeW))
        }
      }
    }

    Icon(
      painter =
        painterResource(
          iconResOverride ?: if (isPlaying) R.drawable.pause else R.drawable.play,
        ),
      contentDescription = contentDescription,
      tint = contentColor,
      modifier = Modifier.size(iconSize),
    )
  }
}

/**
 * Lightweight subtle spider-web accent anchored along the vertical middle of the left screen edge,
 * spanning roughly [widthFraction] of the screen width and 2 * [heightFraction] of the screen
 * height to balance the top-right corner web.
 */
@Composable
fun Modifier.spiderManWebLeftMiddle(
  alpha: Float = 0.08f,
  widthFraction: Float = 0.20f,
  heightFraction: Float = 0.30f,
): Modifier {
  val tokens = MaterialTheme.spiderMan
  val lineColor = (if (tokens.isDark) tokens.accentCyan else tokens.inkBorder).copy(alpha = alpha)
  return this.drawWithContent {
    drawContent()
    if (size.width <= 0f || size.height <= 0f) return@drawWithContent
    val origin = Offset(0f, size.height * 0.5f)
    val maxRx = size.width * widthFraction
    val maxRy = size.height * heightFraction
    val rays = 8
    val startAngle = -PI * 0.48
    val sweepAngle = PI * 0.96
    val angles = (0..rays).map { startAngle + sweepAngle * (it.toFloat() / rays) }
    val strokeW = 1.dp.toPx()
    angles.forEach { a ->
      val end = Offset(origin.x + cos(a).toFloat() * maxRx, origin.y + sin(a).toFloat() * maxRy)
      drawLine(color = lineColor, start = origin, end = end, strokeWidth = strokeW)
    }
    val ringStroke = Stroke(width = 0.9.dp.toPx())
    val path = Path()
    listOf(0.28f, 0.52f, 0.74f, 0.94f).forEach { ring ->
      val rx = maxRx * ring
      val ry = maxRy * ring
      val dip = 0.84f
      path.reset()
      for (i in 0 until angles.lastIndex) {
        val a1 = angles[i]
        val a2 = angles[i + 1]
        val aMid = (a1 + a2) * 0.5
        val p1 = Offset(origin.x + cos(a1).toFloat() * rx, origin.y + sin(a1).toFloat() * ry)
        val p2 = Offset(origin.x + cos(a2).toFloat() * rx, origin.y + sin(a2).toFloat() * ry)
        val ctrl =
          Offset(
            origin.x + cos(aMid).toFloat() * rx * dip,
            origin.y + sin(aMid).toFloat() * ry * dip,
          )
        if (i == 0) path.moveTo(p1.x, p1.y)
        path.quadraticTo(ctrl.x, ctrl.y, p2.x, p2.y)
      }
      drawPath(path = path, color = lineColor, style = ringStroke)
    }
  }
}

/** Crisp geometric minimal spider silhouette emblem drawn in pure Compose vector paths. */
@Composable
fun SpiderManEmblemCanvas(
  color: Color,
  modifier: Modifier = Modifier,
  knockoutColor: Color = Color.Transparent,
  knockoutWidth: Dp = 0.dp,
) {
  Canvas(modifier = modifier) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val s = size.minDimension
    val baseStrokeW = (s * 0.068f).coerceAtLeast(1.2.dp.toPx())
    val path = Path()

    fun drawSpiderPass(passColor: Color, extraPx: Float) {
      val pad = extraPx / 2f
      val legStroke =
        Stroke(
          width = baseStrokeW + extraPx,
          cap = androidx.compose.ui.graphics.StrokeCap.Round,
          join = androidx.compose.ui.graphics.StrokeJoin.Round,
        )

      // Stylized body (head + abdomen)
      drawOval(
        color = passColor,
        topLeft = Offset(cx - s * 0.08f - pad, cy - s * 0.16f - pad),
        size = Size(s * 0.16f + extraPx, s * 0.15f + extraPx),
      )
      drawOval(
        color = passColor,
        topLeft = Offset(cx - s * 0.11f - pad, cy - s * 0.02f - pad),
        size = Size(s * 0.22f + extraPx, s * 0.24f + extraPx),
      )

      // 4 pairs of sharp angled Spider-Verse legs (mirrored left/right)
      for (dir in listOf(-1f, 1f)) {
        path.reset()
        path.moveTo(cx + dir * s * 0.07f, cy - s * 0.07f)
        path.lineTo(cx + dir * s * 0.24f, cy - s * 0.24f)
        path.lineTo(cx + dir * s * 0.34f, cy - s * 0.38f)
        drawPath(path, color = passColor, style = legStroke)

        path.reset()
        path.moveTo(cx + dir * s * 0.09f, cy - s * 0.01f)
        path.lineTo(cx + dir * s * 0.31f, cy - s * 0.11f)
        path.lineTo(cx + dir * s * 0.42f, cy - s * 0.22f)
        drawPath(path, color = passColor, style = legStroke)

        path.reset()
        path.moveTo(cx + dir * s * 0.09f, cy + s * 0.05f)
        path.lineTo(cx + dir * s * 0.32f, cy + s * 0.08f)
        path.lineTo(cx + dir * s * 0.40f, cy + s * 0.22f)
        drawPath(path, color = passColor, style = legStroke)

        path.reset()
        path.moveTo(cx + dir * s * 0.07f, cy + s * 0.11f)
        path.lineTo(cx + dir * s * 0.22f, cy + s * 0.24f)
        path.lineTo(cx + dir * s * 0.28f, cy + s * 0.40f)
        drawPath(path, color = passColor, style = legStroke)
      }
    }

    if (knockoutColor.alpha > 0f && knockoutWidth > 0.dp) {
      drawSpiderPass(passColor = knockoutColor, extraPx = knockoutWidth.toPx())
    }
    drawSpiderPass(passColor = color, extraPx = 0f)
  }
}

/**
 * Spider-web strand pull-to-refresh indicator: a taut silk strand stretches down from the top edge
 * carrying a bouncy circular comic spider crest that spins/pulses while refreshing.
 */
@Composable
fun SpiderManPullToRefreshIndicator(
  isRefreshing: Boolean,
  distanceFraction: Float,
  modifier: Modifier = Modifier,
) {
  val tokens = MaterialTheme.spiderMan
  val clampedPull = distanceFraction.coerceIn(0f, 1.5f)
  val targetDrop =
    when {
      isRefreshing -> 68.dp
      clampedPull > 0.01f -> (12f + clampedPull * 64f).dp
      else -> 0.dp
    }
  val dropOffset by
    animateDpAsState(
      targetValue = targetDrop,
      animationSpec =
        androidx.compose.animation.core.spring(
          dampingRatio = if (isRefreshing) 0.50f else 0.72f,
          stiffness = 380f,
        ),
      label = "spiderWebDrop",
    )
  val visibleAlpha by
    animateFloatAsState(
      targetValue = if (isRefreshing || clampedPull > 0.04f) 1f else 0f,
      animationSpec = tween(160),
      label = "spiderWebVisibleAlpha",
    )

  if (dropOffset <= 1.dp && !isRefreshing) return

  val infiniteTransition = rememberInfiniteTransition(label = "spiderRefresh")
  val swingAngle by
    infiniteTransition.animateFloat(
      initialValue = -10f,
      targetValue = 10f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 650),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "spiderSwing",
    )
  val spinRotation by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 2200, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "spiderRefreshSpin",
    )

  val strandColor = if (tokens.isDark) Color.White.copy(alpha = 0.85f) else tokens.inkBorder
  Box(
    contentAlignment = Alignment.TopCenter,
    modifier = modifier.fillMaxWidth().height(dropOffset + 48.dp).graphicsLayer { alpha = visibleAlpha },
  ) {
    // Taut vertical silk strand anchored to the top edge
    Canvas(modifier = Modifier.size(width = 4.dp, height = dropOffset.coerceAtLeast(1.dp))) {
      val cx = size.width / 2f
      drawLine(
        color = strandColor,
        start = Offset(cx, 0f),
        end = Offset(cx, size.height),
        strokeWidth = 1.6.dp.toPx(),
      )
      // Tiny anchor silk tick marks along strand
      val step = 12.dp.toPx()
      var y = step
      while (y < size.height - 4.dp.toPx()) {
        drawCircle(color = tokens.accentRed, radius = 1.2.dp.toPx(), center = Offset(cx, y))
        y += step
      }
    }

    // Hanging circular comic spider medallion
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.offset(y = (dropOffset - 2.dp).coerceAtLeast(0.dp))
          .size(38.dp)
          .graphicsLayer {
            rotationZ =
              if (isRefreshing) swingAngle
              else (clampedPull * 24f).coerceAtMost(24f)
          }
          .spiderManComicBorder(
            shape = CircleShape,
            highlighted = true,
            offsetDp = 2.dp,
            strokeWidthDp = 1.6.dp,
            shadowColorOverride = tokens.accentRed.copy(alpha = 0.65f),
          )
          .clip(CircleShape)
          .background(tokens.accentRed),
    ) {
      // Subtle rotating web ring behind spider emblem while refreshing
      if (isRefreshing) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          val r = size.minDimension * 0.43f
          rotate(degrees = spinRotation, pivot = Offset(cx, cy)) {
            for (i in 0 until 6) {
              val a = i * (PI / 3.0)
              drawLine(
                color = Color.White.copy(alpha = 0.35f),
                start = Offset(cx, cy),
                end = Offset(cx + cos(a).toFloat() * r, cy + sin(a).toFloat() * r),
                strokeWidth = 1.dp.toPx(),
              )
            }
            drawCircle(
              color = Color.White.copy(alpha = 0.32f),
              radius = r * 0.72f,
              center = Offset(cx, cy),
              style = Stroke(width = 1.dp.toPx()),
            )
          }
        }
      }
      SpiderManEmblemCanvas(
        color = Color.White,
        modifier = Modifier.size(22.dp),
      )
    }
  }
}

/**
 * Distinct Spider-Verse rounded artwork frame with iconic chromatic double-plate misregistration
 * (cyan shifted top-left, crimson shifted bottom-right — zero blur!).
 */
@Composable
fun SpiderManArtworkFrame(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(22.dp),
  ambientShadowColor: Color = Color.Unspecified,
  isPlaying: Boolean = false,
  content: @Composable () -> Unit,
) {
  val tokens = MaterialTheme.spiderMan
  val breathScale: Float
  if (isPlaying) {
    val transition = rememberInfiniteTransition(label = "spiderArtworkBreath")
    val s by
      transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.028f,
        animationSpec =
          infiniteRepeatable(
            animation =
              tween(
                durationMillis = 1700,
                easing = androidx.compose.animation.core.FastOutSlowInEasing,
              ),
            repeatMode = RepeatMode.Reverse,
          ),
        label = "spiderArtworkBreathScale",
      )
    breathScale = s
  } else {
    breathScale = 1f
  }
  val shadowBase =
    when {
      ambientShadowColor != Color.Unspecified && ambientShadowColor != Color.Transparent ->
        ambientShadowColor
      else -> tokens.accentRed
    }
  val shadowTint = shadowBase.copy(alpha = if (tokens.isDark) 0.55f else 0.72f)
  Box(
    modifier =
      modifier
        .graphicsLayer {
          scaleX = breathScale
          scaleY = breathScale
        }
        .drawBehind {
          val d = 4.dp.toPx()
          val outline = shape.createOutline(size, layoutDirection, this)
          translate(left = -d, top = -d * 0.6f) {
            drawOutline(
              outline = outline,
              color = tokens.accentCyan.copy(alpha = if (tokens.isDark) 0.55f else 0.74f),
            )
          }
          translate(left = d, top = d * 0.8f) {
            drawOutline(
              outline = outline,
              color = tokens.accentRed.copy(alpha = if (tokens.isDark) 0.65f else 0.86f),
            )
          }
        }
        .graphicsLayer {
          shadowElevation = (if (tokens.isDark) 20.dp else 24.dp).toPx()
          this.shape = shape
          clip = false
          this.ambientShadowColor = shadowTint
          this.spotShadowColor = shadowTint
        }
        .clip(shape)
        .background(tokens.surface1),
  ) {
    content()
  }
}
