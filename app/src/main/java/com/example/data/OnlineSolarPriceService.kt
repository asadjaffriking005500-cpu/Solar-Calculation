package com.example.data

import android.util.Log
import com.example.domain.CitySunData
import com.example.domain.SolarHardwareRates
import com.example.domain.SolarMarketCatalog
import com.example.domain.SolarPanelCompany
import com.example.domain.SystemType
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "OnlineSolarRates"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES =
  listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
  )

data class OnlineSolarMarketSnapshot(
  val companies: List<SolarPanelCompany>,
  val hardwareRates: SolarHardwareRates,
  val fetchedAtLabel: String,
)

class OnlineSolarPriceService {

  private val marketSchema =
    Schema.obj(
      properties =
        mapOf(
          "marketSummaryRomanUrdu" to
            Schema.string(
              description = "2-line Roman Urdu summary of current Pakistan solar market rates",
            ),
          "bestCompanyPickRomanUrdu" to
            Schema.string(
              description = "Clear High-to-Low Roman Urdu advice on which panel company is best for the user",
            ),
          "onGridInverterPerKwPkr" to
            Schema.double(description = "Average On-grid inverter price per kW in PKR"),
          "hybridInverterPerKwPkr" to
            Schema.double(description = "Average Hybrid inverter price per kW in PKR"),
          "batteryPackPerKwPkr" to
            Schema.double(description = "Average Lithium/backup battery cost per kW in PKR"),
          "structurePerPanelPkr" to
            Schema.double(description = "Elevated L2/GI stand structure cost per solar panel in PKR"),
          "wiringAndProtectionBasePkr" to
            Schema.double(description = "Base DC/AC wiring, breakers, SPD and earthing cost in PKR"),
          "netMeteringAndInstallBasePkr" to
            Schema.double(description = "Base net metering green meter & installation labor cost in PKR"),
          "companies" to
            Schema.array(
              items =
                Schema.obj(
                  properties =
                    mapOf(
                      "id" to Schema.string(description = "Brand id e.g. longi, jinko, canadian, ja_solar, trina, astro, inverex_local"),
                      "name" to Schema.string(description = "Solar panel company name"),
                      "seriesName" to Schema.string(description = "Latest popular model series in Pakistan"),
                      "qualityRank" to Schema.integer(description = "1 = highest quality Tier-1 down to 7"),
                      "tierLabel" to Schema.string(description = "Short tier label e.g. Tier-1 • #1 Best"),
                      "badge" to Schema.string(description = "Short Roman Urdu badge"),
                      "wattagePerPanel" to Schema.integer(description = "Panel wattage e.g. 585"),
                      "ratePerWattPkr" to Schema.double(description = "Current market price per watt in PKR"),
                      "efficiencyPercent" to Schema.double(description = "Efficiency percentage e.g. 22.8"),
                      "warrantyYears" to Schema.integer(description = "Performance warranty years"),
                      "bestForRomanUrdu" to Schema.string(description = "Short Roman Urdu use case"),
                      "prosRomanUrdu" to Schema.string(description = "Short Roman Urdu key advantage"),
                    ),
                ),
              description = "List of 7 Pakistan solar panel companies ranked from qualityRank 1 (highest) to 7",
            ),
        ),
    )

  private fun createConfig(level: ThinkingLevel) = generationConfig {
    responseMimeType = "application/json"
    responseSchema = marketSchema
    maxOutputTokens = 8192
    thinkingConfig = thinkingConfig { thinkingLevel = level }
  }

