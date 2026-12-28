package echo.music.iad1tya.utils

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

enum class AppIconType(val value: Int) {
  DEFAULT(0),
  LEGACY(1),
  STATIC(2),
  CAT(3),
  CRAZY_BLUE(4),
  POOKIE(5),
  SKY(6),
  ECHO_CAT(7),
  BILLIE_EILISH(13),
  SABRINA_CARPENTER(14),
  SABRINA_CARPENTER_2(15),
  CRAFT(16),
  SADIE(17),
  NEON_GLASS(18),
  MILLIE_BOBBY_BROWN(19),
  GTA_6(20),
}

object IconUtils {
  fun setIcon(context: Context, iconType: AppIconType) {
    val pm = context.packageManager

    val dynamic = ComponentName(context, "echo.music.iad1tya.MainActivityAlias")
    val legacy = ComponentName(context, "echo.music.iad1tya.MainActivityLegacy")
    val static = ComponentName(context, "echo.music.iad1tya.MainActivityStatic")
    val cat = ComponentName(context, "echo.music.iad1tya.MainActivityCat")
    val crazyBlue = ComponentName(context, "echo.music.iad1tya.MainActivityCrazyBlue")
    val pookie = ComponentName(context, "echo.music.iad1tya.MainActivityPookie")
    val sky = ComponentName(context, "echo.music.iad1tya.MainActivitySky")
    val echoCat = ComponentName(context, "echo.music.iad1tya.MainActivityEchoCat")
    val billieEilish = ComponentName(context, "echo.music.iad1tya.MainActivityBillieEilish")
    val sabrina = ComponentName(context, "echo.music.iad1tya.MainActivitySabrina")
    val sabrina2 = ComponentName(context, "echo.music.iad1tya.MainActivitySabrina2")
    val craft = ComponentName(context, "echo.music.iad1tya.MainActivityCraft")
    val sadie = ComponentName(context, "echo.music.iad1tya.MainActivitySadie")
    val neonGlass = ComponentName(context, "echo.music.iad1tya.MainActivityNeonGlass")
    val millie = ComponentName(context, "echo.music.iad1tya.MainActivityMillie")
    val gta6 = ComponentName(context, "echo.music.iad1tya.MainActivityGta6")

    pm.setComponentEnabledSetting(
      dynamic,
      if (iconType == AppIconType.DEFAULT) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
      else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      PackageManager.DONT_KILL_APP,
    )
    pm.setComponentEnabledSetting(
      legacy,
      if (iconType == AppIconType.LEGACY) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
      else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      PackageManager.DONT_KILL_APP,
    )
    pm.setComponentEnabledSetting(
      static,
      if (iconType == AppIconType.STATIC) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
      else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      PackageManager.DONT_KILL_APP,
    )
    pm.setComponentEnabledSetting(
      cat,
      if (iconType == AppIconType.CAT) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
      else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      PackageManager.DONT_KILL_APP,
    )
    pm.setComponentEnabledSetting(
      crazyBlue,
      if (iconType == AppIconType.CRAZY_BLUE) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
      else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      PackageManager.DONT_KILL_APP,
    )
    pm.setComponentEnabledSetting(
      pookie,
      if (iconType == AppIconType.POOKIE) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
      else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      PackageManager.DONT_KILL_APP,
    )
    pm.setComponentEnabledSetting(
      sky,
      if (iconType == AppIconType.SKY) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
      else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      PackageManager.DONT_KILL_APP,
    )
    pm.setComponentEnabledSetting(
      echoCat,
      if (iconType == AppIconType.ECHO_CAT) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
      else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      PackageManager.DONT_KILL_APP,
    )
    pm.setComponentEnabledSetting(
      billieEilish,
      if (iconType == AppIconType.BILLIE_EILISH) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
      else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      PackageManager.DONT_KILL_APP,
    )
    pm.setComponentEnabledSetting(
      sabrina,
      if (iconType == AppIconType.SABRINA_CARPENTER) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
      else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      PackageManager.DONT_KILL_APP,
    )
    pm.setComponentEnabledSetting(
      sabrina2,
      if (iconType == AppIconType.SABRINA_CARPENTER_2)
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED
      else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      PackageManager.DONT_KILL_APP,
    )
    pm.setComponentEnabledSetting(
      craft,
      if (iconType == AppIconType.CRAFT) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
      else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      PackageManager.DONT_KILL_APP,
    )
    pm.setComponentEnabledSetting(
      sadie,
      if (iconType == AppIconType.SADIE) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
      else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      PackageManager.DONT_KILL_APP,
    )
    pm.setComponentEnabledSetting(
      neonGlass,
      if (iconType == AppIconType.NEON_GLASS) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
      else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      PackageManager.DONT_KILL_APP,
    )
    pm.setComponentEnabledSetting(
      millie,
      if (iconType == AppIconType.MILLIE_BOBBY_BROWN) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
      else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      PackageManager.DONT_KILL_APP,
    )
    pm.setComponentEnabledSetting(
      gta6,
      if (iconType == AppIconType.GTA_6) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
      else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      PackageManager.DONT_KILL_APP,
    )
  }

