package com.karaokepro.app.domain.importer

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import com.karaokepro.app.data.local.entity.SongEntity
import java.util.Locale

data class ParsedMediaMetadata(
    val title: String,
    val artist: String,
    val album: String = "",
    val rawGenre: String = "",
    val durationMs: Long = 0L,
    val year: Int? = null,
    val videoWidth: Int = 0,
    val videoHeight: Int = 0,
    val bitrateBps: Int = 0,
    val mediaType: String = SongEntity.MEDIA_TYPE_AUDIO,
    val mimeType: String = "",
    val extension: String = ""
)

object MediaFileParser {

    val SUPPORTED_AUDIO_EXTENSIONS = setOf(
        "mp3", "wav", "flac", "m4a", "aac", "ogg", "opus", "wma", "mid", "midi", "kar"
    )

    val SUPPORTED_VIDEO_EXTENSIONS = setOf(
        "mp4", "mkv", "avi", "webm", "mov", "3gp", "m4v", "ts", "wmv", "mpg", "mpeg", "flv", "vob"
    )

    val ALL_SUPPORTED_EXTENSIONS: Set<String> = SUPPORTED_AUDIO_EXTENSIONS + SUPPORTED_VIDEO_EXTENSIONS

    private val LEADING_NUMBER_REGEX = Regex("^\\s*\\d{1,6}\\s*[-._)]\\s*")
    private val KARAOKE_NOISE_REGEX = Regex(
        "\\s*[\\(\\[\\{]?(karaoke|karaokê|playback|instrumental|videoke|videokê|hd|full\\s*hd|1080p|720p|4k|oficial|official\\s*video|lyrics|letra)[\\)\\]\\}]?",
        RegexOption.IGNORE_CASE
    )
    private val MULTI_SPACE_REGEX = Regex("\\s+")
    private val YEAR_REGEX = Regex("\\b(19[5-9]\\d|20[0-2]\\d)\\b")

    fun extractExtension(fileName: String): String {
        val dot = fileName.lastIndexOf('.')
        if (dot <= 0 || dot == fileName.length - 1) return ""
        return fileName.substring(dot + 1).lowercase(Locale.ROOT)
    }

    fun isSupportedMediaFile(fileName: String, mimeType: String? = null): Boolean {
        val ext = extractExtension(fileName)
        if (ext in ALL_SUPPORTED_EXTENSIONS) return true
        if (!mimeType.isNullOrBlank()) {
            val lower = mimeType.lowercase(Locale.ROOT)
            if (lower.startsWith("audio/") || lower.startsWith("video/")) return true
        }
        return false
    }

    fun detectMediaType(fileName: String, mimeType: String? = null): String {
        val ext = extractExtension(fileName)
        if (ext in SUPPORTED_VIDEO_EXTENSIONS) return SongEntity.MEDIA_TYPE_VIDEO
        if (ext in SUPPORTED_AUDIO_EXTENSIONS) return SongEntity.MEDIA_TYPE_AUDIO
        if (!mimeType.isNullOrBlank() && mimeType.lowercase(Locale.ROOT).startsWith("video/")) {
            return SongEntity.MEDIA_TYPE_VIDEO
        }
        return SongEntity.MEDIA_TYPE_AUDIO
    }

    fun inferMimeType(extension: String, mediaType: String): String {
        return when (extension.lowercase(Locale.ROOT)) {
            "mp3" -> "audio/mpeg"
            "wav" -> "audio/wav"
            "flac" -> "audio/flac"
            "m4a", "aac" -> "audio/mp4"
            "ogg", "opus" -> "audio/ogg"
            "mp4", "m4v" -> "video/mp4"
            "mkv" -> "video/x-matroska"
            "avi" -> "video/x-msvideo"
            "webm" -> "video/webm"
            "mov" -> "video/quicktime"
            "3gp" -> "video/3gpp"
            "wmv" -> "video/x-ms-wmv"
            "mpg", "mpeg" -> "video/mpeg"
            else -> if (mediaType == SongEntity.MEDIA_TYPE_VIDEO) "video/*" else "audio/*"
        }
    }

