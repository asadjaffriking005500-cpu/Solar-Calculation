package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.ApplianceType
import com.example.domain.HomeLoadPreset
import com.example.domain.LoadCalculationSummary
import com.example.domain.SolarCalculator
import com.example.domain.SolarLoadCalculator
import com.example.ui.theme.LocalSolarColors
import java.util.Locale

@Composable
fun InputModeTogglePill(
  selectedMode: CalculatorInputMode,
  onModeSelected: (CalculatorInputMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  val solarColors = LocalSolarColors.current
  Surface(
    modifier = modifier.fillMaxWidth().testTag("input_mode_toggle"),
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
    border = BorderStroke(1.dp, solarColors.cardBorder),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      CalculatorInputMode.entries.forEach { mode ->
        val selected = mode == selectedMode
        val bgColor by
          animateColorAsState(
            targetValue = if (selected) solarColors.ctaYellow else Color.Transparent,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "input_mode_bg_${mode.name}",
          )
        val textColor by
          animateColorAsState(
            targetValue =
              if (selected) solarColors.ctaOnYellow else MaterialTheme.colorScheme.onSurface,
            label = "input_mode_txt_${mode.name}",
          )
        Box(
          modifier =
            Modifier.weight(1f)
              .clip(RoundedCornerShape(10.dp))
              .background(bgColor)
              .clickable { onModeSelected(mode) }
              .padding(vertical = 11.dp, horizontal = 8.dp)
              .testTag("mode_${mode.name.lowercase()}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = mode.label,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
fun ApplianceLoadSelector(
  applianceCounts: Map<ApplianceType, Int>,
  selectedPresetId: String?,
  loadSummary: LoadCalculationSummary,
  loadError: String?,
  onApplianceDelta: (ApplianceType, Int) -> Unit,
  onPresetSelected: (HomeLoadPreset) -> Unit,
  modifier: Modifier = Modifier,
) {
  val solarColors = LocalSolarColors.current

  Column(
    modifier = modifier.fillMaxWidth().testTag("appliance_load_selector"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(
      text = "Ghar ka saman chunein (Fans, Lights, AC...)",
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )

    // Quick Home Presets
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      SolarLoadCalculator.HOME_PRESETS.forEach { preset ->
        val selected = preset.id == selectedPresetId
        FilterChip(
          selected = selected,
          onClick = { onPresetSelected(preset) },
          modifier = Modifier.testTag("preset_${preset.id}"),
          label = {
            Column(modifier = Modifier.padding(vertical = 2.dp)) {
              Text(
                text = preset.title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              )
              Text(
                text = preset.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = solarColors.mutedText,
              )
            }
          },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = solarColors.chipSelectedBg,
              selectedLabelColor = MaterialTheme.colorScheme.onSurface,
            ),
        )
      }
    }

    // Live Load Summary Preview Banner
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = solarColors.resultBannerBg,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Total Running Load",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.78f),
            )
            Text(
              text = "${SolarCalculator.formatPkr(loadSummary.totalRunningWatts)} Watts",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
              color = Color.White,
              modifier = Modifier.testTag("live_total_watts"),
            )
          }

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = solarColors.ctaYellow,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = solarColors.ctaOnYellow,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text =
                  if (loadSummary.recommendedSolarKw > 0.0) {
                    val kwLabel =
                      if (loadSummary.recommendedSolarKw % 1.0 == 0.0) {
                        "${loadSummary.recommendedSolarKw.toInt()} kW"
                      } else {
                        "${loadSummary.recommendedSolarKw} kW"
                      }
                    "Best: $kwLabel Solar"
                  } else {
                    "Select Load"
                  },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = solarColors.ctaOnYellow,
                modifier = Modifier.testTag("live_recommended_kw"),
              )
            }
          }
        }

        Text(
          text = loadSummary.adviceRomanUrdu,
          style = MaterialTheme.typography.labelSmall,
          color = Color.White.copy(alpha = 0.88f),
        )
      }
    }

    // Individual Appliance Steppers
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
      border = BorderStroke(1.dp, solarColors.cardBorder),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
      ) {
        ApplianceType.entries.forEachIndexed { index, type ->
          val count = applianceCounts[type] ?: 0
          ApplianceStepperRow(
            type = type,
            count = count,
            onDecrement = { onApplianceDelta(type, -1) },
            onIncrement = { onApplianceDelta(type, +1) },
          )
          if (index < ApplianceType.entries.lastIndex) {
            HorizontalDivider(color = solarColors.cardBorder.copy(alpha = 0.4f))
          }
        }
      }
    }

    if (loadError != null) {
      Text(
        text = loadError,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.testTag("load_error_text"),
      )
    }
  }
}

