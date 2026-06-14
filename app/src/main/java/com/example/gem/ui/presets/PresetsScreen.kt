package com.example.gem.ui.presets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.gem.data.model.GemPreset
import com.example.gem.data.model.ScoringMethod
import com.example.gem.data.model.TickerEntry
import com.example.gem.ui.components.*
import com.example.gem.ui.theme.*
import com.example.gem.util.POPULAR_ETFS
import com.example.gem.util.toShortName
import java.util.UUID

@Composable
fun PresetsScreen(
    allPresets: List<GemPreset>,
    activePreset: GemPreset,
    onSelectPreset: (GemPreset) -> Unit,
    onAddPreset: (GemPreset) -> Unit,
    onDeletePreset: (GemPreset) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(DarkBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("PRESETY", fontSize = 22.sp, fontWeight = FontWeight.Black,
                        color = TextPrimary, letterSpacing = 3.sp)
                    Text("Konfiguracje strategii GEM", fontSize = 12.sp, color = TextSecondary)
                }
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = AccentBlue, contentColor = Color.White,
                    modifier = Modifier.size(44.dp)
                ) { Icon(Icons.Default.Add, contentDescription = "Dodaj preset",
                    modifier = Modifier.size(20.dp)) }
            }
            Spacer(Modifier.height(4.dp))
        }

        items(allPresets, key = { it.id }) { preset ->
            PresetCard(
                preset = preset,
                isActive = preset.id == activePreset.id,
                onSelect = { onSelectPreset(preset) },
                onDelete = if (!preset.isBuiltIn) ({ onDeletePreset(preset) }) else null
            )
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showAddDialog) {
        AddPresetDialog(
            onDismiss = { showAddDialog = false },
            onSave = { onAddPreset(it); showAddDialog = false }
        )
    }
}

