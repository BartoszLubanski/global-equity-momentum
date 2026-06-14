package com.example.gem.ui.backtest

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gem.data.model.BacktestStats
import com.example.gem.data.model.DcaMonthlyRow
import com.example.gem.data.model.MonthlyReturn
import com.example.gem.ui.components.*
import com.example.gem.ui.theme.*
import com.example.gem.util.formatCurrency
import com.example.gem.util.toPercent
import com.example.gem.util.toShortName
import com.example.gem.util.LOCALE_US

@Composable
fun BacktestResultScreen(stats: BacktestStats, onBack: () -> Unit) {
    var showMonthly by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(0) }

    val hasDca = stats.dcaRows != null && stats.dcaMonthly > 0

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(DarkBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Wróć", tint = TextSecondary)
                }
                Column {
                    Text("WYNIKI BACKTESTU", fontSize = 20.sp,
                        fontWeight = FontWeight.Black, color = TextPrimary, letterSpacing = 2.sp)
                    Text("${stats.monthlyReturns.size} mies. | ${stats.nTrades} transakcji",
                        fontSize = 11.sp, color = TextSecondary)
                }
            }
        }

        if (hasDca) {
            item {
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                    .background(CardBg2).padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("STRATEGIA", "DCA").forEachIndexed { idx, label ->
                        val sel = activeTab == idx
                        Box(
                            Modifier.weight(1f).clip(RoundedCornerShape(8.dp))
                                .background(if (sel) AccentBlue else Color.Transparent)
                                .clickable { activeTab = idx }.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, fontSize = 12.sp,
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                color = if (sel) Color.White else TextSecondary)
                        }
                    }
                }
            }
        }

        if (!hasDca || activeTab == 0) {
            item { StatsComparisonCard(stats) }
            item { EquityCurveCard(stats) }
            item { AnnualReturnsCard(stats) }
            item {
                GemCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            Modifier.fillMaxWidth().clickable { showMonthly = !showMonthly },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionLabel("TABELA MIESIĘCZNYCH ZWROTÓW")
                            Icon(
                                if (showMonthly) Icons.Default.KeyboardArrowUp
                                else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp), tint = TextSecondary
                            )
                        }
                        AnimatedVisibility(visible = showMonthly) {
                            MonthlyReturnTable(stats.monthlyReturns)
                        }
                    }
                }
            }
        }

        if (hasDca && activeTab == 1) {
            item { DcaSummaryCard(stats) }
            item { DcaCurveCard(stats) }
            item { DcaTableCard(stats.dcaRows!!) }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun StatsComparisonCard(stats: BacktestStats) {
    GemCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionLabel("STATYSTYKI STRATEGII")
            HorizontalDivider(color = CardBorder)
            val benchNames = stats.benchCagrs.keys.toList()
            Row(Modifier.fillMaxWidth()) {
                Spacer(Modifier.weight(1.5f))
                Text("GEM", fontSize = 10.sp, color = AccentBlue, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                benchNames.forEachIndexed { i, name ->
                    Text(name.toShortName(), fontSize = 9.sp,
                        color = BENCHMARK_COLORS[i % BENCHMARK_COLORS.size],
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            HorizontalDivider(color = CardBorder)
            MultiStatRow("Zwrot całk.", stats.totalReturn.toPercent(),
                benchNames.map { stats.benchTotalReturns[it]?.toPercent() ?: "—" })
            MultiStatRow("CAGR", stats.cagr.toPercent(),
                benchNames.map { stats.benchCagrs[it]?.toPercent() ?: "—" })
            MultiStatRow("Sharpe", String.format(LOCALE_US, "%.2f", stats.sharpe),
                benchNames.map { "—" })
            MultiStatRow("Max DD", stats.maxDrawdown.toPercent(),
                benchNames.map { stats.benchMaxDds[it]?.toPercent() ?: "—" })
            MultiStatRow("Win Rate", stats.winRate.toPercent(), benchNames.map { "—" })
            MultiStatRow("Transakcje", stats.nTrades.toString(), benchNames.map { "—" })
        }
    }
}

@Composable
fun EquityCurveCard(stats: BacktestStats) {
    GemCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionLabel("EQUITY CURVE (baza = 100)")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LegendDot(AccentBlue, "GEM")
                stats.equityCurveBenches.keys.forEachIndexed { i, name ->
                    LegendDot(BENCHMARK_COLORS[i % BENCHMARK_COLORS.size], name.toShortName())
                }
            }

            val allCurves = listOf(stats.equityCurveGem) + stats.equityCurveBenches.values
            val allValues = allCurves.flatten()
            val minVal = allValues.minOrNull() ?: 0.0
            val maxVal = allValues.maxOrNull() ?: 100.0
            val range = if (maxVal - minVal == 0.0) 1.0 else maxVal - minVal

            Canvas(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                val w = size.width; val h = size.height
                val n = stats.equityCurveGem.size
                if (n < 2) return@Canvas

                for (i in 0..4) {
                    drawLine(TextMuted, Offset(0f, h * i / 4), Offset(w, h * i / 4), strokeWidth = 0.5f)
                }

                fun drawCurve(values: List<Double>, color: Color, strokeWidth: Float = 2.5f) {
                    val path = Path()
                    values.forEachIndexed { idx, v ->
                        val x = w * idx / (n - 1)
                        val y = h - ((v - minVal) / range * h).toFloat()
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(path, color, style = Stroke(width = strokeWidth))
                }

                stats.equityCurveBenches.values.toList().forEachIndexed { i, curve ->
                    drawCurve(curve, BENCHMARK_COLORS[i % BENCHMARK_COLORS.size], 1.8f)
                }
                drawCurve(stats.equityCurveGem, AccentBlue, 2.8f)

                val lastGemY = h - ((stats.equityCurveGem.last() - minVal) / range * h).toFloat()
                drawCircle(AccentBlue, radius = 5f, center = Offset(w, lastGemY))
            }

            if (stats.labels.isNotEmpty()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    val step = maxOf(1, stats.labels.size / 5)
                    stats.labels.filterIndexed { i, _ -> i % step == 0 || i == stats.labels.lastIndex }
                        .take(6).forEach { label ->
                            Text(label.take(7), fontSize = 9.sp, color = TextMuted)
                        }
                }
            }
        }
    }
}

