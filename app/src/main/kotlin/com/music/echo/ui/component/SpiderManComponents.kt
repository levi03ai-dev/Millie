package echo.music.iad1tya.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CutCornerShape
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import echo.music.iad1tya.ui.theme.SpiderManMotion
import echo.music.iad1tya.ui.theme.SpiderManTextStyles
import echo.music.iad1tya.ui.theme.spiderMan
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Animated Spider-Verse bar equalizer with crimson, cyan, and magenta bars. */
@Composable
fun SpiderManEqualizer(
  isPlaying: Boolean,
  modifier: Modifier = Modifier,
  bars: Int = 4,
  barWidth: Dp = 3.dp,
  barSpacing: Dp = 2.dp,
) {
  val tokens = MaterialTheme.spiderMan
  val levels = remember(bars) { List(bars) { Animatable(if (isPlaying) 0.55f else 0.25f) } }

  LaunchedEffect(isPlaying, bars) {
    if (!isPlaying) {
      levels.forEachIndexed { idx, anim ->
        launch {
          anim.animateTo(
            targetValue = if (idx % 2 == 0) 0.3f else 0.18f,
            animationSpec = tween(SpiderManMotion.FastDurationMs),
          )
        }
      }
      return@LaunchedEffect
    }
    levels.forEachIndexed { idx, anim ->
      launch {
        delay(idx * 40L)
        while (true) {
          anim.animateTo(
            targetValue = Random.nextFloat().coerceIn(0.25f, 1f),
            animationSpec = tween(durationMillis = 150 + idx * 35),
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
    levels.forEachIndexed { idx, anim ->
      val level = anim.value.coerceIn(0.15f, 1f)
      val barH = h * level
      val x = idx * (w + gap)
      val color =
        when {
          level > 0.80f -> tokens.accentMagenta
          idx % 2 == 0 -> tokens.accentRed
          else -> tokens.accentCyan
        }
      drawRect(
        color = color.copy(alpha = 0.22f),
        topLeft = Offset(x, 0f),
        size = Size(w, h),
      )
      drawRect(
        color = color,
        topLeft = Offset(x, h - barH),
        size = Size(w, barH),
      )
    }
  }
}

/**
 * Spider-Verse seekbar with crimson-to-cyan neon progress bar, segmented remaining track, and a
 * sharp diamond thumb.
 */
@Composable
fun SpiderManSeekbar(
  value: Float,
  onValueChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
  valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
  onValueChangeFinished: (() -> Unit)? = null,
  enabled: Boolean = true,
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

  val thumbSize by
    animateDpAsState(
      targetValue = if (isDragging) 15.dp else 11.dp,
      animationSpec = SpiderManMotion.snappySpring(),
      label = "spiderThumbSize",
    )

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
        .height(34.dp)
        .then(
          if (enabled) {
            Modifier.pointerInput(Unit) {
                detectTapGestures { offset ->
                  val w = size.width.toFloat().coerceAtLeast(1f)
                  updateFraction(offset.x / w)
                  currentOnFinished?.invoke()
                }
              }
              .pointerInput(Unit) {
                detectHorizontalDragGestures(
                  onDragStart = { offset ->
                    isDragging = true
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    updateFraction(offset.x / w)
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
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    updateFraction(change.position.x / w)
                  },
                )
              }
          } else {
            Modifier
          }
        ),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxWidth().height(18.dp)) {
      val cy = size.height / 2f
      val thumbR = thumbSize.toPx() / 2f
      val usableW = (size.width - thumbR * 2f).coerceAtLeast(1f)
      val activeX = thumbR + usableW * activeFraction
      val trackH = 3.2.dp.toPx()

      // Segmented remaining track
      val segWidth = 6.dp.toPx()
      val segGap = 3.dp.toPx()
      var sx = activeX + thumbR + 3.dp.toPx()
      while (sx < size.width - thumbR) {
        val w = minOf(segWidth, size.width - thumbR - sx)
        if (w > 0f) {
          drawRect(
            color = tokens.border,
            topLeft = Offset(sx, cy - trackH / 2f),
            size = Size(w, trackH),
          )
        }
        sx += segWidth + segGap
      }

      // Active crimson -> magenta -> cyan neon gradient bar
      if (activeX > thumbR) {
        drawRoundRect(
          brush =
            Brush.horizontalGradient(
              listOf(tokens.accentRed, tokens.accentMagenta, tokens.accentCyan),
            ),
          topLeft = Offset(thumbR, cy - trackH / 2f),
          size = Size(activeX - thumbR, trackH),
          cornerRadius = CornerRadius(1.5.dp.toPx()),
        )
      }

      // Sharp diamond thumb with subtle glitch echo
      val half = thumbR
      val glitchOffset = 1.4.dp.toPx()
      val glitchPath =
        Path().apply {
          moveTo(activeX + glitchOffset, cy - half)
          lineTo(activeX + half + glitchOffset, cy)
          lineTo(activeX + glitchOffset, cy + half)
          lineTo(activeX - half + glitchOffset, cy)
          close()
        }
      drawPath(path = glitchPath, color = tokens.accentCyan.copy(alpha = 0.65f))

      val mainPath =
        Path().apply {
          moveTo(activeX, cy - half)
          lineTo(activeX + half, cy)
          lineTo(activeX, cy + half)
          lineTo(activeX - half, cy)
          close()
        }
      drawPath(path = mainPath, color = tokens.accentRed)
      drawPath(path = mainPath, color = tokens.canvas, style = Stroke(width = 1.dp.toPx()))
    }
  }
}

/** Thin crimson/magenta/cyan progress line for MiniPlayer in Spider-Verse theme. */
@Composable
fun SpiderManMiniProgressLine(
  progress: Float,
  modifier: Modifier = Modifier,
) {
  val tokens = MaterialTheme.spiderMan
  val clamped = progress.coerceIn(0f, 1f)
  Canvas(modifier = modifier.fillMaxWidth().height(2.5.dp)) {
    drawRect(color = tokens.border.copy(alpha = 0.55f), size = size)
    if (clamped > 0f) {
      drawRect(
        brush =
          Brush.horizontalGradient(
            listOf(tokens.accentRed, tokens.accentMagenta, tokens.accentCyan),
          ),
        size = Size(size.width * clamped, size.height),
      )
    }
  }
}

/** Angled Spider-Verse comic switch with crimson active state and cyan thumb accent. */
@Composable
fun SpiderManSwitch(
  checked: Boolean,
  onCheckedChange: ((Boolean) -> Unit)?,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  val tokens = MaterialTheme.spiderMan
  val trackShape = CutCornerShape(6.dp)
  val thumbOffset by
    animateDpAsState(
      targetValue = if (checked) 22.dp else 4.dp,
      animationSpec = SpiderManMotion.snappySpring(),
      label = "spiderSwitchThumb",
    )
  val trackColor by
    animateColorAsState(
      targetValue = if (checked) tokens.accentRed.copy(alpha = 0.24f) else tokens.surface2,
      animationSpec = tween(SpiderManMotion.FastDurationMs),
      label = "spiderSwitchTrack",
    )
  val borderColor by
    animateColorAsState(
      targetValue = if (checked) tokens.accentRed else tokens.border,
      animationSpec = tween(SpiderManMotion.FastDurationMs),
      label = "spiderSwitchBorder",
    )
  val thumbColor by
    animateColorAsState(
      targetValue = if (checked) tokens.accentRed else tokens.textSecondary,
      animationSpec = tween(SpiderManMotion.FastDurationMs),
      label = "spiderSwitchThumbColor",
    )

  Box(
    modifier =
      modifier
        .size(width = 48.dp, height = 26.dp)
        .clip(trackShape)
        .background(trackColor)
        .border(1.dp, borderColor, trackShape)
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
          .size(width = 18.dp, height = 16.dp)
          .clip(CutCornerShape(3.dp))
          .background(thumbColor),
    )
  }
}

/** Crimson-led dashed divider for Spider-Verse sections. */
@Composable
fun SpiderManDivider(
  modifier: Modifier = Modifier,
  color: Color = MaterialTheme.spiderMan.border,
) {
  val tokens = MaterialTheme.spiderMan
  Canvas(modifier = modifier.fillMaxWidth().height(1.5.dp)) {
    val redEnd = minOf(26.dp.toPx(), size.width)
    drawLine(
      color = tokens.accentRed,
      start = Offset(0f, 0.75f),
      end = Offset(redEnd, 0.75f),
      strokeWidth = 1.5.dp.toPx(),
    )
    drawLine(
      color = tokens.accentCyan.copy(alpha = 0.75f),
      start = Offset(redEnd + 3.dp.toPx(), 0.75f),
      end = Offset(minOf(redEnd + 14.dp.toPx(), size.width), 0.75f),
      strokeWidth = 1.5.dp.toPx(),
    )
    val dash = 8.dp.toPx()
    val gap = 4.dp.toPx()
    var x = redEnd + 18.dp.toPx()
    while (x < size.width) {
      drawLine(
        color = color,
        start = Offset(x, 0.75f),
        end = Offset(minOf(x + dash, size.width), 0.75f),
        strokeWidth = 1.dp.toPx(),
      )
      x += dash + gap
    }
  }
}

/** Spider-Verse comic section header with crimson/cyan chromatic slash markers. */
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
      Box(modifier = Modifier.size(width = 6.dp, height = 14.dp)) {
        Box(
          modifier =
            Modifier.offset(x = 2.dp)
              .size(width = 4.dp, height = 14.dp)
              .background(tokens.accentCyan.copy(alpha = 0.8f)),
        )
        Box(
          modifier =
            Modifier.size(width = 4.dp, height = 14.dp)
              .background(if (showLiveDot) tokens.accentMagenta else tokens.accentRed),
        )
      }
      Text(
        text = title.uppercase(),
        style = SpiderManTextStyles.sectionHeader,
        color = if (tokens.isDark) tokens.textPrimary else tokens.accentRed,
        maxLines = 1,
      )
      Spacer(modifier = Modifier.weight(1f))
      if (showLiveDot) {
        Text(
          text = "EARTH-1610",
          style = SpiderManTextStyles.badge,
          color = tokens.accentCyan,
        )
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    SpiderManDivider()
  }
}

