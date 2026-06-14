package com.example.gem.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gem.data.model.GemPreset
import com.example.gem.data.model.GemResult
import com.example.gem.ui.components.*
import com.example.gem.ui.theme.*
import com.example.gem.util.toPercent
import com.example.gem.util.toShortName

@Composable
fun DashboardScreen(preset: GemPreset, vm: DashboardViewModel) {
    vm.resetIfPresetChanged(preset)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(DarkBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("GEM", fontSize = 38.sp, fontWeight = FontWeight.Black,
                        color = AccentBlue, letterSpacing = 6.sp)
                    Text("Global Equity Momentum", fontSize = 12.sp,
                        color = TextSecondary, letterSpacing = 1.5.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(preset.name, fontSize = 11.sp, color = AccentBlue, fontWeight = FontWeight.Medium)
                    if (vm.analysisMonth.isNotEmpty())
                        Text(vm.analysisMonth, fontSize = 10.sp, color = TextSecondary)
                }
            }
        }

        item {
            Button(
                onClick = { vm.runAnalysis(preset) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (vm.appState == "loading") TextMuted else AccentBlue
                )
            ) {
                if (vm.appState == "loading") {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = TextSecondary)
                        Text("Pobieranie i obliczanie...", fontSize = 13.sp)
                    }
                } else {
                    Text("URUCHOM ANALIZĘ", fontSize = 12.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }
            }
        }

        if (vm.appState == "error") item {
            GemCard(borderColor = AccentRed) {
                Text("⚠  ${vm.errorMsg}", color = AccentRed, fontSize = 12.sp)
            }
        }

        if (vm.appState == "done" && vm.plnResult != null && vm.usdResult != null) {
            item { IkeRecommendationCard(vm.recommendation, vm.reason, preset) }
            item { StrategyWinnersCard(vm.plnResult!!, vm.usdResult!!) }
            item { SectionLabel("WYNIKI GEM — PLN (sortowane ACC)") }
            items(
                vm.plnResult!!.scores.sortedByDescending { it.acc },
                key = { "pln_${it.name}" }
            ) { score ->
                AssetScoreCard(score, isWinner = score.name == vm.plnResult!!.winAcc)
            }
            item { Spacer(Modifier.height(4.dp)); SectionLabel("WYNIKI GEM — USD") }
            items(
                vm.usdResult!!.scores.sortedByDescending { it.acc },
                key = { "usd_${it.name}" }
            ) { score ->
                AssetScoreCard(score, isWinner = score.name == vm.usdResult!!.winAcc)
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun IkeRecommendationCard(recommendation: String, reason: String, preset: GemPreset) {
    val isCashProtect = recommendation.contains("GOTÓWKI")
    val isHold = !isCashProtect && (recommendation.contains("HOLD") ||
            recommendation.contains("TRZYMAJ") || recommendation.contains("BRAK"))
    val accent = when {
        isCashProtect -> AccentRed
        isHold        -> AccentGold
        else          -> AccentGreen
    }

    GemCard(borderColor = accent) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text("PORTFEL IKE", fontSize = 9.sp, color = TextSecondary,
                    letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                Box(Modifier.clip(RoundedCornerShape(4.dp))
                    .background(accent.copy(0.15f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)) {
                    Text(if (isHold) "HOLD" else "DZIAŁAJ", fontSize = 9.sp,
                        fontWeight = FontWeight.Bold, color = accent, letterSpacing = 1.sp)
                }
            }
            HorizontalDivider(color = CardBorder)
            Text(recommendation, fontSize = 15.sp, fontWeight = FontWeight.Black, color = accent)
            Text(reason, fontSize = 12.sp, color = TextSecondary)
            HorizontalDivider(color = CardBorder)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("POZYCJA", fontSize = 8.sp, color = TextMuted, letterSpacing = 1.sp)
                    Text(preset.currentAsset.toShortName(), fontSize = 11.sp, color = TextSecondary)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("BUFOR", fontSize = 8.sp, color = TextMuted, letterSpacing = 1.sp)
                    Text("${preset.bufferPct}%", fontSize = 11.sp, color = TextSecondary)
                }
            }
        }
    }
}

@Composable
fun StrategyWinnersCard(pln: GemResult, usd: GemResult) {
    GemCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel("ZWYCIĘZCY STRATEGII")
            HorizontalDivider(color = CardBorder)
            listOf(
                Triple("Klasyczny 12M", pln.win12m, usd.win12m),
                Triple("Stabilny 12-1",  pln.win121, usd.win121),
                Triple("ACC ważony",     pln.winAcc, usd.winAcc)
            ).forEach { (label, p, u) ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Text(label, fontSize = 11.sp, color = TextSecondary, modifier = Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End) {
                        Text("PLN: ${p.toShortName()}", fontSize = 11.sp,
                            color = TextPrimary, fontWeight = FontWeight.Medium)
                        Text("USD: ${u.toShortName()}", fontSize = 10.sp, color = TextSecondary)
                    }
                }
            }
            HorizontalDivider(color = CardBorder)
            val plnColor = if (pln.absMargin >= 0) AccentGreen else AccentRed
            val usdColor = if (usd.absMargin >= 0) AccentGreen else AccentRed
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ABS. MOMENTUM", fontSize = 9.sp, color = TextMuted, letterSpacing = 1.sp)
                    Text(
                        if (pln.absMargin >= 0) "✓ Pozytywne" else "✗ Ujemne",
                        fontSize = 10.sp, color = plnColor, fontWeight = FontWeight.Medium
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "PLN: ${if (pln.absMargin >= 0) "+" else ""}${String.format("%.2f", pln.absMargin * 100)}%",
                        fontSize = 11.sp, color = plnColor, fontWeight = FontWeight.Medium
                    )
                    Text(
                        "USD: ${if (usd.absMargin >= 0) "+" else ""}${String.format("%.2f", usd.absMargin * 100)}%",
                        fontSize = 10.sp, color = usdColor
                    )
                }
            }
        }
    }
}
