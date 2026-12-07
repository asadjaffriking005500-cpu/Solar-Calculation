package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cable
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SolarPower
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.BomCategory
import com.example.domain.CompleteSolarQuote
import com.example.domain.SolarBomItem
import com.example.domain.SolarCalculator
import com.example.ui.theme.LocalSolarColors
import java.util.Locale
import kotlin.math.max

@Composable
fun OnlineModeControlCard(
  isOnlineMode: Boolean,
  onlineStatus: OnlineRatesStatus,
  onToggleOnlineMode: (Boolean) -> Unit,
  onRetryOnline: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val solarColors = LocalSolarColors.current
  val pulseTransition = rememberInfiniteTransition(label = "live_pulse")
  val pulseScale by
    pulseTransition.animateFloat(
      initialValue = 0.85f,
      targetValue = 1.25f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_scale",
    )

  Surface(
    modifier = modifier.fillMaxWidth().testTag("online_mode_card"),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (onlineStatus is OnlineRatesStatus.Live) solarColors.bachatGreen
          else solarColors.cardBorder,
      ),
    shadowElevation = 4.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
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
                  if (isOnlineMode) solarColors.bachatGreen.copy(alpha = 0.16f)
                  else MaterialTheme.colorScheme.surfaceVariant,
                ),
            contentAlignment = Alignment.Center,
          ) {
            when (onlineStatus) {
              is OnlineRatesStatus.Loading ->
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  strokeWidth = 2.5.dp,
                  color = solarColors.ctaYellow,
                )
              is OnlineRatesStatus.Live ->
                Box(contentAlignment = Alignment.Center) {
                  Box(
                    modifier =
                      Modifier.size(16.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(solarColors.bachatGreen.copy(alpha = 0.3f)),
                  )
                  Icon(
                    imageVector = Icons.Rounded.CloudDone,
                    contentDescription = null,
                    tint = solarColors.bachatGreen,
                    modifier = Modifier.size(20.dp),
                  )
                }
              else ->
                Icon(
                  imageVector = Icons.Rounded.CloudOff,
                  contentDescription = null,
                  tint = solarColors.mutedText,
                  modifier = Modifier.size(20.dp),
                )
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = if (isOnlineMode) "Online Live Rates" else "Standard Market Rates",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              if (onlineStatus is OnlineRatesStatus.Live) {
                Surface(
                  shape = CircleShape,
                  color = solarColors.bachatGreen.copy(alpha = 0.16f),
                ) {
                  Text(
                    text = "LIVE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = solarColors.bachatGreen,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                  )
                }
              }
            }
            Text(
              text =
                when (onlineStatus) {
                  OnlineRatesStatus.OfflineStandard ->
                    "Online Mode on karke taaza plate & saman rates laayein"
                  OnlineRatesStatus.Loading ->
                    "Pakistan solar companies ke taaza rates fetch ho rahe hain..."
                  is OnlineRatesStatus.Live ->
                    "Companies, plates, inverters aur saman ke live rates active hain"
                  is OnlineRatesStatus.Error ->
                    "Offline fallback active hai — dobara refresh kar sakte hain"
                },
              style = MaterialTheme.typography.labelSmall,
              color = solarColors.mutedText,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Switch(
          checked = isOnlineMode,
          onCheckedChange = onToggleOnlineMode,
          modifier = Modifier.testTag("online_mode_switch"),
          colors =
            SwitchDefaults.colors(
              checkedThumbColor = Color.White,
              checkedTrackColor = solarColors.bachatGreen,
            ),
        )
      }

      AnimatedVisibility(
        visible = onlineStatus is OnlineRatesStatus.Error,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        val errMsg = (onlineStatus as? OnlineRatesStatus.Error)?.message.orEmpty()
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = errMsg,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onRetryOnline) {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text("Retry")
            }
          }
        }
      }
    }
  }
}

