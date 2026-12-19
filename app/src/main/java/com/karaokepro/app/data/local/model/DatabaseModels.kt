package com.karaokepro.app.data.local.model

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.karaokepro.app.data.local.entity.CategoryEntity
import com.karaokepro.app.data.local.entity.QueueItemEntity
import com.karaokepro.app.data.local.entity.SongCategoryCrossRef
import com.karaokepro.app.data.local.entity.SongEntity
import com.karaokepro.app.domain.util.TextNormalizer

data class SongWithCategories(
    @Embedded
    val song: SongEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = SongCategoryCrossRef::class,
            parentColumn = "song_id",
            entityColumn = "category_id"
        )
    )
    val categories: List<CategoryEntity> = emptyList()
) {
    val formattedNumber: String
        get() = TextNormalizer.formatSongNumber(song.songNumber)

    val primaryCategoryName: String
        get() = categories.firstOrNull()?.name ?: CategoryEntity.UNIDENTIFIED_NAME

    val categoriesDisplay: String
        get() = if (categories.isEmpty()) {
            CategoryEntity.UNIDENTIFIED_NAME
        } else {
            categories.joinToString(", ") { it.name }
        }
}

data class CategoryWithCount(
    @Embedded
    val category: CategoryEntity,

    @ColumnInfo(name = "song_count")
    val songCount: Int
)

data class QueueEntryWithSong(
    @Embedded
    val queueItem: QueueItemEntity,

    @Relation(
        entity = SongEntity::class,
        parentColumn = "song_id",
        entityColumn = "id"
    )
    val songWithCategories: SongWithCategories
)