@Composable
fun PresetCard(
    preset: GemPreset,
    isActive: Boolean,
    onSelect: () -> Unit,
    onDelete: (() -> Unit)?
) {
    GemCard(borderColor = if (isActive) AccentBlue else CardBorder) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isActive) Box(Modifier.size(7.dp).clip(RoundedCornerShape(4.dp)).background(AccentBlue))
                    Text(preset.name, fontWeight = FontWeight.Bold,
                        color = TextPrimary, fontSize = 14.sp)
                    if (preset.isBuiltIn) {
                        Box(
                            Modifier.clip(RoundedCornerShape(4.dp))
                                .background(AccentBlue.copy(0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("WBUDOWANY", fontSize = 8.sp, color = AccentBlue,
                                letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Row {
                    TextButton(onClick = onSelect,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                        Text(if (isActive) "AKTYWNY" else "WYBIERZ",
                            fontSize = 10.sp,
                            color = if (isActive) AccentGreen else AccentBlue,
                            letterSpacing = 1.sp)
                    }
                    if (onDelete != null) {
                        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Delete,
                                contentDescription = "Usuń preset",
                                modifier = Modifier.size(16.dp),
                                tint = AccentRed.copy(0.7f))
                        }
                    }
                }
            }
            HorizontalDivider(color = CardBorder)
            Text("Aktywa ryzykowne:", fontSize = 10.sp, color = TextSecondary, letterSpacing = 1.sp)
            preset.assets.forEach { a ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("•", color = AccentBlue, fontSize = 11.sp)
                    Text(a.name, fontSize = 11.sp, color = TextPrimary)
                    Text("(${a.ticker})", fontSize = 11.sp, color = TextSecondary)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Gotówka:", fontSize = 10.sp, color = TextSecondary)
                Text("${preset.cashAsset.name} (${preset.cashAsset.ticker})",
                    fontSize = 11.sp, color = AccentGold)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Bieżąca pozycja: ${preset.currentAsset.toShortName()}",
                    fontSize = 10.sp, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Bufor: ${preset.bufferPct}%", fontSize = 10.sp, color = TextSecondary)
                    Text(
                        when (preset.scoringMethod) {
                            ScoringMethod.COMPOSITE -> "ACC"
                            ScoringMethod.PURE_12M  -> "12M"
                        },
                        fontSize = 10.sp, color = AccentBlue.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun AddPresetDialog(onDismiss: () -> Unit, onSave: (GemPreset) -> Unit) {
    var presetName by remember { mutableStateOf("") }
    var bufferText by remember { mutableStateOf("1.0") }
    var assets by remember { mutableStateOf(listOf<TickerEntry>()) }
    var cashAsset by remember { mutableStateOf<TickerEntry?>(null) }
    var currentAsset by remember { mutableStateOf("") }
    var customTickerName by remember { mutableStateOf("") }
    var customTickerSymbol by remember { mutableStateOf("") }
    var scoringMethod by remember { mutableStateOf(ScoringMethod.COMPOSITE) }
    var showEtfPicker by remember { mutableStateOf(false) }
    var showCashPicker by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CardBg)
                .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
        ) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("NOWY PRESET", fontWeight = FontWeight.Black,
                    fontSize = 16.sp, color = TextPrimary, letterSpacing = 2.sp)
                HorizontalDivider(color = CardBorder)

                OutlinedTextField(
                    value = presetName, onValueChange = { presetName = it },
                    label = { Text("Nazwa presetu", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    colors = gemTextFieldColors()
                )
                OutlinedTextField(
                    value = bufferText, onValueChange = { bufferText = it },
                    label = { Text("Bufor % (np. 1.0)", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = gemTextFieldColors()
                )

                ScoringMethodSection(scoringMethod) { scoringMethod = it }

                CashAssetSection(cashAsset,
                    onClearCash = { cashAsset = null },
                    onPickFromList = { showCashPicker = true })

                RiskyAssetsSection(assets,
                    onRemove = { a -> assets = assets.filter { it != a } },
                    onPickFromList = { showEtfPicker = true })

                CustomTickerSection(
                    name = customTickerName, symbol = customTickerSymbol,
                    onNameChange = { customTickerName = it },
                    onSymbolChange = { customTickerSymbol = it.uppercase() },
                    onAddToRisky = {
                        if (customTickerName.isNotBlank() && customTickerSymbol.isNotBlank()) {
                            assets = assets + TickerEntry(customTickerName.trim(), customTickerSymbol.trim())
                            customTickerName = ""; customTickerSymbol = ""
                        }
                    },
                    onSetAsCash = {
                        if (customTickerName.isNotBlank() && customTickerSymbol.isNotBlank()) {
                            cashAsset = TickerEntry(customTickerName.trim(), customTickerSymbol.trim())
                            customTickerName = ""; customTickerSymbol = ""
                        }
                    }
                )

                if (assets.isNotEmpty() || cashAsset != null) {
                    CurrentPositionSection(
                        assets = assets,
                        cashAsset = cashAsset,
                        currentAsset = currentAsset,
                        onSelect = { currentAsset = it }
                    )
                }

                if (errorText.isNotEmpty())
                    Text(errorText, color = AccentRed, fontSize = 11.sp)

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)) {
                        Text("Anuluj", color = TextSecondary)
                    }
                    Button(
                        onClick = {
                            val buf = bufferText.toDoubleOrNull()
                            errorText = when {
                                presetName.isBlank()         -> "Podaj nazwę presetu."
                                cashAsset == null            -> "Wybierz aktywo bezpieczne."
                                assets.size < 2              -> "Dodaj min. 2 aktywa ryzykowne."
                                currentAsset.isEmpty()       -> "Wybierz bieżącą pozycję."
                                buf == null || buf < 0       -> "Nieprawidłowy bufor."
                                else -> {
                                    onSave(GemPreset(
                                        id = UUID.randomUUID().toString(),
                                        name = presetName.trim(),
                                        assets = assets,
                                        cashAsset = cashAsset!!,
                                        currentAsset = currentAsset,
                                        bufferPct = buf,
                                        isBuiltIn = false,
                                        scoringMethod = scoringMethod
                                    ))
                                    return@Button
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                    ) { Text("Zapisz", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }

    if (showEtfPicker) {
        EtfPickerDialog(
            title = "Dodaj aktywo ryzykowne",
            exclude = assets.map { it.ticker } + listOfNotNull(cashAsset?.ticker),
            onSelect = { assets = assets + it; showEtfPicker = false },
            onDismiss = { showEtfPicker = false }
        )
    }
    if (showCashPicker) {
        EtfPickerDialog(
            title = "Wybierz aktywo bezpieczne",
            exclude = assets.map { it.ticker },
            onSelect = { cashAsset = it; showCashPicker = false },
            onDismiss = { showCashPicker = false }
        )
    }
}

@Composable
private fun CashAssetSection(
    cashAsset: TickerEntry?,
    onClearCash: () -> Unit,
    onPickFromList: () -> Unit
) {
    Text("AKTYWO BEZPIECZNE (Gotówka)", fontSize = 10.sp, color = TextSecondary, letterSpacing = 1.sp)
    if (cashAsset != null) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                .background(AccentGold.copy(0.1f)).padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${cashAsset.name} (${cashAsset.ticker})", fontSize = 12.sp, color = AccentGold)
            IconButton(onClick = onClearCash, Modifier.size(20.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Usuń gotówkę",
                    modifier = Modifier.size(14.dp), tint = TextSecondary)
            }
        }
    } else {
        OutlinedButton(
            onClick = onPickFromList, modifier = Modifier.fillMaxWidth(),
            border = androidx.compose.foundation.BorderStroke(1.dp, AccentGold.copy(0.5f)),
            shape = RoundedCornerShape(8.dp)
        ) { Text("Wybierz z listy ETF", fontSize = 11.sp, color = AccentGold) }
    }
}

@Composable
private fun RiskyAssetsSection(
    assets: List<TickerEntry>,
    onRemove: (TickerEntry) -> Unit,
    onPickFromList: () -> Unit
) {
    Text("AKTYWA RYZYKOWNE (min. 2)", fontSize = 10.sp, color = TextSecondary, letterSpacing = 1.sp)
    assets.forEach { a ->
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp))
                .background(CardBg2).padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${a.name} (${a.ticker})", fontSize = 11.sp, color = TextPrimary)
            IconButton(onClick = { onRemove(a) }, Modifier.size(20.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Usuń aktywo",
                    modifier = Modifier.size(14.dp), tint = TextSecondary)
            }
        }
    }
    OutlinedButton(
        onClick = onPickFromList, modifier = Modifier.fillMaxWidth(),
        border = androidx.compose.foundation.BorderStroke(1.dp, AccentBlue.copy(0.5f)),
        shape = RoundedCornerShape(8.dp)
    ) { Text("+ Z listy ETF", fontSize = 11.sp, color = AccentBlue) }
}

@Composable
private fun CustomTickerSection(
    name: String, symbol: String,
    onNameChange: (String) -> Unit, onSymbolChange: (String) -> Unit,
    onAddToRisky: () -> Unit, onSetAsCash: () -> Unit
) {
    Text("LUB DODAJ WŁASNY TICKER", fontSize = 10.sp, color = TextSecondary, letterSpacing = 1.sp)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = name, onValueChange = onNameChange,
            label = { Text("Nazwa", fontSize = 11.sp) },
            modifier = Modifier.weight(1f), singleLine = true, colors = gemTextFieldColors()
        )
        OutlinedTextField(
            value = symbol, onValueChange = onSymbolChange,
            label = { Text("Ticker", fontSize = 11.sp) },
            modifier = Modifier.weight(1f), singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            colors = gemTextFieldColors()
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onAddToRisky, modifier = Modifier.weight(1f),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
            shape = RoundedCornerShape(8.dp)
        ) { Text("Do ryzykownych", fontSize = 10.sp, color = TextSecondary) }
        OutlinedButton(
            onClick = onSetAsCash, modifier = Modifier.weight(1f),
            border = androidx.compose.foundation.BorderStroke(1.dp, AccentGold.copy(0.4f)),
            shape = RoundedCornerShape(8.dp)
        ) { Text("Ustaw jako Gotówkę", fontSize = 10.sp, color = AccentGold) }
    }
}

@Composable
private fun CurrentPositionSection(
    assets: List<TickerEntry>,
    cashAsset: TickerEntry?,
    currentAsset: String,
    onSelect: (String) -> Unit
) {
    Text("TWOJA BIEŻĄCA POZYCJA", fontSize = 10.sp, color = TextSecondary, letterSpacing = 1.sp)
    val allOptions = assets + listOfNotNull(cashAsset)
    allOptions.forEach { a ->
        val isCash = a == cashAsset
        val sel = currentAsset == a.name
        val accent = if (isCash) AccentGold else AccentBlue
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                .background(if (sel) accent.copy(0.15f) else CardBg2)
                .border(1.dp, if (sel) accent else CardBorder, RoundedCornerShape(8.dp))
                .clickable { onSelect(a.name) }.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RadioButton(
                selected = sel, onClick = { onSelect(a.name) },
                colors = RadioButtonDefaults.colors(
                    selectedColor = accent, unselectedColor = TextSecondary),
                modifier = Modifier.size(18.dp)
            )
            Text(
                if (isCash) "${a.name} (gotówka)" else a.name,
                fontSize = 12.sp,
                color = if (sel) (if (isCash) AccentGold else TextPrimary) else TextSecondary
            )
        }
    }
}

