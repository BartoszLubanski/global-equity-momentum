package com.example.gem.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.gem.data.db.GemDatabase
import com.example.gem.data.repository.AnalysisRepository
import com.example.gem.data.repository.PresetRepository
import com.example.gem.ui.backtest.BacktestViewModel
import com.example.gem.ui.dashboard.DashboardViewModel
import com.example.gem.ui.history.HistoryViewModel
import com.example.gem.ui.presets.PresetsViewModel

class AppContainer(val appContext: Context) {
    private val database = GemDatabase.getInstance(appContext)
    val analysisRepo = AnalysisRepository(database.analysisDao())
    val presetRepo = PresetRepository(database.presetDao())

    val viewModelFactory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            val savedState = extras.createSavedStateHandle()
            return when {
                modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                    DashboardViewModel(savedState, analysisRepo, appContext) as T
                modelClass.isAssignableFrom(PresetsViewModel::class.java) ->
                    PresetsViewModel(presetRepo) as T
                modelClass.isAssignableFrom(BacktestViewModel::class.java) ->
                    BacktestViewModel(savedState) as T
                modelClass.isAssignableFrom(HistoryViewModel::class.java) ->
                    HistoryViewModel(analysisRepo) as T
                else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
            }
        }
    }
}
