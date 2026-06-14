package com.example.gem.domain

import com.example.gem.data.model.GemPreset
import com.example.gem.data.model.GemResult
import com.example.gem.data.model.ScoringMethod
import com.example.gem.data.model.StrategyData
import com.example.gem.data.model.AssetScore
import com.example.gem.data.remote.fetchYahooDailyResampledMonthly
import com.example.gem.util.LOCALE_US
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun computeRecommendation(plnResult: GemResult, preset: GemPreset): Pair<String, String> {
    val method = preset.scoringMethod
    val cashName = preset.cashAsset.name
    val cashPln = plnResult.scores.firstOrNull { it.name == cashName }
        ?: return Pair("BRAK DANYCH", "Nie znaleziono aktywa bezpiecznego.")
    val riskPln = plnResult.scores.filter { it.name != cashName }
    val winRisk = riskPln.maxByOrNull { computeScore(it, method) }
        ?: return Pair("BRAK DANYCH", "")
    val currentScore = plnResult.scores.firstOrNull { it.name == preset.currentAsset }
        ?: return Pair("BRAK DANYCH", "Nie znaleziono bieżącej pozycji.")

    val cashScore    = computeScore(cashPln, method)
    val winScore     = computeScore(winRisk, method)
    val currentMethodScore = computeScore(currentScore, method)

    // Absolute momentum gate — jeśli najlepszy ryzykowny nie bije gotówki → capital protection
    val absMomentumPositive = winScore > cashScore
    val effectiveWinner = if (absMomentumPositive) winRisk.name else cashName

    val marginPct = String.format(LOCALE_US, "%.2f", (winScore - cashScore) * 100)
    val ddWarning = if (absMomentumPositive && winRisk.dd < -0.15)
        " ⚠ DD: ${String.format(LOCALE_US, "%.1f", winRisk.dd * 100)}%" else ""

    return when {
        effectiveWinner == cashName && preset.currentAsset == cashName ->
            Pair("BRAK ZMIAN (HOLD)", "Momentum ujemne ($marginPct%) — pozostajesz w ${cashName}.")

        effectiveWinner == cashName ->
            Pair(
                "PRZEJDŹ DO GOTÓWKI",
                "Żadne aktywo nie bije ${cashName} (margin: $marginPct%). Ochrona kapitału."
            )

        effectiveWinner == preset.currentAsset ->
            Pair(
                "BRAK ZMIAN (HOLD)",
                "Twoje aktywo jest liderem. Margin nad gotówką: +$marginPct%.$ddWarning"
            )

        else -> {
            val diff = String.format(LOCALE_US, "%.2f", (winScore - currentMethodScore) * 100)
            val diffVal = (winScore - currentMethodScore) * 100
            if (diffVal > preset.bufferPct) {
                Pair(
                    "ZAMIEŃ NA ${winRisk.name.uppercase()}",
                    "Lider wygrywa o $diff% (bufor ${preset.bufferPct}%). Margin nad gotówką: +$marginPct%.$ddWarning"
                )
            } else {
                Pair(
                    "TRZYMAJ (HOLD)",
                    "Przewaga $diff% < bufor ${preset.bufferPct}%.$ddWarning"
                )
            }
        }
    }
}

suspend fun runGemStrategy(preset: GemPreset): StrategyData = coroutineScope {
    val allTickers = preset.assets + preset.cashAsset
    val symbols = allTickers.map { it.ticker } + "USDPLN=X"

    val downloads = symbols.associateWith { async { fetchYahooDailyResampledMonthly(it) } }
        .mapValues { it.value.await() }

    val usdPlnData = downloads["USDPLN=X"] ?: emptyMap()
    val sdf = SimpleDateFormat("yyyy-MM", LOCALE_US)
    val currentMonthStr = sdf.format(Date())
    val validDates = usdPlnData.keys.sorted().filter { it < currentMonthStr }.takeLast(25)

    if (validDates.size < 13)
        throw Exception("Za mało danych (${validDates.size} mies.). Min. 13.")

    val sdfDisplay = SimpleDateFormat("MMMM yyyy", Locale("pl", "PL"))
    val analysisMonth = sdfDisplay.format(sdf.parse(validDates.last())!!).uppercase()

    val usdScores = mutableListOf<AssetScore>()
    val plnScores = mutableListOf<AssetScore>()

    for (asset in allTickers) {
        val data = downloads[asset.ticker] ?: continue
        val pricesUsd = mutableListOf<Double>()
        val pricesPln = mutableListOf<Double>()
        var lastUsd = data.values.firstOrNull() ?: continue
        var lastPln = usdPlnData.values.firstOrNull() ?: 4.0
        for (date in validDates) {
            val p = data[date] ?: lastUsd
            val r = usdPlnData[date] ?: lastPln
            pricesUsd.add(p); pricesPln.add(p * r)
            lastUsd = p; lastPln = r
        }
        if (pricesUsd.size >= 13) {
            usdScores.add(computeAssetScore(asset.name, pricesUsd))
            plnScores.add(computeAssetScore(asset.name, pricesPln))
        }
    }

    StrategyData(
        buildGemResult("USD", usdScores, preset.cashAsset.name, preset.scoringMethod),
        buildGemResult("PLN", plnScores, preset.cashAsset.name, preset.scoringMethod),
        analysisMonth
    )
}
