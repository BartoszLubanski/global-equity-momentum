package com.example.gem.data.db.converter

import androidx.room.TypeConverter
import com.example.gem.data.model.AssetScore
import com.example.gem.data.model.TickerEntry
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    @TypeConverter
    fun fromAssetScoreList(scores: List<AssetScore>): String = Json.encodeToString(scores)

    @TypeConverter
    fun toAssetScoreList(json: String): List<AssetScore> = Json.decodeFromString(json)

    @TypeConverter
    fun fromTickerEntryList(entries: List<TickerEntry>): String = Json.encodeToString(entries)

    @TypeConverter
    fun toTickerEntryList(json: String): List<TickerEntry> = Json.decodeFromString(json)

    @TypeConverter
    fun fromTickerEntry(entry: TickerEntry): String = Json.encodeToString(entry)

    @TypeConverter
    fun toTickerEntry(json: String): TickerEntry = Json.decodeFromString(json)
}
