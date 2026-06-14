package com.example.gem.data.repository

import com.example.gem.data.db.dao.PresetDao
import com.example.gem.data.db.entity.UserPresetEntity
import com.example.gem.data.model.GemPreset
import com.example.gem.data.model.TickerEntry
import com.example.gem.util.BUILTIN_PRESETS
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class PresetRepository(private val dao: PresetDao) {

    val allPresetsFlow: Flow<List<GemPreset>> = dao.getAllFlow().map { entities ->
        BUILTIN_PRESETS + entities.map { it.toGemPreset() }
    }

    suspend fun save(preset: GemPreset) {
        dao.upsert(preset.toEntity())
    }

    suspend fun delete(presetId: String) {
        dao.deleteById(presetId)
    }

    private fun UserPresetEntity.toGemPreset() = GemPreset(
        id = id,
        name = name,
        assets = Json.decodeFromString<List<TickerEntry>>(assetsJson),
        cashAsset = Json.decodeFromString<TickerEntry>(cashAssetJson),
        currentAsset = currentAsset,
        bufferPct = bufferPct,
        isBuiltIn = false
    )

    private fun GemPreset.toEntity() = UserPresetEntity(
        id = id,
        name = name,
        assetsJson = Json.encodeToString(assets),
        cashAssetJson = Json.encodeToString(cashAsset),
        currentAsset = currentAsset,
        bufferPct = bufferPct
    )
}