@Composable
fun AnnualReturnsCard(stats: BacktestStats) {
    val benchNames = stats.benchTotalReturns.keys.toList()
    val byYear = stats.monthlyReturns
        .groupBy { it.yearMonth.take(4) }
        .mapValues { (_, months) ->
            val gem = months.fold(1.0) { acc, m -> acc * (1 + m.gemReturn) } - 1.0
            val benches = benchNames.associateWith { b ->
                months.fold(1.0) { acc, m -> acc * (1 + (m.benchReturns[b] ?: 0.0)) } - 1.0
            }
            Pair(gem, benches)
        }
        .entries.sortedBy { it.key }

    GemCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel("ZWROTY ROCZNE")
            Row(Modifier.fillMaxWidth()) {
                Text("ROK", fontSize = 9.sp, color = TextMuted, modifier = Modifier.weight(1f))
                Text("GEM", fontSize = 9.sp, color = AccentBlue,
                    modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                benchNames.forEachIndexed { i, name ->
                    Text(name.toShortName(), fontSize = 9.sp,
                        color = BENCHMARK_COLORS[i % BENCHMARK_COLORS.size],
                        modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            HorizontalDivider(color = CardBorder)
            byYear.forEach { (year, returns) ->
                val (gem, benches) = returns
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(year, fontSize = 11.sp, color = TextSecondary, modifier = Modifier.weight(1f))
                    Text(gem.toPercent(), fontSize = 11.sp,
                        color = if (gem >= 0) AccentGreen else AccentRed,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    benchNames.forEachIndexed { i, name ->
                        val bRet = benches[name] ?: 0.0
                        Text(bRet.toPercent(), fontSize = 10.sp,
                            color = (if (bRet >= 0) BENCHMARK_COLORS[i % BENCHMARK_COLORS.size]
                            else AccentRed).copy(alpha = 0.8f),
                            modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyReturnTable(returns: List<MonthlyReturn>) {
    val benchNames = returns.firstOrNull()?.benchReturns?.keys?.toList() ?: emptyList()
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth()) {
            Text("MIESIĄC", fontSize = 9.sp, color = TextMuted, modifier = Modifier.weight(1.2f))
            Text("GEM", fontSize = 9.sp, color = AccentBlue,
                modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center)
            benchNames.forEachIndexed { i, name ->
                Text(name.toShortName(), fontSize = 9.sp,
                    color = BENCHMARK_COLORS[i % BENCHMARK_COLORS.size],
                    modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text("AKTYWO", fontSize = 9.sp, color = TextMuted,
                modifier = Modifier.weight(1.2f), textAlign = TextAlign.End)
        }
        HorizontalDivider(color = CardBorder)
        returns.reversed().forEach { m ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(m.yearMonth, fontSize = 10.sp, color = TextSecondary,
                    modifier = Modifier.weight(1.2f))
                Text(m.gemReturn.toPercent(), fontSize = 10.sp,
                    color = if (m.gemReturn >= 0) AccentGreen else AccentRed,
                    modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center)
                benchNames.forEachIndexed { i, name ->
                    val bRet = m.benchReturns[name] ?: 0.0
                    Text(bRet.toPercent(), fontSize = 10.sp,
                        color = (if (bRet >= 0) BENCHMARK_COLORS[i % BENCHMARK_COLORS.size]
                        else AccentRed).copy(alpha = 0.8f),
                        modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center)
                }
                Text(m.heldAsset.toShortName(), fontSize = 9.sp, color = TextSecondary,
                    modifier = Modifier.weight(1.2f), textAlign = TextAlign.End,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun DcaSummaryCard(stats: BacktestStats) {
    val rows = stats.dcaRows ?: return
    if (rows.isEmpty()) return
    val lastRow = rows.last()
    val totalContrib = lastRow.totalContrib
    val gemFinal = lastRow.gemValue
    val gemGain = gemFinal - totalContrib
    val gemGainPct = if (totalContrib > 0) gemGain / totalContrib else 0.0

    GemCard(borderColor = AccentGreen) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionLabel("PODSUMOWANIE DCA — ${String.format(LOCALE_US, "%.0f", stats.dcaMonthly)} mies.")
            HorizontalDivider(color = CardBorder)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                DcaStatBox("Wpłacono łącznie", formatCurrency(totalContrib), AccentGold)
                DcaStatBox("GEM końcowo", formatCurrency(gemFinal), AccentBlue)
                DcaStatBox("Zysk GEM", formatCurrency(gemGain),
                    if (gemGain >= 0) AccentGreen else AccentRed)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                DcaStatBox("Zwrot GEM", gemGainPct.toPercent(),
                    if (gemGainPct >= 0) AccentGreen else AccentRed)
                lastRow.benchValues.entries.toList().take(2).forEachIndexed { i, (name, bVal) ->
                    DcaStatBox(name.toShortName(), formatCurrency(bVal),
                        BENCHMARK_COLORS[i % BENCHMARK_COLORS.size])
                }
            }
        }
    }
}

@Composable
private fun DcaStatBox(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 9.sp, color = TextMuted,
            textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value, fontSize = 13.sp, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun DcaCurveCard(stats: BacktestStats) {
    val rows = stats.dcaRows ?: return
    if (rows.size < 2) return
    val benchNames = rows.first().benchValues.keys.toList()

    GemCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionLabel("WARTOŚĆ PORTFELA DCA")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LegendDot(AccentGold, "Wpłacono")
                LegendDot(AccentBlue, "GEM DCA")
                benchNames.forEachIndexed { i, name ->
                    LegendDot(BENCHMARK_COLORS[i % BENCHMARK_COLORS.size], name.toShortName())
                }
            }

            val contribCurve = rows.map { it.totalContrib }
            val gemCurve = rows.map { it.gemValue }
            val benchCurves = benchNames.map { b -> rows.map { it.benchValues[b] ?: 0.0 } }
            val allValues = contribCurve + gemCurve + benchCurves.flatten()
            val minVal = allValues.minOrNull() ?: 0.0
            val maxVal = allValues.maxOrNull() ?: 1.0
            val range = if (maxVal - minVal == 0.0) 1.0 else maxVal - minVal
            val n = rows.size

            Canvas(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                val w = size.width; val h = size.height
                if (n < 2) return@Canvas

                for (i in 0..4) drawLine(TextMuted, Offset(0f, h * i / 4), Offset(w, h * i / 4), 0.5f)

                fun drawCurve(values: List<Double>, color: Color, sw: Float = 2f) {
                    val path = Path()
                    values.forEachIndexed { idx, v ->
                        val x = w * idx / (n - 1)
                        val y = h - ((v - minVal) / range * h).toFloat()
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(path, color, style = Stroke(width = sw))
                }

                drawCurve(contribCurve, AccentGold, 1.5f)
                benchCurves.forEachIndexed { i, curve ->
                    drawCurve(curve, BENCHMARK_COLORS[i % BENCHMARK_COLORS.size], 1.8f)
                }
                drawCurve(gemCurve, AccentBlue, 2.8f)
                val lastY = h - ((gemCurve.last() - minVal) / range * h).toFloat()
                drawCircle(AccentBlue, 5f, Offset(w, lastY))
            }

            if (rows.isNotEmpty()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    val step = maxOf(1, rows.size / 5)
                    rows.filterIndexed { i, _ -> i % step == 0 || i == rows.lastIndex }
                        .take(6).forEach { row ->
                            Text(row.yearMonth.take(7), fontSize = 9.sp, color = TextMuted)
                        }
                }
            }
        }
    }
}

@Composable
fun DcaTableCard(rows: List<DcaMonthlyRow>) {
    var expanded by remember { mutableStateOf(false) }
    val benchNames = rows.firstOrNull()?.benchValues?.keys?.toList() ?: emptyList()

    GemCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.fillMaxWidth().clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionLabel("TABELA MIESIĘCZNA DCA")
                Icon(
                    if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp), tint = TextSecondary
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        Text("MIES.", fontSize = 9.sp, color = TextMuted, modifier = Modifier.weight(1.2f))
                        Text("WPŁACONO", fontSize = 9.sp, color = AccentGold,
                            modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                        Text("GEM", fontSize = 9.sp, color = AccentBlue,
                            modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                        benchNames.forEachIndexed { i, name ->
                            Text(name.toShortName(), fontSize = 9.sp,
                                color = BENCHMARK_COLORS[i % BENCHMARK_COLORS.size],
                                modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    HorizontalDivider(color = CardBorder)
                    rows.reversed().forEach { row ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(row.yearMonth, fontSize = 10.sp, color = TextSecondary,
                                modifier = Modifier.weight(1.2f))
                            Text(formatCurrency(row.totalContrib), fontSize = 10.sp,
                                color = AccentGold, modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center)
                            Text(formatCurrency(row.gemValue), fontSize = 10.sp,
                                color = if (row.gemValue >= row.totalContrib) AccentGreen else AccentRed,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            benchNames.forEachIndexed { i, name ->
                                val bVal = row.benchValues[name] ?: 0.0
                                Text(formatCurrency(bVal), fontSize = 10.sp,
                                    color = BENCHMARK_COLORS[i % BENCHMARK_COLORS.size].copy(0.8f),
                                    modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
    }
}
