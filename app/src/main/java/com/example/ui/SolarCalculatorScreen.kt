package com.example.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.SolarPower
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.PAKISTAN_CITIES
import com.example.domain.SolarCalculator
import com.example.domain.SystemType
import com.example.ui.theme.LocalSolarColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolarCalculatorScreen(
  viewModel: SolarCalculatorViewModel,
  isDarkTheme: Boolean,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val solarColors = LocalSolarColors.current
  val scrollState = rememberScrollState()
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  val focusManager = LocalFocusManager.current
  val context = LocalContext.current
  val whatsappUnavailableMsg = stringResource(R.string.whatsapp_no_app)

  var resultSectionTopPx by remember { mutableStateOf(0) }

  LaunchedEffect(uiState.calculationSequence) {
    if (uiState.calculationSequence > 0 && uiState.completeQuote != null) {
      delay(140)
      scrollState.animateScrollTo((resultSectionTopPx - 18).coerceAtLeast(0))
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.navigationBarsPadding(),
      )
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(scrollState)
          .navigationBarsPadding(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      SolarHeroHeader(
        isDarkTheme = isDarkTheme,
        onToggleTheme = { viewModel.toggleTheme(isDarkTheme) },
      )

      Column(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 620.dp)
            .padding(horizontal = 16.dp)
            .offset(y = (-38).dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        OnlineModeControlCard(
          isOnlineMode = uiState.isOnlineMode,
          onlineStatus = uiState.onlineStatus,
          onToggleOnlineMode = viewModel::toggleOnlineMode,
          onRetryOnline = viewModel::refreshOnlineMarketRates,
        )

        SolarTabBar(
          activeTab = uiState.activeTab,
          onTabSelected = { tab ->
            focusManager.clearFocus()
            viewModel.onTabSelected(tab)
          },
        )

        AnimatedContent(
          targetState = uiState.activeTab,
          transitionSpec = {
            (fadeIn(tween(240)) + slideInHorizontally(tween(260)) { width -> width / 8 }) togetherWith
              (fadeOut(tween(180)) + slideOutHorizontally(tween(200)) { width -> -width / 8 })
          },
          label = "solar_tab_content",
        ) { currentTab ->
          when (currentTab) {
            SolarTab.CALCULATOR -> {
              Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SolarInputCard(
                  uiState = uiState,
                  onInputModeSelected = { mode ->
                    focusManager.clearFocus()
                    viewModel.onInputModeSelected(mode)
                  },
                  onBillChanged = viewModel::onBillChanged,
                  onQuickBillSelected = { amount ->
                    focusManager.clearFocus()
                    viewModel.onQuickBillSelected(amount)
                  },
                  onApplianceDelta = viewModel::onApplianceDelta,
                  onLoadPresetSelected = { preset ->
                    focusManager.clearFocus()
                    viewModel.onLoadPresetSelected(preset)
                  },
                  onCitySelected = viewModel::onCitySelected,
                  onSystemTypeSelected = viewModel::onSystemTypeSelected,
                  onOpenCompaniesTab = { viewModel.onTabSelected(SolarTab.COMPANIES) },
                  onCalculate = {
                    focusManager.clearFocus()
                    viewModel.calculate()
                  },
                )

                AnimatedVisibility(
                  visible = uiState.completeQuote != null,
                  enter = fadeIn(tween(320)) + expandVertically(),
                  exit = fadeOut(tween(200)) + shrinkVertically(),
                  modifier =
                    Modifier.onGloballyPositioned { coords ->
                      resultSectionTopPx = coords.positionInParent().y.toInt()
                    },
                ) {
                  val quote = uiState.completeQuote
                  if (quote != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                      ResultHeroBanner(quote = quote)

                      SolarStatsGrid(quote = quote)

                      SystemCapacityCard(
                        systemKw = quote.baseCalculation.systemSizeKw,
                        userLoadSummaryText = uiState.lastLoadSummaryText,
                      )

                      CompleteBomBreakdownCard(quote = quote)

                      BillComparisonCard(quote = quote)

                      LeadQuoteCard(
                        leadName = uiState.leadName,
                        leadPhone = uiState.leadPhone,
                        leadCity = uiState.leadCity,
                        onLeadNameChanged = viewModel::onLeadNameChanged,
                        onLeadPhoneChanged = viewModel::onLeadPhoneChanged,
                        onLeadCityChanged = viewModel::onLeadCityChanged,
                        onWhatsAppClick = {
                          focusManager.clearFocus()
                          val url =
                            SolarCalculator.buildWhatsAppUrl(
                              quote = quote,
                              leadName = uiState.leadName,
                              leadPhone = uiState.leadPhone,
                              leadCity = uiState.leadCity,
                              loadSummaryText = uiState.lastLoadSummaryText,
                            )
                          val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                          try {
                            context.startActivity(intent)
                          } catch (_: ActivityNotFoundException) {
                            coroutineScope.launch {
                              snackbarHostState.showSnackbar(whatsappUnavailableMsg)
                            }
                          }
                        },
                      )

                      Text(
                        text = stringResource(R.string.disclaimer_text),
                        style = MaterialTheme.typography.labelSmall,
                        color = solarColors.mutedText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                      )
                    }
                  }
                }
              }
            }

            SolarTab.COMPANIES -> {
              CompaniesRankingSection(
                companies = uiState.sortedCompanies,
                selectedCompanyId = uiState.selectedCompanyId,
                sortOrder = uiState.sortOrder,
                hardwareRates = uiState.hardwareRates,
                baseCalculation = uiState.result,
                isOnlineLive = uiState.onlineStatus is OnlineRatesStatus.Live,
                onSortOrderSelected = viewModel::onSortOrderSelected,
                onCompanySelected = { company ->
                  viewModel.onCompanySelected(company, switchToCalculator = true)
                },
              )
            }

            SolarTab.EQUIPMENT -> {
              EquipmentRatesSection(
                hardwareRates = uiState.hardwareRates,
                companies = uiState.sortedCompanies,
                activeQuote = uiState.completeQuote,
                isOnlineLive = uiState.onlineStatus is OnlineRatesStatus.Live,
                onRefreshOnline = viewModel::refreshOnlineMarketRates,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
      }
    }
  }
}

@Composable
private fun SolarHeroHeader(
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit,
) {
  val solarColors = LocalSolarColors.current
  val sunTransition = rememberInfiniteTransition(label = "hero_sun_anim")
  val sunRotation by
    sunTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(tween(24_000)),
      label = "sun_rotation",
    )
  val glowScale by
    sunTransition.animateFloat(
      initialValue = 0.94f,
      targetValue = 1.08f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1800, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "sun_glow_scale",
    )

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
        .background(
          Brush.linearGradient(
            colors = listOf(solarColors.heroGradientStart, solarColors.heroGradientEnd),
          ),
        ),
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_solar_hero_1796637886147),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.matchParentSize().alpha(0.22f),
    )

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .statusBarsPadding()
          .padding(top = 14.dp, bottom = 58.dp, start = 20.dp, end = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.size(58.dp)
                .scale(glowScale)
                .clip(CircleShape)
                .background(solarColors.ctaYellow.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.WbSunny,
              contentDescription = null,
              tint = solarColors.ctaYellow,
              modifier = Modifier.size(34.dp).rotate(sunRotation),
            )
          }

          Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.16f),
          ) {
            IconButton(
              onClick = onToggleTheme,
              modifier = Modifier.size(48.dp).testTag("theme_toggle_button"),
            ) {
              Icon(
                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = stringResource(R.string.toggle_theme_desc),
                tint = Color.White,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = stringResource(R.string.hero_title),
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = stringResource(R.string.hero_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.88f),
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SolarInputCard(
  uiState: SolarCalculatorUiState,
  onInputModeSelected: (CalculatorInputMode) -> Unit,
  onBillChanged: (String) -> Unit,
  onQuickBillSelected: (Int) -> Unit,
  onApplianceDelta: (com.example.domain.ApplianceType, Int) -> Unit,
  onLoadPresetSelected: (com.example.domain.HomeLoadPreset) -> Unit,
  onCitySelected: (com.example.domain.CitySunData) -> Unit,
  onSystemTypeSelected: (SystemType) -> Unit,
  onOpenCompaniesTab: () -> Unit,
  onCalculate: () -> Unit,
) {
  val solarColors = LocalSolarColors.current
  var cityMenuExpanded by remember { mutableStateOf(false) }
  var systemMenuExpanded by remember { mutableStateOf(false) }
  val selectedCompany = uiState.selectedCompany

  Surface(
    modifier = Modifier.fillMaxWidth().testTag("input_card"),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, solarColors.cardBorder),
    shadowElevation = 8.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      InputModeTogglePill(
        selectedMode = uiState.inputMode,
        onModeSelected = onInputModeSelected,
      )

      AnimatedContent(
        targetState = uiState.inputMode,
        transitionSpec = {
          fadeIn(tween(220)) togetherWith fadeOut(tween(160))
        },
        label = "input_mode_content",
      ) { mode ->
        when (mode) {
          CalculatorInputMode.BILL -> {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                  text = stringResource(R.string.bill_label),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedTextField(
                  value = uiState.billInput,
                  onValueChange = onBillChanged,
                  modifier = Modifier.fillMaxWidth().testTag("bill_input"),
                  placeholder = {
                    Text(
                      text = stringResource(R.string.bill_placeholder),
                      color = solarColors.mutedText,
                    )
                  },
                  prefix = {
                    Text(
                      text = "Rs ",
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  },
                  trailingIcon = {
                    if (uiState.billInput.isNotEmpty()) {
                      IconButton(
                        onClick = { onBillChanged("") },
                        modifier = Modifier.size(48.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.Clear,
                          contentDescription = "Bill saaf karein",
                        )
                      }
                    }
                  },
                  isError = uiState.billError != null,
                  singleLine = true,
                  keyboardOptions =
                    KeyboardOptions(
                      keyboardType = KeyboardType.Number,
                      imeAction = ImeAction.Done,
                    ),
                  keyboardActions = KeyboardActions(onDone = { onCalculate() }),
                  shape = RoundedCornerShape(14.dp),
                  colors =
                    OutlinedTextFieldDefaults.colors(
                      focusedBorderColor = solarColors.ctaYellow,
                      unfocusedBorderColor = solarColors.cardBorder,
                    ),
                )
                if (uiState.billError != null) {
                  Text(
                    text = uiState.billError,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.testTag("bill_error_text"),
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                listOf(15_000, 35_000, 60_000, 100_000).forEach { preset ->
                  val selected = uiState.billInput == preset.toString()
                  FilterChip(
                    selected = selected,
                    onClick = { onQuickBillSelected(preset) },
                    label = {
                      Text(
                        text = "Rs ${SolarCalculator.formatPkr(preset)}",
                        style = MaterialTheme.typography.labelSmall,
                      )
                    },
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = solarColors.chipSelectedBg,
                        selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                      ),
                  )
                }
              }
            }
          }

          CalculatorInputMode.LOAD -> {
            ApplianceLoadSelector(
              applianceCounts = uiState.applianceCounts,
              selectedPresetId = uiState.selectedPresetId,
              loadSummary = uiState.liveLoadSummary,
              loadError = uiState.loadError,
              onApplianceDelta = onApplianceDelta,
              onPresetSelected = onLoadPresetSelected,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = stringResource(R.string.city_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          ExposedDropdownMenuBox(
            expanded = cityMenuExpanded,
            onExpandedChange = { cityMenuExpanded = !cityMenuExpanded },
          ) {
            OutlinedTextField(
              value = uiState.selectedCity.name,
              onValueChange = {},
              readOnly = true,
              singleLine = true,
              trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = cityMenuExpanded)
              },
              supportingText = {
                Text(
                  text = "${uiState.selectedCity.sunHours} hrs dhoop",
                  style = MaterialTheme.typography.labelSmall,
                  color = solarColors.mutedText,
                  maxLines = 1,
                )
              },
              modifier =
                Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                  .fillMaxWidth()
                  .testTag("city_dropdown"),
              shape = RoundedCornerShape(14.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = solarColors.ctaYellow,
                  unfocusedBorderColor = solarColors.cardBorder,
                ),
            )
            ExposedDropdownMenu(
              expanded = cityMenuExpanded,
              onDismissRequest = { cityMenuExpanded = false },
            ) {
              PAKISTAN_CITIES.forEach { city ->
                DropdownMenuItem(
                  text = {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Text(
                        text = city.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                      )
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(
                        text = "${city.sunHours}h",
                        style = MaterialTheme.typography.labelSmall,
                        color = solarColors.mutedText,
                      )
                    }
                  },
                  onClick = {
                    onCitySelected(city)
                    cityMenuExpanded = false
                  },
                )
              }
            }
          }
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = stringResource(R.string.system_type_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          ExposedDropdownMenuBox(
            expanded = systemMenuExpanded,
            onExpandedChange = { systemMenuExpanded = !systemMenuExpanded },
          ) {
            OutlinedTextField(
              value = uiState.selectedSystemType.label,
              onValueChange = {},
              readOnly = true,
              singleLine = true,
              trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = systemMenuExpanded)
              },
              supportingText = {
                Text(
                  text = uiState.selectedSystemType.subtitle,
                  style = MaterialTheme.typography.labelSmall,
                  color = solarColors.mutedText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              },
              modifier =
                Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                  .fillMaxWidth()
                  .testTag("system_type_dropdown"),
              shape = RoundedCornerShape(14.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = solarColors.ctaYellow,
                  unfocusedBorderColor = solarColors.cardBorder,
                ),
            )
            ExposedDropdownMenu(
              expanded = systemMenuExpanded,
              onDismissRequest = { systemMenuExpanded = false },
            ) {
              SystemType.entries.forEach { systemType ->
                DropdownMenuItem(
                  text = {
                    Column {
                      Text(
                        text = systemType.label,
                        fontWeight = FontWeight.SemiBold,
                      )
                      Text(
                        text = systemType.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = solarColors.mutedText,
                      )
                    }
                  },
                  onClick = {
                    onSystemTypeSelected(systemType)
                    systemMenuExpanded = false
                  },
                )
              }
            }
          }
        }
      }

      // Selected Panel Company Selector Pill
      Surface(
        modifier =
          Modifier.fillMaxWidth()
            .clickable { onOpenCompaniesTab() }
            .testTag("selected_company_selector"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, solarColors.cardBorder),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.SolarPower,
              contentDescription = null,
              tint = solarColors.ctaYellow,
              modifier = Modifier.size(22.dp),
            )
            Column {
              Text(
                text = "Panel Company: #${selectedCompany.qualityRank} ${selectedCompany.name}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text =
                  "${selectedCompany.wattagePerPanel}W • Rs ${SolarCalculator.formatPkr(selectedCompany.pricePerPlatePkr)}/plate (Badalne ke liye tap karein)",
                style = MaterialTheme.typography.labelSmall,
                color = solarColors.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = "Companies dekhein",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      Button(
        onClick = onCalculate,
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag("calculate_button"),
        shape = RoundedCornerShape(16.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = solarColors.ctaYellow,
            contentColor = solarColors.ctaOnYellow,
          ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 20.dp),
      ) {
        Text(
          text = stringResource(R.string.calculate_cta),
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          imageVector = Icons.Rounded.Bolt,
          contentDescription = null,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@Composable
private fun LeadQuoteCard(
  leadName: String,
  leadPhone: String,
  leadCity: String,
  onLeadNameChanged: (String) -> Unit,
  onLeadPhoneChanged: (String) -> Unit,
  onLeadCityChanged: (String) -> Unit,
  onWhatsAppClick: () -> Unit,
) {
  val solarColors = LocalSolarColors.current
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("lead_quote_card"),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, solarColors.cardBorder),
    shadowElevation = 4.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = stringResource(R.string.lead_title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      OutlinedTextField(
        value = leadName,
        onValueChange = onLeadNameChanged,
        modifier = Modifier.fillMaxWidth().testTag("lead_name_input"),
        placeholder = { Text(stringResource(R.string.name_placeholder)) },
        leadingIcon = { Icon(imageVector = Icons.Rounded.Person, contentDescription = null) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        shape = RoundedCornerShape(14.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = solarColors.bachatGreen,
            unfocusedBorderColor = solarColors.cardBorder,
          ),
      )

      OutlinedTextField(
        value = leadPhone,
        onValueChange = onLeadPhoneChanged,
        modifier = Modifier.fillMaxWidth().testTag("lead_phone_input"),
        placeholder = { Text(stringResource(R.string.phone_placeholder)) },
        leadingIcon = { Icon(imageVector = Icons.Rounded.Phone, contentDescription = null) },
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Next,
          ),
        shape = RoundedCornerShape(14.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = solarColors.bachatGreen,
            unfocusedBorderColor = solarColors.cardBorder,
          ),
      )

      OutlinedTextField(
        value = leadCity,
        onValueChange = onLeadCityChanged,
        modifier = Modifier.fillMaxWidth().testTag("lead_city_input"),
        placeholder = { Text(stringResource(R.string.city_label)) },
        leadingIcon = { Icon(imageVector = Icons.Rounded.LocationCity, contentDescription = null) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        shape = RoundedCornerShape(14.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = solarColors.bachatGreen,
            unfocusedBorderColor = solarColors.cardBorder,
          ),
      )

      Button(
        onClick = onWhatsAppClick,
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag("whatsapp_button"),
        shape = RoundedCornerShape(16.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = solarColors.bachatGreen,
            contentColor = Color.White,
          ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 20.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Chat,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.whatsapp_cta),
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
        )
      }
    }
  }
}
