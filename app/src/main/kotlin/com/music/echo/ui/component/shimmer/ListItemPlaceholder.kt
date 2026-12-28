package echo.music.iad1tya.ui.component.shimmer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import echo.music.iad1tya.constants.ListItemHeight
import echo.music.iad1tya.constants.ListThumbnailSize
import echo.music.iad1tya.constants.ThumbnailCornerRadius
import echo.music.iad1tya.ui.component.spiderManComicBorder
import echo.music.iad1tya.ui.theme.isSpiderManTheme
import echo.music.iad1tya.ui.theme.spiderMan

@Composable
fun ListItemPlaceHolder(
  modifier: Modifier = Modifier,
  thumbnailShape: Shape = RoundedCornerShape(ThumbnailCornerRadius),
) {
  val isSpiderMan = MaterialTheme.isSpiderManTheme
  val spider = MaterialTheme.spiderMan
  val cardShape = RoundedCornerShape(16.dp)
  val thumbColor = if (isSpiderMan) spider.surface2 else MaterialTheme.colorScheme.surfaceVariant
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier =
      modifier
        .then(
          if (isSpiderMan) {
            Modifier.padding(vertical = 3.5.dp, horizontal = 12.dp)
              .spiderManComicBorder(
                shape = cardShape,
                highlighted = false,
                offsetDp = 1.5.dp,
                strokeWidthDp = 0.dp,
                shadowColorOverride =
                  spider.accentRed.copy(alpha = if (spider.isDark) 0.30f else 0.24f),
                outlineColorOverride = Color.Transparent,
              )
              .clip(cardShape)
              .background(spider.surface1)
              .height(ListItemHeight)
              .padding(horizontal = 6.dp)
          } else {
            Modifier.padding(vertical = 2.dp).height(ListItemHeight).padding(horizontal = 16.dp)
          },
        ),
  ) {
    Spacer(
      modifier =
        Modifier.padding(6.dp)
          .size(ListThumbnailSize)
          .clip(if (isSpiderMan) RoundedCornerShape(10.dp) else thumbnailShape)
          .background(thumbColor),
    )

    Column(
      modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
    ) {
      TextPlaceholder()
      TextPlaceholder()
    }
  }
}
