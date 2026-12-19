package com.karaokepro.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.karaokepro.app.data.local.entity.CategoryEntity
import com.karaokepro.app.data.local.entity.SongCategoryCrossRef
import com.karaokepro.app.data.local.model.CategoryWithCount
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Query(
        """
        SELECT c.*, COUNT(sc.song_id) AS song_count
        FROM categories c
        LEFT JOIN song_categories sc ON sc.category_id = c.id
        GROUP BY c.id
        ORDER BY c.is_unidentified ASC, c.sort_order ASC, c.name ASC
        """
    )
    fun observeCategoriesWithCount(): Flow<List<CategoryWithCount>>

    @Query(
        """
        SELECT c.*, COUNT(sc.song_id) AS song_count
        FROM categories c
        LEFT JOIN song_categories sc ON sc.category_id = c.id
        GROUP BY c.id
        ORDER BY c.is_unidentified ASC, c.sort_order ASC, c.name ASC
        """
    )
    suspend fun getCategoriesWithCount(): List<CategoryWithCount>

    @Query("SELECT * FROM categories ORDER BY is_unidentified ASC, sort_order ASC, name ASC")
    suspend fun getAllCategories(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE normalized_name = :normalizedName LIMIT 1")
    suspend fun getByNormalizedName(normalizedName: String): CategoryEntity?

    @Query("SELECT * FROM categories WHERE is_unidentified = 1 LIMIT 1")
    suspend fun getUnidentifiedCategory(): CategoryEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategories(categories: List<CategoryEntity>): List<Long>

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :categoryId AND is_unidentified = 0")
    suspend fun deleteCategoryById(categoryId: Long)

    @Query("DELETE FROM categories")
    suspend fun deleteAllCategories()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrossRefs(refs: List<SongCategoryCrossRef>)

    @Query("SELECT * FROM song_categories")
    suspend fun getAllCrossRefs(): List<SongCategoryCrossRef>

    @Query("DELETE FROM song_categories WHERE song_id = :songId")
    suspend fun clearCategoriesForSong(songId: Long)

    @Query("DELETE FROM song_categories WHERE song_id IN (:songIds)")
    suspend fun clearCategoriesForSongs(songIds: List<Long>)

    @Transaction
    suspend fun replaceSongCategories(
        songId: Long,
        categoryIds: List<Long>,
        isManual: Boolean = true,
        confidence: Float = 1.0f
    ) {
        clearCategoriesForSong(songId)
        val distinctIds = categoryIds.distinct()
        if (distinctIds.isNotEmpty()) {
            insertCrossRefs(
                distinctIds.map { catId ->
                    SongCategoryCrossRef(
                        songId = songId,
                        categoryId = catId,
                        isManual = isManual,
                        confidence = confidence
                    )
                }
            )
        }
    }
}
