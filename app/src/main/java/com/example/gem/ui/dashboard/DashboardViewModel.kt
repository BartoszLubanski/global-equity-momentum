package com.example.gem.ui.dashboard

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gem.data.model.GemPreset
import com.example.gem.data.model.GemResult
import com.example.gem.data.repository.AnalysisRepository
import com.example.gem.domain.computeRecommendation
import com.example.gem.domain.runGemStrategy
import androidx.glance.appwidget.updateAll
import com.example.gem.widget.GemWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DashboardViewModel(
    private val savedState: SavedStateHandle,
    private val analysisRepo: AnalysisRepository,
    private val appContext: Context
) : ViewModel() {

    var appState by mutableStateOf("idle")
        private set
    var usdResult by mutableStateOf<GemResult?>(null)
        private set
    var plnResult by mutableStateOf<GemResult?>(null)
        private set
    var errorMsg by mutableStateOf("")
        private set
    var recommendation by mutableStateOf("")
        private set
    var reason by mutableStateOf("")
        private set
    var analysisMonth by mutableStateOf("")
        private set
    private var lastPresetId: String = ""

    fun resetIfPresetChanged(preset: GemPreset) {
        if (preset.id != lastPresetId) {
            lastPresetId = preset.id
            appState = "idle"; usdResult = null; plnResult = null
            recommendation = ""; reason = ""; analysisMonth = ""
        }
    }

    fun runAnalysis(preset: GemPreset) {
        if (appState == "loading") return
        appState = "loading"; errorMsg = ""
        viewModelScope.launch {
            try {
                val data = withContext(Dispatchers.IO) { runGemStrategy(preset) }
                usdResult = data.usdResult
                plnResult = data.plnResult
                analysisMonth = data.analysisMonth
                val rec = computeRecommendation(data.plnResult, preset)
                recommendation = rec.first; reason = rec.second
                appState = "done"

                withContext(Dispatchers.IO) {
                    analysisRepo.saveAnalysis(
                        presetId = preset.id,
                        presetName = preset.name,
                        data = data,
                        recommendation = rec.first,
                        reason = rec.second
                    )
                }
                GemWidget().updateAll(appContext)
            } catch (e: Exception) {
                errorMsg = e.message ?: "Nieznany błąd"; appState = "error"
            }
        }
    }
}
