package com.karaokepro.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_sequences")
data class AppSequenceEntity(
    @PrimaryKey
    @ColumnInfo(name = "seq_key")
    val seqKey: String,

    @ColumnInfo(name = "next_value")
    val nextValue: Int
) {
    companion object {
        const val KEY_SONG_NUMBER = "song_number"
    }
}

@Entity(tableName = "app_settings")
data class AppSettingEntity(
    @PrimaryKey
    @ColumnInfo(name = "setting_key")
    val settingKey: String,

    @ColumnInfo(name = "setting_value")
    val settingValue: String
)
