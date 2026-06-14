package com.example.gem.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gem.data.model.AssetScore
import com.example.gem.ui.theme.*
import com.example.gem.util.toPct
import com.example.gem.util.toShortName

@Composable
fun GemCard(
    modifier: Modifier = Modifier,
    borderColor: Color = CardBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardBg)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Column(content = content)
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(text, fontSize = 9.sp, color = TextSecondary,
        letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
}

@Composable
fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(color))
        Text(label, fontSize = 10.sp, color = TextSecondary)
    }
}

@Composable
fun MetricChip(label: String, value: Double, highlight: Boolean, invertColors: Boolean = false) {
    val color = when {
        highlight    -> AccentBlue
        invertColors -> if (value >= 0) TextSecondary else AccentRed
        else         -> if (value >= 0) AccentGreen else AccentRed
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clip(RoundedCornerShape(8.dp))
            .background(color.copy(if (highlight) 0.15f else 0.08f))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(label, fontSize = 9.sp, color = TextMuted, letterSpacing = 1.sp)
        Spacer(Modifier.height(2.dp))
        Text(value.toPct(), fontSize = 12.sp,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
            color = color)
    }
}

@Composable
fun DetailMetric(label: String, value: Double) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 10.sp, color = TextMuted, letterSpacing = 1.sp)
        Text(value.toPct(), fontSize = 12.sp,
            color = if (value >= 0) AccentGreen else AccentRed,
            fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun gemTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor   = AccentBlue,
    unfocusedBorderColor = CardBorder,
    focusedLabelColor    = AccentBlue,
    unfocusedLabelColor  = TextSecondary,
    cursorColor          = AccentBlue,
    focusedTextColor     = TextPrimary,
    unfocusedTextColor   = TextPrimary
)

@Composable
fun AssetScoreCard(score: AssetScore, isWinner: Boolean) {
    var expanded by remember { mutableStateOf(false) }
    GemCard(borderColor = if (isWinner) AccentBlue else CardBorder) {
        Column {
            Row(Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)) {
                    if (isWinner)
                        Box(Modifier.size(6.dp).clip(RoundedCornerShape(3.dp)).background(AccentBlue))
                    Text(score.name.toShortName(),
                        fontWeight = if (isWinner) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp,
                        color = if (isWinner) TextPrimary else TextSecondary)
                }
                IconButton(onClick = { expanded = !expanded }, Modifier.size(24.dp)) {
                    Icon(
                        if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (expanded) "Zwiń" else "Rozwiń",
                        modifier = Modifier.size(18.dp), tint = TextMuted
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MetricChip("1M",  score.m1,  false)
                MetricChip("12M", score.m12, false)
                MetricChip("ACC", score.acc, isWinner)
                MetricChip("DD",  score.dd,  false, invertColors = true)
            }
            AnimatedVisibility(visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit  = fadeOut() + shrinkVertically()) {
                Column {
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = CardBorder)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        DetailMetric("3M",   score.m3)
                        DetailMetric("6M",   score.m6)
                        DetailMetric("12-1M", score.m12_1)
                    }
                }
            }
        }
    }
}

@Composable
fun MultiStatRow(label: String, gemVal: String, benchVals: List<String>) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 10.sp, color = TextSecondary, modifier = Modifier.weight(1.5f))
        Text(gemVal, fontSize = 11.sp, color = AccentBlue, fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
        benchVals.forEachIndexed { i, v ->
            Text(v, fontSize = 10.sp,
                color = BENCHMARK_COLORS[i % BENCHMARK_COLORS.size].copy(alpha = 0.8f),
                modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
        }
    }
}
