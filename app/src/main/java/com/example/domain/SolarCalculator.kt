package com.example.domain

import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

enum class SystemType(
  val label: String,
  val subtitle: String,
  val ratePerKw: Long,
) {
  ON_GRID(
    label = "On-grid",
    subtitle = "Net metering ke saath",
    ratePerKw = 140_000L,
  ),
  HYBRID(
    label = "Hybrid (battery)",
    subtitle = "Backup battery ke saath",
    ratePerKw = 230_000L,
  ),
}

data class CitySunData(
  val name: String,
  val sunHours: Double,
)

val PAKISTAN_CITIES: List<CitySunData> =
  listOf(
    CitySunData("Lahore", 4.6),
    CitySunData("Karachi", 4.8),
    CitySunData("Islamabad / Rawalpindi", 4.4),
    CitySunData("Multan", 4.9),
    CitySunData("Faisalabad", 4.5),
    CitySunData("Peshawar", 4.3),
    CitySunData("Quetta", 5.2),
    CitySunData("Hyderabad", 4.7),
    CitySunData("Doosra sheher", 4.5),
  )

data class SolarCalculationResult(
  val monthlyBill: Double,
  val city: CitySunData,
  val systemType: SystemType,
  val systemSizeKw: Double,
  val monthlyUnitsGenerated: Double,
  val monthlyUnitsConsumed: Double,
  val estimatedCost: Double,
  val monthlySaving: Double,
  val panelsCount: Int,
  val roofAreaSqFt: Int,
  val paybackYears: Double,
  val savings25Years: Double,
  val newMonthlyBill: Double,
) {
  val savingsPercentage: Int
    get() =
      if (monthlyBill <= 0.0) 0
      else (((monthlyBill - newMonthlyBill) / monthlyBill) * 100.0).toInt().coerceIn(0, 100)

  fun formattedKw(): String =
    if (systemSizeKw % 1.0 == 0.0) "${systemSizeKw.toInt()} kW" else "$systemSizeKw kW"
}

object SolarCalculator {
  const val UNIT_RATE_PKR = 55.0
  const val EXPORT_RATE_PKR = 11.0
  const val MIN_BILL_PKR = 500.0
  const val PANEL_WATTAGE = 580.0
  const val SQ_FT_PER_PANEL = 27
  const val TWENTY_FIVE_YEAR_DERATE = 0.85

  private val pkrFormatter: DecimalFormat
    get() = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))

  fun calculate(
    monthlyBillRs: Double,
    city: CitySunData,
    systemType: SystemType,
  ): SolarCalculationResult? {
    if (monthlyBillRs.isNaN() || monthlyBillRs.isInfinite() || monthlyBillRs < MIN_BILL_PKR) {
      return null
    }
    val units = monthlyBillRs / UNIT_RATE_PKR
    val perKw = city.sunHours * 30.0 * 0.8
    val kw = max(1.0, ceil(((units * 0.9) / perKw) * 2.0) / 2.0)
    val gen = kw * perKw
    val used = min(gen, units)
    val sav = used * UNIT_RATE_PKR + max(0.0, gen - units) * EXPORT_RATE_PKR
    val cost = kw * systemType.ratePerKw.toDouble()
    val panels = ceil((kw * 1000.0) / PANEL_WATTAGE).toInt()
    val area = panels * SQ_FT_PER_PANEL
    val payback = cost / (sav * 12.0)
    val y25 = sav * 12.0 * 25.0 * TWENTY_FIVE_YEAR_DERATE - cost
    val newBill = max(0.0, monthlyBillRs - sav)

    return SolarCalculationResult(
      monthlyBill = monthlyBillRs,
      city = city,
      systemType = systemType,
      systemSizeKw = kw,
      monthlyUnitsGenerated = gen,
      monthlyUnitsConsumed = units,
      estimatedCost = cost,
      monthlySaving = sav,
      panelsCount = panels,
      roofAreaSqFt = area,
      paybackYears = payback,
      savings25Years = y25,
      newMonthlyBill = newBill,
    )
  }

  fun calculateFromLoad(
    loadSummary: LoadCalculationSummary,
    city: CitySunData,
    systemType: SystemType,
  ): SolarCalculationResult? {
    val kw = loadSummary.recommendedSolarKw
    if (kw <= 0.0) return null
    val perKw = city.sunHours * 30.0 * 0.8
    val gen = kw * perKw
    val estimatedBillOffset = gen * UNIT_RATE_PKR
    val cost = kw * systemType.ratePerKw.toDouble()
    val panels = ceil((kw * 1000.0) / PANEL_WATTAGE).toInt()
    val area = panels * SQ_FT_PER_PANEL
    val payback = cost / (estimatedBillOffset * 12.0)
    val y25 = estimatedBillOffset * 12.0 * 25.0 * TWENTY_FIVE_YEAR_DERATE - cost

    return SolarCalculationResult(
      monthlyBill = estimatedBillOffset,
      city = city,
      systemType = systemType,
      systemSizeKw = kw,
      monthlyUnitsGenerated = gen,
      monthlyUnitsConsumed = gen,
      estimatedCost = cost,
      monthlySaving = estimatedBillOffset,
      panelsCount = panels,
      roofAreaSqFt = area,
      paybackYears = payback,
      savings25Years = y25,
      newMonthlyBill = 0.0,
    )
  }

  fun formatPkr(value: Double): String = pkrFormatter.format(value.roundToLong())

  fun formatPkr(value: Int): String = pkrFormatter.format(value.toLong())

  fun buildWhatsAppUrl(
    result: SolarCalculationResult,
    leadName: String,
    leadPhone: String,
    leadCity: String,
  ): String {
    val cleanName = leadName.trim().ifEmpty { "-" }
    val cleanPhone = leadPhone.trim().ifEmpty { "-" }
    val cleanCity = leadCity.trim().ifEmpty { result.city.name }
    val message =
      "Salam, mujhe ${result.formattedKw()} solar system (${result.systemType.label}) ka quote chahiye. " +
        "Naam: $cleanName, Phone: $cleanPhone, Sheher: $cleanCity, mahana bill: Rs ${formatPkr(result.monthlyBill)}."
    val encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.name()).replace("+", "%20")
    return "https://wa.me/?text=$encoded"
  }

  fun buildWhatsAppUrl(
    quote: CompleteSolarQuote,
    leadName: String,
    leadPhone: String,
    leadCity: String,
    loadSummaryText: String? = null,
  ): String {
    val cleanName = leadName.trim().ifEmpty { "-" }
    val cleanPhone = leadPhone.trim().ifEmpty { "-" }
    val cleanCity = leadCity.trim().ifEmpty { quote.baseCalculation.city.name }
    val company = quote.selectedCompany
    val loadPart =
      if (!loadSummaryText.isNullOrBlank()) " Load: $loadSummaryText." else ""
    val message =
      "Salam, mujhe ${quote.baseCalculation.formattedKw()} (${quote.baseCalculation.systemType.label}) complete solar package ka quote chahiye. " +
        "Panels: ${company.name} ${company.seriesName} (${quote.panelsRequired}x ${company.wattagePerPanel}W), " +
        "Andaza Total Kharcha: Rs ${formatPkr(quote.totalTurnkeyCostPkr)}.$loadPart " +
        "Naam: $cleanName, Phone: $cleanPhone, Sheher: $cleanCity, Mahana Bill: Rs ${formatPkr(quote.baseCalculation.monthlyBill)}."
    val encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.name()).replace("+", "%20")
    return "https://wa.me/?text=$encoded"
  }
}
