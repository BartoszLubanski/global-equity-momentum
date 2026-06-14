package com.example.gem.ui.history

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gem.data.db.entity.AnalysisRecordEntity
import com.example.gem.data.model.AssetScore
import com.example.gem.ui.components.GemCard
import com.example.gem.ui.components.MetricChip
import com.example.gem.ui.components.SectionLabel
import com.example.gem.ui.theme.*
import com.example.gem.util.toShortName
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(vm: HistoryViewModel) {
    val history by vm.history.collectAsState()
    var showClearDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = DarkBg
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("HISTORIA", fontSize = 22.sp, fontWeight = FontWeight.Black,
                            color = TextPrimary, letterSpacing = 3.sp)
                        Text("Zapisane analizy GEM", fontSize = 12.sp, color = TextSecondary)
                    }
                    if (history.isNotEmpty()) {
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Wyczyść historię",
                                tint = AccentRed.copy(0.7f))
                        }
                    }
                }
            }

            if (history.isEmpty()) {
                item {
                    Box(
                        Modifier.fillMaxWidth().padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Brak historii analiz", fontSize = 14.sp, color = TextSecondary)
                            Text("Uruchom analizę na ekranie głównym",
                                fontSize = 12.sp, color = TextMuted)
                        }
                    }
                }
            } else {
                items(history, key = { it.id }) { record ->
                    HistoryRecordCard(
                        record = record,
                        onDelete = {
                            vm.deleteRecord(record.id)
                        }
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Wyczyść historię", color = TextPrimary) },
            text = { Text("Usunąć wszystkie ${history.size} zapisanych analiz?",
                color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { vm.clearAll(); showClearDialog = false }) {
                    Text("Usuń wszystko", color = AccentRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Anuluj", color = TextSecondary)
                }
            },
            containerColor = CardBg,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun HistoryRecordCard(
    record: AnalysisRecordEntity,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val isHold = record.recommendation.contains("HOLD") ||
            record.recommendation.contains("TRZYMAJ") ||
            record.recommendation.contains("BRAK")
    val accent = if (isHold) AccentGold else AccentGreen

    val dateStr = remember(record.timestampMs) {
        SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("pl", "PL"))
            .format(Date(record.timestampMs))
    }

    GemCard(borderColor = accent.copy(0.4f)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.fillMaxWidth().clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(record.presetName, fontSize = 13.sp,
                        fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(dateStr, fontSize = 10.sp, color = TextMuted)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Usuń",
                            modifier = Modifier.size(16.dp), tint = AccentRed.copy(0.5f))
                    }
                    Icon(
                        if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp), tint = TextMuted
                    )
                }
            }

            HorizontalDivider(color = CardBorder)

            Text(record.recommendation, fontSize = 14.sp,
                fontWeight = FontWeight.Black, color = accent,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(record.reason, fontSize = 11.sp, color = TextSecondary)

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier.clip(RoundedCornerShape(6.dp))
                        .background(AccentBlue.copy(0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("PLN: ${record.winnerPln.toShortName()}", fontSize = 10.sp,
                        color = AccentBlue, fontWeight = FontWeight.Medium)
                }
                Box(
                    Modifier.clip(RoundedCornerShape(6.dp))
                        .background(TextMuted.copy(0.3f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("USD: ${record.winnerUsd.toShortName()}", fontSize = 10.sp,
                        color = TextSecondary)
                }
                Spacer(Modifier.weight(1f))
                Text(record.analysisMonth, fontSize = 9.sp, color = TextMuted)
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HorizontalDivider(color = CardBorder)
                    SectionLabel("WYNIKI PLN (ACC)")
                    val scores = runCatching {
                        Json.decodeFromString<List<AssetScore>>(record.scoresJson)
                    }.getOrDefault(emptyList())

                    scores.sortedByDescending { it.acc }.forEach { score ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(score.name.toShortName(), fontSize = 11.sp,
                                color = TextSecondary, modifier = Modifier.weight(1f))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MetricChip("ACC", score.acc, score.name == record.winnerPln)
                                MetricChip("12M", score.m12, false)
                            }
                        }
                    }
                }
            }
        }
    }
}
