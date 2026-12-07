package com.example.domain

import kotlin.math.ceil
import kotlin.math.max

enum class ApplianceType(
  val id: String,
  val title: String,
  val subtitle: String,
  val watts: Int,
  val defaultCount: Int,
  val maxCount: Int,
) {
  FAN(
    id = "fan",
    title = "Ceiling Fan (Pankha)",
    subtitle = "75W • Standard / AC-DC",
    watts = 75,
    defaultCount = 4,
    maxCount = 25,
  ),
  LIGHT(
    id = "light",
    title = "LED Lights / Bulbs",
    subtitle = "15W • Energy Saver",
    watts = 15,
    defaultCount = 8,
    maxCount = 50,
  ),
  FRIDGE(
    id = "fridge",
    title = "Fridge / Freezer",
    subtitle = "200W • Inverter Fridge",
    watts = 200,
    defaultCount = 1,
    maxCount = 5,
  ),
  TV_WIFI(
    id = "tv_wifi",
    title = "LED TV & Wi-Fi Router",
    subtitle = "100W • Home Media",
    watts = 100,
    defaultCount = 1,
    maxCount = 6,
  ),
  AC_INVERTER(
    id = "ac",
    title = "1.5 Ton Inverter AC",
    subtitle = "1,500W • Cooling",
    watts = 1500,
    defaultCount = 0,
    maxCount = 8,
  ),
  WATER_MOTOR(
    id = "motor",
    title = "Water Pump / Motor",
    subtitle = "750W • 1 HP Bore/Tank",
    watts = 750,
    defaultCount = 0,
    maxCount = 4,
  ),
  IRON_WASHER(
    id = "iron_washer",
    title = "Iron / Washing Machine",
    subtitle = "1,000W • Heavy Load",
    watts = 1000,
    defaultCount = 0,
    maxCount = 4,
  ),
}

data class HomeLoadPreset(
  val id: String,
  val title: String,
  val subtitle: String,
  val counts: Map<ApplianceType, Int>,
)

data class LoadCalculationSummary(
  val totalRunningWatts: Int,
  val recommendedSolarKw: Double,
  val recommendedInverterLabel: String,
  val adviceRomanUrdu: String,
  val applianceSummaryText: String,
)

data class SystemCapacityGuide(
  val inverterLabel: String,
  val fansLightsCapacity: String,
  val heavyAppliancesCapacity: String,
  val bestPackageNote: String,
)

object SolarLoadCalculator {

  val HOME_PRESETS: List<HomeLoadPreset> =
    listOf(
      HomeLoadPreset(
        id = "small_home",
        title = "Chota Ghar (3 Fans)",
        subtitle = "3 Fans, 6 Lights, TV & Fridge",
        counts =
          mapOf(
            ApplianceType.FAN to 3,
            ApplianceType.LIGHT to 6,
            ApplianceType.FRIDGE to 1,
            ApplianceType.TV_WIFI to 1,
            ApplianceType.AC_INVERTER to 0,
            ApplianceType.WATER_MOTOR to 0,
            ApplianceType.IRON_WASHER to 0,
          ),
      ),
      HomeLoadPreset(
        id = "medium_1ac",
        title = "Medium Ghar (1 AC)",
        subtitle = "4 Fans, 8 Lights, Fridge, 1 AC",
        counts =
          mapOf(
            ApplianceType.FAN to 4,
            ApplianceType.LIGHT to 8,
            ApplianceType.FRIDGE to 1,
            ApplianceType.TV_WIFI to 1,
            ApplianceType.AC_INVERTER to 1,
            ApplianceType.WATER_MOTOR to 0,
            ApplianceType.IRON_WASHER to 0,
          ),
      ),
      HomeLoadPreset(
        id = "large_2ac",
        title = "Bara Ghar (2 AC + Motor)",
        subtitle = "6 Fans, 12 Lights, 2 AC, Motor",
        counts =
          mapOf(
            ApplianceType.FAN to 6,
            ApplianceType.LIGHT to 12,
            ApplianceType.FRIDGE to 1,
            ApplianceType.TV_WIFI to 2,
            ApplianceType.AC_INVERTER to 2,
            ApplianceType.WATER_MOTOR to 1,
            ApplianceType.IRON_WASHER to 0,
          ),
      ),
    )

  fun defaultCounts(): Map<ApplianceType, Int> =
    ApplianceType.entries.associateWith { it.defaultCount }

