package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.OnlineSolarPriceService
import com.example.domain.ApplianceType
import com.example.domain.CitySunData
import com.example.domain.CompanySortOrder
import com.example.domain.CompleteSolarQuote
import com.example.domain.HomeLoadPreset
import com.example.domain.LoadCalculationSummary
import com.example.domain.PAKISTAN_CITIES
import com.example.domain.SolarCalculationResult
import com.example.domain.SolarCalculator
import com.example.domain.SolarHardwareRates
import com.example.domain.SolarLoadCalculator
import com.example.domain.SolarMarketCatalog
import com.example.domain.SolarPanelCompany
import com.example.domain.SystemType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "SolarCalcVM"

enum class ThemePreference {
  SYSTEM,
  LIGHT,
  DARK,
}

enum class SolarTab(val title: String) {
  CALCULATOR("Calculator"),
  COMPANIES("Companies"),
  EQUIPMENT("Saman & Rates"),
}

enum class CalculatorInputMode(val label: String) {
  BILL("Bill Se Hisab"),
  LOAD("Fans & Lights Load"),
}

sealed interface OnlineRatesStatus {
  data object OfflineStandard : OnlineRatesStatus
  data object Loading : OnlineRatesStatus
  data class Live(val updatedLabel: String) : OnlineRatesStatus
  data class Error(val message: String) : OnlineRatesStatus
}

data class SolarCalculatorUiState(
  val activeTab: SolarTab = SolarTab.CALCULATOR,
  val inputMode: CalculatorInputMode = CalculatorInputMode.BILL,
  val billInput: String = "",
  val applianceCounts: Map<ApplianceType, Int> = SolarLoadCalculator.defaultCounts(),
  val selectedPresetId: String? = null,
  val loadError: String? = null,
  val selectedCity: CitySunData = PAKISTAN_CITIES.first(),
  val selectedSystemType: SystemType = SystemType.ON_GRID,
  val billError: String? = null,
  val result: SolarCalculationResult? = null,
  val completeQuote: CompleteSolarQuote? = null,
  val lastCalculatedMode: CalculatorInputMode = CalculatorInputMode.BILL,
  val lastLoadSummaryText: String? = null,
  val calculationSequence: Int = 0,
  val companies: List<SolarPanelCompany> = SolarMarketCatalog.DEFAULT_COMPANIES,
  val sortOrder: CompanySortOrder = CompanySortOrder.QUALITY_HIGH_TO_LOW,
  val selectedCompanyId: String = SolarMarketCatalog.DEFAULT_COMPANIES.first().id,
  val hardwareRates: SolarHardwareRates = SolarHardwareRates(),
  val isOnlineMode: Boolean = false,
  val onlineStatus: OnlineRatesStatus = OnlineRatesStatus.OfflineStandard,
  val leadName: String = "",
  val leadPhone: String = "",
  val leadCity: String = PAKISTAN_CITIES.first().name,
  val leadCityEdited: Boolean = false,
  val themePreference: ThemePreference = ThemePreference.SYSTEM,
) {
  val selectedCompany: SolarPanelCompany
    get() = companies.firstOrNull { it.id == selectedCompanyId } ?: companies.first()

  val sortedCompanies: List<SolarPanelCompany>
    get() = SolarMarketCatalog.sortCompanies(companies, sortOrder)

  val liveLoadSummary: LoadCalculationSummary
    get() = SolarLoadCalculator.calculateLoadSummary(applianceCounts, selectedSystemType)
}

