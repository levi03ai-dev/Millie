package echo.music.iad1tya.ui.component

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.view.SurfaceView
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import echo.music.iad1tya.R
import echo.music.iad1tya.ui.theme.SpiderManFonts
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/** The intro video's own background, so its faded edges blend into the screen around it. */
private val LaunchIntroBackground = Color(0xFF050407)

/** The intro is skipped when its first frame is not on screen by then, as on a busy phone. */
private const val LaunchIntroFirstFrameTimeoutMs = 3_000L

/** Ends the intro even if the video never reports that it ended. */
private const val LaunchIntroTimeoutMs = 8_000L

/** How long the video takes to fade into the background before the intro fades out. */
private const val LaunchIntroCoverFadeMs = 250

/**
 * Plays the Millie launch intro over the app as it opens. In Spider-Verse theme it plays a crisp
 * pure-Compose Spider-Man web-shooting + chromatic spider emblem intro; otherwise it plays the
 * bundled video intro. Tapping or pressing back skips immediately.
 */
@Composable
fun LaunchIntro(
  onFinished: () -> Unit,
  modifier: Modifier = Modifier,
  isSpiderManTheme: Boolean = false,
  isDarkTheme: Boolean = true,
) {
  if (isSpiderManTheme) {
    SpiderManLaunchIntro(
      onFinished = onFinished,
      isDarkTheme = isDarkTheme,
      modifier = modifier,
    )
    return
  }

  val context = LocalContext.current
  val currentOnFinished by rememberUpdatedState(onFinished)
  val audioManager = remember { context.getSystemService(AudioManager::class.java) }
  // Other audio is checked only before the intro plays: once it does, its own sound is active too.
  val mustBeSilent = { beforePlaying: Boolean ->
    audioManager == null ||
      audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL ||
      (beforePlaying && audioManager.isMusicActive)
  }
  val player = remember {
    ExoPlayer.Builder(context).build().apply {
      volume = if (mustBeSilent(true)) 0f else 1f
      setMediaItem(
        MediaItem.fromUri("android.resource://${context.packageName}/${R.raw.launch_intro}")
      )
      prepare()
    }
  }
  var started by remember { mutableStateOf(false) }
  var finishing by remember { mutableStateOf(false) }
  var showVideo by remember { mutableStateOf(true) }
  val cover = remember { Animatable(1f) }
  val finish = {
    if (!finishing) {
      finishing = true
      player.pause()
    }
  }

  DisposableEffect(player) {
    val listener =
      object : Player.Listener {
        override fun onRenderedFirstFrame() {
          if (!started && !finishing) {
            started = true
            // Music may have started while the first frame was on its way.
            if (mustBeSilent(true)) player.volume = 0f
            player.play()
          }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
          if (playbackState == Player.STATE_ENDED) finish()
        }

        override fun onPlayerError(error: PlaybackException) {
          finish()
        }
      }
    val ringerReceiver =
      object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
          if (mustBeSilent(false)) player.volume = 0f
        }
      }
    player.addListener(listener)
    ContextCompat.registerReceiver(
      context,
      ringerReceiver,
      IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION),
      ContextCompat.RECEIVER_NOT_EXPORTED,
    )
    onDispose {
      context.unregisterReceiver(ringerReceiver)
      player.removeListener(listener)
      player.release()
    }
  }

  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_STOP) finish()
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  LaunchedEffect(player) {
    withTimeoutOrNull(LaunchIntroFirstFrameTimeoutMs) {
      snapshotFlow { started || finishing }.first { it }
    }
    if (started && !finishing) {
      cover.snapTo(0f)
      withTimeoutOrNull(LaunchIntroTimeoutMs) { snapshotFlow { finishing }.first { it } }
      finish()
      cover.animateTo(1f, tween(durationMillis = LaunchIntroCoverFadeMs))
    }
    finish()
    showVideo = false
    currentOnFinished()
  }

  BackHandler(enabled = !finishing) { finish() }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(LaunchIntroBackground)
        .drawWithContent {
          drawContent()
          drawRect(LaunchIntroBackground, alpha = cover.value)
        }
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = finish,
        ),
    contentAlignment = Alignment.Center,
  ) {
    if (showVideo) {
      AndroidView(
        factory = { viewContext -> SurfaceView(viewContext).also(player::setVideoSurfaceView) },
        modifier = Modifier.sizeIn(maxWidth = 480.dp, maxHeight = 480.dp).aspectRatio(1f),
      )
    }
  }
}

/**
 * High-FPS Spider-Verse animated intro:
 * radial web silk shoots outward, concentric scalloped rings snap in, the crimson spider emblem
 * slams in with cyan/red chromatic glitch echo, and the bold "MILLIE" wordmark reveals beneath.
 */
