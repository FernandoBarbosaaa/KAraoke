package com.karaokepro.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.karaokepro.app.data.local.entity.QueueItemEntity
import com.karaokepro.app.data.local.model.QueueEntryWithSong
import kotlinx.coroutines.flow.Flow

@Dao
interface QueueDao {

    @Transaction
    @Query("SELECT * FROM queue_items ORDER BY position ASC, id ASC")
    fun observeQueue(): Flow<List<QueueEntryWithSong>>

    @Transaction
    @Query("SELECT * FROM queue_items ORDER BY position ASC, id ASC")
    suspend fun getQueueEntries(): List<QueueEntryWithSong>

    @Query("SELECT * FROM queue_items ORDER BY position ASC, id ASC")
    suspend fun getRawQueueItems(): List<QueueItemEntity>

    @Query("SELECT COUNT(*) FROM queue_items")
    fun observeQueueCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM queue_items")
    suspend fun getQueueCount(): Int

    @Query("SELECT COALESCE(MAX(position), -1) FROM queue_items")
    suspend fun getMaxPosition(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQueueItem(item: QueueItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQueueItems(items: List<QueueItemEntity>)

    @Update
    suspend fun updateQueueItems(items: List<QueueItemEntity>)

    @Query("DELETE FROM queue_items WHERE id = :queueItemId")
    suspend fun deleteById(queueItemId: Long)

    @Query("DELETE FROM queue_items")
    suspend fun clearQueue()

    @Transaction
    suspend fun enqueueSong(songId: Long, singerName: String = ""): Long {
        val nextPos = getMaxPosition() + 1
        return insertQueueItem(
            QueueItemEntity(
                songId = songId,
                position = nextPos,
                singerName = singerName.trim(),
                addedAt = System.currentTimeMillis()
            )
        )
    }

    @Transaction
    suspend fun enqueueNext(songId: Long, singerName: String = ""): Long {
        val current = getRawQueueItems().toMutableList()
        val shifted = current.mapIndexed { idx, item -> item.copy(position = idx + 1) }
        if (shifted.isNotEmpty()) {
            updateQueueItems(shifted)
        }
        return insertQueueItem(
            QueueItemEntity(
                songId = songId,
                position = 0,
                singerName = singerName.trim(),
                addedAt = System.currentTimeMillis()
            )
        )
    }

    @Transaction
    suspend fun popFirst(): QueueEntryWithSong? {
        val all = getQueueEntries()
        val first = all.firstOrNull() ?: return null
        deleteById(first.queueItem.id)
        normalizePositions()
        return first
    }

    @Transaction
    suspend fun removeAndNormalize(queueItemId: Long) {
        deleteById(queueItemId)
        normalizePositions()
    }

    @Transaction
    suspend fun moveItem(fromIndex: Int, toIndex: Int) {
        val current = getRawQueueItems().toMutableList()
        if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) {
            return
        }
        val moved = current.removeAt(fromIndex)
        current.add(toIndex, moved)
        val reindexed = current.mapIndexed { idx, item -> item.copy(position = idx) }
        updateQueueItems(reindexed)
    }

    @Transaction
    suspend fun normalizePositions() {
        val current = getRawQueueItems()
        val reindexed = current.mapIndexed { idx, item -> item.copy(position = idx) }
        if (reindexed.isNotEmpty()) {
            updateQueueItems(reindexed)
        }
    }
}
