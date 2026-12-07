package com.example

import com.example.domain.BomCategory
import com.example.domain.CompanySortOrder
import com.example.domain.PAKISTAN_CITIES
import com.example.domain.SolarCalculator
import com.example.domain.SolarHardwareRates
import com.example.domain.SolarMarketCatalog
import com.example.domain.SystemType
import com.example.ui.SolarCalculatorViewModel
import com.example.ui.SolarTab
import com.example.ui.ThemePreference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SolarCalculatorTest {

  @Test
  fun `calculate for Lahore 35000 on-grid matches expected formula`() {
    val lahore = PAKISTAN_CITIES.first { it.name == "Lahore" }
    val result = SolarCalculator.calculate(35_000.0, lahore, SystemType.ON_GRID)
    assertNotNull(result)
    result!!

    assertEquals(5.5, result.systemSizeKw, 0.001)
    assertEquals(770_000.0, result.estimatedCost, 0.01)
    assertEquals(10, result.panelsCount)
    assertEquals(270, result.roofAreaSqFt)
    assertTrue(result.monthlySaving > 30_000.0)
    assertTrue(result.newMonthlyBill < 5_000.0)
  }

  @Test
  fun `companies sort high to low by quality rank and price`() {
    val companies = SolarMarketCatalog.DEFAULT_COMPANIES
    val byQuality = SolarMarketCatalog.sortCompanies(companies, CompanySortOrder.QUALITY_HIGH_TO_LOW)
    assertEquals("longi", byQuality.first().id)
    assertEquals(1, byQuality.first().qualityRank)
    assertEquals(7, byQuality.last().qualityRank)

    val byPriceDesc = SolarMarketCatalog.sortCompanies(companies, CompanySortOrder.PRICE_HIGH_TO_LOW)
    assertTrue(byPriceDesc.first().pricePerPlatePkr >= byPriceDesc.last().pricePerPlatePkr)

    val byPriceAsc = SolarMarketCatalog.sortCompanies(companies, CompanySortOrder.PRICE_LOW_TO_HIGH)
    assertTrue(byPriceAsc.first().pricePerPlatePkr <= byPriceAsc.last().pricePerPlatePkr)
  }

  @Test
  fun `complete solar BOM includes all items for on-grid and battery for hybrid`() {
    val karachi = PAKISTAN_CITIES.first { it.name == "Karachi" }
    val longi = SolarMarketCatalog.DEFAULT_COMPANIES.first { it.id == "longi" }
    val rates = SolarHardwareRates()

    val onGridBase = SolarCalculator.calculate(45_000.0, karachi, SystemType.ON_GRID)!!
    val onGridQuote = SolarMarketCatalog.buildCompleteQuote(onGridBase, longi, rates, false)
    assertEquals(5, onGridQuote.bomItems.size)
    assertTrue(onGridQuote.bomItems.none { it.category == BomCategory.BATTERY })
    assertEquals(onGridQuote.bomItems.sumOf { it.totalPricePkr }, onGridQuote.totalTurnkeyCostPkr, 0.01)

    val hybridBase = SolarCalculator.calculate(45_000.0, karachi, SystemType.HYBRID)!!
    val hybridQuote = SolarMarketCatalog.buildCompleteQuote(hybridBase, longi, rates, false)
    assertEquals(6, hybridQuote.bomItems.size)
    assertTrue(hybridQuote.bomItems.any { it.category == BomCategory.BATTERY })
    assertTrue(hybridQuote.totalTurnkeyCostPkr > onGridQuote.totalTurnkeyCostPkr)
  }

  @Test
  fun `bill below 500 returns null`() {
    val lahore = PAKISTAN_CITIES.first()
    assertNull(SolarCalculator.calculate(499.0, lahore, SystemType.ON_GRID))
    assertNull(SolarCalculator.calculate(0.0, lahore, SystemType.ON_GRID))
  }

  @Test
  fun `whatsapp url for complete quote includes company name and turnkey total`() {
    val multan = PAKISTAN_CITIES.first { it.name == "Multan" }
    val jinko = SolarMarketCatalog.DEFAULT_COMPANIES.first { it.id == "jinko" }
    val base = SolarCalculator.calculate(35_000.0, multan, SystemType.ON_GRID)!!
    val quote = SolarMarketCatalog.buildCompleteQuote(base, jinko, SolarHardwareRates(), true)
    val url = SolarCalculator.buildWhatsAppUrl(quote, "Ali", "03001234567", "Multan")
    assertTrue(url.startsWith("https://wa.me/?text="))
    assertTrue(url.contains("Jinko"))
    assertTrue(url.contains("Ali"))
    assertTrue(url.contains("Multan"))
  }

  @Test
  fun `viewModel recalculates complete quote when switching company`() {
    val vm = SolarCalculatorViewModel()
    vm.onQuickBillSelected(35_000)
    val longiTotal = vm.uiState.value.completeQuote?.totalTurnkeyCostPkr
    assertNotNull(longiTotal)

    val economy = SolarMarketCatalog.DEFAULT_COMPANIES.last()
    vm.onCompanySelected(economy, switchToCalculator = true)
    assertEquals(SolarTab.CALCULATOR, vm.uiState.value.activeTab)
    val economyTotal = vm.uiState.value.completeQuote?.totalTurnkeyCostPkr
    assertNotNull(economyTotal)
    assertTrue(economyTotal!! < longiTotal!!)

    vm.toggleTheme(currentlyDark = false)
    assertEquals(ThemePreference.DARK, vm.uiState.value.themePreference)
  }

  @Test
  fun `appliance load summary calculates watts and recommended kW for fans lights and AC`() {
    val preset = com.example.domain.SolarLoadCalculator.HOME_PRESETS.first { it.id == "medium_1ac" }
    val summary =
      com.example.domain.SolarLoadCalculator.calculateLoadSummary(
        counts = preset.counts,
        systemType = SystemType.HYBRID,
      )
    // 4*75 + 8*15 + 1*200 + 1*100 + 1*1500 = 300 + 120 + 200 + 100 + 1500 = 2220W
    assertEquals(2220, summary.totalRunningWatts)
    // ceil((2220 * 1.35 / 1000) * 2) / 2 = ceil(2.997 * 2) / 2 = 3.0 kW
    assertEquals(3.0, summary.recommendedSolarKw, 0.001)
    assertTrue(summary.applianceSummaryText.contains("Fans"))
    assertTrue(summary.applianceSummaryText.contains("Lights"))
    assertTrue(summary.applianceSummaryText.contains("AC"))
  }

  @Test
  fun `viewModel calculates complete quote in LOAD mode and updates on stepper change`() {
    val vm = SolarCalculatorViewModel()
    vm.onInputModeSelected(com.example.ui.CalculatorInputMode.LOAD)
    vm.onApplianceDelta(com.example.domain.ApplianceType.AC_INVERTER, +1)
    vm.calculate()

    val quote = vm.uiState.value.completeQuote
    assertNotNull(quote)
    assertTrue(vm.uiState.value.lastLoadSummaryText?.contains("1 AC") == true)
    val initialKw = quote!!.baseCalculation.systemSizeKw

    vm.onApplianceDelta(com.example.domain.ApplianceType.AC_INVERTER, +1)
    val updatedKw = vm.uiState.value.completeQuote!!.baseCalculation.systemSizeKw
    assertTrue(updatedKw > initialKw)
  }
}
