package echo.music.iad1tya.ui.component

import android.annotation.SuppressLint
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import echo.music.iad1tya.R
import echo.music.iad1tya.ui.screens.OptionStats
import echo.music.iad1tya.ui.theme.CyberpunkTextStyles
import echo.music.iad1tya.ui.theme.NothingRed
import echo.music.iad1tya.ui.theme.NothingTextStyles
import echo.music.iad1tya.ui.theme.SpiderManTextStyles
import echo.music.iad1tya.ui.theme.cyberpunk
import echo.music.iad1tya.ui.theme.isCyberpunkTheme
import echo.music.iad1tya.ui.theme.isNothingTheme
import echo.music.iad1tya.ui.theme.isSpiderManTheme
import echo.music.iad1tya.ui.theme.nothing
import echo.music.iad1tya.ui.theme.spiderMan

@Composable
fun <E> ChipsRow(
  chips: List<Pair<E, String>>,
  currentValue: E,
  onValueUpdate: (E) -> Unit,
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
  leading: (@Composable () -> Unit)? = null,
) {
  val isNothing = MaterialTheme.isNothingTheme
  val tokens = MaterialTheme.nothing
  val isCyberpunk = MaterialTheme.isCyberpunkTheme
  val cyber = MaterialTheme.cyberpunk
  val isSpiderMan = MaterialTheme.isSpiderManTheme
  val spider = MaterialTheme.spiderMan
  Row(
    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    modifier =
      modifier
        .fillMaxWidth()
        .padding(top = 8.dp, bottom = if (isSpiderMan) 8.dp else 4.dp)
        .horizontalScroll(rememberScrollState())
        .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal)),
  ) {
    Spacer(Modifier.width(12.dp))

    if (leading != null) {
      leading()
      Spacer(Modifier.width(8.dp))
    }

    chips.forEach { (value, label) ->
      val isSelected = currentValue == value

      if (isSpiderMan) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.height(30.dp)
              .spiderManComicBorder(
                shape = CircleShape,
                highlighted = isSelected,
                offsetDp = 1.8.dp,
                strokeWidthDp = if (isSelected) 1.6.dp else 1.4.dp,
                shadowColorOverride =
                  if (isSelected) spider.accentRed.copy(alpha = if (spider.isDark) 0.72f else 0.55f)
                  else spider.accentRed.copy(alpha = if (spider.isDark) 0.42f else 0.48f),
                outlineColorOverride =
                  if (isSelected) spider.inkBorder else spider.inkBorder,
              )
              .clip(CircleShape)
              .background(if (isSelected) spider.accentRed else spider.surface1)
              .clickable { onValueUpdate(value) }
              .padding(horizontal = 12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (isSelected) {
              Box(
                modifier = Modifier.size(6.dp).clip(CircleShape).background(spider.accentCyan),
              )
            }
            Text(
              text = label.uppercase(),
              style = SpiderManTextStyles.badge.copy(fontSize = 10.5.sp),
              color = if (isSelected) Color.White else spider.textPrimary,
              maxLines = 1,
            )
          }
        }
        Spacer(Modifier.width(9.dp))
        return@forEach
      }

      val cornerRadius by
        animateDpAsState(
          targetValue = if (isNothing) 999.dp else 12.dp,
          animationSpec =
            spring(
              dampingRatio = Spring.DampingRatioMediumBouncy,
              stiffness = Spring.StiffnessMedium,
            ),
          label = "corner_radius",
        )

      FilterChip(
        label = {
          Text(
            text = if (isNothing || isCyberpunk) label.uppercase() else label,
            style =
              when {
                isCyberpunk -> CyberpunkTextStyles.monoBadge.copy(fontSize = 11.sp)
                isNothing -> NothingTextStyles.monoBadge.copy(fontSize = 11.sp)
                else -> MaterialTheme.typography.labelLarge
              },
          )
        },
        selected = isSelected,
        colors =
          when {
            isCyberpunk ->
              FilterChipDefaults.filterChipColors(
                containerColor = cyber.surface1,
                labelColor = cyber.textSecondary,
                selectedContainerColor = cyber.accentCyan.copy(alpha = 0.2f),
                selectedLabelColor = cyber.accentCyan,
                selectedLeadingIconColor = cyber.accentYellow,
              )
            isNothing ->
              FilterChipDefaults.filterChipColors(
                containerColor = tokens.surface1,
                labelColor = tokens.textSecondary,
                selectedContainerColor = tokens.textPrimary,
                selectedLabelColor = tokens.canvas,
                selectedLeadingIconColor = NothingRed,
              )
            else ->
              FilterChipDefaults.filterChipColors(
                containerColor = containerColor,
                selectedContainerColor = MaterialTheme.colorScheme.onSurface,
                selectedLabelColor = MaterialTheme.colorScheme.surface,
                selectedLeadingIconColor = MaterialTheme.colorScheme.surface,
              )
          },
        onClick = { onValueUpdate(value) },
        leadingIcon =
          if (isSelected) {
            when {
              isCyberpunk -> {
                {
                  Box(modifier = Modifier.size(6.dp).background(cyber.accentYellow))
                }
              }
              isNothing -> {
                {
                  Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(NothingRed))
                }
              }
              else -> {
                {
                  Icon(
                    imageVector = Icons.Filled.Done,
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize),
                  )
                }
              }
            }
          } else {
            null
          },
        shape =
          when {
            isCyberpunk -> cyber.pillShape
            isNothing -> CircleShape
            else -> RoundedCornerShape(cornerRadius)
          },
        border =
          when {
            isCyberpunk ->
              BorderStroke(1.dp, if (isSelected) cyber.accentCyan else cyber.border)
            isNothing ->
              BorderStroke(1.dp, if (isSelected) tokens.textPrimary else tokens.border)
            else -> null
          },
        modifier =
          Modifier
            .then(
              if (isCyberpunk && isSelected) {
                Modifier.cyberpunkNeonBorder(cyber.pillShape, highlighted = true)
              } else {
                Modifier
              },
            )
            .animateContentSize(
            animationSpec =
              spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
              ),
          ),
      )

      Spacer(Modifier.width(8.dp))
    }
  }
}