@Composable
fun SolarTabBar(
  activeTab: SolarTab,
  onTabSelected: (SolarTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val solarColors = LocalSolarColors.current
  Surface(
    modifier = modifier.fillMaxWidth().testTag("solar_tab_bar"),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, solarColors.cardBorder),
    shadowElevation = 4.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(5.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      SolarTab.entries.forEach { tab ->
        val selected = tab == activeTab
        val bgColor by
          animateColorAsState(
            targetValue =
              if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "tab_bg_${tab.name}",
          )
        val textColor by
          animateColorAsState(
            targetValue =
              if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            label = "tab_text_${tab.name}",
          )
        Box(
          modifier =
            Modifier.weight(1f)
              .clip(RoundedCornerShape(14.dp))
              .background(bgColor)
              .clickable { onTabSelected(tab) }
              .padding(vertical = 12.dp, horizontal = 6.dp)
              .testTag("tab_${tab.name.lowercase()}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = tab.title,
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
fun ResultHeroBanner(
  quote: CompleteSolarQuote,
  modifier: Modifier = Modifier,
) {
  val solarColors = LocalSolarColors.current
  val base = quote.baseCalculation
  val animatedCost by
    animateFloatAsState(
      targetValue = quote.totalTurnkeyCostPkr.toFloat(),
      animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
      label = "animated_turnkey_cost",
    )

  Surface(
    modifier = modifier.fillMaxWidth().testTag("result_summary_card"),
    shape = RoundedCornerShape(22.dp),
    color = solarColors.resultBannerBg,
    shadowElevation = 8.dp,
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.linearGradient(
              colors = listOf(solarColors.heroGradientStart, solarColors.heroGradientEnd),
            ),
          )
          .padding(horizontal = 20.dp, vertical = 22.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = stringResource(R.string.result_heading),
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.82f),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = base.formattedKw(),
          style = MaterialTheme.typography.displayLarge,
          color = solarColors.ctaYellow,
          modifier = Modifier.testTag("result_kw_text"),
        )
        Text(
          text = "Complete Kharcha: Rs ${SolarCalculator.formatPkr(animatedCost.toDouble())}",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
          color = Color.White,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text =
            "${quote.panelsRequired}x ${quote.selectedCompany.name} (${quote.selectedCompany.wattagePerPanel}W) • ${SolarCalculator.formatPkr(base.monthlyUnitsGenerated)} units/mah",
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.84f),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.14f),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.WbSunny,
                contentDescription = null,
                tint = solarColors.ctaYellow,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "${base.city.name} • ${base.systemType.label}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
              )
            }
          }
          if (quote.isOnlineLiveRates) {
            Surface(
              shape = CircleShape,
              color = solarColors.bachatGreen.copy(alpha = 0.28f),
            ) {
              Text(
                text = "Live Rates",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
        }
      }
    }
  }
}

private data class StatCardModel(
  val icon: ImageVector,
  val iconTint: Color,
  val value: String,
  val label: String,
  val tag: String,
)

