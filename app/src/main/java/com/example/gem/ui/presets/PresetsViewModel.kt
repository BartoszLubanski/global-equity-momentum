package com.example.gem.ui.presets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gem.data.model.GemPreset
import com.example.gem.data.repository.PresetRepository
import com.example.gem.util.BUILTIN_PRESETS
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PresetsViewModel(private val presetRepo: PresetRepository) : ViewModel() {

    val allPresets: StateFlow<List<GemPreset>> = presetRepo.allPresetsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BUILTIN_PRESETS)

    fun addPreset(preset: GemPreset) {
        viewModelScope.launch { presetRepo.save(preset) }
    }

    fun deletePreset(presetId: String) {
        viewModelScope.launch { presetRepo.delete(presetId) }
    }
}
