package com.karaokepro.app.domain.player

import android.content.Context
import android.net.Uri

data class LyricLine(
    val timestampMs: Long,
    val text: String
)

/**
 * Parses synchronized `.lrc` karaoke lyrics files:
 * Example: `[00:15.40]Quando eu digo que deixei de te amar`
 */
object LrcParser {

    private val TIME_TAG_REGEX = Regex("\\[(\\d{1,2}):(\\d{2})(?:[.:](\\d{1,3}))?]")

    fun parse(rawContent: String): List<LyricLine> {
        val lines = mutableListOf<LyricLine>()
        rawContent.lineSequence().forEach { rawLine ->
            val matches = TIME_TAG_REGEX.findAll(rawLine).toList()
            if (matches.isNotEmpty()) {
                val text = TIME_TAG_REGEX.replace(rawLine, "").trim()
                if (text.isNotEmpty()) {
                    for (m in matches) {
                        val min = m.groupValues[1].toLongOrNull() ?: 0L
                        val sec = m.groupValues[2].toLongOrNull() ?: 0L
                        val fracStr = m.groupValues.getOrNull(3).orEmpty()
                        val ms = when (fracStr.length) {
                            1 -> (fracStr.toLongOrNull() ?: 0L) * 100L
                            2 -> (fracStr.toLongOrNull() ?: 0L) * 10L
                            3 -> fracStr.toLongOrNull() ?: 0L
                            else -> 0L
                        }
                        val totalMs = (min * 60_000L) + (sec * 1_000L) + ms
                        lines.add(LyricLine(totalMs, text))
                    }
                }
            }
        }
        return lines.sortedBy { it.timestampMs }
    }

    fun loadFromUri(context: Context, uriString: String?): List<LyricLine> {
        if (uriString.isNullOrBlank()) return emptyList()
        return try {
            context.contentResolver.openInputStream(Uri.parse(uriString))?.bufferedReader()?.use { reader ->
                parse(reader.readText())
            }.orEmpty()
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun findActiveLineIndex(lines: List<LyricLine>, positionMs: Long): Int {
        if (lines.isEmpty()) return -1
        var active = -1
        for (i in lines.indices) {
            if (lines[i].timestampMs <= positionMs) {
                active = i
            } else {
                break
            }
        }
        return active
    }
}