class SolarCalculatorViewModel(
  private val onlinePriceService: OnlineSolarPriceService = OnlineSolarPriceService(),
) : ViewModel() {

  private val _uiState = MutableStateFlow(SolarCalculatorUiState())
  val uiState: StateFlow<SolarCalculatorUiState> = _uiState.asStateFlow()

  fun onTabSelected(tab: SolarTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun onInputModeSelected(mode: CalculatorInputMode) {
    _uiState.update { it.copy(inputMode = mode, billError = null, loadError = null) }
  }

  fun onBillChanged(raw: String) {
    val filtered = raw.filter { it.isDigit() }.take(8)
    _uiState.update { it.copy(billInput = filtered, billError = null) }
  }

  fun onQuickBillSelected(amount: Int) {
    _uiState.update {
      it.copy(
        inputMode = CalculatorInputMode.BILL,
        billInput = amount.toString(),
        billError = null,
      )
    }
    calculate()
  }

  fun onApplianceDelta(type: ApplianceType, delta: Int) {
    _uiState.update { state ->
      val currentCount = state.applianceCounts[type] ?: 0
      val nextCount = (currentCount + delta).coerceIn(0, type.maxCount)
      val nextMap = state.applianceCounts.toMutableMap().apply { put(type, nextCount) }
      val nextState =
        state.copy(
          applianceCounts = nextMap,
          selectedPresetId = null,
          loadError = null,
        )
      if (state.result != null && state.lastCalculatedMode == CalculatorInputMode.LOAD) {
        recalculateIfPresent(nextState)
      } else {
        nextState
      }
    }
  }

  fun onLoadPresetSelected(preset: HomeLoadPreset) {
    _uiState.update { state ->
      state.copy(
        inputMode = CalculatorInputMode.LOAD,
        applianceCounts = preset.counts,
        selectedPresetId = preset.id,
        loadError = null,
      )
    }
    calculate()
  }

  fun onCitySelected(city: CitySunData) {
    _uiState.update { state ->
      val nextState =
        state.copy(
          selectedCity = city,
          leadCity = if (state.leadCityEdited) state.leadCity else city.name,
        )
      recalculateIfPresent(nextState)
    }
  }

  fun onSystemTypeSelected(systemType: SystemType) {
    _uiState.update { state ->
      recalculateIfPresent(state.copy(selectedSystemType = systemType))
    }
  }

  fun onCompanySelected(company: SolarPanelCompany, switchToCalculator: Boolean = false) {
    _uiState.update { state ->
      val updated =
        state.copy(
          selectedCompanyId = company.id,
          activeTab = if (switchToCalculator) SolarTab.CALCULATOR else state.activeTab,
        )
      recalculateIfPresent(updated)
    }
  }

  fun onSortOrderSelected(sortOrder: CompanySortOrder) {
    _uiState.update { it.copy(sortOrder = sortOrder) }
  }

  fun onLeadNameChanged(name: String) {
    _uiState.update { it.copy(leadName = name) }
  }

  fun onLeadPhoneChanged(phone: String) {
    val sanitized = phone.filter { it.isDigit() || it == '+' || it == ' ' || it == '-' }.take(18)
    _uiState.update { it.copy(leadPhone = sanitized) }
  }

  fun onLeadCityChanged(city: String) {
    _uiState.update { it.copy(leadCity = city, leadCityEdited = true) }
  }

  fun toggleTheme(currentlyDark: Boolean) {
    val next = if (currentlyDark) ThemePreference.LIGHT else ThemePreference.DARK
    _uiState.update { it.copy(themePreference = next) }
  }

  fun toggleOnlineMode(enableOnline: Boolean) {
    if (!enableOnline) {
      _uiState.update { state ->
        val offlineState =
          state.copy(
            isOnlineMode = false,
            onlineStatus = OnlineRatesStatus.OfflineStandard,
            companies = SolarMarketCatalog.DEFAULT_COMPANIES,
            hardwareRates = SolarHardwareRates(),
          )
        recalculateIfPresent(offlineState)
      }
      return
    }
    refreshOnlineMarketRates()
  }

  fun refreshOnlineMarketRates() {
    val current = _uiState.value
    viewModelScope.launch {
      _uiState.update {
        it.copy(
          isOnlineMode = true,
          onlineStatus = OnlineRatesStatus.Loading,
        )
      }
      try {
        val snapshot =
          onlinePriceService.fetchLatestPakistanRates(
            city = current.selectedCity,
            systemType = current.selectedSystemType,
            monthlyBillRs = current.billInput.toDoubleOrNull(),
          )
        _uiState.update { state ->
          val nextSelectedId =
            if (snapshot.companies.any { it.id == state.selectedCompanyId }) {
              state.selectedCompanyId
            } else {
              snapshot.companies.first().id
            }
          val updated =
            state.copy(
              isOnlineMode = true,
              onlineStatus = OnlineRatesStatus.Live(snapshot.fetchedAtLabel),
              companies = snapshot.companies,
              selectedCompanyId = nextSelectedId,
              hardwareRates = snapshot.hardwareRates,
            )
          recalculateIfPresent(updated)
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Online solar rate fetch timed out", e)
        _uiState.update {
          it.copy(
            onlineStatus =
              OnlineRatesStatus.Error(
                "Online rates timeout ho gaye. Internet check karein ya dobara try karein.",
              ),
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Failed to fetch online solar rates", e)
        _uiState.update {
          it.copy(
            onlineStatus =
              OnlineRatesStatus.Error(
                e.localizedMessage ?: "Online solar rates load nahi ho sake. Offline rates active hain.",
              ),
          )
        }
      }
    }
  }

  fun calculate() {
    val current = _uiState.value
    if (current.inputMode == CalculatorInputMode.BILL) {
      val billValue = current.billInput.toDoubleOrNull()
      if (billValue == null || billValue < SolarCalculator.MIN_BILL_PKR) {
        _uiState.update {
          it.copy(
            billError = "Sahi bijli bill (Rs) daalein — kam az kam Rs 500.",
          )
        }
        return
      }
      val calculated =
        SolarCalculator.calculate(
          monthlyBillRs = billValue,
          city = current.selectedCity,
          systemType = current.selectedSystemType,
        )
      if (calculated != null) {
        val completeQuote =
          SolarMarketCatalog.buildCompleteQuote(
            baseCalculation = calculated,
            company = current.selectedCompany,
            hardwareRates = current.hardwareRates,
            isOnlineLiveRates = current.onlineStatus is OnlineRatesStatus.Live,
          )
        _uiState.update {
          it.copy(
            billError = null,
            loadError = null,
            result = calculated,
            completeQuote = completeQuote,
            lastCalculatedMode = CalculatorInputMode.BILL,
            lastLoadSummaryText = null,
            calculationSequence = it.calculationSequence + 1,
          )
        }
      }
    } else {
      val loadSummary = current.liveLoadSummary
      if (loadSummary.totalRunningWatts <= 0) {
        _uiState.update {
          it.copy(
            loadError = "Kam az kam 1 pankha, light ya ghar ka saman select karein.",
          )
        }
        return
      }
      val calculated =
        SolarCalculator.calculateFromLoad(
          loadSummary = loadSummary,
          city = current.selectedCity,
          systemType = current.selectedSystemType,
        )
      if (calculated != null) {
        val completeQuote =
          SolarMarketCatalog.buildCompleteQuote(
            baseCalculation = calculated,
            company = current.selectedCompany,
            hardwareRates = current.hardwareRates,
            isOnlineLiveRates = current.onlineStatus is OnlineRatesStatus.Live,
          )
        _uiState.update {
          it.copy(
            billError = null,
            loadError = null,
            result = calculated,
            completeQuote = completeQuote,
            lastCalculatedMode = CalculatorInputMode.LOAD,
            lastLoadSummaryText = loadSummary.applianceSummaryText,
            calculationSequence = it.calculationSequence + 1,
          )
        }
      }
    }
  }

  private fun recalculateIfPresent(state: SolarCalculatorUiState): SolarCalculatorUiState {
    val existingResult = state.result ?: return state
    val recalculatedBase =
      if (state.lastCalculatedMode == CalculatorInputMode.LOAD) {
        val loadSummary = state.liveLoadSummary
        if (loadSummary.totalRunningWatts <= 0) return state
        SolarCalculator.calculateFromLoad(
          loadSummary = loadSummary,
          city = state.selectedCity,
          systemType = state.selectedSystemType,
        ) ?: return state
      } else {
        SolarCalculator.calculate(
          monthlyBillRs = existingResult.monthlyBill,
          city = state.selectedCity,
          systemType = state.selectedSystemType,
        ) ?: return state
      }
    val completeQuote =
      SolarMarketCatalog.buildCompleteQuote(
        baseCalculation = recalculatedBase,
        company = state.selectedCompany,
        hardwareRates = state.hardwareRates,
        isOnlineLiveRates = state.onlineStatus is OnlineRatesStatus.Live,
      )
    return state.copy(
      result = recalculatedBase,
      completeQuote = completeQuote,
      lastLoadSummaryText =
        if (state.lastCalculatedMode == CalculatorInputMode.LOAD) {
          state.liveLoadSummary.applianceSummaryText
        } else {
          null
        },
    )
  }
}
