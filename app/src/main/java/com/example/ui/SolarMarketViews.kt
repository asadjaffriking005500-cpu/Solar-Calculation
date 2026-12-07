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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cable
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SolarPower
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.CompanySortOrder
import com.example.domain.SolarCalculationResult
import com.example.domain.SolarCalculator
import com.example.domain.SolarHardwareRates
import com.example.domain.SolarMarketCatalog
import com.example.domain.SolarPanelCompany
import com.example.ui.theme.LocalSolarColors

@Composable
fun CompaniesRankingSection(
  companies: List<SolarPanelCompany>,
  selectedCompanyId: String,
  sortOrder: CompanySortOrder,
  hardwareRates: SolarHardwareRates,
  baseCalculation: SolarCalculationResult?,
  isOnlineLive: Boolean,
  onSortOrderSelected: (CompanySortOrder) -> Unit,
  onCompanySelected: (SolarPanelCompany) -> Unit,
  modifier: Modifier = Modifier,
) {
  val solarColors = LocalSolarColors.current

  Column(
    modifier = modifier.fillMaxWidth().testTag("companies_ranking_section"),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Market Verdict & High-to-Low Guide Banner
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = solarColors.resultBannerBg,
      shadowElevation = 4.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = solarColors.ctaYellow,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = "Konsi Solar Company Best Hai? (High → Low)",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
          )
        }
        Text(
          text = hardwareRates.bestCompanyPickRomanUrdu,
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.9f),
        )
        Text(
          text = hardwareRates.marketSummaryRomanUrdu,
          style = MaterialTheme.typography.labelSmall,
          color = Color.White.copy(alpha = 0.74f),
        )
      }
    }

    // Sort Chips
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      CompanySortOrder.entries.forEach { order ->
        val active = order == sortOrder
        FilterChip(
          selected = active,
          onClick = { onSortOrderSelected(order) },
          label = {
            Text(
              text = order.label,
              style = MaterialTheme.typography.labelSmall,
            )
          },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = solarColors.ctaYellow.copy(alpha = 0.24f),
              selectedLabelColor = MaterialTheme.colorScheme.onSurface,
            ),
        )
      }
    }

    // Ranked Company Cards
    companies.forEach { company ->
      val isSelected = company.id == selectedCompanyId
      val completePackageEstimate =
        baseCalculation?.let { base ->
          SolarMarketCatalog.buildCompleteQuote(
            baseCalculation = base,
            company = company,
            hardwareRates = hardwareRates,
            isOnlineLiveRates = isOnlineLive,
          ).totalTurnkeyCostPkr
        }

      CompanyRankCard(
        company = company,
        isSelected = isSelected,
        estimatedPackageCost = completePackageEstimate,
        onSelectClick = { onCompanySelected(company) },
      )
    }
  }
}