@SuppressLint("UnusedContentLambdaTargetStateParameter")
@Composable
fun <Int> ChoiceChipsRow(
  chips: List<Pair<Int, String>>,
  options: List<Pair<OptionStats, String>>,
  selectedOption: OptionStats,
  onSelectionChange: (OptionStats) -> Unit,
  currentValue: Int,
  onValueUpdate: (Int) -> Unit,
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
) {
  val isNothing = MaterialTheme.isNothingTheme
  val tokens = MaterialTheme.nothing
  val isCyberpunk = MaterialTheme.isCyberpunkTheme
  val cyber = MaterialTheme.cyberpunk
  val isSpiderMan = MaterialTheme.isSpiderManTheme
  val spider = MaterialTheme.spiderMan
  var menuExpanded by remember { mutableStateOf(false) }

  var expandIconDegree by remember { mutableFloatStateOf(0f) }
  val rotationAnimation by
    animateFloatAsState(
      targetValue = expandIconDegree,
      animationSpec = tween(durationMillis = 400),
      label = "rotation",
    )

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .padding(bottom = if (isSpiderMan) 4.dp else 0.dp)
          .horizontalScroll(rememberScrollState())
          .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal)),
    ) {
      Spacer(Modifier.width(12.dp))
      Box(contentAlignment = Alignment.Center) {
        FilterChip(
          selected = false,
          modifier =
            Modifier.padding(horizontal = 4.dp)
              .then(
                if (isSpiderMan)
                  Modifier.spiderManComicBorder(
                    shape = CircleShape,
                    highlighted = false,
                    offsetDp = 1.5.dp,
                    strokeWidthDp = 1.4.dp,
                  )
                else Modifier,
              ),
          onClick = {
            menuExpanded = !menuExpanded
            expandIconDegree -= 180
          },
          label = {
            val selectedLabel =
              when (selectedOption) {
                OptionStats.WEEKS -> stringResource(id = R.string.weeks)
                OptionStats.MONTHS -> stringResource(id = R.string.months)
                OptionStats.YEARS -> stringResource(id = R.string.years)
                OptionStats.CONTINUOUS -> stringResource(id = R.string.continuous)
              }
            Text(
              text =
                if (isNothing || isCyberpunk || isSpiderMan) selectedLabel.uppercase()
                else selectedLabel,
              style =
                when {
                  isSpiderMan -> SpiderManTextStyles.badge.copy(fontSize = 11.sp)
                  isCyberpunk -> CyberpunkTextStyles.monoBadge.copy(fontSize = 11.sp)
                  isNothing -> NothingTextStyles.monoBadge
                  else -> MaterialTheme.typography.labelLarge
                },
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Tune,
              contentDescription = null,
              modifier = Modifier.size(FilterChipDefaults.IconSize),
            )
          },
          trailingIcon = {
            Icon(
              painter = painterResource(R.drawable.expand_more),
              contentDescription = null,
              modifier = Modifier.graphicsLayer(rotationZ = rotationAnimation),
            )
          },
          shape =
            when {
              isSpiderMan -> CircleShape
              isCyberpunk -> cyber.pillShape
              isNothing -> CircleShape
              else -> RoundedCornerShape(16.dp)
            },
          border =
            when {
              isSpiderMan -> null
              isCyberpunk -> BorderStroke(1.dp, cyber.border)
              isNothing -> BorderStroke(1.dp, tokens.border)
              else -> null
            },
          colors =
            FilterChipDefaults.filterChipColors(
              containerColor =
                when {
                  isSpiderMan -> spider.surface1
                  isCyberpunk -> cyber.surface1
                  isNothing -> tokens.surface1
                  else -> containerColor
                },
              selectedContainerColor =
                when {
                  isSpiderMan -> spider.accentRed
                  isCyberpunk -> cyber.accentCyan.copy(alpha = 0.2f)
                  isNothing -> tokens.textPrimary
                  else -> MaterialTheme.colorScheme.onSurface
                },
              labelColor =
                when {
                  isSpiderMan -> spider.textPrimary
                  isCyberpunk -> cyber.textPrimary
                  isNothing -> tokens.textPrimary
                  else -> MaterialTheme.colorScheme.onSurface
                },
              selectedLabelColor =
                when {
                  isSpiderMan -> Color.White
                  isCyberpunk -> cyber.accentCyan
                  isNothing -> tokens.canvas
                  else -> MaterialTheme.colorScheme.surface
                },
              iconColor =
                when {
                  isSpiderMan -> spider.accentRed
                  isCyberpunk -> cyber.accentCyan
                  isNothing -> tokens.textSecondary
                  else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
            ),
        )

        DropdownMenu(
          expanded = menuExpanded,
          onDismissRequest = {
            menuExpanded = false
            expandIconDegree += 180
          },
        ) {
          options.forEach { option ->
            DropdownMenuItem(
              text = {
                Text(
                  text =
                    if (isSpiderMan || isCyberpunk || isNothing) option.second.uppercase()
                    else option.second,
                  style =
                    when {
                      isSpiderMan -> SpiderManTextStyles.badge.copy(fontSize = 11.sp)
                      isCyberpunk -> CyberpunkTextStyles.monoBadge.copy(fontSize = 11.sp)
                      isNothing -> NothingTextStyles.monoBadge
                      else -> MaterialTheme.typography.bodyLarge
                    },
                )
              },
              onClick = {
                onSelectionChange(option.first)
                expandIconDegree += 180
                menuExpanded = false
              },
            )
          }
        }
      }

      Box(
        Modifier.height(FilterChipDefaults.Height)
          .padding(horizontal = 4.dp)
          .align(Alignment.CenterVertically),
      ) {
        VerticalDivider(
          color =
            when {
              isSpiderMan -> spider.inkBorder.copy(alpha = 0.45f)
              isCyberpunk -> cyber.border
              isNothing -> tokens.border
              else -> MaterialTheme.colorScheme.outlineVariant
            },
        )
      }

      chips.forEach { (value, label) ->
        val isSelected = currentValue == value

        val cornerRadius by
          animateDpAsState(
            targetValue = if (isNothing || isSpiderMan) 999.dp else 12.dp,
            animationSpec =
              spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
              ),
            label = "corner_radius",
          )

        FilterChip(
          label = {
            Text(
              text = if (isNothing || isCyberpunk || isSpiderMan) label.uppercase() else label,
              style =
                when {
                  isSpiderMan -> SpiderManTextStyles.badge.copy(fontSize = 11.sp)
                  isCyberpunk -> CyberpunkTextStyles.monoBadge.copy(fontSize = 11.sp)
                  isNothing -> NothingTextStyles.monoBadge
                  else -> MaterialTheme.typography.labelLarge
                },
            )
          },
          selected = isSelected,
          colors =
            FilterChipDefaults.filterChipColors(
              containerColor =
                when {
                  isSpiderMan -> spider.surface1
                  isCyberpunk -> cyber.surface1
                  isNothing -> tokens.surface1
                  else -> containerColor
                },
              selectedContainerColor =
                when {
                  isSpiderMan -> spider.accentRed
                  isCyberpunk -> cyber.accentCyan.copy(alpha = 0.2f)
                  isNothing -> tokens.textPrimary
                  else -> MaterialTheme.colorScheme.onSurface
                },
              labelColor =
                when {
                  isSpiderMan -> spider.textPrimary
                  isCyberpunk -> cyber.textSecondary
                  isNothing -> tokens.textSecondary
                  else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
              selectedLabelColor =
                when {
                  isSpiderMan -> Color.White
                  isCyberpunk -> cyber.accentCyan
                  isNothing -> tokens.canvas
                  else -> MaterialTheme.colorScheme.surface
                },
              selectedLeadingIconColor =
                when {
                  isSpiderMan -> spider.accentCyan
                  isCyberpunk -> cyber.accentYellow
                  isNothing -> tokens.canvas
                  else -> MaterialTheme.colorScheme.surface
                },
            ),
          onClick = { onValueUpdate(value) },
          leadingIcon =
            if (isSelected) {
              {
                when {
                  isSpiderMan ->
                    Box(
                      modifier =
                        Modifier.size(7.dp)
                          .clip(CircleShape)
                          .background(spider.accentCyan),
                    )
                  isCyberpunk ->
                    Box(modifier = Modifier.size(6.dp).background(cyber.accentYellow))
                  isNothing ->
                    Box(
                      modifier = Modifier.size(6.dp).clip(CircleShape).background(NothingRed),
                    )
                  else ->
                    Icon(
                      imageVector = Icons.Filled.Done,
                      contentDescription = null,
                      modifier = Modifier.size(FilterChipDefaults.IconSize),
                    )
                }
              }
            } else {
              null
            },
          shape =
            when {
              isSpiderMan -> CircleShape
              isCyberpunk -> cyber.pillShape
              isNothing -> CircleShape
              else -> RoundedCornerShape(cornerRadius)
            },
          border =
            when {
              isSpiderMan -> null
              isCyberpunk ->
                BorderStroke(1.dp, if (isSelected) cyber.accentCyan else cyber.border)
              isNothing ->
                BorderStroke(1.dp, if (isSelected) tokens.textPrimary else tokens.border)
              else -> null
            },
          modifier =
            Modifier.padding(horizontal = 4.dp)
              .then(
                when {
                  isSpiderMan ->
                    Modifier.spiderManComicBorder(
                      shape = CircleShape,
                      highlighted = isSelected,
                      offsetDp = if (isSelected) 2.5.dp else 1.5.dp,
                      strokeWidthDp = if (isSelected) 1.8.dp else 1.4.dp,
                      shadowColorOverride =
                        if (isSelected)
                          spider.accentRed.copy(alpha = if (spider.isDark) 0.72f else 0.55f)
                        else null,
                      outlineColorOverride =
                        if (isSelected && !spider.isDark) spider.inkBorder else null,
                    )
                  isCyberpunk && isSelected ->
                    Modifier.cyberpunkNeonBorder(cyber.pillShape, highlighted = true)
                  else -> Modifier
                },
              )
              .animateContentSize(
                animationSpec =
                  spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                  ),
              ),
        )
      }
    }
  }
}
