package com.example.gem.util

import com.example.gem.data.model.GemPreset
import com.example.gem.data.model.TickerEntry
import java.util.Locale

val LOCALE_US: Locale = Locale.US

fun Double.toPct() = String.format(LOCALE_US, "%+.2f%%", this * 100)
fun Double.toPercent() = String.format(LOCALE_US, "%+.1f%%", this * 100)

fun formatCurrency(v: Double): String = when {
    v >= 1_000_000 -> String.format(LOCALE_US, "%.1fM", v / 1_000_000)
    v >= 1_000     -> String.format(LOCALE_US, "%.0fk", v / 1_000)
    else           -> String.format(LOCALE_US, "%.0f", v)
}

fun String.toShortName(): String = POPULAR_ETFS.firstOrNull {
    it.name == this || it.shortName == this
}?.shortName ?: when (this) {
    "Nasdaq 100 (USA Tech)", "Nasdaq 100 (CNDX)" -> "Nasdaq 100"
    "Emerging Markets (EIMI)"                     -> "EM (EIMI)"
    "Bonds 20yr+ (DTLA)"                          -> "Obligacje 20Y"
    "Cash 0-1yr (IB01)"                           -> "Gotówka"
    "S&P 500 (CSPX)"                              -> "S&P 500"
    "Gold (SGLN)"                                 -> "Złoto"
    "MSCI World (IWDA)"                           -> "MSCI World"
    "GOTÓWKA"                                     -> "Gotówka"
    else                                          -> this.take(14)
}

val POPULAR_ETFS = listOf(
    TickerEntry("Nasdaq 100 (CNDX)",      "CNDX.L",   "Nasdaq 100"),
    TickerEntry("S&P 500 (CSPX)",         "CSPX.L",   "S&P 500"),
    TickerEntry("MSCI World (IWDA)",       "IWDA.L",   "MSCI World"),
    TickerEntry("Emerging Markets (EIMI)", "EIMI.L",   "EM (EIMI)"),
    TickerEntry("Europe (IMAE)",           "IMAE.L",   "Europe"),
    TickerEntry("Small Cap World (WSML)",  "WSML.L",   "Small Cap"),
    TickerEntry("Bonds 20yr+ (DTLA)",      "DTLA.L",   "Obligacje 20Y"),
    TickerEntry("Bonds 7-10yr (IBTM)",     "IBTM.L",   "Obligacje 7-10Y"),
    TickerEntry("Gold (SGLN)",             "SGLN.L",   "Złoto"),
    TickerEntry("Real Estate (IWDP)",      "IWDP.L",   "Real Estate"),
    TickerEntry("Cash 0-1yr (IB01)",       "IB01.L",   "Gotówka"),
    TickerEntry("Cash 1-3yr (IB3A)",       "IB3A.L",   "Gotówka 1-3Y"),
    TickerEntry("EUR/USD",                 "EURUSD=X", "EUR/USD"),
    TickerEntry("USD/PLN",                 "USDPLN=X", "USD/PLN")
)

val BUILTIN_PRESETS = listOf(
    GemPreset(
        id = "gem_ike",
        name = "GEM IKE (LSE)",
        assets = listOf(
            TickerEntry("Nasdaq 100 (USA Tech)", "CNDX.L", "Nasdaq 100"),
            TickerEntry("Emerging Markets (EIMI)", "EIMI.L", "EM (EIMI)"),
            TickerEntry("Bonds 20yr+ (DTLA)", "DTLA.L", "Obligacje 20Y")
        ),
        cashAsset = TickerEntry("Cash 0-1yr (IB01)", "IB01.L", "Gotówka"),
        currentAsset = "Emerging Markets (EIMI)",
        bufferPct = 1.0,
        isBuiltIn = true
    ),
    GemPreset(
        id = "gem_global",
        name = "GEM Global (szeroki)",
        assets = listOf(
            TickerEntry("Nasdaq 100 (CNDX)", "CNDX.L", "Nasdaq 100"),
            TickerEntry("S&P 500 (CSPX)", "CSPX.L", "S&P 500"),
            TickerEntry("Emerging Markets (EIMI)", "EIMI.L", "EM (EIMI)"),
            TickerEntry("Gold (SGLN)", "SGLN.L", "Złoto"),
            TickerEntry("Bonds 20yr+ (DTLA)", "DTLA.L", "Obligacje 20Y")
        ),
        cashAsset = TickerEntry("Cash 0-1yr (IB01)", "IB01.L", "Gotówka"),
        currentAsset = "Nasdaq 100 (CNDX)",
        bufferPct = 1.0,
        isBuiltIn = true
    )
)
