package echo.music.iad1tya.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import echo.music.iad1tya.constants.AppIconTypeKey
import echo.music.iad1tya.utils.AppIconType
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
