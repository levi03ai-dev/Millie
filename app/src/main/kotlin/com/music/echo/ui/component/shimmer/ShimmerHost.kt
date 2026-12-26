package echo.music.iad1tya.ui.component.shimmer

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.valentinilk.shimmer.defaultShimmerTheme
import com.valentinilk.shimmer.shimmer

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
  val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
  return defaultShimmerTheme.copy(
    animationSpec =
      infiniteRepeatable(
        animation =
          tween(
            durationMillis = 1200,
            easing = FastOutSlowInEasing,
            delayMillis = 120,
          ),
        repeatMode = RepeatMode.Restart,
      ),
    shaderColors =
      listOf(
        surfaceVariant.copy(alpha = 0.22f),
        surfaceVariant.copy(alpha = 0.45f),
        surfaceVariant.copy(alpha = 0.22f),
      ),
  )
}

/**
 * Lightweight, zero-saveLayer pulsing skeleton for initial Home load.
 * Uses a single shared InfiniteTransition driving GPU-composited alpha so it stays silky at 120fps.
 */
@Composable
fun HomeLoadingSkeleton(modifier: Modifier = Modifier) {
  val transition = rememberInfiniteTransition(label = "home_skeleton_pulse")
  val pulseAlpha by
    transition.animateFloat(
      initialValue = 0.32f,
      targetValue = 0.68f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_alpha",
    )
  val baseColor = MaterialTheme.colorScheme.surfaceVariant

  @Composable
  fun PulseBlock(blockModifier: Modifier, shape: Shape = RoundedCornerShape(12.dp)) {
    Box(
      modifier =
        blockModifier
          .graphicsLayer { alpha = pulseAlpha }
          .clip(shape)
          .background(baseColor),
    )
  }

  Column(
    modifier = modifier.fillMaxWidth().padding(top = 8.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    // Filter chips strip
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      PulseBlock(Modifier.size(32.dp), CircleShape)
      PulseBlock(Modifier.width(74.dp).height(32.dp), RoundedCornerShape(16.dp))
      PulseBlock(Modifier.width(88.dp).height(32.dp), RoundedCornerShape(16.dp))
      PulseBlock(Modifier.width(68.dp).height(32.dp), RoundedCornerShape(16.dp))
      PulseBlock(Modifier.width(82.dp).height(32.dp), RoundedCornerShape(16.dp))
    }

    // Hero card placeholder
    PulseBlock(
      Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(240.dp),
      RoundedCornerShape(24.dp),
    )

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
                  .graphicsLayer { alpha = pulseAlpha }
                  .clip(RoundedCornerShape(10.dp))
                  .background(baseColor.copy(alpha = 0.5f))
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
                    .background(baseColor),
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
        RoundedCornerShape(8.dp),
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
            PulseBlock(Modifier.fillMaxWidth().aspectRatio(1f), RoundedCornerShape(12.dp))
            PulseBlock(Modifier.fillMaxWidth(0.85f).height(12.dp), RoundedCornerShape(6.dp))
            PulseBlock(Modifier.fillMaxWidth(0.55f).height(10.dp), RoundedCornerShape(5.dp))
          }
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
  Box(
    modifier = modifier.fillMaxWidth().padding(vertical = 20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      tonalElevation = 2.dp,
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        CircularProgressIndicator(
          modifier = Modifier.size(16.dp),
          strokeWidth = 2.dp,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "Loading more…",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
