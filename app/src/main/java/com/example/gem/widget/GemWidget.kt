package com.example.gem.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.unit.ColorProvider
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.*
import com.example.gem.MainActivity
import com.example.gem.data.db.GemDatabase
import com.example.gem.data.db.entity.AnalysisRecordEntity

class GemWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = GemDatabase.getInstance(context)
        val latest = db.analysisDao().getLatest()

        provideContent {
            GemWidgetContent(latest)
        }
    }

    @Composable
    private fun GemWidgetContent(record: AnalysisRecordEntity?) {
        val isHold = record == null ||
                record.recommendation.contains("HOLD") ||
                record.recommendation.contains("TRZYMAJ") ||
                record.recommendation.contains("BRAK")
        val accentColor = if (isHold) Color(0xFFF59E0B) else Color(0xFF10B981)

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color(0xFF0F1623))
                .padding(12.dp)
                .clickable(actionStartActivity<MainActivity>()),
            contentAlignment = Alignment.TopStart
        ) {
            Column(modifier = GlanceModifier.fillMaxSize()) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "GEM",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFF3B82F6)),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(GlanceModifier.defaultWeight())
                    Text(
                        if (isHold) "HOLD" else "DZIAŁAJ",
                        style = TextStyle(
                            color = ColorProvider(accentColor),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(GlanceModifier.height(6.dp))
                if (record != null) {
                    Text(
                        record.recommendation,
                        style = TextStyle(
                            color = ColorProvider(accentColor),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 2
                    )
                    Spacer(GlanceModifier.height(4.dp))
                    Text(
                        record.analysisMonth,
                        style = TextStyle(
                            color = ColorProvider(Color(0xFF64748B)),
                            fontSize = 10.sp
                        )
                    )
                    Spacer(GlanceModifier.height(2.dp))
                    Text(
                        record.presetName,
                        style = TextStyle(
                            color = ColorProvider(Color(0xFF2D3F55)),
                            fontSize = 9.sp
                        )
                    )
                } else {
                    Text(
                        "Brak analizy",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFF64748B)),
                            fontSize = 11.sp
                        )
                    )
                    Spacer(GlanceModifier.height(4.dp))
                    Text(
                        "Dotknij aby uruchomić",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFF3B82F6)),
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}

class GemWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = GemWidget()
}
