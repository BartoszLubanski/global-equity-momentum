package com.example.gem.data.repository

import com.example.gem.data.db.dao.AnalysisDao
import com.example.gem.data.db.entity.AnalysisRecordEntity
import com.example.gem.data.model.StrategyData
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class AnalysisRepository(private val dao: AnalysisDao) {

    fun getAllFlow(): Flow<List<AnalysisRecordEntity>> = dao.getAllFlow()

    suspend fun getLatest(): AnalysisRecordEntity? = dao.getLatest()

    suspend fun saveAnalysis(
        presetId: String,
        presetName: String,
        data: StrategyData,
        recommendation: String,
        reason: String
    ) {
        dao.insert(
            AnalysisRecordEntity(
                presetId = presetId,
                presetName = presetName,
                analysisMonth = data.analysisMonth,
                timestampMs = System.currentTimeMillis(),
                recommendation = recommendation,
                reason = reason,
                winnerPln = data.plnResult.winAcc,
                winnerUsd = data.usdResult.winAcc,
                scoresJson = Json.encodeToString(data.plnResult.scores)
            )
        )
    }

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun deleteAll() = dao.deleteAll()
}