@Composable
private fun SpiderManLaunchIntro(
  onFinished: () -> Unit,
  isDarkTheme: Boolean,
  modifier: Modifier = Modifier,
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
      animationSpec = tween(durationMillis = 1550, easing = LinearEasing),
    )
    delay(120)
    finishNow()
  }

  BackHandler(enabled = !skipped) { finishNow() }

  val t = timeline.value
  val webProgress = ((t / 0.48f).coerceIn(0f, 1f)).let { FastOutSlowInEasing.transform(it) }
  val ringProgress = (((t - 0.14f) / 0.42f).coerceIn(0f, 1f)).let { FastOutSlowInEasing.transform(it) }
  val spiderIn = (((t - 0.20f) / 0.34f).coerceIn(0f, 1f)).let { FastOutSlowInEasing.transform(it) }
  val spiderOvershoot =
    when {
      spiderIn < 0.72f -> (spiderIn / 0.72f) * 1.16f
      else -> 1.16f - ((spiderIn - 0.72f) / 0.28f) * 0.16f
    }
  val glitchStrength =
    if (t in 0.24f..0.62f) {
      val local = (t - 0.24f) / 0.38f
      (1f - local) * sin(local * PI * 4.0).toFloat()
    } else 0f
  val wordmarkProgress =
    (((t - 0.48f) / 0.30f).coerceIn(0f, 1f)).let { FastOutSlowInEasing.transform(it) }
  val pulse =
    if (t > 0.65f) 1f + 0.03f * sin(((t - 0.65f) / 0.35f) * PI * 2.0).toFloat() else 1f

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(bgColor)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = finishNow,
        ),
    contentAlignment = Alignment.Center,
  ) {
    // Subtle crimson & cyan Spider-Verse ambient glow
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.radialGradient(
              colors =
                listOf(
                  accentRed.copy(alpha = (if (isDarkTheme) 0.26f else 0.14f) * webProgress),
                  Color.Transparent,
                ),
              radius = 900f,
            ),
          ),
    )

    // Shooting radial web strands + concentric scalloped rings
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = size.width / 2f
      val cy = size.height / 2f - 28.dp.toPx()
      val maxR = size.maxDimension * 0.68f
      val spokes = 12
      val spokeStroke = 1.6.dp.toPx()

      for (i in 0 until spokes) {
        val angle = (i * (2.0 * PI / spokes)) - (PI / 12.0)
        val ex = cx + cos(angle).toFloat() * maxR * webProgress
        val ey = cy + sin(angle).toFloat() * maxR * webProgress
        drawLine(
          color = if (i % 3 == 0) accentRed.copy(alpha = 0.28f * webProgress) else webColor,
          start = Offset(cx, cy),
          end = Offset(ex, ey),
          strokeWidth = spokeStroke,
          cap = StrokeCap.Round,
        )
      }

      if (ringProgress > 0.02f) {
        val ringFractions = listOf(0.14f, 0.26f, 0.40f, 0.56f)
        ringFractions.forEachIndexed { idx, frac ->
          val local = ((ringProgress - idx * 0.14f) / 0.55f).coerceIn(0f, 1f)
          if (local > 0.01f) {
            val r = maxR * frac * (0.4f + 0.6f * local)
            val path = Path()
            for (i in 0..spokes) {
              val a0 = (i * (2.0 * PI / spokes)) - (PI / 12.0)
              val x0 = cx + cos(a0).toFloat() * r
              val y0 = cy + sin(a0).toFloat() * r
              if (i == 0) {
                path.moveTo(x0, y0)
              } else {
                val aPrev = ((i - 1) * (2.0 * PI / spokes)) - (PI / 12.0)
                val aMid = (aPrev + a0) / 2.0
                val sagR = r * 0.87f
                path.quadraticTo(
                  cx + cos(aMid).toFloat() * sagR,
                  cy + sin(aMid).toFloat() * sagR,
                  x0,
                  y0,
                )
              }
            }
            drawPath(
              path = path,
              color = webColor.copy(alpha = webColor.alpha * local),
              style = Stroke(width = 1.25.dp.toPx()),
            )
          }
        }
      }
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      // Spider emblem with chromatic glitch echo (cyan + crimson ghost layers)
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.size(136.dp)
            .graphicsLayer {
              val s = spiderOvershoot * pulse
              scaleX = s
              scaleY = s
              alpha = spiderIn
            },
      ) {
        if (kotlin.math.abs(glitchStrength) > 0.02f) {
          val dx = (glitchStrength * 14f).roundToInt()
          SpiderManEmblemCanvas(
            color = accentCyan.copy(alpha = 0.72f),
            modifier = Modifier.size(124.dp).offset { IntOffset(-dx, (-dx * 0.35f).roundToInt()) },
          )
          SpiderManEmblemCanvas(
            color = accentRed.copy(alpha = 0.55f),
            modifier = Modifier.size(124.dp).offset { IntOffset(dx, (dx * 0.35f).roundToInt()) },
          )
        }
        SpiderManEmblemCanvas(
          color = accentRed,
          knockoutColor = bgColor,
          knockoutWidth = 4.dp,
          modifier = Modifier.size(124.dp),
        )
      }

      Spacer(Modifier.height(14.dp))

      // Bold comic wordmark
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
          Modifier.graphicsLayer {
            alpha = wordmarkProgress
            translationY = (1f - wordmarkProgress) * 24.dp.toPx()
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
            Modifier.width(92.dp * wordmarkProgress.coerceAtLeast(0.1f))
              .height(3.5.dp)
              .clip(CircleShape)
              .background(Brush.horizontalGradient(listOf(accentRed, accentCyan))),
        )
        Spacer(Modifier.height(10.dp))
        Text(
          text = "SPIDER-VERSE EDITION",
          fontFamily = SpiderManFonts.Sans,
          fontWeight = FontWeight.Bold,
          fontSize = 11.sp,
          letterSpacing = 2.6.sp,
          color = accentRed.copy(alpha = 0.92f),
          modifier = Modifier.alpha(wordmarkProgress).padding(horizontal = 12.dp),
        )
      }
    }
  }
}
