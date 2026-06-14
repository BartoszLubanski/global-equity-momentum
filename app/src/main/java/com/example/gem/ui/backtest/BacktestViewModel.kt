package com.example.gem.ui.backtest

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gem.data.model.BacktestStats
import com.example.gem.data.model.GemPreset
import com.example.gem.domain.runBacktest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BacktestViewModel(private val savedState: SavedStateHandle) : ViewModel() {
    var isRunning by mutableStateOf(false)
        private set
    var errorMsg by mutableStateOf("")
        private set
    var result by mutableStateOf<BacktestStats?>(null)
        private set

    fun runBacktestJob(
        preset: GemPreset,
        yearsBack: Int,
        currency: String,
        benchmarkNames: List<String>,
        dcaMonthly: Double,
        onDone: (BacktestStats) -> Unit
    ) {
        if (isRunning) return
        isRunning = true; errorMsg = ""
        viewModelScope.launch {
            try {
                val stats = withContext(Dispatchers.IO) {
                    runBacktest(preset, yearsBack, currency, benchmarkNames, dcaMonthly)
                }
                result = stats
                onDone(stats)
            } catch (e: Exception) {
                errorMsg = e.message ?: "Błąd backtestu"
            } finally {
                isRunning = false
            }
        }
    }
}
