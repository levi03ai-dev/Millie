package echo.music.iad1tya.ui.component

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import echo.music.iad1tya.ui.theme.SpiderManFonts
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

/** Precomputed spoke unit vectors for the opening web burst (zero per-frame trig). */
private const val INTRO_SPOKES = 12
private val IntroSpokeCos =
  FloatArray(INTRO_SPOKES + 1) { i -> cos((i * (2.0 * PI / INTRO_SPOKES)) - (PI / 12.0)).toFloat() }
private val IntroSpokeSin =
  FloatArray(INTRO_SPOKES + 1) { i -> sin((i * (2.0 * PI / INTRO_SPOKES)) - (PI / 12.0)).toFloat() }
private val IntroMidCos =
  FloatArray(INTRO_SPOKES) { i ->
    val aPrev = (i * (2.0 * PI / INTRO_SPOKES)) - (PI / 12.0)
    val aNext = ((i + 1) * (2.0 * PI / INTRO_SPOKES)) - (PI / 12.0)
    cos((aPrev + aNext) * 0.5).toFloat()
  }
private val IntroMidSin =
  FloatArray(INTRO_SPOKES) { i ->
    val aPrev = (i * (2.0 * PI / INTRO_SPOKES)) - (PI / 12.0)
    val aNext = ((i + 1) * (2.0 * PI / INTRO_SPOKES)) - (PI / 12.0)
    sin((aPrev + aNext) * 0.5).toFloat()
  }
private val IntroRingFractions = floatArrayOf(0.14f, 0.26f, 0.40f, 0.56f)

/**
 * Plays the Millie Spider-Man opening animation on every app launch regardless of the selected
 * theme. Reads animation progress strictly in draw/layer phases for zero-recomposition 120fps.
 * Tapping or pressing back skips immediately.
 */
