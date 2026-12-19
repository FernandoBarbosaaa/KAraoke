package com.karaokepro.app.domain.util

import java.text.Normalizer
import java.util.Locale

object TextNormalizer {

    private val DIACRITICS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val NON_ALNUM_REGEX = Regex("[^a-z0-9\\s]+")
    private val MULTI_SPACE_REGEX = Regex("\\s+")

    /**
     * Normalizes text for accent-insensitive, case-insensitive searching:
     * "Chitãozinho & Xororó - Evidências" -> "chitaozinho xororo evidencias"
     */
    fun normalize(input: String?): String {
        if (input.isNullOrBlank()) return ""
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        val withoutAccents = DIACRITICS_REGEX.replace(decomposed, "")
        val lower = withoutAccents.lowercase(Locale.ROOT)
        val cleaned = NON_ALNUM_REGEX.replace(lower, " ")
        return MULTI_SPACE_REGEX.replace(cleaned, " ").trim()
    }

    /**
     * Formats song numbers with at least 3 digits:
     * 1 -> "001", 42 -> "042", 999 -> "999", 1000 -> "1000", 10500 -> "10500"
     */
    fun formatSongNumber(number: Int): String {
        return if (number < 1000) {
            String.format(Locale.ROOT, "%03d", number)
        } else {
            number.toString()
        }
    }

    /**
     * Builds the combined search blob stored in Room so queries match by:
     * - unpadded number ("1"), padded number ("001"),
     * - song title without accents,
     * - artist without accents,
     * - album / genre / filename without accents.
     */
    fun buildSearchBlob(
        songNumber: Int,
        title: String,
        artist: String,
        album: String = "",
        rawGenre: String = "",
        fileName: String = ""
    ): String {
        val parts = listOf(
            songNumber.toString(),
            formatSongNumber(songNumber),
            normalize(title),
            normalize(artist),
            normalize(album),
            normalize(rawGenre),
            normalize(fileName)
        ).filter { it.isNotBlank() }
        return parts.joinToString(" ")
    }

    /**
     * Generates a stable duplicate-detection fingerprint from normalized title, artist, and file size.
     */
    fun buildContentFingerprint(title: String, artist: String, fileSize: Long, durationMs: Long): String {
        val normTitle = normalize(title)
        val normArtist = normalize(artist)
        val durationBucket = if (durationMs > 0) (durationMs / 2000L) else 0L
        return if (fileSize > 0L) {
            "$normTitle|$normArtist|$fileSize"
        } else {
            "$normTitle|$normArtist|d$durationBucket"
        }
    }

    /**
     * Formats milliseconds as mm:ss or hh:mm:ss.
     */
    fun formatDuration(durationMs: Long): String {
        if (durationMs <= 0L) return "00:00"
        val totalSeconds = durationMs / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.ROOT, "%02d:%02d", minutes, seconds)
        }
    }
}
