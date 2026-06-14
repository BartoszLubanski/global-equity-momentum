package com.example.gem.data.db.dao

import androidx.room.*
import com.example.gem.data.db.entity.AnalysisRecordEntity
import com.example.gem.data.db.entity.UserPresetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AnalysisDao {
    @Query("SELECT * FROM analysis_history ORDER BY timestampMs DESC")
    fun getAllFlow(): Flow<List<AnalysisRecordEntity>>

    @Query("SELECT * FROM analysis_history ORDER BY timestampMs DESC LIMIT 1")
    suspend fun getLatest(): AnalysisRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: AnalysisRecordEntity)

    @Query("DELETE FROM analysis_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM analysis_history")
    suspend fun deleteAll()
}

@Dao
interface PresetDao {
    @Query("SELECT * FROM user_presets ORDER BY sortOrder ASC, name ASC")
    fun getAllFlow(): Flow<List<UserPresetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(preset: UserPresetEntity)

    @Query("DELETE FROM user_presets WHERE id = :id")
    suspend fun deleteById(id: String)
}