@Composable
fun SolarStatsGrid(
  quote: CompleteSolarQuote,
  modifier: Modifier = Modifier,
) {
  val solarColors = LocalSolarColors.current
  val base = quote.baseCalculation
  val stats =
    listOf(
      StatCardModel(
        icon = Icons.Rounded.GridView,
        iconTint = solarColors.ctaYellow,
        value = "${quote.panelsRequired} (${quote.selectedCompany.wattagePerPanel}W)",
        label = "${quote.selectedCompany.name} Plates",
        tag = "stat_panels",
      ),
      StatCardModel(
        icon = Icons.Rounded.Straighten,
        iconTint = solarColors.warmOrange,
        value = "${SolarCalculator.formatPkr(quote.roofAreaSqFt)} sq ft",
        label = "Chhat ki jagah",
        tag = "stat_area",
      ),
      StatCardModel(
        icon = Icons.Rounded.AccountBalanceWallet,
        iconTint = MaterialTheme.colorScheme.primary,
        value = "Rs ${SolarCalculator.formatPkr(quote.totalTurnkeyCostPkr)}",
        label = "Total Complete Cost",
        tag = "stat_cost",
      ),
      StatCardModel(
        icon = Icons.Rounded.TrendingDown,
        iconTint = solarColors.bachatGreen,
        value = "Rs ${SolarCalculator.formatPkr(base.monthlySaving)}",
        label = "Mahana bachat",
        tag = "stat_saving",
      ),
      StatCardModel(
        icon = Icons.Rounded.HourglassTop,
        iconTint = solarColors.warmOrange,
        value = "${String.format(Locale.US, "%.1f", quote.paybackYears)} saal",
        label = "Payback",
        tag = "stat_payback",
      ),
      StatCardModel(
        icon = Icons.Rounded.EmojiEvents,
        iconTint = solarColors.ctaYellow,
        value = "Rs ${SolarCalculator.formatPkr(quote.savings25YearsPkr)}",
        label = "25 saal ki bachat",
        tag = "stat_25_year",
      ),
    )

  BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
    val columns = if (maxWidth >= 500.dp) 3 else 2
    val rows = stats.chunked(columns)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      rows.forEach { rowItems ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          rowItems.forEach { item ->
            SolarStatCard(
              item = item,
              modifier = Modifier.weight(1f),
            )
          }
          if (rowItems.size < columns) {
            repeat(columns - rowItems.size) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SolarStatCard(
  item: StatCardModel,
  modifier: Modifier = Modifier,
) {
  val solarColors = LocalSolarColors.current
  Surface(
    modifier = modifier.testTag(item.tag),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, solarColors.cardBorder),
    shadowElevation = 3.dp,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier =
          Modifier.size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(item.iconTint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = item.icon,
          contentDescription = null,
          tint = item.iconTint,
          modifier = Modifier.size(20.dp),
        )
      }
      Text(
        text = item.value,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = item.label,
        style = MaterialTheme.typography.labelSmall,
        color = solarColors.mutedText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun CompleteBomBreakdownCard(
  quote: CompleteSolarQuote,
  modifier: Modifier = Modifier,
) {
  val solarColors = LocalSolarColors.current
  Surface(
    modifier = modifier.fillMaxWidth().testTag("bom_breakdown_card"),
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
            text = "Complete Saman aur Prices",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Naya solar lagwane mein jo jo chizein use hongi",
            style = MaterialTheme.typography.labelSmall,
            color = solarColors.mutedText,
          )
        }
        Surface(
          shape = CircleShape,
          color = solarColors.chipSelectedBg,
        ) {
          Text(
            text = "${quote.bomItems.size} items",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      HorizontalDivider(color = solarColors.cardBorder)

      quote.bomItems.forEachIndexed { index, item ->
        BomItemRow(item = item)
        if (index < quote.bomItems.lastIndex) {
          HorizontalDivider(color = solarColors.cardBorder.copy(alpha = 0.45f))
        }
      }

      HorizontalDivider(color = solarColors.cardBorder)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Total Mukammal Kharcha",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "Rs ${SolarCalculator.formatPkr(quote.totalTurnkeyCostPkr)}",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
          color = solarColors.bachatGreen,
          modifier = Modifier.testTag("bom_total_cost"),
        )
      }
    }
  }
}

@Composable
private fun BomItemRow(item: SolarBomItem) {
  val solarColors = LocalSolarColors.current
  val icon =
    when (item.category) {
      BomCategory.PANELS -> Icons.Rounded.SolarPower
      BomCategory.INVERTER -> Icons.Rounded.ElectricalServices
      BomCategory.BATTERY -> Icons.Rounded.BatteryChargingFull
      BomCategory.STRUCTURE -> Icons.Rounded.Construction
      BomCategory.WIRING_PROTECTION -> Icons.Rounded.Cable
      BomCategory.INSTALLATION_METER -> Icons.Rounded.Build
    }
  val iconColor =
    when (item.category) {
      BomCategory.PANELS -> solarColors.ctaYellow
      BomCategory.INVERTER -> MaterialTheme.colorScheme.primary
      BomCategory.BATTERY -> solarColors.bachatGreen
      BomCategory.STRUCTURE -> solarColors.warmOrange
      BomCategory.WIRING_PROTECTION -> solarColors.mutedText
      BomCategory.INSTALLATION_METER -> solarColors.bachatGreen
    }

  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier =
        Modifier.size(38.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(iconColor.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconColor,
        modifier = Modifier.size(20.dp),
      )
    }

    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = item.title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = item.specification,
        style = MaterialTheme.typography.labelSmall,
        color = solarColors.mutedText,
      )
      Text(
        text = item.quantityLabel,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.primary,
      )
    }

    Text(
      text = "Rs ${SolarCalculator.formatPkr(item.totalPricePkr)}",
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
fun BillComparisonCard(
  quote: CompleteSolarQuote,
  modifier: Modifier = Modifier,
) {
  val solarColors = LocalSolarColors.current
  val result = quote.baseCalculation
  val rawRatio =
    if (result.monthlyBill <= 0.0) 0.06f
    else max(0.06f, (result.newMonthlyBill / result.monthlyBill).toFloat().coerceIn(0.06f, 1f))
  val animatedRatio by
    animateFloatAsState(
      targetValue = rawRatio,
      animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
      label = "after_bill_ratio",
    )

  Surface(
    modifier = modifier.fillMaxWidth().testTag("bill_comparison_card"),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, solarColors.cardBorder),
    shadowElevation = 3.dp,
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
        Text(
          text = stringResource(R.string.comparison_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Surface(
          shape = CircleShape,
          color = solarColors.bachatGreen.copy(alpha = 0.16f),
        ) {
          Text(
            text = "${result.savingsPercentage}% bachat",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = solarColors.bachatGreen,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Pehle: Rs ${SolarCalculator.formatPkr(result.monthlyBill)}",
          style = MaterialTheme.typography.labelSmall,
          color = solarColors.mutedText,
        )
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(16.dp)
              .clip(CircleShape)
              .background(solarColors.warmOrange),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Ab: Rs ${SolarCalculator.formatPkr(result.newMonthlyBill)}",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = solarColors.bachatGreen,
        )
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(16.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth(animatedRatio)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(solarColors.bachatGreen),
          )
        }
      }
    }
  }
}
