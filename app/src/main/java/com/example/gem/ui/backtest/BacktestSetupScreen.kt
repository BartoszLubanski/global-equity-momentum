package com.example.gem.ui.backtest

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gem.data.model.GemPreset
import com.example.gem.ui.components.*
import com.example.gem.ui.theme.*

@Composable
fun BacktestSetupScreen(
    presets: List<GemPreset>,
    activePreset: GemPreset,
    vm: BacktestViewModel,
    onRunBacktest: (com.example.gem.data.model.BacktestStats) -> Unit
) {
    var selectedPreset by remember { mutableStateOf(activePreset) }
    var yearsBack by remember { mutableStateOf(5) }
    var currency by remember { mutableStateOf("PLN") }
    var selectedBenchmarks by remember {
        mutableStateOf(setOf(selectedPreset.assets.firstOrNull()?.name ?: ""))
    }
    var dcaEnabled by remember { mutableStateOf(false) }
    var dcaAmountText by remember { mutableStateOf("500") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(DarkBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("BACKTEST", fontSize = 28.sp, fontWeight = FontWeight.Black,
                color = TextPrimary, letterSpacing = 4.sp)
            Text("Symulacja historyczna strategii GEM", fontSize = 12.sp, color = TextSecondary)
        }

        item {
            GemCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel("PRESET")
                    presets.forEach { p ->
                        val sel = p.id == selectedPreset.id
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                                .background(if (sel) AccentBlue.copy(0.12f) else CardBg2)
                                .border(1.dp, if (sel) AccentBlue else CardBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    selectedPreset = p
                                    selectedBenchmarks = setOf(p.assets.firstOrNull()?.name ?: "")
                                }.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(selected = sel, onClick = {
                                selectedPreset = p
                                selectedBenchmarks = setOf(p.assets.firstOrNull()?.name ?: "")
                            },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = AccentBlue, unselectedColor = TextSecondary),
                                modifier = Modifier.size(18.dp))
                            Text(p.name, fontSize = 13.sp,
                                color = if (sel) TextPrimary else TextSecondary)
                        }
                    }
                }
            }
        }

        item {
            GemCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel("WALUTA ANALIZY")
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("USD", "PLN").forEach { c ->
                            val sel = currency == c
                            Box(
                                Modifier.weight(1f).clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) AccentBlue.copy(0.15f) else CardBg2)
                                    .border(1.dp, if (sel) AccentBlue else CardBorder, RoundedCornerShape(8.dp))
                                    .clickable { currency = c }.padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(c, fontSize = 14.sp,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                    color = if (sel) AccentBlue else TextSecondary)
                            }
                        }
                    }
                }
            }
        }

        item {
            GemCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SectionLabel("HORYZONT HISTORYCZNY")
                        Text("$yearsBack lat", fontSize = 12.sp,
                            color = AccentBlue, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = yearsBack.toFloat(),
                        onValueChange = { yearsBack = it.toInt() },
                        valueRange = 2f..20f,
                        steps = 17,
                        colors = SliderDefaults.colors(
                            thumbColor = AccentBlue,
                            activeTrackColor = AccentBlue,
                            inactiveTrackColor = CardBorder)
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("2 lata", fontSize = 10.sp, color = TextMuted)
                        Text("10 lat", fontSize = 10.sp, color = TextMuted)
                        Text("20 lat", fontSize = 10.sp, color = TextMuted)
                    }
                }
            }
        }

        item {
            GemCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel("BENCHMARKI (buy & hold, można wybrać kilka)")
                    val benchOptions = selectedPreset.assets + selectedPreset.cashAsset
                    benchOptions.forEach { a ->
                        val sel = a.name in selectedBenchmarks
                        val colorIdx = benchOptions.indexOf(a) % BENCHMARK_COLORS.size
                        val accent = BENCHMARK_COLORS[colorIdx]
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp))
                                .background(if (sel) accent.copy(0.1f) else CardBg2)
                                .border(1.dp, if (sel) accent else CardBorder, RoundedCornerShape(6.dp))
                                .clickable {
                                    selectedBenchmarks = if (sel)
                                        selectedBenchmarks - a.name
                                    else
                                        selectedBenchmarks + a.name
                                }.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Checkbox(
                                checked = sel,
                                onCheckedChange = {
                                    selectedBenchmarks = if (sel)
                                        selectedBenchmarks - a.name
                                    else
                                        selectedBenchmarks + a.name
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = accent, uncheckedColor = TextSecondary),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(a.name, fontSize = 12.sp,
                                color = if (sel) TextPrimary else TextSecondary)
                            if (sel) {
                                Spacer(Modifier.weight(1f))
                                Box(Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(accent))
                            }
                        }
                    }
                    if (selectedBenchmarks.isEmpty()) {
                        Text("Wybierz co najmniej 1 benchmark", fontSize = 10.sp, color = AccentRed)
                    }
                }
            }
        }

        item {
            GemCard(borderColor = if (dcaEnabled) AccentGreen else CardBorder) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            SectionLabel("SYMULACJA DCA")
                            Text("Dopłata co miesiąc (1. dnia)", fontSize = 11.sp, color = TextSecondary)
                        }
                        Switch(
                            checked = dcaEnabled, onCheckedChange = { dcaEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = androidx.compose.ui.graphics.Color.White,
                                checkedTrackColor = AccentGreen)
                        )
                    }
                    AnimatedVisibility(visible = dcaEnabled) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            HorizontalDivider(color = CardBorder)
                            Text(
                                "Kwota jest inwestowana 1. dnia każdego miesiąca w aktywo " +
                                        "aktualnie wskazane przez GEM (i proporcjonalnie w benchmarki). " +
                                        "Wyniki pokaże zakładka DCA w wynikach.",
                                fontSize = 10.sp, color = TextSecondary
                            )
                            OutlinedTextField(
                                value = dcaAmountText,
                                onValueChange = { dcaAmountText = it.filter { c -> c.isDigit() || c == '.' } },
                                label = { Text("Kwota miesięczna ($currency)", fontSize = 12.sp) },
                                modifier = Modifier.fillMaxWidth(), singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = gemTextFieldColors()
                            )
                        }
                    }
                }
            }
        }

        if (vm.errorMsg.isNotEmpty()) item {
            GemCard(borderColor = AccentRed) {
                Text("⚠  ${vm.errorMsg}", color = AccentRed, fontSize = 12.sp)
            }
        }

        item {
            Button(
                onClick = {
                    if (selectedBenchmarks.isEmpty()) return@Button
                    val dcaAmount = if (dcaEnabled) (dcaAmountText.toDoubleOrNull() ?: 0.0) else 0.0
                    vm.runBacktestJob(
                        preset = selectedPreset,
                        yearsBack = yearsBack,
                        currency = currency,
                        benchmarkNames = selectedBenchmarks.toList(),
                        dcaMonthly = dcaAmount,
                        onDone = onRunBacktest
                    )
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (vm.isRunning) TextMuted else AccentBlue)
            ) {
                if (vm.isRunning) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(Modifier.size(16.dp),
                            strokeWidth = 2.dp, color = TextSecondary)
                        Text("Pobieranie danych...", fontSize = 13.sp)
                    }
                } else {
                    Text("URUCHOM BACKTEST", fontSize = 12.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
