package com.karaokepro.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "songs",
    indices = [
        Index(value = ["song_number"], unique = true),
        Index(value = ["file_uri"], unique = true),
        Index(value = ["content_fingerprint"]),
        Index(value = ["normalized_title"]),
        Index(value = ["normalized_artist"]),
        Index(value = ["normalized_search"]),
        Index(value = ["media_type"])
    ]
)
data class SongEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    @ColumnInfo(name = "song_number")
    val songNumber: Int,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "artist")
    val artist: String,

    @ColumnInfo(name = "album")
    val album: String = "",

    @ColumnInfo(name = "duration_ms")
    val durationMs: Long = 0L,

    @ColumnInfo(name = "file_uri")
    val fileUri: String,

    @ColumnInfo(name = "file_path")
    val filePath: String = "",

    @ColumnInfo(name = "file_name")
    val fileName: String,

    @ColumnInfo(name = "file_size")
    val fileSize: Long = 0L,

    @ColumnInfo(name = "file_extension")
    val fileExtension: String = "",

    @ColumnInfo(name = "media_type")
    val mediaType: String = MEDIA_TYPE_AUDIO,

    @ColumnInfo(name = "mime_type")
    val mimeType: String = "",

    @ColumnInfo(name = "video_width")
    val videoWidth: Int = 0,

    @ColumnInfo(name = "video_height")
    val videoHeight: Int = 0,

    @ColumnInfo(name = "year")
    val year: Int? = null,

    @ColumnInfo(name = "raw_genre")
    val rawGenre: String = "",

    @ColumnInfo(name = "lyrics_uri")
    val lyricsUri: String? = null,

    @ColumnInfo(name = "content_fingerprint")
    val contentFingerprint: String,

    @ColumnInfo(name = "normalized_title")
    val normalizedTitle: String,

    @ColumnInfo(name = "normalized_artist")
    val normalizedArtist: String,

    @ColumnInfo(name = "normalized_search")
    val normalizedSearch: String,

    @ColumnInfo(name = "added_at")
    val addedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "play_count")
    val playCount: Int = 0,

    @ColumnInfo(name = "last_played_at")
    val lastPlayedAt: Long? = null
) {
    val isVideo: Boolean
        get() = mediaType == MEDIA_TYPE_VIDEO

    companion object {
        const val MEDIA_TYPE_AUDIO = "AUDIO"
        const val MEDIA_TYPE_VIDEO = "VIDEO"
    }
}
