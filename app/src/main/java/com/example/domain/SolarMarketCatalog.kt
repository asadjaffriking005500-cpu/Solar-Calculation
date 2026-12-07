package com.example.domain

import kotlin.math.ceil
import kotlin.math.roundToLong

enum class CompanySortOrder(val label: String) {
  QUALITY_HIGH_TO_LOW("Best Quality (High → Low)"),
  PRICE_HIGH_TO_LOW("Rate (High → Low)"),
  PRICE_LOW_TO_HIGH("Rate (Low → High)"),
}

data class SolarPanelCompany(
  val id: String,
  val name: String,
  val seriesName: String,
  val qualityRank: Int, // 1 = highest quality
  val tierLabel: String,
  val badge: String,
  val wattagePerPanel: Int,
  val ratePerWattPkr: Double,
  val efficiencyPercent: Double,
  val warrantyYears: Int,
  val bestForRomanUrdu: String,
  val prosRomanUrdu: String,
) {
  val pricePerPlatePkr: Double
    get() = wattagePerPanel * ratePerWattPkr
}

data class SolarHardwareRates(
  val onGridInverterPerKwPkr: Double = 32_000.0,
  val hybridInverterPerKwPkr: Double = 62_000.0,
  val batteryPackPerKwPkr: Double = 55_000.0, // Lithium / backup bank avg per kW
  val structurePerPanelPkr: Double = 6_500.0, // Elevated L2 / GI stand
  val wiringAndProtectionBasePkr: Double = 28_000.0,
  val wiringPerKwPkr: Double = 5_500.0, // AC/DC cables, SPD, breakers, earthing
  val netMeteringAndInstallBasePkr: Double = 35_000.0,
  val installPerKwPkr: Double = 6_000.0,
  val marketSummaryRomanUrdu: String =
    "Pakistan mein N-Type Bifacial panels (LONGi Hi-MO 7, Jinko Tiger Neo, Canadian TOPBiHiKu) garmi mein sab se zyada bijli banate hain.",
  val bestCompanyPickRomanUrdu: String =
    "Agar budget ijazat de to LONGi ya Jinko Tier-1 N-Type lagwayein; balanced qeemat ke liye JA Solar ya Trina best hain.",
)

data class SolarBomItem(
  val id: String,
  val title: String,
  val specification: String,
  val quantityLabel: String,
  val unitPricePkr: Double,
  val totalPricePkr: Double,
  val category: BomCategory,
)

enum class BomCategory {
  PANELS,
  INVERTER,
  BATTERY,
  STRUCTURE,
  WIRING_PROTECTION,
  INSTALLATION_METER,
}

data class CompleteSolarQuote(
  val baseCalculation: SolarCalculationResult,
  val selectedCompany: SolarPanelCompany,
  val panelsRequired: Int,
  val totalPanelWatts: Int,
  val roofAreaSqFt: Int,
  val bomItems: List<SolarBomItem>,
  val totalTurnkeyCostPkr: Double,
  val paybackYears: Double,
  val savings25YearsPkr: Double,
  val isOnlineLiveRates: Boolean,
) {
  fun formattedActualKw(): String {
    val actualKw = totalPanelWatts / 1000.0
    return String.format(java.util.Locale.US, "%.1f kW", actualKw)
  }
}

object SolarMarketCatalog {

