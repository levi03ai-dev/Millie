package echo.music.iad1tya.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import echo.music.iad1tya.R
import echo.music.iad1tya.constants.AppIconTypeKey
import echo.music.iad1tya.utils.IconUtils
import echo.music.iad1tya.utils.rememberEnumPreference

/**
 * Returns the mipmap resource of the currently selected app icon, updating instantly when the user
 * picks a new icon in App Icon Settings (falling back to the active launcher alias).
 */
@Composable
fun rememberActiveAppIconRes(): Int {
  val context = LocalContext.current
  val iconType by
    rememberEnumPreference(
      key = AppIconTypeKey,
      defaultValue = IconUtils.getActiveIconType(context),
    )
  return IconUtils.getIconMipmapRes(iconType)
}

/**
 * Safely renders the active app icon (including `<adaptive-icon>` XML mipmaps on Android 8+)
 * as a Compose [Painter]. Compose's `painterResource()` throws [IllegalArgumentException] on
 * adaptive-icon XML drawables, so UI surfaces must use this helper instead.
 */
@Composable
fun rememberActiveAppIconPainter(sizePx: Int = 256): Painter {
  val context = LocalContext.current
  val iconRes = rememberActiveAppIconRes()
  val bitmap =
    remember(context, iconRes, sizePx) {
      runCatching {
        ContextCompat.getDrawable(context, iconRes)?.toBitmap(width = sizePx, height = sizePx)
      }.getOrNull()
    }
  return if (bitmap != null) {
    remember(bitmap) { BitmapPainter(bitmap.asImageBitmap()) }
  } else {
    painterResource(R.drawable.ic_launcher_nobg)
  }
}