@Composable
private fun ApplianceStepperRow(
  type: ApplianceType,
  count: Int,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
) {
  val solarColors = LocalSolarColors.current
  val icon = applianceIcon(type)
  val totalItemWatts = count * type.watts

  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(
      modifier =
        Modifier.size(36.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(
            if (count > 0) solarColors.ctaYellow.copy(alpha = 0.2f)
            else MaterialTheme.colorScheme.surfaceVariant,
          ),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint =
          if (count > 0) MaterialTheme.colorScheme.primary
          else solarColors.mutedText,
        modifier = Modifier.size(20.dp),
      )
    }

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = type.title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text =
          if (count > 0) "${type.subtitle} • ${SolarCalculator.formatPkr(totalItemWatts)}W"
          else type.subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = if (count > 0) solarColors.bachatGreen else solarColors.mutedText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, solarColors.cardBorder),
      ) {
        IconButton(
          onClick = onDecrement,
          enabled = count > 0,
          modifier = Modifier.size(48.dp).testTag("appliance_minus_${type.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Remove,
            contentDescription = "${type.title} kam karein",
            tint =
              if (count > 0) MaterialTheme.colorScheme.onSurface
              else solarColors.mutedText.copy(alpha = 0.4f),
          )
        }
      }

      Text(
        text = "$count",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(30.dp),
      )

      Surface(
        shape = CircleShape,
        color = solarColors.ctaYellow,
      ) {
        IconButton(
          onClick = onIncrement,
          enabled = count < type.maxCount,
          modifier = Modifier.size(48.dp).testTag("appliance_plus_${type.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = "${type.title} barhayein",
            tint = solarColors.ctaOnYellow,
          )
        }
      }
    }
  }
}

@Composable
fun SystemCapacityCard(
  systemKw: Double,
  userLoadSummaryText: String?,
  modifier: Modifier = Modifier,
) {
  val solarColors = LocalSolarColors.current
  val guide = SolarLoadCalculator.suggestCapacityForKw(systemKw)

  Surface(
    modifier = modifier.fillMaxWidth().testTag("system_capacity_card"),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, solarColors.cardBorder),
    shadowElevation = 4.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Is System Par Kya Chal Sakta Hai?",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Fans, lights aur ghar ke saman ki capacity",
            style = MaterialTheme.typography.labelSmall,
            color = solarColors.mutedText,
          )
        }
        Surface(
          shape = CircleShape,
          color = solarColors.chipSelectedBg,
        ) {
          Text(
            text =
              if (systemKw % 1.0 == 0.0) "${systemKw.toInt()} kW"
              else String.format(Locale.US, "%.1f kW", systemKw),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      if (!userLoadSummaryText.isNullOrBlank()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = solarColors.bachatGreen.copy(alpha = 0.12f),
        ) {
          Text(
            text = "Aapka Selected Load: $userLoadSummaryText",
            style = MaterialTheme.typography.labelLarge,
            color = solarColors.bachatGreen,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
          )
        }
      }

      CapacityDetailRow(
        icon = Icons.Rounded.Air,
        tint = solarColors.ctaYellow,
        title = "Fans & Lights",
        value = guide.fansLightsCapacity,
      )
      CapacityDetailRow(
        icon = Icons.Rounded.AcUnit,
        tint = MaterialTheme.colorScheme.primary,
        title = "Heavy Appliances",
        value = guide.heavyAppliancesCapacity,
      )
      CapacityDetailRow(
        icon = Icons.Rounded.ElectricalServices,
        tint = solarColors.warmOrange,
        title = "Recommended Inverter",
        value = guide.inverterLabel,
      )

      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = guide.bestPackageNote,
        style = MaterialTheme.typography.labelSmall,
        color = solarColors.mutedText,
      )
    }
  }
}

@Composable
private fun CapacityDetailRow(
  icon: ImageVector,
  tint: Color,
  title: String,
  value: String,
) {
  val solarColors = LocalSolarColors.current
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier =
        Modifier.size(34.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(tint.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(18.dp),
      )
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = solarColors.mutedText,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

private fun applianceIcon(type: ApplianceType): ImageVector =
  when (type) {
    ApplianceType.FAN -> Icons.Rounded.Air
    ApplianceType.LIGHT -> Icons.Rounded.Lightbulb
    ApplianceType.FRIDGE -> Icons.Rounded.Kitchen
    ApplianceType.TV_WIFI -> Icons.Rounded.Tv
    ApplianceType.AC_INVERTER -> Icons.Rounded.AcUnit
    ApplianceType.WATER_MOTOR -> Icons.Rounded.WaterDrop
    ApplianceType.IRON_WASHER -> Icons.Rounded.LocalLaundryService
  }