  fun calculateLoadSummary(
    counts: Map<ApplianceType, Int>,
    systemType: SystemType,
  ): LoadCalculationSummary {
    val totalWatts =
      ApplianceType.entries.sumOf { type ->
        val qty = counts[type] ?: 0
        qty * type.watts
      }

    if (totalWatts <= 0) {
      return LoadCalculationSummary(
        totalRunningWatts = 0,
        recommendedSolarKw = 0.0,
        recommendedInverterLabel = "—",
        adviceRomanUrdu = "Kam az kam 1 pankha ya light select karein.",
        applianceSummaryText = "",
      )
    }

    // 1.35x headroom accounts for inverter efficiency, wiring losses, and motor/AC startup surge
    val rawKw = (totalWatts * 1.35) / 1000.0
    val recommendedKw = max(1.5, ceil(rawKw * 2.0) / 2.0)
    val inverterLabel = recommendedInverterForKw(recommendedKw)
    val hasAcOrMotor =
      (counts[ApplianceType.AC_INVERTER] ?: 0) > 0 ||
        (counts[ApplianceType.WATER_MOTOR] ?: 0) > 0

    val adviceRomanUrdu =
      when {
        systemType == SystemType.HYBRID && hasAcOrMotor ->
          "Raat mein fans/lights backup aur din mein AC chalane ke liye $inverterLabel Hybrid setup best rahega."
        systemType == SystemType.HYBRID ->
          "Bijli jane par pankhe aur lights chalte rakhne ke liye $inverterLabel Hybrid (battery ke saath) munasib hai."
        hasAcOrMotor ->
          "Din mein AC aur motor chalane aur net-metering bill zero karne ke liye $inverterLabel On-Grid behtareen hai."
        else ->
          "Is load ke liye $inverterLabel solar system aaram se poora ghar chala sakta hai."
      }

    val parts =
      ApplianceType.entries.mapNotNull { type ->
        val qty = counts[type] ?: 0
        if (qty > 0) "$qty ${shortLabel(type)}" else null
      }

    return LoadCalculationSummary(
      totalRunningWatts = totalWatts,
      recommendedSolarKw = recommendedKw,
      recommendedInverterLabel = inverterLabel,
      adviceRomanUrdu = adviceRomanUrdu,
      applianceSummaryText = parts.joinToString(", "),
    )
  }

  fun suggestCapacityForKw(kw: Double): SystemCapacityGuide =
    when {
      kw <= 2.0 ->
        SystemCapacityGuide(
          inverterLabel = "2 kW – 3 kW Inverter",
          fansLightsCapacity = "3–4 Fans + 8–10 LED Lights",
          heavyAppliancesCapacity = "1 Fridge + 1 LED TV & Wi-Fi (AC nahi chalega)",
          bestPackageNote = "Basic load aur loadshedding backup ke liye Hybrid 3kW setup behtar rehta hai.",
        )
      kw <= 3.5 ->
        SystemCapacityGuide(
          inverterLabel = "3.2 kW – 3.6 kW Inverter",
          fansLightsCapacity = "4–6 Fans + 10–12 LED Lights",
          heavyAppliancesCapacity = "1 Fridge + 1x 1.5 Ton Inverter AC (din mein)",
          bestPackageNote = "Chhote aur medium ghar ke liye sab se popular 3kW/3.6kW package.",
        )
      kw <= 6.0 ->
        SystemCapacityGuide(
          inverterLabel = "5 kW – 6 kW Inverter",
          fansLightsCapacity = "6–8 Fans + 15 LED Lights",
          heavyAppliancesCapacity = "1 Fridge + 1–2x Inverter AC + 1 Water Motor",
          bestPackageNote = "Pakistan mein sab se zyada lagne wala 5kW–6kW complete home solar setup.",
        )
      kw <= 10.0 ->
        SystemCapacityGuide(
          inverterLabel = "8 kW – 10 kW Inverter",
          fansLightsCapacity = "10–12 Fans + 20+ LED Lights",
          heavyAppliancesCapacity = "2 Fridge + 2–3x Inverter AC + Motor & Iron",
          bestPackageNote = "Bade ghar aur net-metering zero-bill ke liye ideal 10kW system.",
        )
      else ->
        SystemCapacityGuide(
          inverterLabel = "12 kW – 15+ kW Three-Phase",
          fansLightsCapacity = "15+ Fans + 30+ LED Lights",
          heavyAppliancesCapacity = "4+ Inverter ACs + 2 Water Motors + Poora Ghar",
          bestPackageNote = "Heavy residential / commercial load ke liye 3-phase high-capacity setup.",
        )
    }

  private fun recommendedInverterForKw(kw: Double): String =
    when {
      kw <= 2.0 -> "2 kW"
      kw <= 3.0 -> "3.2 kW"
      kw <= 3.5 -> "3.6 kW"
      kw <= 5.0 -> "5 kW"
      kw <= 6.0 -> "6 kW"
      kw <= 8.0 -> "8 kW"
      kw <= 10.0 -> "10 kW"
      kw <= 12.0 -> "12 kW"
      else -> "15 kW"
    }

  private fun shortLabel(type: ApplianceType): String =
    when (type) {
      ApplianceType.FAN -> "Fans"
      ApplianceType.LIGHT -> "Lights"
      ApplianceType.FRIDGE -> "Fridge"
      ApplianceType.TV_WIFI -> "TV/Wi-Fi"
      ApplianceType.AC_INVERTER -> "AC"
      ApplianceType.WATER_MOTOR -> "Motor"
      ApplianceType.IRON_WASHER -> "Iron/Washer"
    }
}
