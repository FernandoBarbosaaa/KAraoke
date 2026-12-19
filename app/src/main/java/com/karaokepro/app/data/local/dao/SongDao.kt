package com.karaokepro.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Transaction
import androidx.room.Update
import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteQuery
import com.karaokepro.app.data.local.entity.CategoryEntity
import com.karaokepro.app.data.local.entity.SongCategoryCrossRef
import com.karaokepro.app.data.local.entity.SongEntity
import com.karaokepro.app.data.local.model.SongWithCategories
import com.karaokepro.app.domain.util.TextNormalizer
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {

    @Transaction
    @Query("SELECT * FROM songs ORDER BY song_number ASC LIMIT :limit OFFSET :offset")
    suspend fun getSongsPaged(limit: Int, offset: Int): List<SongWithCategories>

    @Transaction
    @Query("SELECT * FROM songs ORDER BY song_number ASC")
    suspend fun getAllSongsWithCategories(): List<SongWithCategories>

    @Query("SELECT * FROM songs ORDER BY song_number ASC")
    suspend fun getAllSongEntities(): List<SongEntity>

    @Transaction
    @Query("SELECT * FROM songs ORDER BY song_number ASC LIMIT :limit")
    fun observeSongs(limit: Int = 500): Flow<List<SongWithCategories>>

    @Query("SELECT COUNT(*) FROM songs")
    fun observeSongCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM songs")
    suspend fun getSongCount(): Int

    @Query("SELECT MAX(song_number) FROM songs")
    suspend fun getMaxSongNumber(): Int?

    @Transaction
    @Query("SELECT * FROM songs WHERE id = :songId LIMIT 1")
    suspend fun getSongById(songId: Long): SongWithCategories?

    @Transaction
    @Query("SELECT * FROM songs WHERE song_number = :songNumber LIMIT 1")
    suspend fun getSongByNumber(songNumber: Int): SongWithCategories?

    @Transaction
    @Query("SELECT * FROM songs WHERE song_number = :songNumber LIMIT 1")
    fun observeSongByNumber(songNumber: Int): Flow<SongWithCategories?>

    @Query("SELECT file_uri FROM songs")
    suspend fun getAllFileUris(): List<String>

    @Query("SELECT content_fingerprint FROM songs")
    suspend fun getAllContentFingerprints(): List<String>

    @Query("SELECT EXISTS(SELECT 1 FROM songs WHERE file_uri = :uri)")
    suspend fun existsByUri(uri: String): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM songs WHERE content_fingerprint = :fingerprint)")
    suspend fun existsByFingerprint(fingerprint: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSong(song: SongEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSongs(songs: List<SongEntity>): List<Long>

    @Update
    suspend fun updateSong(song: SongEntity)

    @Delete
    suspend fun deleteSong(song: SongEntity)

    @Query("DELETE FROM songs WHERE id = :songId")
    suspend fun deleteSongById(songId: Long)

    @Query("DELETE FROM songs")
    suspend fun deleteAllSongs()

    @Query("UPDATE songs SET play_count = play_count + 1, last_played_at = :playedAt WHERE id = :songId")
    suspend fun incrementPlayCount(songId: Long, playedAt: Long = System.currentTimeMillis())

    @Transaction
    @RawQuery(observedEntities = [SongEntity::class, CategoryEntity::class, SongCategoryCrossRef::class])
    fun searchSongsRawFlow(query: SupportSQLiteQuery): Flow<List<SongWithCategories>>

    @Transaction
    @RawQuery
    suspend fun searchSongsRaw(query: SupportSQLiteQuery): List<SongWithCategories>

    @Transaction
    @Query(
        """
        SELECT s.* FROM songs s
        INNER JOIN song_categories sc ON sc.song_id = s.id
        WHERE sc.category_id = :categoryId
        ORDER BY s.song_number ASC
        """
    )
    suspend fun getSongsByCategory(categoryId: Long): List<SongWithCategories>

    @Transaction
    @Query(
        """
        SELECT s.* FROM songs s
        INNER JOIN song_categories sc ON sc.song_id = s.id
        INNER JOIN categories c ON c.id = sc.category_id
        WHERE c.is_unidentified = 1
        ORDER BY s.song_number ASC
        """
    )
    suspend fun getUnidentifiedSongs(): List<SongWithCategories>

    companion object {
        enum class SortOrder {
            NUMBER_ASC,
            TITLE_ASC,
            ARTIST_ASC,
            RECENT_DESC,
            MOST_PLAYED_DESC
        }

        /**
         * Builds a parameterized, accent-insensitive multi-token SQL query that works cleanly
         * across 10,000+ songs with optional category & media type filters.
         */
        fun buildSearchQuery(
            rawQuery: String,
            categoryId: Long? = null,
            mediaType: String? = null,
            sortOrder: SortOrder = SortOrder.NUMBER_ASC,
            limit: Int = 300,
            offset: Int = 0
        ): SupportSQLiteQuery {
            val sql = StringBuilder("SELECT DISTINCT s.* FROM songs s ")
            val args = mutableListOf<Any>()
            val whereClauses = mutableListOf<String>()

            if (categoryId != null) {
                sql.append("INNER JOIN song_categories sc_filter ON sc_filter.song_id = s.id ")
                whereClauses.add("sc_filter.category_id = ?")
                args.add(categoryId)
            }

            if (!mediaType.isNullOrBlank()) {
                whereClauses.add("s.media_type = ?")
                args.add(mediaType)
            }

            val trimmed = rawQuery.trim()
            if (trimmed.isNotEmpty()) {
                val numericCandidate = trimmed.toIntOrNull()
                if (numericCandidate != null && trimmed.all { it.isDigit() }) {
                    // Numeric search matches exact song number, prefix of padded number, OR text containing digits (e.g. "80", "90")
                    whereClauses.add(
                        "(s.song_number = ? OR s.normalized_search LIKE ?)"
                    )
                    args.add(numericCandidate)
                    args.add("%${trimmed.lowercase()}%")
                } else {
                    val normalized = TextNormalizer.normalize(trimmed)
                    val tokens = normalized.split(" ").filter { it.isNotBlank() }
                    if (tokens.isNotEmpty()) {
                        for (token in tokens) {
                            whereClauses.add(
                                """(s.normalized_search LIKE ? OR EXISTS (
                                    SELECT 1 FROM song_categories sc_q
                                    INNER JOIN categories c_q ON c_q.id = sc_q.category_id
                                    WHERE sc_q.song_id = s.id AND c_q.normalized_name LIKE ?
                                ))"""
                            )
                            val likeArg = "%$token%"
                            args.add(likeArg)
                            args.add(likeArg)
                        }
                    }
                }
            }

            if (whereClauses.isNotEmpty()) {
                sql.append("WHERE ")
                sql.append(whereClauses.joinToString(" AND "))
                sql.append(" ")
            }

            val numericPriority = trimmed.toIntOrNull()?.takeIf { trimmed.all { ch -> ch.isDigit() } }
            if (numericPriority != null) {
                sql.append("ORDER BY CASE WHEN s.song_number = ? THEN 0 ELSE 1 END, s.song_number ASC ")
                args.add(numericPriority)
            } else {
                val orderClause = when (sortOrder) {
                    SortOrder.NUMBER_ASC -> "s.song_number ASC"
                    SortOrder.TITLE_ASC -> "s.normalized_title ASC, s.song_number ASC"
                    SortOrder.ARTIST_ASC -> "s.normalized_artist ASC, s.normalized_title ASC"
                    SortOrder.RECENT_DESC -> "s.added_at DESC, s.song_number DESC"
                    SortOrder.MOST_PLAYED_DESC -> "s.play_count DESC, s.song_number ASC"
                }
                sql.append("ORDER BY $orderClause ")
            }

            sql.append("LIMIT ? OFFSET ?")
            args.add(limit)
            args.add(offset)

            return SimpleSQLiteQuery(sql.toString(), args.toTypedArray())
        }
    }
}
