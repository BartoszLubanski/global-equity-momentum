package com.example.gem.domain

import com.example.gem.data.model.AssetScore
import com.example.gem.data.model.GemResult
import com.example.gem.data.model.ScoringMethod

fun computeScore(score: AssetScore, method: ScoringMethod): Double = when (method) {
    ScoringMethod.COMPOSITE -> score.acc
    ScoringMethod.PURE_12M  -> score.m12
}

fun computeAssetScore(name: String, series: List<Double>): AssetScore {
    require(series.size >= 13) { "Za mało danych dla $name (${series.size} < 13)" }
    val n = series.size
    val curr  = series[n - 1]
    val m1    = (curr / series[n - 2])  - 1.0
    val m3    = (curr / series[n - 4])  - 1.0
    val m6    = (curr / series[n - 7])  - 1.0
    val m12   = (curr / series[n - 13]) - 1.0
    val m12_1 = (series[n - 2] / series[n - 13]) - 1.0
    val acc   = (4 * m1 + 3 * m3 + 2 * m6 + 1 * m12) / 10.0

    val last13 = series.takeLast(13)
    var runMax = last13[0]; var minDd = 0.0
    for (p in last13) {
        if (p > runMax) runMax = p
        val dd = (p / runMax) - 1.0
        if (dd < minDd) minDd = dd
    }
    return AssetScore(name, m1, m3, m6, m12, m12_1, acc, minDd)
}

fun buildGemResult(
    currency: String,
    scores: List<AssetScore>,
    cashName: String,
    method: ScoringMethod = ScoringMethod.COMPOSITE
): GemResult {
    val cash = scores.firstOrNull { it.name == cashName }
        ?: return GemResult(currency, scores, "GOTÓWKA", "GOTÓWKA", "GOTÓWKA", 0.0)
    val risk = scores.filter { it.name != cashName }
    val w12  = risk.maxByOrNull { it.m12 }
    val w121 = risk.maxByOrNull { it.m12_1 }
    val wAcc = risk.maxByOrNull { computeScore(it, method) }
    val cashMethodScore = computeScore(cash, method)
    val absMargin = if (wAcc != null) computeScore(wAcc, method) - cashMethodScore else -cashMethodScore
    return GemResult(
        currency, scores,
        if (w12  != null && w12.m12    > cash.m12)            w12.name  else "GOTÓWKA",
        if (w121 != null && w121.m12_1 > cash.m12_1)          w121.name else "GOTÓWKA",
        if (wAcc != null && computeScore(wAcc, method) > cashMethodScore) wAcc.name else "GOTÓWKA",
        absMargin
    )
}