    /**
     * Parses song title and artist from common karaoke filename formats:
     * - "001 - Evidências - Chitãozinho & Xororó.mp4" -> title="Evidências", artist="Chitãozinho & Xororó"
     * - "Bruno & Marrone - Boate Azul (Karaokê).mp3" -> title="Boate Azul", artist="Bruno & Marrone" (or heuristically clean)
     * - "Evidências_Chitãozinho.mp4"
     */
    fun parseFromFilename(fileName: String): Pair<String, String> {
        val dot = fileName.lastIndexOf('.')
        val base = if (dot > 0) fileName.substring(0, dot) else fileName
        val hadLeadingNumber = LEADING_NUMBER_REGEX.containsMatchIn(base)
        val withoutNumber = LEADING_NUMBER_REGEX.replaceFirst(base, "")
        val cleaned = KARAOKE_NOISE_REGEX.replace(withoutNumber, " ")
            .replace('_', ' ')
            .replace(MULTI_SPACE_REGEX, " ")
            .trim()

        val parts = cleaned.split(" - ").map { it.trim() }.filter { it.isNotEmpty() }
        return when {
            parts.size >= 2 -> {
                // When filename started with a catalog number like "001 - Evidências - Chitãozinho & Xororó",
                // first segment is usually the Title and second is the Artist.
                if (hadLeadingNumber) {
                    parts[0] to parts[1]
                } else {
                    // Standard "Artist - Title" convention
                    parts[1] to parts[0]
                }
            }
            else -> {
                val finalTitle = cleaned.ifBlank { base.ifBlank { "Sem título" } }
                finalTitle to "Artista desconhecido"
            }
        }
    }

    /**
     * Extracts metadata safely from a content/file Uri using Android's MediaMetadataRetriever,
     * falling back gracefully to filename parsing when tags are absent or unreadable.
     */
    fun extractMetadata(
        context: Context,
        uri: Uri,
        fileName: String,
        mimeTypeHint: String? = null
    ): ParsedMediaMetadata {
        val ext = extractExtension(fileName)
        val defaultMediaType = detectMediaType(fileName, mimeTypeHint)
        val (fallbackTitle, fallbackArtist) = parseFromFilename(fileName)

        var title = ""
        var artist = ""
        var album = ""
        var genre = ""
        var durationMs = 0L
        var year: Int? = null
        var width = 0
        var height = 0
        var bitrate = 0
        var hasVideo = defaultMediaType == SongEntity.MEDIA_TYPE_VIDEO

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)?.trim().orEmpty()
            artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)?.trim().orEmpty()
            if (artist.isBlank()) {
                artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST)?.trim().orEmpty()
            }
            album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)?.trim().orEmpty()
            genre = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE)?.trim().orEmpty()
            durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            bitrate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toIntOrNull() ?: 0

            val yearRaw = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_YEAR)
                ?: retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DATE)
            if (!yearRaw.isNullOrBlank()) {
                year = YEAR_REGEX.find(yearRaw)?.groupValues?.getOrNull(1)?.toIntOrNull()
            }

            val hasVideoMeta = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)
            if (hasVideoMeta.equals("yes", ignoreCase = true)) {
                hasVideo = true
            }
            width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
            height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
            if (width > 0 && height > 0) {
                hasVideo = true
            }
        } catch (_: Throwable) {
            // Fallback silently to filename-derived metadata for corrupt or unsupported metadata containers
        } finally {
            try {
                retriever.release()
            } catch (_: Throwable) {
            }
        }

        val resolvedTitle = title.ifBlank { fallbackTitle }
        val resolvedArtist = artist.ifBlank { fallbackArtist }
        val resolvedMediaType = if (hasVideo) SongEntity.MEDIA_TYPE_VIDEO else defaultMediaType
        val resolvedMime = mimeTypeHint?.takeIf { it.isNotBlank() } ?: inferMimeType(ext, resolvedMediaType)

        return ParsedMediaMetadata(
            title = resolvedTitle,
            artist = resolvedArtist,
            album = album,
            rawGenre = genre,
            durationMs = durationMs,
            year = year,
            videoWidth = width,
            videoHeight = height,
            bitrateBps = bitrate,
            mediaType = resolvedMediaType,
            mimeType = resolvedMime,
            extension = ext
        )
    }
}
