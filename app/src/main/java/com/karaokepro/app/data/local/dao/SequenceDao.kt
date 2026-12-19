package com.karaokepro.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.karaokepro.app.data.local.entity.AppSequenceEntity
import com.karaokepro.app.data.local.entity.AppSettingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SequenceDao {

    @Query("SELECT * FROM app_sequences WHERE seq_key = :key LIMIT 1")
    suspend fun getSequence(key: String = AppSequenceEntity.KEY_SONG_NUMBER): AppSequenceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSequence(entity: AppSequenceEntity)

    /**
     * Atomically allocates [count] strictly sequential, never-reused permanent song numbers.
     * Guarantees no collisions with existing songs even after restores or deletions.
     */
    @Transaction
    suspend fun allocateSongNumbers(count: Int, currentMaxSongNumber: Int): IntRange {
        require(count > 0) { "Count must be positive" }
        val existing = getSequence(AppSequenceEntity.KEY_SONG_NUMBER)
        val safeStart = maxOf(existing?.nextValue ?: 1, currentMaxSongNumber + 1)
        val nextAfter = safeStart + count
        upsertSequence(AppSequenceEntity(AppSequenceEntity.KEY_SONG_NUMBER, nextAfter))
        return safeStart until nextAfter
    }

    @Transaction
    suspend fun ensureAtLeast(minNextValue: Int) {
        val existing = getSequence(AppSequenceEntity.KEY_SONG_NUMBER)
        val target = maxOf(existing?.nextValue ?: 1, minNextValue)
        upsertSequence(AppSequenceEntity(AppSequenceEntity.KEY_SONG_NUMBER, target))
    }
}

@Dao
interface SettingsDao {

    @Query("SELECT * FROM app_settings")
    suspend fun getAllSettings(): List<AppSettingEntity>

    @Query("SELECT * FROM app_settings")
    fun observeAllSettings(): Flow<List<AppSettingEntity>>

    @Query("SELECT setting_value FROM app_settings WHERE setting_key = :key LIMIT 1")
    suspend fun getSetting(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putSetting(setting: AppSettingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putSettings(settings: List<AppSettingEntity>)

    @Query("DELETE FROM app_settings")
    suspend fun clearAll()
}