  private val aliasToType: List<Pair<String, AppIconType>> =
    listOf(
      "echo.music.iad1tya.MainActivityAlias" to AppIconType.DEFAULT,
      "echo.music.iad1tya.MainActivityLegacy" to AppIconType.LEGACY,
      "echo.music.iad1tya.MainActivityStatic" to AppIconType.STATIC,
      "echo.music.iad1tya.MainActivityCat" to AppIconType.CAT,
      "echo.music.iad1tya.MainActivityCrazyBlue" to AppIconType.CRAZY_BLUE,
      "echo.music.iad1tya.MainActivityPookie" to AppIconType.POOKIE,
      "echo.music.iad1tya.MainActivitySky" to AppIconType.SKY,
      "echo.music.iad1tya.MainActivityEchoCat" to AppIconType.ECHO_CAT,
      "echo.music.iad1tya.MainActivityBillieEilish" to AppIconType.BILLIE_EILISH,
      "echo.music.iad1tya.MainActivitySabrina" to AppIconType.SABRINA_CARPENTER,
      "echo.music.iad1tya.MainActivitySabrina2" to AppIconType.SABRINA_CARPENTER_2,
      "echo.music.iad1tya.MainActivityCraft" to AppIconType.CRAFT,
      "echo.music.iad1tya.MainActivitySadie" to AppIconType.SADIE,
      "echo.music.iad1tya.MainActivityNeonGlass" to AppIconType.NEON_GLASS,
      "echo.music.iad1tya.MainActivityMillie" to AppIconType.MILLIE_BOBBY_BROWN,
      "echo.music.iad1tya.MainActivityGta6" to AppIconType.GTA_6,
    )

  /** Resolves the currently active launcher icon alias from PackageManager. */
  fun getActiveIconType(context: Context): AppIconType {
    val pm = context.packageManager
    for ((className, type) in aliasToType) {
      val state =
        runCatching { pm.getComponentEnabledSetting(ComponentName(context, className)) }
          .getOrDefault(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
      if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) return type
    }
    return AppIconType.DEFAULT
  }

  /** Maps any [AppIconType] to its full-color mipmap launcher resource. */
  fun getIconMipmapRes(iconType: AppIconType): Int =
    when (iconType) {
      AppIconType.DEFAULT -> echo.music.iad1tya.R.mipmap.ic_launcher
      AppIconType.LEGACY -> echo.music.iad1tya.R.mipmap.legacy_icon
      AppIconType.STATIC -> echo.music.iad1tya.R.mipmap.ic_launcher_static
      AppIconType.CAT -> echo.music.iad1tya.R.mipmap.cat_icon
      AppIconType.CRAZY_BLUE -> echo.music.iad1tya.R.mipmap.crazy_blue_icon
      AppIconType.POOKIE -> echo.music.iad1tya.R.mipmap.pookie_icon
      AppIconType.SKY -> echo.music.iad1tya.R.mipmap.sky_icon
      AppIconType.ECHO_CAT -> echo.music.iad1tya.R.mipmap.echo_cat_icon
      AppIconType.BILLIE_EILISH -> echo.music.iad1tya.R.mipmap.billie_eilish_icon
      AppIconType.SABRINA_CARPENTER -> echo.music.iad1tya.R.mipmap.ic_launcher_sabrina
      AppIconType.SABRINA_CARPENTER_2 -> echo.music.iad1tya.R.mipmap.ic_launcher_sabrina2
      AppIconType.CRAFT -> echo.music.iad1tya.R.mipmap.ic_launcher_craft
      AppIconType.SADIE -> echo.music.iad1tya.R.mipmap.ic_launcher_sadie
      AppIconType.NEON_GLASS -> echo.music.iad1tya.R.mipmap.ic_launcher_neon_glass
      AppIconType.MILLIE_BOBBY_BROWN -> echo.music.iad1tya.R.mipmap.ic_launcher_millie
      AppIconType.GTA_6 -> echo.music.iad1tya.R.mipmap.ic_launcher_gta6
    }

  /** Returns the mipmap resource for whichever app icon is currently enabled. */
  fun getActiveIconMipmapRes(context: Context): Int = getIconMipmapRes(getActiveIconType(context))
}