/** Angled Spider-Verse card with crimson/cyan active border and snappy press scale. */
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
    border =
      BorderStroke(
        width = if (highlighted) 1.5.dp else 1.dp,
        brush =
          if (highlighted) {
            Brush.linearGradient(listOf(tokens.accentRed, tokens.accentCyan))
          } else {
            Brush.linearGradient(listOf(tokens.border, tokens.border))
          },
      ),
    shadowElevation = 0.dp,
    tonalElevation = 0.dp,
  ) {
    Column(content = content)
  }
}

/** Compact angled badge styled for Spider-Verse headers and tags. */
@Composable
fun SpiderManStatusPill(
  text: String,
  modifier: Modifier = Modifier,
  accentColor: Color = MaterialTheme.spiderMan.accentRed,
) {
  val tokens = MaterialTheme.spiderMan
  val shape = CutCornerShape(5.dp)
  Box(
    modifier =
      modifier
        .clip(shape)
        .background(accentColor.copy(alpha = 0.14f))
        .border(1.dp, accentColor.copy(alpha = 0.72f), shape)
        .padding(horizontal = 8.dp, vertical = 3.dp),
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
 * Lightweight crimson-to-cyan chromatic border (subtle outer halo + crisp stroke, zero blur!).
 */
@Composable
fun Modifier.spiderManGlitchBorder(
  shape: Shape = MaterialTheme.spiderMan.cardShape,
  highlighted: Boolean = false,
): Modifier {
  val tokens = MaterialTheme.spiderMan
  val primary = if (highlighted) tokens.accentRed else tokens.glowBorder
  val secondary = if (highlighted) tokens.accentCyan else tokens.accentRed.copy(alpha = 0.45f)
  return this.drawBehind {
    val outline = shape.createOutline(size, layoutDirection, this)
    drawOutline(
      outline = outline,
      brush =
        Brush.linearGradient(listOf(primary.copy(alpha = 0.24f), secondary.copy(alpha = 0.24f))),
      style = Stroke(width = 4.dp.toPx()),
    )
    drawOutline(
      outline = outline,
      brush = Brush.linearGradient(listOf(primary, secondary)),
      style = Stroke(width = 1.3.dp.toPx()),
    )
  }
}

/** Angled artwork frame with crimson/cyan glitch border for Spider-Verse theme. */
@Composable
fun SpiderManArtworkFrame(
  modifier: Modifier = Modifier,
  shape: Shape = MaterialTheme.spiderMan.cardShape,
  content: @Composable () -> Unit,
) {
  val tokens = MaterialTheme.spiderMan
  Box(
    modifier =
      modifier
        .spiderManGlitchBorder(shape = shape, highlighted = true)
        .clip(shape)
        .background(tokens.surface1),
  ) {
    content()
  }
}
