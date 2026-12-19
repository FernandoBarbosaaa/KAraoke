package com.karaokepro.app.data.repository

import androidx.room.withTransaction
import com.karaokepro.app.data.local.KaraokeDatabase
import com.karaokepro.app.data.local.dao.SongDao
import com.karaokepro.app.data.local.entity.CategoryEntity
import com.karaokepro.app.data.local.entity.SongEntity
import com.karaokepro.app.data.local.model.CategoryWithCount
import com.karaokepro.app.data.local.model.SongWithCategories
import com.karaokepro.app.domain.util.TextNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class LibraryRepository(
    private val database: KaraokeDatabase
) {
    private val songDao = database.songDao()
    private val categoryDao = database.categoryDao()

    fun observeTotalSongCount(): Flow<Int> = songDao.observeSongCount()

    fun observeCategoriesWithCount(): Flow<List<CategoryWithCount>> =
        categoryDao.observeCategoriesWithCount()

    fun observeSongByNumber(songNumber: Int): Flow<SongWithCategories?> =
        songDao.observeSongByNumber(songNumber)

    fun observeSearch(
        query: String,
        categoryId: Long? = null,
        mediaType: String? = null,
        sortOrder: SongDao.Companion.SortOrder = SongDao.Companion.SortOrder.NUMBER_ASC,
        limit: Int = 300
    ): Flow<List<SongWithCategories>> {
        val sqlQuery = SongDao.buildSearchQuery(
            rawQuery = query,
            categoryId = categoryId,
            mediaType = mediaType,
            sortOrder = sortOrder,
            limit = limit
        )
        return songDao.searchSongsRawFlow(sqlQuery)
    }

    suspend fun searchSongs(
        query: String,
        categoryId: Long? = null,
        mediaType: String? = null,
        sortOrder: SongDao.Companion.SortOrder = SongDao.Companion.SortOrder.NUMBER_ASC,
        limit: Int = 300,
        offset: Int = 0
    ): List<SongWithCategories> = withContext(Dispatchers.IO) {
        val sqlQuery = SongDao.buildSearchQuery(
            rawQuery = query,
            categoryId = categoryId,
            mediaType = mediaType,
            sortOrder = sortOrder,
            limit = limit,
            offset = offset
        )
        songDao.searchSongsRaw(sqlQuery)
    }

    suspend fun getSongByNumber(songNumber: Int): SongWithCategories? = withContext(Dispatchers.IO) {
        songDao.getSongByNumber(songNumber)
    }

    suspend fun getSongById(songId: Long): SongWithCategories? = withContext(Dispatchers.IO) {
        songDao.getSongById(songId)
    }

    suspend fun getAllSongsWithCategories(): List<SongWithCategories> = withContext(Dispatchers.IO) {
        songDao.getAllSongsWithCategories()
    }

    suspend fun getSongsByCategory(categoryId: Long): List<SongWithCategories> = withContext(Dispatchers.IO) {
        songDao.getSongsByCategory(categoryId)
    }

    suspend fun getAllCategories(): List<CategoryEntity> = withContext(Dispatchers.IO) {
        categoryDao.getAllCategories()
    }

    /**
     * Updates song metadata and categories while strictly preserving its permanent [SongEntity.songNumber].
     */
    suspend fun updateSongDetails(
        songId: Long,
        newTitle: String,
        newArtist: String,
        newAlbum: String,
        newYear: Int?,
        selectedCategoryIds: List<Long>
    ): Boolean = withContext(Dispatchers.IO) {
        val existing = songDao.getSongById(songId)?.song ?: return@withContext false
        val cleanTitle = newTitle.trim().ifBlank { existing.title }
        val cleanArtist = newArtist.trim().ifBlank { existing.artist }
        val cleanAlbum = newAlbum.trim()

        val updated = existing.copy(
            title = cleanTitle,
            artist = cleanArtist,
            album = cleanAlbum,
            year = newYear,
            normalizedTitle = TextNormalizer.normalize(cleanTitle),
            normalizedArtist = TextNormalizer.normalize(cleanArtist),
            normalizedSearch = TextNormalizer.buildSearchBlob(
                songNumber = existing.songNumber,
                title = cleanTitle,
                artist = cleanArtist,
                album = cleanAlbum,
                rawGenre = existing.rawGenre,
                fileName = existing.fileName
            )
        )

        database.withTransaction {
            songDao.updateSong(updated)
            val fallbackUnidentified = categoryDao.getUnidentifiedCategory()?.id
            val finalCategories = selectedCategoryIds.distinct().ifEmpty {
                listOfNotNull(fallbackUnidentified)
            }
            categoryDao.replaceSongCategories(
                songId = songId,
                categoryIds = finalCategories,
                isManual = true,
                confidence = 1.0f
            )
        }
        true
    }

    suspend fun deleteSong(songId: Long) = withContext(Dispatchers.IO) {
        songDao.deleteSongById(songId)
    }

    suspend fun createCategory(name: String, colorHex: String = "#06B6D4"): Result<CategoryEntity> =
        withContext(Dispatchers.IO) {
            val clean = name.trim()
            if (clean.isBlank()) {
                return@withContext Result.failure(IllegalArgumentException("Nome da categoria não pode ser vazio"))
            }
            val norm = TextNormalizer.normalize(clean)
            val existing = categoryDao.getByNormalizedName(norm)
            if (existing != null) {
                return@withContext Result.failure(IllegalStateException("A categoria \"$clean\" já existe"))
            }
            val entity = CategoryEntity(
                name = clean,
                normalizedName = norm,
                colorHex = colorHex,
                isSystem = false,
                isUnidentified = false,
                sortOrder = 50
            )
            val id = categoryDao.insertCategory(entity)
            Result.success(entity.copy(id = id))
        }

    suspend fun deleteCustomCategory(categoryId: Long) = withContext(Dispatchers.IO) {
        database.withTransaction {
            val affectedSongs = songDao.getSongsByCategory(categoryId)
            categoryDao.deleteCategoryById(categoryId)
            val unidentified = categoryDao.getUnidentifiedCategory()
            if (unidentified != null) {
                for (song in affectedSongs) {
                    val remaining = song.categories.filter { it.id != categoryId }
                    if (remaining.isEmpty()) {
                        categoryDao.replaceSongCategories(
                            songId = song.song.id,
                            categoryIds = listOf(unidentified.id),
                            isManual = false,
                            confidence = 0f
                        )
                    }
                }
            }
        }
    }

    suspend fun rebuildSearchIndex(): Int = withContext(Dispatchers.IO) {
        val all = songDao.getAllSongEntities()
        database.withTransaction {
            for (s in all) {
                songDao.updateSong(
                    s.copy(
                        normalizedTitle = TextNormalizer.normalize(s.title),
                        normalizedArtist = TextNormalizer.normalize(s.artist),
                        normalizedSearch = TextNormalizer.buildSearchBlob(
                            songNumber = s.songNumber,
                            title = s.title,
                            artist = s.artist,
                            album = s.album,
                            rawGenre = s.rawGenre,
                            fileName = s.fileName
                        )
                    )
                )
            }
        }
        all.size
    }
}
