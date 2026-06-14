package com.example.gem.data.model

import kotlinx.serialization.Serializable

@Serializable
data class TickerEntry(
    val name: String,
    val ticker: String,
    val shortName: String = name.take(14)
)

@Serializable
enum class ScoringMethod { COMPOSITE, PURE_12M }

@Serializable
data class GemPreset(
    val id: String,
    val name: String,
    val assets: List<TickerEntry>,
    val cashAsset: TickerEntry,
    val currentAsset: String,
    val bufferPct: Double = 1.0,
    val isBuiltIn: Boolean = false,
    val scoringMethod: ScoringMethod = ScoringMethod.COMPOSITE
)

@Serializable
data class AssetScore(
    val name: String,
    val m1: Double, val m3: Double, val m6: Double,
    val m12: Double, val m12_1: Double,
    val acc: Double, val dd: Double
)

data class GemResult(
    val currency: String,
    val scores: List<AssetScore>,
    val win12m: String,
    val win121: String,
    val winAcc: String,
    val absMargin: Double = 0.0
)

data class MonthlyReturn(
    val yearMonth: String,
    val gemReturn: Double,
    val benchReturns: Map<String, Double>,
    val heldAsset: String
)

data class DcaMonthlyRow(
    val yearMonth: String,
    val gemValue: Double,
    val benchValues: Map<String, Double>,
    val gemContrib: Double,
    val totalContrib: Double
)

data class BacktestStats(
    val cagr: Double,
    val sharpe: Double,
    val maxDrawdown: Double,
    val totalReturn: Double,
    val winRate: Double,
    val benchCagrs: Map<String, Double>,
    val benchMaxDds: Map<String, Double>,
    val benchTotalReturns: Map<String, Double>,
    val nTrades: Int,
    val monthlyReturns: List<MonthlyReturn>,
    val equityCurveGem: List<Double>,
    val equityCurveBenches: Map<String, List<Double>>,
    val labels: List<String>,
    val dcaRows: List<DcaMonthlyRow>?,
    val dcaMonthly: Double
)

data class StrategyData(
    val usdResult: GemResult,
    val plnResult: GemResult,
    val analysisMonth: String
)
