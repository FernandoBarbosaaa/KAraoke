package com.karaokepro.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.karaokepro.app.data.local.dao.CategoryDao
import com.karaokepro.app.data.local.dao.QueueDao
import com.karaokepro.app.data.local.dao.SequenceDao
import com.karaokepro.app.data.local.dao.SettingsDao
import com.karaokepro.app.data.local.dao.SongDao
import com.karaokepro.app.data.local.entity.AppSequenceEntity
import com.karaokepro.app.data.local.entity.AppSettingEntity
import com.karaokepro.app.data.local.entity.CategoryEntity
import com.karaokepro.app.data.local.entity.QueueItemEntity
import com.karaokepro.app.data.local.entity.SongCategoryCrossRef
import com.karaokepro.app.data.local.entity.SongEntity
import com.karaokepro.app.domain.util.TextNormalizer

@Database(
    entities = [
        SongEntity::class,
        CategoryEntity::class,
        SongCategoryCrossRef::class,
        QueueItemEntity::class,
        AppSequenceEntity::class,
        AppSettingEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class KaraokeDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
    abstract fun categoryDao(): CategoryDao
    abstract fun queueDao(): QueueDao
    abstract fun sequenceDao(): SequenceDao
    abstract fun settingsDao(): SettingsDao

    suspend fun ensureSeeded() {
        categoryDao().insertCategories(DefaultCategories.all())
        val maxNum = songDao().getMaxSongNumber() ?: 0
        sequenceDao().ensureAtLeast(maxNum + 1)
    }

    companion object {
        const val DATABASE_NAME = "karaoke_pro.db"

        fun create(context: Context, dbName: String = DATABASE_NAME): KaraokeDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                KaraokeDatabase::class.java,
                dbName
            )
                .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                .fallbackToDestructiveMigration()
                .build()
        }
    }
}

object DefaultCategories {
    private data class Seed(
        val name: String,
        val colorHex: String,
        val sortOrder: Int,
        val isUnidentified: Boolean = false
    )

    private val seeds = listOf(
        Seed("Sertanejo", "#F59E0B", 1),
        Seed("Forró", "#F97316", 2),
        Seed("Piseiro", "#FB923C", 3),
        Seed("Pagode", "#10B981", 4),
        Seed("Samba", "#14B8A6", 5),
        Seed("Gospel", "#38BDF8", 6),
        Seed("Rock", "#EF4444", 7),
        Seed("Pop nacional", "#EC4899", 8),
        Seed("Pop internacional", "#A855F7", 9),
        Seed("Funk", "#EAB308", 10),
        Seed("Axé", "#22C55E", 11),
        Seed("MPB", "#06B6D4", 12),
        Seed("Românticas", "#F43F5E", 13),
        Seed("Anos 80", "#8B5CF6", 14),
        Seed("Anos 90", "#6366F1", 15),
        Seed("Anos 2000", "#3B82F6", 16),
        Seed("Internacionais", "#0EA5E9", 17),
        Seed("Outros", "#64748B", 98),
        Seed(CategoryEntity.UNIDENTIFIED_NAME, "#475569", 99, isUnidentified = true)
    )

    fun all(): List<CategoryEntity> = seeds.map {
        CategoryEntity(
            name = it.name,
            normalizedName = TextNormalizer.normalize(it.name),
            colorHex = it.colorHex,
            isSystem = true,
            isUnidentified = it.isUnidentified,
            sortOrder = it.sortOrder
        )
    }
}
