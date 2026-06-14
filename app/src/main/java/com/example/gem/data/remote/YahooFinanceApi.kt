package com.example.gem.data.remote

import com.example.gem.util.LOCALE_US
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date

fun fetchYahooDailyResampledMonthly(ticker: String, range: String = "5y"): Map<String, Double> {
    // Próba 1: dane dzienne → resample do miesięcznych
    runCatching {
        val result = mutableMapOf<String, Double>()
        val conn = URL("https://query2.finance.yahoo.com/v8/finance/chart/$ticker?interval=1d&range=$range")
            .openConnection() as HttpURLConnection
        conn.apply {
            setRequestProperty("User-Agent", "Mozilla/5.0 (compatible; GEM-App/1.0)")
            setRequestProperty("Accept", "application/json")
            connectTimeout = 15_000; readTimeout = 20_000
        }
        if (conn.responseCode != HttpURLConnection.HTTP_OK)
            throw Exception("HTTP ${conn.responseCode} dla $ticker")

        val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
        val data = json.getJSONObject("chart").getJSONArray("result").getJSONObject(0)
        val ts = data.getJSONArray("timestamp")
        val cl = data.getJSONObject("indicators")
            .getJSONArray("quote").getJSONObject(0).getJSONArray("close")

        val sdf = SimpleDateFormat("yyyy-MM", LOCALE_US)
        for (i in 0 until ts.length()) {
            if (!cl.isNull(i))
                result[sdf.format(Date(ts.getLong(i) * 1000L))] = cl.getDouble(i)
        }
        return result.ifEmpty { throw Exception("Brak danych dziennych dla $ticker") }
    }

    // Próba 2: miesięczne bezpośrednio
    runCatching {
        val result = mutableMapOf<String, Double>()
        val conn = URL("https://query2.finance.yahoo.com/v8/finance/chart/$ticker?interval=1mo&range=$range")
            .openConnection() as HttpURLConnection
        conn.apply {
            setRequestProperty("User-Agent", "Mozilla/5.0 (compatible; GEM-App/1.0)")
            connectTimeout = 15_000; readTimeout = 20_000
        }
        if (conn.responseCode != HttpURLConnection.HTTP_OK)
            throw Exception("HTTP ${conn.responseCode} dla $ticker (fallback)")

        val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
        val data = json.getJSONObject("chart").getJSONArray("result").getJSONObject(0)
        val ts = data.getJSONArray("timestamp")
        val cl = data.getJSONObject("indicators")
            .getJSONArray("quote").getJSONObject(0).getJSONArray("close")

        val sdf = SimpleDateFormat("yyyy-MM", LOCALE_US)
        for (i in 0 until ts.length()) {
            if (!cl.isNull(i))
                result[sdf.format(Date(ts.getLong(i) * 1000L))] = cl.getDouble(i)
        }
        return result.ifEmpty { throw Exception("Brak danych miesięcznych dla $ticker") }
    }

    throw Exception("Nie udało się pobrać danych dla $ticker. Sprawdź połączenie internetowe.")
}