@Composable
private fun CompanyRankCard(
  company: SolarPanelCompany,
  isSelected: Boolean,
  estimatedPackageCost: Double?,
  onSelectClick: () -> Unit,
) {
  val solarColors = LocalSolarColors.current
  val borderColor by
    animateColorAsState(
      targetValue = if (isSelected) solarColors.ctaYellow else solarColors.cardBorder,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "company_card_border",
    )

  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .clickable { onSelectClick() }
        .testTag("company_card_${company.id}"),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
    shadowElevation = if (isSelected) 6.dp else 3.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier.size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                  if (company.qualityRank <= 2) solarColors.ctaYellow
                  else MaterialTheme.colorScheme.surfaceVariant,
                ),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "#${company.qualityRank}",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
              color =
                if (company.qualityRank <= 2) solarColors.ctaOnYellow
                else MaterialTheme.colorScheme.onSurface,
            )
          }

          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = company.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
              )
              if (company.qualityRank <= 3) {
                Icon(
                  imageVector = Icons.Rounded.Verified,
                  contentDescription = null,
                  tint = solarColors.bachatGreen,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
            Text(
              text = "${company.seriesName} • ${company.tierLabel}",
              style = MaterialTheme.typography.labelSmall,
              color = solarColors.mutedText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Surface(
          shape = CircleShape,
          color =
            if (isSelected) solarColors.bachatGreen.copy(alpha = 0.16f)
            else solarColors.chipSelectedBg,
        ) {
          Text(
            text = if (isSelected) "Selected" else company.badge,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isSelected) solarColors.bachatGreen else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      // Plate Rates Row
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        MetricMiniColumn(
          label = "Per Watt",
          value = "Rs ${String.format(java.util.Locale.US, "%.1f", company.ratePerWattPkr)}",
        )
        MetricMiniColumn(
          label = "1 Plate (${company.wattagePerPanel}W)",
          value = "Rs ${SolarCalculator.formatPkr(company.pricePerPlatePkr)}",
        )
        MetricMiniColumn(
          label = "Efficiency",
          value = "${company.efficiencyPercent}% • ${company.warrantyYears}y",
        )
      }

      Text(
        text = "Best for: ${company.bestForRomanUrdu}",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = company.prosRomanUrdu,
        style = MaterialTheme.typography.bodyMedium,
        color = solarColors.mutedText,
      )

      if (estimatedPackageCost != null) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = solarColors.bachatGreen.copy(alpha = 0.12f),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Aapka Complete Package Estimate",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Rs ${SolarCalculator.formatPkr(estimatedPackageCost)}",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
              color = solarColors.bachatGreen,
            )
          }
        }
      }

      Button(
        onClick = onSelectClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        colors =
          if (isSelected) {
            ButtonDefaults.buttonColors(
              containerColor = solarColors.bachatGreen,
              contentColor = Color.White,
            )
          } else {
            ButtonDefaults.buttonColors(
              containerColor = solarColors.ctaYellow,
              contentColor = solarColors.ctaOnYellow,
            )
          },
        contentPadding = PaddingValues(vertical = 10.dp),
      ) {
        if (isSelected) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Calculator mein Selected",
            style = MaterialTheme.typography.labelLarge,
          )
        } else {
          Text(
            text = "${company.name} ke saath Hisab Karein",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun MetricMiniColumn(label: String, value: String) {
  val solarColors = LocalSolarColors.current
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = solarColors.mutedText,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
fun EquipmentRatesSection(
  hardwareRates: SolarHardwareRates,
  companies: List<SolarPanelCompany>,
  activeQuote: com.example.domain.CompleteSolarQuote?,
  isOnlineLive: Boolean,
  onRefreshOnline: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val solarColors = LocalSolarColors.current

  Column(
    modifier = modifier.fillMaxWidth().testTag("equipment_rates_section"),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, solarColors.cardBorder),
      shadowElevation = 4.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Naya Solar Lagwane Ki Complete Chizein",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text =
                if (isOnlineLive) "Live AI Market Rates active hain"
                else "Pakistan standard market rates (PKR)",
              style = MaterialTheme.typography.labelSmall,
              color = if (isOnlineLive) solarColors.bachatGreen else solarColors.mutedText,
            )
          }
          OutlinedButton(
            onClick = onRefreshOnline,
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Live Rates", style = MaterialTheme.typography.labelSmall)
          }
        }

        HorizontalDivider(color = solarColors.cardBorder)

        val topCompany = companies.first()
        val budgetCompany = companies.last()

        EquipmentRateRow(
          icon = Icons.Rounded.SolarPower,
          tint = solarColors.ctaYellow,
          title = "Solar Plates (N-Type / Mono PERC)",
          subtitle = "${topCompany.name} se ${budgetCompany.name} tak",
          rate =
            "Rs ${SolarCalculator.formatPkr(budgetCompany.ratePerWattPkr)} – ${SolarCalculator.formatPkr(topCompany.ratePerWattPkr)} / Watt",
        )
        HorizontalDivider(color = solarColors.cardBorder.copy(alpha = 0.45f))

        EquipmentRateRow(
          icon = Icons.Rounded.ElectricalServices,
          tint = MaterialTheme.colorScheme.primary,
          title = "On-Grid Inverter (Sungrow / Solis / Knox)",
          subtitle = "Smart Wi-Fi Net-Metering compatible",
          rate = "Rs ${SolarCalculator.formatPkr(hardwareRates.onGridInverterPerKwPkr)} / kW",
        )
        HorizontalDivider(color = solarColors.cardBorder.copy(alpha = 0.45f))

        EquipmentRateRow(
          icon = Icons.Rounded.ElectricalServices,
          tint = solarColors.warmOrange,
          title = "Hybrid Inverter (Nitrox / GoodWe / Fronus)",
          subtitle = "Battery + Grid + Solar dual backup",
          rate = "Rs ${SolarCalculator.formatPkr(hardwareRates.hybridInverterPerKwPkr)} / kW",
        )
        HorizontalDivider(color = solarColors.cardBorder.copy(alpha = 0.45f))

        EquipmentRateRow(
          icon = Icons.Rounded.BatteryChargingFull,
          tint = solarColors.bachatGreen,
          title = "Lithium / Backup Battery Bank (Hybrid)",
          subtitle = "48V LiFePO4 ya Deep-Cycle Tubular",
          rate = "Rs ${SolarCalculator.formatPkr(hardwareRates.batteryPackPerKwPkr)} / kW",
        )
        HorizontalDivider(color = solarColors.cardBorder.copy(alpha = 0.45f))

        EquipmentRateRow(
          icon = Icons.Rounded.Construction,
          tint = solarColors.warmOrange,
          title = "Elevated L2 / GI Mounting Stand",
          subtitle = "14-gauge rust-proof frame + anchor bolts",
          rate = "Rs ${SolarCalculator.formatPkr(hardwareRates.structurePerPanelPkr)} / plate",
        )
        HorizontalDivider(color = solarColors.cardBorder.copy(alpha = 0.45f))

        EquipmentRateRow(
          icon = Icons.Rounded.Cable,
          tint = solarColors.mutedText,
          title = "DC/AC Cable, Breakers, SPD & Earthing",
          subtitle = "4mm/6mm Tin-Copper wire, surge protection, 2x earthing",
          rate = "Rs ${SolarCalculator.formatPkr(hardwareRates.wiringAndProtectionBasePkr)}+ kit",
        )
        HorizontalDivider(color = solarColors.cardBorder.copy(alpha = 0.45f))

        EquipmentRateRow(
          icon = Icons.Rounded.Build,
          tint = solarColors.bachatGreen,
          title = "Green Meter & Professional Installation",
          subtitle = "WAPDA/DISCO file + testing & commissioning",
          rate = "Rs ${SolarCalculator.formatPkr(hardwareRates.netMeteringAndInstallBasePkr)}+",
        )
      }
    }

    if (activeQuote != null) {
      CompleteBomBreakdownCard(quote = activeQuote)
    } else {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = solarColors.chipSelectedBg,
      ) {
        Text(
          text = "Tip: Calculator tab mein apna bijli bill daal kar har chiz ka exact total kharcha dekhein.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(16.dp),
        )
      }
    }
  }
}

@Composable
private fun EquipmentRateRow(
  icon: ImageVector,
  tint: Color,
  title: String,
  subtitle: String,
  rate: String,
) {
  val solarColors = LocalSolarColors.current
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier =
        Modifier.size(38.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(tint.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(20.dp),
      )
    }
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = solarColors.mutedText,
      )
    }
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = rate,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
      color = MaterialTheme.colorScheme.primary,
    )
  }
}
