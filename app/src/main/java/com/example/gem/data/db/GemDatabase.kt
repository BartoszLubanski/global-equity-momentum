package com.example.gem.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.gem.data.db.converter.Converters
import com.example.gem.data.db.dao.AnalysisDao
import com.example.gem.data.db.dao.PresetDao
import com.example.gem.data.db.entity.AnalysisRecordEntity
import com.example.gem.data.db.entity.UserPresetEntity

@Database(
    entities = [AnalysisRecordEntity::class, UserPresetEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class GemDatabase : RoomDatabase() {
    abstract fun analysisDao(): AnalysisDao
    abstract fun presetDao(): PresetDao

    companion object {
        @Volatile private var INSTANCE: GemDatabase? = null

        fun getInstance(context: Context): GemDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GemDatabase::class.java,
                    "gem_database"
                ).build().also { INSTANCE = it }
            }
    }
}