  private val primaryModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-4-hydrogen",
      generationConfig = createConfig(ThinkingLevel.LOW),
    )
  }

  private val fallbackModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.5-flash-lite",
      generationConfig = createConfig(ThinkingLevel.MINIMAL),
    )
  }

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) return true
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) throw e
      Log.w(TAG, "Primary model hit transient error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  suspend fun fetchLatestPakistanRates(
    city: CitySunData,
    systemType: SystemType,
    monthlyBillRs: Double?,
  ): OnlineSolarMarketSnapshot {
    val billContext = monthlyBillRs?.let { "User monthly bill is Rs ${it.toLong()}." } ?: ""
    val prompt =
      """
      Provide current realistic Pakistan solar market rates in PKR for ${city.name} (${systemType.label} setup). $billContext
      Rank the 7 top solar panel brands available in Pakistan strictly from qualityRank 1 (Best Tier-1) to 7 (Economy):
      1. longi (LONGi Solar - Hi-MO 7)
      2. jinko (Jinko Solar - Tiger Neo)
      3. canadian (Canadian Solar - TOPBiHiKu)
      4. ja_solar (JA Solar - DeepBlue 4.0 Pro)
      5. trina (Trina Solar - Vertex N)
      6. astro (AstroEnergy - ASTRO N5)
      7. inverex_local (Inverex / Crown - Mono PERC)
      Also provide realistic current Pakistan PKR rates for On-grid inverter per kW, Hybrid inverter per kW, battery pack per kW, elevated GI structure per panel, wiring/breakers/SPD/earthing base, and net metering + installation base.
      Keep all Roman Urdu fields natural, concise, and helpful for a homeowner installing solar in Pakistan.
      """.trimIndent()

    val jsonString =
      runWithFallback { model ->
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
          buffer.append(chunk.text.orEmpty())
        }
        buffer.toString()
      }

    if (jsonString.isBlank()) {
      throw IllegalStateException("Online market rates khali wapas aaye. Dobara koshish karein.")
    }

    return parseSnapshot(jsonString)
  }

  private fun parseSnapshot(jsonString: String): OnlineSolarMarketSnapshot {
    val root = JSONObject(jsonString)
    val defaults = SolarHardwareRates()

    val hardwareRates =
      SolarHardwareRates(
        onGridInverterPerKwPkr =
          root.optDouble("onGridInverterPerKwPkr", defaults.onGridInverterPerKwPkr)
            .coerceIn(15_000.0, 90_000.0),
        hybridInverterPerKwPkr =
          root.optDouble("hybridInverterPerKwPkr", defaults.hybridInverterPerKwPkr)
            .coerceIn(30_000.0, 140_000.0),
        batteryPackPerKwPkr =
          root.optDouble("batteryPackPerKwPkr", defaults.batteryPackPerKwPkr)
            .coerceIn(25_000.0, 140_000.0),
        structurePerPanelPkr =
          root.optDouble("structurePerPanelPkr", defaults.structurePerPanelPkr)
            .coerceIn(3_000.0, 18_000.0),
        wiringAndProtectionBasePkr =
          root.optDouble("wiringAndProtectionBasePkr", defaults.wiringAndProtectionBasePkr)
            .coerceIn(12_000.0, 80_000.0),
        netMeteringAndInstallBasePkr =
          root.optDouble("netMeteringAndInstallBasePkr", defaults.netMeteringAndInstallBasePkr)
            .coerceIn(15_000.0, 100_000.0),
        marketSummaryRomanUrdu =
          root.optString("marketSummaryRomanUrdu").ifBlank { defaults.marketSummaryRomanUrdu },
        bestCompanyPickRomanUrdu =
          root.optString("bestCompanyPickRomanUrdu").ifBlank { defaults.bestCompanyPickRomanUrdu },
      )

    val companiesArray = root.optJSONArray("companies")
    val parsedCompanies =
      if (companiesArray != null && companiesArray.length() > 0) {
        (0 until companiesArray.length()).mapNotNull { index ->
          val item = companiesArray.optJSONObject(index) ?: return@mapNotNull null
          val name = item.optString("name").trim()
          if (name.isEmpty()) return@mapNotNull null
          val wattage = item.optInt("wattagePerPanel", 580).coerceIn(450, 750)
          val ratePerWatt = item.optDouble("ratePerWattPkr", 29.0).coerceIn(18.0, 55.0)
          SolarPanelCompany(
            id = item.optString("id").ifBlank { "brand_$index" },
            name = name,
            seriesName = item.optString("seriesName").ifBlank { "N-Type Bifacial" },
            qualityRank = item.optInt("qualityRank", index + 1).coerceIn(1, 20),
            tierLabel = item.optString("tierLabel").ifBlank { "Tier-1" },
            badge = item.optString("badge").ifBlank { "Verified" },
            wattagePerPanel = wattage,
            ratePerWattPkr = ratePerWatt,
            efficiencyPercent = item.optDouble("efficiencyPercent", 22.0).coerceIn(18.0, 26.0),
            warrantyYears = item.optInt("warrantyYears", 25).coerceIn(10, 35),
            bestForRomanUrdu = item.optString("bestForRomanUrdu").ifBlank { "Home & commercial rooftops" },
            prosRomanUrdu = item.optString("prosRomanUrdu").ifBlank { "Reliable Pakistan market availability" },
          )
        }
      } else {
        emptyList()
      }

    val finalCompanies =
      if (parsedCompanies.isNotEmpty()) {
        parsedCompanies.sortedBy { it.qualityRank }
      } else {
        SolarMarketCatalog.DEFAULT_COMPANIES
      }

    return OnlineSolarMarketSnapshot(
      companies = finalCompanies,
      hardwareRates = hardwareRates,
      fetchedAtLabel = "Live AI Market Sync",
    )
  }
}
