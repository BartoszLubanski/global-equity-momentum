package com.example.gem.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gem.data.db.entity.AnalysisRecordEntity
import com.example.gem.data.repository.AnalysisRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(private val analysisRepo: AnalysisRepository) : ViewModel() {

    val history: StateFlow<List<AnalysisRecordEntity>> = analysisRepo.getAllFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteRecord(id: Long) {
        viewModelScope.launch { analysisRepo.deleteById(id) }
    }

    fun clearAll() {
        viewModelScope.launch { analysisRepo.deleteAll() }
    }
}
