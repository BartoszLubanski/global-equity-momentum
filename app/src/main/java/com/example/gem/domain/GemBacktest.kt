package com.example.gem.domain

import com.example.gem.data.model.*
import com.example.gem.data.remote.fetchYahooDailyResampledMonthly
import com.example.gem.util.LOCALE_US
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.text.SimpleDateFormat
import java.util.Date
import kotlin.math.pow
import kotlin.math.sqrt

suspend fun runBacktest(
    preset: GemPreset,
    yearsBack: Int,
    currency: String,
    benchmarkNames: List<String>,
    dcaMonthly: Double
): BacktestStats = coroutineScope {
    val allTickers = preset.assets + preset.cashAsset
    val symbols = allTickers.map { it.ticker } + "USDPLN=X"

    val range = "${yearsBack + 2}y"
    val downloads = symbols.associateWith { async { fetchYahooDailyResampledMonthly(it, range) } }
        .mapValues { it.value.await() }

    val usdPlnData = downloads["USDPLN=X"] ?: emptyMap()
    val sdf = SimpleDateFormat("yyyy-MM", LOCALE_US)
    val currentMonthStr = sdf.format(Date())

    val allDates = (allTickers.mapNotNull { downloads[it.ticker] }.flatMap { it.keys } + usdPlnData.keys)
        .toSortedSet().filter { it < currentMonthStr }

    val priceMatrix = mutableMapOf<String, MutableList<Double>>()
    val dateList = mutableListOf<String>()
    val lastPrices = mutableMapOf<String, Double>()
    var lastPlnRate = usdPlnData.values.firstOrNull() ?: 4.0

    for (date in allDates) {
        val plnRate = usdPlnData[date]?.also { lastPlnRate = it } ?: lastPlnRate
        var allPresent = true
        for (asset in allTickers) {
            val p = downloads[asset.ticker]?.get(date)
            if (p != null) lastPrices[asset.name] = p
            if (lastPrices[asset.name] == null) { allPresent = false; break }
        }
        if (!allPresent) continue
        dateList.add(date)
        for (asset in allTickers) {
            val rawPrice = lastPrices[asset.name]!!
            val price = if (currency == "PLN") rawPrice * plnRate else rawPrice
            priceMatrix.getOrPut(asset.name) { mutableListOf() }.add(price)
        }
    }

    if (dateList.size < 14)
        throw Exception("Za mało danych do backtestu (${dateList.size} mies.). Spróbuj krótszy horyzont.")

    val targetMonths = yearsBack * 12
    val startIdx = maxOf(13, dateList.size - targetMonths - 1)

    val monthlyReturns = mutableListOf<MonthlyReturn>()
    var currentHolding = preset.currentAsset
    var nTrades = 0

    for (i in startIdx until dateList.size - 1) {
        val scores = allTickers.mapNotNull { asset ->
            val prices = priceMatrix[asset.name] ?: return@mapNotNull null
            if (i < 12) return@mapNotNull null
            runCatching { computeAssetScore(asset.name, prices.subList(0, i + 1)) }.getOrNull()
        }

        val cashScore = scores.firstOrNull { it.name == preset.cashAsset.name } ?: continue
        val riskScores = scores.filter { it.name != preset.cashAsset.name }
        val leader = riskScores.maxByOrNull { computeScore(it, preset.scoringMethod) }

        val target = if (leader != null &&
            computeScore(leader, preset.scoringMethod) > computeScore(cashScore, preset.scoringMethod))
            leader.name else preset.cashAsset.name

        val shouldSwitch = when {
            target == currentHolding -> false
            else -> {
                val targetScore = scores.firstOrNull { it.name == target }
                val currentScore = scores.firstOrNull { it.name == currentHolding }
                if (targetScore != null && currentScore != null)
                    (computeScore(targetScore, preset.scoringMethod) -
                     computeScore(currentScore, preset.scoringMethod)) * 100 > preset.bufferPct
                else target != currentHolding
            }
        }

        if (shouldSwitch) { currentHolding = target; nTrades++ }

        val gemPrices = priceMatrix[currentHolding] ?: continue
        val gemRet = if (i + 1 < gemPrices.size && gemPrices[i] != 0.0)
            (gemPrices[i + 1] / gemPrices[i]) - 1.0 else 0.0

        val benchReturns = benchmarkNames.associateWith { bName ->
            val bPrices = priceMatrix[bName]
            if (bPrices != null && i + 1 < bPrices.size && bPrices[i] != 0.0)
                (bPrices[i + 1] / bPrices[i]) - 1.0 else 0.0
        }

        monthlyReturns.add(MonthlyReturn(dateList[i + 1], gemRet, benchReturns, currentHolding))
    }

    if (monthlyReturns.isEmpty())
        throw Exception("Backtest nie wygenerował żadnych danych.")

    val equityGem = mutableListOf(100.0)
    val equityBenches = benchmarkNames.associateWith { mutableListOf(100.0) }
    for (m in monthlyReturns) {
        equityGem.add(equityGem.last() * (1 + m.gemReturn))
        benchmarkNames.forEach { b ->
            equityBenches[b]!!.add(equityBenches[b]!!.last() * (1 + (m.benchReturns[b] ?: 0.0)))
        }
    }

    val n = monthlyReturns.size.toDouble()
    val gemReturns = monthlyReturns.map { it.gemReturn }
    val totalReturn = equityGem.last() / 100.0 - 1.0
    val benchTotalReturns = benchmarkNames.associateWith { b -> (equityBenches[b]!!.last() / 100.0) - 1.0 }
    val years = n / 12.0
    val cagr = (equityGem.last() / 100.0).pow(1.0 / years) - 1.0
    val benchCagrs = benchmarkNames.associateWith { b ->
        (equityBenches[b]!!.last() / 100.0).pow(1.0 / years) - 1.0
    }

    val meanRet = gemReturns.average()
    val stdRet = sqrt(gemReturns.map { (it - meanRet).pow(2) }.average())
    val sharpe = if (stdRet > 0) (meanRet / stdRet) * sqrt(12.0) else 0.0

    fun maxDrawdown(curve: List<Double>): Double {
        var peak = curve[0]; var maxDd = 0.0
        for (v in curve) {
            if (v > peak) peak = v
            val dd = (v / peak) - 1.0
            if (dd < maxDd) maxDd = dd
        }
        return maxDd
    }

    val benchMaxDds = benchmarkNames.associateWith { b -> maxDrawdown(equityBenches[b]!!) }
    val winRate = gemReturns.count { it > 0 } / n

    val dcaRows: List<DcaMonthlyRow>? = if (dcaMonthly > 0 && monthlyReturns.isNotEmpty()) {
        var gemPortfolio = 0.0
        val benchPortfolios = benchmarkNames.associateWith { 0.0 }.toMutableMap()
        var totalContrib = 0.0
        val rows = mutableListOf<DcaMonthlyRow>()

        for (m in monthlyReturns) {
            gemPortfolio += dcaMonthly
            benchmarkNames.forEach { b -> benchPortfolios[b] = (benchPortfolios[b] ?: 0.0) + dcaMonthly }
            totalContrib += dcaMonthly
            gemPortfolio *= (1 + m.gemReturn)
            benchmarkNames.forEach { b ->
                benchPortfolios[b] = (benchPortfolios[b] ?: 0.0) * (1 + (m.benchReturns[b] ?: 0.0))
            }
            rows.add(DcaMonthlyRow(
                yearMonth = m.yearMonth,
                gemValue = gemPortfolio,
                benchValues = benchPortfolios.toMap(),
                gemContrib = dcaMonthly,
                totalContrib = totalContrib
            ))
        }
        rows
    } else null

    BacktestStats(
        cagr = cagr, sharpe = sharpe, maxDrawdown = maxDrawdown(equityGem),
        totalReturn = totalReturn, winRate = winRate,
        benchCagrs = benchCagrs, benchMaxDds = benchMaxDds, benchTotalReturns = benchTotalReturns,
        nTrades = nTrades,
        monthlyReturns = monthlyReturns,
        equityCurveGem = equityGem,
        equityCurveBenches = equityBenches,
        labels = listOf(monthlyReturns.first().yearMonth) + monthlyReturns.map { it.yearMonth },
        dcaRows = dcaRows,
        dcaMonthly = dcaMonthly
    )
}