  val DEFAULT_COMPANIES: List<SolarPanelCompany> =
    listOf(
      SolarPanelCompany(
        id = "longi",
        name = "LONGi Solar",
        seriesName = "Hi-MO 7 Bifacial N-Type",
        qualityRank = 1,
        tierLabel = "Tier-1 • #1 Best",
        badge = "Sab se Best",
        wattagePerPanel = 585,
        ratePerWattPkr = 31.5,
        efficiencyPercent = 22.8,
        warrantyYears = 30,
        bestForRomanUrdu = "Long life, shade tolerance aur high heat performance",
        prosRomanUrdu = "Pakistan mein sab se zyada demand, genuine warranty claim, aur kam degradation.",
      ),
      SolarPanelCompany(
        id = "jinko",
        name = "Jinko Solar",
        seriesName = "Tiger Neo N-Type TOPCon",
        qualityRank = 2,
        tierLabel = "Tier-1 • #2 Top Pick",
        badge = "High Efficiency",
        wattagePerPanel = 585,
        ratePerWattPkr = 30.5,
        efficiencyPercent = 22.6,
        warrantyYears = 30,
        bestForRomanUrdu = "Kam dhoop / badal mein bhi tez generation",
        prosRomanUrdu = "N-Type technology ke sath behtareen low-light output aur mazboot frame.",
      ),
      SolarPanelCompany(
        id = "canadian",
        name = "Canadian Solar",
        seriesName = "TOPBiHiKu Bifacial",
        qualityRank = 3,
        tierLabel = "Tier-1 • #3 Heat Pro",
        badge = "Garmi Champion",
        wattagePerPanel = 580,
        ratePerWattPkr = 30.0,
        efficiencyPercent = 22.5,
        warrantyYears = 25,
        bestForRomanUrdu = "Multan, Lahore, Karachi ki shadeed garmi ke liye",
        prosRomanUrdu = "High temperature par kam voltage drop, solid build quality.",
      ),
      SolarPanelCompany(
        id = "ja_solar",
        name = "JA Solar",
        seriesName = "DeepBlue 4.0 Pro",
        qualityRank = 4,
        tierLabel = "Tier-1 • #4 Balanced",
        badge = "Value + Quality",
        wattagePerPanel = 580,
        ratePerWattPkr = 29.0,
        efficiencyPercent = 22.4,
        warrantyYears = 25,
        bestForRomanUrdu = "Munasib qeemat mein Tier-1 bharosa",
        prosRomanUrdu = "Stable output aur market mein asani se available spare replacement.",
      ),
      SolarPanelCompany(
        id = "trina",
        name = "Trina Solar",
        seriesName = "Vertex N i-TOPCon",
        qualityRank = 5,
        tierLabel = "Tier-1 • #5 Smart Pick",
        badge = "Commercial Favorite",
        wattagePerPanel = 585,
        ratePerWattPkr = 28.5,
        efficiencyPercent = 22.5,
        warrantyYears = 25,
        bestForRomanUrdu = "Bari chhat aur 10kW+ systems ke liye",
        prosRomanUrdu = "High wattage density aur budget-friendly Tier-1 rate.",
      ),
      SolarPanelCompany(
        id = "astro",
        name = "AstroEnergy",
        seriesName = "ASTRO N5 Bifacial",
        qualityRank = 6,
        tierLabel = "Tier-1 • #6 Budget Tier-1",
        badge = "Kam Kharcha",
        wattagePerPanel = 580,
        ratePerWattPkr = 27.5,
        efficiencyPercent = 22.3,
        warrantyYears = 25,
        bestForRomanUrdu = "Kam budget mein N-Type double glass plate",
        prosRomanUrdu = "CHINT group ki quality kam rate per wat ke saath.",
      ),
      SolarPanelCompany(
        id = "inverex_local",
        name = "Inverex / Crown",
        seriesName = "Mono PERC Half-Cut",
        qualityRank = 7,
        tierLabel = "Tier-2 • #7 Economy",
        badge = "Economy Option",
        wattagePerPanel = 550,
        ratePerWattPkr = 26.0,
        efficiencyPercent = 21.3,
        warrantyYears = 15,
        bestForRomanUrdu = "Chhote 3kW–5kW budget setups ke liye",
        prosRomanUrdu = "Local warranty center aur sab se kam initial lagat.",
      ),
    )

  fun sortCompanies(
    companies: List<SolarPanelCompany>,
    sortOrder: CompanySortOrder,
  ): List<SolarPanelCompany> =
    when (sortOrder) {
      CompanySortOrder.QUALITY_HIGH_TO_LOW -> companies.sortedBy { it.qualityRank }
      CompanySortOrder.PRICE_HIGH_TO_LOW -> companies.sortedByDescending { it.pricePerPlatePkr }
      CompanySortOrder.PRICE_LOW_TO_HIGH -> companies.sortedBy { it.pricePerPlatePkr }
    }