@Composable
private fun ScoringMethodSection(
    current: ScoringMethod,
    onChange: (ScoringMethod) -> Unit
) {
    Text("METODA SCORINGU", fontSize = 10.sp, color = TextSecondary, letterSpacing = 1.sp)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            ScoringMethod.COMPOSITE to "ACC ważony\n(4×1M + 3×3M + 2×6M + 12M)",
            ScoringMethod.PURE_12M  to "Czysty 12M\n(oryginalny GEM)"
        ).forEach { (method, label) ->
            val sel = current == method
            Box(
                Modifier.weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (sel) AccentBlue.copy(alpha = 0.15f) else CardBg2)
                    .border(1.dp, if (sel) AccentBlue else CardBorder, RoundedCornerShape(8.dp))
                    .clickable { onChange(method) }
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(label, fontSize = 10.sp,
                    color = if (sel) AccentBlue else TextSecondary,
                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}

@Composable
fun EtfPickerDialog(
    title: String,
    exclude: List<String>,
    onSelect: (TickerEntry) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .background(CardBg).border(1.dp, CardBorder, RoundedCornerShape(16.dp))
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(title.uppercase(), fontWeight = FontWeight.Black,
                    fontSize = 14.sp, color = TextPrimary, letterSpacing = 2.sp)
                HorizontalDivider(color = CardBorder)
                Column(Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    POPULAR_ETFS.filter { it.ticker !in exclude }.forEach { etf ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                                .background(CardBg2).clickable { onSelect(etf) }.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(etf.name, fontSize = 12.sp, color = TextPrimary,
                                modifier = Modifier.weight(1f))
                            Text(etf.ticker, fontSize = 11.sp, color = AccentBlue)
                        }
                    }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Zamknij", color = TextSecondary)
                }
            }
        }
    }
}
