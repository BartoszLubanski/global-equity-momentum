package com.example.gem.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "analysis_history")
data class AnalysisRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val presetId: String,
    val presetName: String,
    val analysisMonth: String,
    val timestampMs: Long,
    val recommendation: String,
    val reason: String,
    val winnerPln: String,
    val winnerUsd: String,
    val scoresJson: String
)

@Entity(tableName = "user_presets")
data class UserPresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val assetsJson: String,
    val cashAssetJson: String,
    val currentAsset: String,
    val bufferPct: Double,
    val sortOrder: Int = 0
)