  fun buildCompleteQuote(
    baseCalculation: SolarCalculationResult,
    company: SolarPanelCompany,
    hardwareRates: SolarHardwareRates,
    isOnlineLiveRates: Boolean,
  ): CompleteSolarQuote {
    val targetWatts = baseCalculation.systemSizeKw * 1000.0
    val panelsRequired = ceil(targetWatts / company.wattagePerPanel.toDouble()).toInt().coerceAtLeast(2)
    val totalWatts = panelsRequired * company.wattagePerPanel
    val roofArea = panelsRequired * SolarCalculator.SQ_FT_PER_PANEL
    val kw = baseCalculation.systemSizeKw

    val panelsCost = totalWatts * company.ratePerWattPkr
    val isHybrid = baseCalculation.systemType == SystemType.HYBRID

    val inverterTotal =
      if (isHybrid) {
        (kw * hardwareRates.hybridInverterPerKwPkr).roundToLong().toDouble()
      } else {
        (kw * hardwareRates.onGridInverterPerKwPkr).roundToLong().toDouble()
      }
    val inverterSpec =
      if (isHybrid) {
        "Hybrid MPPT Inverter (Inverex Nitrox / GoodWe / Fronus)"
      } else {
        "On-Grid Smart Inverter (Sungrow / Solis / Huawei / Knox)"
      }

    val bomItems = mutableListOf<SolarBomItem>()

    bomItems +=
      SolarBomItem(
        id = "panels",
        title = "${company.name} Solar Plates",
        specification = "${company.seriesName} (${company.wattagePerPanel}W • Rs ${SolarCalculator.formatPkr(company.ratePerWattPkr)}/W)",
        quantityLabel = "$panelsRequired plates",
        unitPricePkr = company.pricePerPlatePkr,
        totalPricePkr = panelsCost,
        category = BomCategory.PANELS,
      )

    bomItems +=
      SolarBomItem(
        id = "inverter",
        title = "${baseCalculation.systemType.label} Inverter",
        specification = inverterSpec,
        quantityLabel = "${baseCalculation.formattedKw()} unit",
        unitPricePkr = inverterTotal,
        totalPricePkr = inverterTotal,
        category = BomCategory.INVERTER,
      )

    if (isHybrid) {
      val batteryTotal = (kw * hardwareRates.batteryPackPerKwPkr).roundToLong().toDouble()
      val batteryPacks = (ceil(kw / 5.0)).toInt().coerceAtLeast(1)
      bomItems +=
        SolarBomItem(
          id = "battery",
          title = "Lithium / Backup Battery Bank",
          specification = "48V LiFePO4 / Deep-Cycle Backup Storage",
          quantityLabel = "$batteryPacks bank",
          unitPricePkr = batteryTotal / batteryPacks,
          totalPricePkr = batteryTotal,
          category = BomCategory.BATTERY,
        )
    }

    val structureTotal = panelsRequired * hardwareRates.structurePerPanelPkr
    bomItems +=
      SolarBomItem(
        id = "structure",
        title = "Elevated / L2 Mounting Stand",
        specification = "Hot-Dip GI / Aluminum 14-Gauge Frame + Fasteners",
        quantityLabel = "$panelsRequired panel stands",
        unitPricePkr = hardwareRates.structurePerPanelPkr,
        totalPricePkr = structureTotal,
        category = BomCategory.STRUCTURE,
      )

    val wiringTotal =
      hardwareRates.wiringAndProtectionBasePkr + (kw * hardwareRates.wiringPerKwPkr)
    bomItems +=
      SolarBomItem(
        id = "wiring",
        title = "DC/AC Cable, Breakers & Earthing",
        specification = "4mm/6mm Tin-Copper DC Wire, AC/DC SPD, DB Box & 2x Earthing Rods",
        quantityLabel = "Complete kit",
        unitPricePkr = wiringTotal,
        totalPricePkr = wiringTotal,
        category = BomCategory.WIRING_PROTECTION,
      )

    val installAndMeterTotal =
      hardwareRates.netMeteringAndInstallBasePkr + (kw * hardwareRates.installPerKwPkr)
    bomItems +=
      SolarBomItem(
        id = "install",
        title = if (isHybrid) "Installation & Net Metering" else "Green Meter & Installation",
        specification = "DISCO Green Meter File, Transport, Civil Work & Commissioning",
        quantityLabel = "Turnkey service",
        unitPricePkr = installAndMeterTotal,
        totalPricePkr = installAndMeterTotal,
        category = BomCategory.INSTALLATION_METER,
      )

    val totalCost = bomItems.sumOf { it.totalPricePkr }
    val annualSaving = baseCalculation.monthlySaving * 12.0
    val payback = if (annualSaving > 0) totalCost / annualSaving else 0.0
    val savings25Years =
      annualSaving * 25.0 * SolarCalculator.TWENTY_FIVE_YEAR_DERATE - totalCost

    return CompleteSolarQuote(
      baseCalculation = baseCalculation,
      selectedCompany = company,
      panelsRequired = panelsRequired,
      totalPanelWatts = totalWatts,
      roofAreaSqFt = roofArea,
      bomItems = bomItems,
      totalTurnkeyCostPkr = totalCost,
      paybackYears = payback,
      savings25YearsPkr = savings25Years,
      isOnlineLiveRates = isOnlineLiveRates,
    )
  }
}