@Composable
fun LaunchIntro(
  onFinished: () -> Unit,
  modifier: Modifier = Modifier,
  isSpiderManTheme: Boolean = false,
  isDarkTheme: Boolean = true,
) {
  val currentOnFinished by rememberUpdatedState(onFinished)
  val timeline = remember { Animatable(0f) }
  var skipped by remember { mutableStateOf(false) }

  val bgColor = if (isDarkTheme) Color(0xFF0D0E14) else Color(0xFFEFEAE4)
  val accentRed = Color(0xFFE62429)
  val accentCyan = Color(0xFF00B8E6)
  val textColor = if (isDarkTheme) Color(0xFFF6F7FB) else Color(0xFF12131A)
  val webColor =
    if (isDarkTheme) Color.White.copy(alpha = 0.28f) else Color(0xFF12131A).copy(alpha = 0.22f)
  val glowColor = accentRed.copy(alpha = if (isDarkTheme) 0.26f else 0.14f)
  val barBrush = remember { Brush.horizontalGradient(listOf(accentRed, accentCyan)) }
  val webPath = remember { Path() }
  val interactionSource = remember { MutableInteractionSource() }

  val finishNow = {
    if (!skipped) {
      skipped = true
      currentOnFinished()
    }
  }

  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_STOP) finishNow()
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  LaunchedEffect(Unit) {
    timeline.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 1500, easing = LinearEasing),
    )
    delay(100)
    finishNow()
  }

  BackHandler(enabled = !skipped) { finishNow() }

  fun webProgressAt(t: Float): Float =
    FastOutSlowInEasing.transform((t / 0.48f).coerceIn(0f, 1f))

  fun ringProgressAt(t: Float): Float =
    FastOutSlowInEasing.transform(((t - 0.14f) / 0.42f).coerceIn(0f, 1f))

  fun spiderInAt(t: Float): Float =
    FastOutSlowInEasing.transform(((t - 0.20f) / 0.34f).coerceIn(0f, 1f))

  fun spiderScaleAt(t: Float): Float {
    val spiderIn = spiderInAt(t)
    val overshoot =
      if (spiderIn < 0.72f) (spiderIn / 0.72f) * 1.16f
      else 1.16f - ((spiderIn - 0.72f) / 0.28f) * 0.16f
    val pulse =
      if (t > 0.65f) 1f + 0.03f * sin(((t - 0.65f) / 0.35f) * PI * 2.0).toFloat() else 1f
    return overshoot * pulse
  }

  fun glitchAt(t: Float): Float {
    if (t !in 0.24f..0.62f) return 0f
    val local = (t - 0.24f) / 0.38f
    return (1f - local) * sin(local * PI * 4.0).toFloat()
  }

  fun wordmarkAt(t: Float): Float =
    FastOutSlowInEasing.transform(((t - 0.48f) / 0.30f).coerceIn(0f, 1f))

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(bgColor)
        .clickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = finishNow,
        ),
    contentAlignment = Alignment.Center,
  ) {
    // Ambient glow faded purely via GPU graphicsLayer alpha
    Box(
      modifier =
        Modifier.fillMaxSize()
          .graphicsLayer { alpha = webProgressAt(timeline.value) }
          .background(
            Brush.radialGradient(
              colors = listOf(glowColor, Color.Transparent),
              radius = 900f,
            ),
          ),
    )

    // Shooting radial web strands + concentric scalloped rings (precomputed trig, reused Path)
    Canvas(modifier = Modifier.fillMaxSize()) {
      val t = timeline.value
      val webProgress = webProgressAt(t)
      if (webProgress <= 0.001f) return@Canvas
      val ringProgress = ringProgressAt(t)
      val cx = size.width * 0.5f
      val cy = size.height * 0.5f - 28.dp.toPx()
      val maxR = size.maxDimension * 0.68f
      val spokeStroke = 1.6.dp.toPx()
      val redSpokeColor = accentRed.copy(alpha = 0.28f * webProgress)

      for (i in 0 until INTRO_SPOKES) {
        val len = maxR * webProgress
        drawLine(
          color = if (i % 3 == 0) redSpokeColor else webColor,
          start = Offset(cx, cy),
          end = Offset(cx + IntroSpokeCos[i] * len, cy + IntroSpokeSin[i] * len),
          strokeWidth = spokeStroke,
          cap = StrokeCap.Round,
        )
      }

      if (ringProgress > 0.02f) {
        val ringStroke = Stroke(width = 1.25.dp.toPx())
        for (idx in IntroRingFractions.indices) {
          val local = ((ringProgress - idx * 0.14f) / 0.55f).coerceIn(0f, 1f)
          if (local > 0.01f) {
            val r = maxR * IntroRingFractions[idx] * (0.4f + 0.6f * local)
            val sagR = r * 0.87f
            webPath.reset()
            webPath.moveTo(cx + IntroSpokeCos[0] * r, cy + IntroSpokeSin[0] * r)
            for (i in 0 until INTRO_SPOKES) {
              webPath.quadraticTo(
                cx + IntroMidCos[i] * sagR,
                cy + IntroMidSin[i] * sagR,
                cx + IntroSpokeCos[i + 1] * r,
                cy + IntroSpokeSin[i + 1] * r,
              )
            }
            drawPath(
              path = webPath,
              color = webColor.copy(alpha = webColor.alpha * local),
              style = ringStroke,
            )
          }
        }
      }
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      // Spider emblem with chromatic glitch echo (all animated purely on GPU layers)
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.size(136.dp).graphicsLayer {
            val t = timeline.value
            val s = spiderScaleAt(t)
            scaleX = s
            scaleY = s
            alpha = spiderInAt(t)
          },
      ) {
        SpiderManEmblemCanvas(
          color = accentCyan.copy(alpha = 0.72f),
          modifier =
            Modifier.size(124.dp).graphicsLayer {
              val g = glitchAt(timeline.value)
              val active = abs(g) > 0.02f
              alpha = if (active) 1f else 0f
              val dx = g * 14f
              translationX = -dx
              translationY = -dx * 0.35f
            },
        )
        SpiderManEmblemCanvas(
          color = accentRed.copy(alpha = 0.55f),
          modifier =
            Modifier.size(124.dp).graphicsLayer {
              val g = glitchAt(timeline.value)
              val active = abs(g) > 0.02f
              alpha = if (active) 1f else 0f
              val dx = g * 14f
              translationX = dx
              translationY = dx * 0.35f
            },
        )
        SpiderManEmblemCanvas(
          color = accentRed,
          knockoutColor = bgColor,
          knockoutWidth = 4.dp,
          modifier = Modifier.size(124.dp),
        )
      }

      Spacer(Modifier.height(14.dp))

      // Bold Millie wordmark (animated strictly via graphicsLayer)
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
          Modifier.graphicsLayer {
            val wp = wordmarkAt(timeline.value)
            alpha = wp
            translationY = (1f - wp) * 24.dp.toPx()
          },
      ) {
        Text(
          text = "MILLIE",
          fontFamily = SpiderManFonts.Sans,
          fontWeight = FontWeight.Black,
          fontSize = 36.sp,
          letterSpacing = 6.sp,
          color = textColor,
        )
        Spacer(Modifier.height(6.dp))
        Box(
          modifier =
            Modifier.width(92.dp)
              .height(3.5.dp)
              .graphicsLayer { scaleX = wordmarkAt(timeline.value).coerceAtLeast(0.08f) }
              .clip(CircleShape)
              .background(barBrush),
        )
        if (isSpiderManTheme) {
          Spacer(Modifier.height(10.dp))
          Text(
            text = "SPIDER-VERSE EDITION",
            fontFamily = SpiderManFonts.Sans,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 2.6.sp,
            color = accentRed.copy(alpha = 0.92f),
            modifier = Modifier.padding(horizontal = 12.dp),
          )
        }
      }
    }
  }
}
