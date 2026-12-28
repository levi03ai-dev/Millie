package echo.music.iad1tya.ui.component.shimmer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import echo.music.iad1tya.constants.GridThumbnailHeight
import echo.music.iad1tya.constants.ThumbnailCornerRadius
import echo.music.iad1tya.ui.component.spiderManComicBorder
import echo.music.iad1tya.ui.theme.isSpiderManTheme
import echo.music.iad1tya.ui.theme.spiderMan

@Composable
fun GridItemPlaceHolder(
  modifier: Modifier = Modifier,
  thumbnailShape: Shape = RoundedCornerShape(ThumbnailCornerRadius),
  fillMaxWidth: Boolean = false,
  gridHeight: Dp = GridThumbnailHeight,
) {
  val isSpiderMan = MaterialTheme.isSpiderManTheme
  val spider = MaterialTheme.spiderMan
  val effectiveShape = if (isSpiderMan) spider.cardShape else thumbnailShape
  val baseColor = if (isSpiderMan) spider.surface2 else MaterialTheme.colorScheme.surfaceVariant
  Column(
    modifier =
      if (fillMaxWidth) {
        modifier.padding(12.dp).fillMaxWidth()
      } else {
        modifier.padding(12.dp).width(gridHeight)
      },
  ) {
    Spacer(
      modifier =
        (if (fillMaxWidth) {
            Modifier.fillMaxWidth()
          } else {
            Modifier.height(gridHeight)
          })
          .aspectRatio(1f)
          .then(
            if (isSpiderMan) {
              Modifier.spiderManComicBorder(
                shape = effectiveShape,
                highlighted = false,
                offsetDp = 2.dp,
                strokeWidthDp = 1.4.dp,
                shadowColorOverride =
                  spider.accentRed.copy(alpha = if (spider.isDark) 0.42f else 0.34f),
              )
            } else Modifier,
          )
          .clip(effectiveShape)
          .background(baseColor),
    )

    Spacer(modifier = Modifier.height(6.dp))

    TextPlaceholder()

    TextPlaceholder()
  }
}
