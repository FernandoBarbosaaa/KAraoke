package com.karaokepro.app

import com.karaokepro.app.data.local.entity.CategoryEntity
import com.karaokepro.app.data.local.entity.SongEntity
import com.karaokepro.app.domain.classifier.RhythmClassifier
import com.karaokepro.app.domain.importer.MediaFileParser
import com.karaokepro.app.domain.player.LrcParser
import com.karaokepro.app.domain.util.TextNormalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RhythmClassifierAndParserTest {

    @Test
    fun textNormalizer_stripsAccentsAndFormatsNumbers() {
        assertEquals("evidencias", TextNormalizer.normalize("Evidências"))
        assertEquals("chitaozinho xororo", TextNormalizer.normalize("Chitãozinho & Xororó"))
        assertEquals("001", TextNormalizer.formatSongNumber(1))
        assertEquals("042", TextNormalizer.formatSongNumber(42))
        assertEquals("999", TextNormalizer.formatSongNumber(999))
        assertEquals("1000", TextNormalizer.formatSongNumber(1000))
        assertEquals("10000", TextNormalizer.formatSongNumber(10000))
    }

    @Test
    fun mediaFileParser_detectsAllRequiredFormats() {
        val supported = listOf(
            "001 - Evidências - Chitãozinho & Xororó.mp4",
            "Boate Azul - Bruno & Marrone.mkv",
            "Anna Julia.avi",
            "A Barata.mp3",
            "Porque Ele Vive.wav",
            "Studio Track.flac"
        )
        supported.forEach { file ->
            assertTrue("Expected supported: $file", MediaFileParser.isSupportedMediaFile(file))
        }
        assertFalse(MediaFileParser.isSupportedMediaFile("documento.pdf"))
        assertFalse(MediaFileParser.isSupportedMediaFile("foto.jpg"))

        assertEquals(SongEntity.MEDIA_TYPE_VIDEO, MediaFileParser.detectMediaType("clip.mp4"))
        assertEquals(SongEntity.MEDIA_TYPE_VIDEO, MediaFileParser.detectMediaType("clip.mkv"))
        assertEquals(SongEntity.MEDIA_TYPE_VIDEO, MediaFileParser.detectMediaType("clip.avi"))
        assertEquals(SongEntity.MEDIA_TYPE_AUDIO, MediaFileParser.detectMediaType("track.mp3"))
        assertEquals(SongEntity.MEDIA_TYPE_AUDIO, MediaFileParser.detectMediaType("track.wav"))
        assertEquals(SongEntity.MEDIA_TYPE_AUDIO, MediaFileParser.detectMediaType("track.flac"))

        val (title1, artist1) = MediaFileParser.parseFromFilename("001 - Evidências - Chitãozinho & Xororó (Karaokê).mp4")
        assertEquals("Evidências", title1)
        assertEquals("Chitãozinho & Xororó", artist1)

        val (title2, artist2) = MediaFileParser.parseFromFilename("Bruno & Marrone - Boate Azul [Playback].mp3")
        assertEquals("Boate Azul", title2)
        assertEquals("Bruno & Marrone", artist2)
    }

    @Test
    fun rhythmClassifier_identifiesKnownArtistsGenresMultiCategoriesAndConservativeUnidentified() {
        val sertanejo = RhythmClassifier.classify(
            title = "Evidências",
            artist = "Chitãozinho & Xororó",
            year = 1990
        )
        assertTrue(sertanejo.isIdentified)
        assertTrue("Sertanejo" in sertanejo.categoryNames)
        assertTrue("Multi-category expected", sertanejo.categoryNames.size >= 2)

        val gospel = RhythmClassifier.classify(
            title = "Porque Ele Vive",
            artist = "Harpa Cristã"
        )
        assertTrue(gospel.isIdentified)
        assertTrue("Gospel" in gospel.categoryNames)

        val pagode = RhythmClassifier.classify(
            title = "A Barata",
            artist = "Só Pra Contrariar"
        )
        assertTrue(pagode.isIdentified)
        assertTrue("Pagode" in pagode.categoryNames)

        val rock = RhythmClassifier.classify(
            title = "Anna Júlia",
            artist = "Los Hermanos"
        )
        assertTrue(rock.isIdentified)
        assertTrue("Rock" in rock.categoryNames)

        val folderBased = RhythmClassifier.classify(
            title = "Faixa Nova 01",
            artist = "Banda Local",
            filePath = "/SDCard/Karaoke/Piseiro/Faixa Nova 01.mp4"
        )
        assertTrue(folderBased.isIdentified)
        assertTrue("Piseiro" in folderBased.categoryNames)

        // Conservative requirement: unknown songs with insufficient data MUST be "Não identificado"
        val unknown = RhythmClassifier.classify(
            title = "Track_8831",
            artist = "Desconhecido"
        )
        assertFalse(unknown.isIdentified)
        assertEquals(listOf(CategoryEntity.UNIDENTIFIED_NAME), unknown.categoryNames)
    }

    @Test
    fun lrcParser_parsesAndTracksActiveSyncedLine() {
        val raw = """
            [00:05.00]Quando eu digo que deixei de te amar
            [00:10.50]É porque eu te amo
            [00:15.00]Quando eu digo que não quero mais você
        """.trimIndent()
        val lines = LrcParser.parse(raw)
        assertEquals(3, lines.size)
        assertEquals(-1, LrcParser.findActiveLineIndex(lines, 2_000L))
        assertEquals(0, LrcParser.findActiveLineIndex(lines, 6_000L))
        assertEquals(1, LrcParser.findActiveLineIndex(lines, 12_000L))
        assertEquals(2, LrcParser.findActiveLineIndex(lines, 20_000L))
    }
}
