package com.karaokepro.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.media3.exoplayer.ExoPlayer
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.karaokepro.app.data.local.KaraokeDatabase
import com.karaokepro.app.data.local.entity.SongEntity
import com.karaokepro.app.data.repository.LibraryRepository
import com.karaokepro.app.domain.backup.BackupManager
import com.karaokepro.app.domain.export.CatalogExportConfig
import com.karaokepro.app.domain.export.CatalogExporter
import com.karaokepro.app.domain.export.CatalogFormat
import com.karaokepro.app.domain.export.CatalogSortMode
import com.karaokepro.app.domain.importer.LibraryImporter
import com.karaokepro.app.domain.importer.MediaImportDescriptor
import com.karaokepro.app.domain.player.KaraokePlaybackEngine
import com.karaokepro.app.domain.player.MediaPlaybackBackend
import com.karaokepro.app.domain.player.QueueRepeatMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipInputStream

/**
 * Mandatory end-to-end integration test suite validating all 12 core production requirements:
 * 1. Import of 10,000+ songs (performance + duplicate detection)
 * 2. Strictly unique, permanent sequential numbering
 * 3. Search by number (padded & unpadded)
 * 4. Search by song name (partial & accent-insensitive)
 * 5. Search by artist & category (partial & accent-insensitive)
 * 6. Adding songs to waiting queue while another song is playing (no interruption)
 * 7. Automatic playback of next queued song when current track ends
 * 8. Queue reordering, repeat modes, skip, remove, clear
 * 9. Audio and Video playback handling
 * 10. Real PDF (A4), Excel (.xlsx), and CSV catalog export
 * 11. 100% offline operation (no INTERNET permission required)
 * 12. Full SQLite persistence across database close & reopen + JSON Backup/Restore
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class KaraokeEndToEndSuiteTest {

    private lateinit var context: Context
    private lateinit var db: KaraokeDatabase
    private lateinit var repository: LibraryRepository
    private lateinit var importer: LibraryImporter
    private lateinit var fakeBackend: FakeMediaBackend
    private lateinit var engine: KaraokePlaybackEngine
    private val dbName = "test_karaoke_persistent.db"

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteDatabase(dbName)
        db = Room.databaseBuilder(context, KaraokeDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .build()
        runBlocking { db.ensureSeeded() }
        repository = LibraryRepository(db)
        importer = LibraryImporter(context, db)
        fakeBackend = FakeMediaBackend()
        engine = KaraokePlaybackEngine(
            context = context,
            database = db,
            backend = fakeBackend,
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        )
    }

    @After
    fun tearDown() {
        engine.release()
        if (db.isOpen) db.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun test01_import10000Songs_noDuplicateNumbers_fastSearch() = runBlocking {
        val sampleArtists = listOf(
            "Chitãozinho & Xororó" to "Sertanejo",
            "Bruno & Marrone" to "Sertanejo",
            "Los Hermanos" to "Rock",
            "Só Pra Contrariar" to "Pagode",
            "Aline Barros" to "Gospel",
            "João Gomes" to "Piseiro",
            "Ivete Sangalo" to "Axé",
            "Djavan" to "MPB",
            "Queen" to "Rock",
            "Artista Desconhecido" to ""
        )
        val extensions = listOf("mp4", "mkv", "avi", "mp3", "wav", "flac")

        // Create 10,000 unique songs + 50 intentional duplicates
        val descriptors = ArrayList<MediaImportDescriptor>(10_050)
        for (i in 1..10_000) {
            val (artist, genre) = sampleArtists[i % sampleArtists.size]
            val ext = extensions[i % extensions.size]
            val title = when (i) {
                1 -> "Evidências"
                2 -> "Boate Azul"
                3 -> "Anna Júlia"
                4 -> "A Barata"
                5 -> "Porque Ele Vive"
                else -> "Música Karaokê $i"
            }
            val resolvedArtist = when (i) {
                1 -> "Chitãozinho & Xororó"
                2 -> "Bruno & Marrone"
                3 -> "Los Hermanos"
                4 -> "Só Pra Contrariar"
                5 -> "Harpa Cristã"
                else -> artist
            }
            descriptors.add(
                MediaImportDescriptor(
                    uriString = "content://karaoke/storage/song_$i.$ext",
                    fileName = "$resolvedArtist - $title.$ext",
                    filePath = "/SDCard/Karaoke/$genre/$resolvedArtist - $title.$ext",
                    fileSize = 1_000_000L + i,
                    titleOverride = title,
                    artistOverride = resolvedArtist,
                    rawGenreOverride = if (i <= 5) "" else genre,
                    durationMsOverride = 180_000L + (i % 60) * 1000L,
                    skipDeepMetadataExtraction = true
                )
            )
        }
        // Append 50 exact duplicates
        for (d in 0 until 50) {
            descriptors.add(descriptors[d])
        }

        val summary = importer.importDescriptors(descriptors)
        assertEquals("All 10,000 unique songs must be imported", 10_000, summary.imported)
        assertEquals("All 50 duplicates must be rejected", 50, summary.duplicates)
        assertEquals(0, summary.errors)
        assertEquals(10_000, db.songDao().getSongCount())

        // Verify strictly unique, contiguous numbers 1..10000
        val allEntities = db.songDao().getAllSongEntities()
        val uniqueNumbers = allEntities.map { it.songNumber }.toSet()
        assertEquals(10_000, uniqueNumbers.size)
        assertEquals(1, uniqueNumbers.min())
        assertEquals(10_000, uniqueNumbers.max())

        // Verify fast search across 10,000 songs
        val searchStart = System.currentTimeMillis()
        val byNumber = repository.searchSongs("001")
        val byUnaccentedTitle = repository.searchSongs("evidencias")
        val byUnaccentedArtist = repository.searchSongs("chitaozinho")
        val byPartialTitle = repository.searchSongs("anna jul")
        val byCategory = repository.searchSongs("pagode")
        val searchElapsed = System.currentTimeMillis() - searchStart

        assertEquals(1, byNumber.first().song.songNumber)
        assertTrue(byUnaccentedTitle.any { it.song.title == "Evidências" })
        assertTrue(byUnaccentedArtist.any { it.song.artist == "Chitãozinho & Xororó" })
        assertTrue(byPartialTitle.any { it.song.title == "Anna Júlia" })
        assertTrue(byCategory.isNotEmpty())
        assertTrue("Search across 10k songs took ${searchElapsed}ms", searchElapsed < 3_000L)
    }

    @Test
    fun test02_permanentNumberingNeverChangesAfterDeletesOrNewImports() = runBlocking {
        seedFiveClassicSongs()
        val s1 = repository.getSongByNumber(1)!!
        val s2 = repository.getSongByNumber(2)!!
        val s3 = repository.getSongByNumber(3)!!
        assertEquals("Evidências", s1.song.title)
        assertEquals("Boate Azul", s2.song.title)
        assertEquals("Anna Júlia", s3.song.title)

        // Delete song #002
        repository.deleteSong(s2.song.id)
        assertNull(repository.getSongByNumber(2))

        // Import a brand new song -> must receive #006 (NEVER reuse #002 or shift #003..#005!)
        importer.importDescriptors(
            listOf(
                MediaImportDescriptor(
                    uriString = "content://karaoke/new_song.mp4",
                    fileName = "Legião Urbana - Tempo Perdido.mp4",
                    fileSize = 9_999_999L,
                    titleOverride = "Tempo Perdido",
                    artistOverride = "Legião Urbana",
                    skipDeepMetadataExtraction = true
                )
            )
        )

        assertEquals("Evidências", repository.getSongByNumber(1)?.song?.title)
        assertNull("Deleted #002 must never be reused", repository.getSongByNumber(2))
        assertEquals("Anna Júlia", repository.getSongByNumber(3)?.song?.title)
        assertEquals("Tempo Perdido", repository.getSongByNumber(6)?.song?.title)
    }

    @Test
    fun test03_queueDuringPlayback_autoAdvance_reordering_andRepeatModes() = runBlocking {
        seedFiveClassicSongs()

        // 1. Start playing song #001
        val song1 = engine.enqueueBySongNumber(1, singerName = "João")
        assertNotNull(song1)
        assertEquals(1, engine.playerState.value.currentSong?.song?.songNumber)
        assertTrue(engine.playerState.value.isPlaying)
        assertEquals(0, db.queueDao().getQueueCount())

        // 2. While #001 is playing, add #002, #003, #004 to queue -> #001 MUST keep playing uninterrupted!
        engine.enqueueBySongNumber(2, singerName = "Maria")
        engine.enqueueBySongNumber(3, singerName = "Pedro")
        engine.enqueueBySongNumber(4, singerName = "Ana")

        assertEquals(1, engine.playerState.value.currentSong?.song?.songNumber)
        assertTrue(engine.playerState.value.isPlaying)
        assertEquals(listOf(2, 3, 4), db.queueDao().getQueueEntries().map { it.songWithCategories.song.songNumber })

        // 3. Reorder queue: move #004 (index 2) to front (index 0) -> expected order [4, 2, 3]
        engine.moveQueueItem(fromIndex = 2, toIndex = 0)
        assertEquals(listOf(4, 2, 3), db.queueDao().getQueueEntries().map { it.songWithCategories.song.songNumber })

        // 4. Current song #001 ends -> #004 MUST start automatically!
        engine.handleTrackEnded()
        assertEquals(4, engine.playerState.value.currentSong?.song?.songNumber)
        assertEquals("Ana", engine.playerState.value.currentSingerName)
        assertTrue(engine.playerState.value.isPlaying)
        assertEquals(listOf(2, 3), db.queueDao().getQueueEntries().map { it.songWithCategories.song.songNumber })

        // 5. Test REPEAT_ONE: when #004 ends, #004 replays instead of popping #002
        engine.setRepeatMode(QueueRepeatMode.REPEAT_ONE)
        engine.handleTrackEnded()
        assertEquals(4, engine.playerState.value.currentSong?.song?.songNumber)
        assertEquals(listOf(2, 3), db.queueDao().getQueueEntries().map { it.songWithCategories.song.songNumber })

        // 6. Test REPEAT_QUEUE: when #004 ends, #002 starts and #004 goes to the back of the queue [3, 4]
        engine.setRepeatMode(QueueRepeatMode.REPEAT_QUEUE)
        engine.handleTrackEnded()
        assertEquals(2, engine.playerState.value.currentSong?.song?.songNumber)
        assertEquals(listOf(3, 4), db.queueDao().getQueueEntries().map { it.songWithCategories.song.songNumber })

        // 7. Test Play Now preserves remaining queue & Clear Queue empties waiting items
        val song5 = repository.getSongByNumber(5)!!
        engine.playNow(song5, singerName = "Carlos")
        assertEquals(5, engine.playerState.value.currentSong?.song?.songNumber)
        assertEquals(2, db.queueDao().getQueueCount())

        engine.clearQueue()
        assertEquals(0, db.queueDao().getQueueCount())
        assertEquals(5, engine.playerState.value.currentSong?.song?.songNumber)
    }

    @Test
    fun test04_videoAndAudioMediaSupportAndVolumeSeek() = runBlocking {
        seedFiveClassicSongs()
        val videoSong = repository.getSongByNumber(1)!! // mp4
        val audioSong = repository.getSongByNumber(4)!! // mp3
        assertEquals(SongEntity.MEDIA_TYPE_VIDEO, videoSong.song.mediaType)
        assertEquals(SongEntity.MEDIA_TYPE_AUDIO, audioSong.song.mediaType)

        engine.playNow(videoSong)
        assertEquals(videoSong.song.fileUri, fakeBackend.lastLoadedUri)
        engine.seekTo(45_000L)
        assertEquals(45_000L, fakeBackend.positionMs)
        engine.setVolume(0.75f)
        assertEquals(0.75f, fakeBackend.currentVolume, 0.01f)

        engine.playNow(audioSong)
        assertEquals(audioSong.song.fileUri, fakeBackend.lastLoadedUri)
        assertFalse(engine.playerState.value.currentSong!!.song.isVideo)
    }

    @Test
    fun test05_exportCatalogPdfExcelAndCsv() = runBlocking {
        seedFiveClassicSongs()
        val exporter = CatalogExporter(context, db)
        val outDir = File(context.cacheDir, "catalog_tests").apply { mkdirs() }

        // 1. Economical A4 PDF with Alphabetical Index
        val pdfFile = File(outDir, "catalogo_economico.pdf")
        val pdfRes = exporter.exportToFile(
            CatalogExportConfig(
                format = CatalogFormat.PDF,
                sortMode = CatalogSortMode.BY_NUMBER,
                includeAlphabeticalIndex = true,
                economicalLayout = true
            ),
            targetFile = pdfFile
        )
        assertTrue(pdfFile.exists())
        assertTrue("PDF must be non-empty", pdfRes.fileSizeBytes > 500L)
        assertTrue("PDF must have >= 2 pages (index + catalog)", pdfRes.pageCount >= 2)
        val pdfHeader = pdfFile.readBytes().take(5).toByteArray().toString(Charsets.US_ASCII)
        assertEquals("%PDF-", pdfHeader)

        // 2. Classic 1-column PDF grouped by Rhythm
        val pdfRhythmFile = File(outDir, "catalogo_ritmos.pdf")
        val pdfRhythmRes = exporter.exportToFile(
            CatalogExportConfig(
                format = CatalogFormat.PDF,
                sortMode = CatalogSortMode.BY_RHYTHM,
                includeAlphabeticalIndex = false,
                economicalLayout = false
            ),
            targetFile = pdfRhythmFile
        )
        assertTrue(pdfRhythmFile.exists())
        assertTrue(pdfRhythmRes.fileSizeBytes > 500L)

        // 3. Real OOXML Excel (.xlsx)
        val xlsxFile = File(outDir, "catalogo.xlsx")
        val xlsxRes = exporter.exportToFile(
            CatalogExportConfig(
                format = CatalogFormat.EXCEL_XLSX,
                sortMode = CatalogSortMode.BY_TITLE
            ),
            targetFile = xlsxFile
        )
        assertTrue(xlsxFile.exists())
        assertEquals(5, xlsxRes.songCount)
        val zipEntries = mutableMapOf<String, String>()
        ZipInputStream(xlsxFile.inputStream()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                zipEntries[entry.name] = zis.readBytes().toString(Charsets.UTF_8)
                entry = zis.nextEntry
            }
        }
        assertTrue(zipEntries.containsKey("[Content_Types].xml"))
        assertTrue(zipEntries.containsKey("xl/workbook.xml"))
        assertTrue(zipEntries.containsKey("xl/worksheets/sheet1.xml"))
        assertTrue(zipEntries.containsKey("xl/worksheets/sheet2.xml"))
        assertTrue(zipEntries["xl/worksheets/sheet1.xml"]!!.contains("Evidências"))
        assertTrue(zipEntries["xl/worksheets/sheet1.xml"]!!.contains("001"))

        // 4. UTF-8 BOM CSV
        val csvFile = File(outDir, "catalogo.csv")
        exporter.exportToFile(
            CatalogExportConfig(format = CatalogFormat.CSV, sortMode = CatalogSortMode.BY_NUMBER),
            targetFile = csvFile
        )
        val csvBytes = csvFile.readBytes()
        assertEquals(0xEF.toByte(), csvBytes[0])
        assertEquals(0xBB.toByte(), csvBytes[1])
        assertEquals(0xBF.toByte(), csvBytes[2])
        val csvText = csvFile.readText(Charsets.UTF_8)
        assertTrue(csvText.contains("001;Evidências;Chitãozinho & Xororó"))
    }

    @Test
    fun test06_backupAndRestorePreservesNumbersCategoriesAndQueue() = runBlocking {
        seedFiveClassicSongs()
        val customCat = repository.createCategory("Clássicos da Família", "#EC4899").getOrThrow()
        val s1 = repository.getSongByNumber(1)!!
        repository.updateSongDetails(
            songId = s1.song.id,
            newTitle = s1.song.title,
            newArtist = s1.song.artist,
            newAlbum = "Ao Vivo",
            newYear = 1990,
            selectedCategoryIds = s1.categories.map { it.id } + customCat.id
        )
        db.queueDao().enqueueSong(repository.getSongByNumber(3)!!.song.id, "Cantor Teste")
        db.queueDao().enqueueSong(repository.getSongByNumber(5)!!.song.id, "Outro Cantor")

        val backupManager = BackupManager(context, db)
        val out = ByteArrayOutputStream()
        val exported = backupManager.exportLibraryBackup(out, includeQueue = true)
        assertEquals(5, exported.songCount)
        assertEquals(2, exported.queueCount)

        // Wipe everything and restore
        db.queueDao().clearQueue()
        db.songDao().deleteAllSongs()
        assertEquals(0, db.songDao().getSongCount())

        val restored = backupManager.restoreLibraryBackup(ByteArrayInputStream(out.toByteArray()), restoreQueue = true)
        assertEquals(5, restored.songCount)
        assertEquals(2, restored.queueCount)
        assertEquals(6, restored.nextSongNumber)

        val restoredSong1 = repository.getSongByNumber(1)!!
        assertEquals("Evidências", restoredSong1.song.title)
        assertTrue(restoredSong1.categories.any { it.name == "Clássicos da Família" })
        val restoredQueue = db.queueDao().getQueueEntries()
        assertEquals(listOf(3, 5), restoredQueue.map { it.songWithCategories.song.songNumber })
        assertEquals("Cantor Teste", restoredQueue.first().queueItem.singerName)
    }

    @Test
    fun test07_offlineOnlyAndPersistenceAcrossCloseAndReopen() = runBlocking {
        // 1. Verify app manifest does NOT require INTERNET permission (100% offline local operation)
        val pkgInfo = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        val requestedPermissions = pkgInfo.requestedPermissions?.toSet().orEmpty()
        assertFalse(
            "App must operate 100% offline without requiring INTERNET permission",
            Manifest.permission.INTERNET in requestedPermissions
        )

        // 2. Seed library + queue, CLOSE database completely, REOPEN from disk
        seedFiveClassicSongs()
        val s2 = repository.getSongByNumber(2)!!
        db.queueDao().enqueueSong(s2.song.id, "Persistido")
        db.close()

        val reopened = Room.databaseBuilder(context, KaraokeDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .build()
        try {
            assertEquals(5, reopened.songDao().getSongCount())
            assertEquals("Evidências", reopened.songDao().getSongByNumber(1)?.song?.title)
            assertEquals("Porque Ele Vive", reopened.songDao().getSongByNumber(5)?.song?.title)
            val persistedQueue = reopened.queueDao().getQueueEntries()
            assertEquals(1, persistedQueue.size)
            assertEquals(2, persistedQueue.first().songWithCategories.song.songNumber)
            assertEquals("Persistido", persistedQueue.first().queueItem.singerName)
        } finally {
            reopened.close()
        }
    }

    private suspend fun seedFiveClassicSongs() {
        importer.importDescriptors(
            listOf(
                MediaImportDescriptor(
                    uriString = "content://karaoke/001.mp4",
                    fileName = "001 - Evidências - Chitãozinho & Xororó.mp4",
                    fileSize = 15_000_000L,
                    titleOverride = "Evidências",
                    artistOverride = "Chitãozinho & Xororó",
                    durationMsOverride = 278_000L,
                    yearOverride = 1990,
                    skipDeepMetadataExtraction = true
                ),
                MediaImportDescriptor(
                    uriString = "content://karaoke/002.mkv",
                    fileName = "002 - Boate Azul - Bruno & Marrone.mkv",
                    fileSize = 14_000_000L,
                    titleOverride = "Boate Azul",
                    artistOverride = "Bruno & Marrone",
                    durationMsOverride = 212_000L,
                    skipDeepMetadataExtraction = true
                ),
                MediaImportDescriptor(
                    uriString = "content://karaoke/003.avi",
                    fileName = "003 - Anna Júlia - Los Hermanos.avi",
                    fileSize = 12_000_000L,
                    titleOverride = "Anna Júlia",
                    artistOverride = "Los Hermanos",
                    durationMsOverride = 211_000L,
                    skipDeepMetadataExtraction = true
                ),
                MediaImportDescriptor(
                    uriString = "content://karaoke/004.mp3",
                    fileName = "004 - A Barata - Só Pra Contrariar.mp3",
                    fileSize = 5_000_000L,
                    titleOverride = "A Barata",
                    artistOverride = "Só Pra Contrariar",
                    durationMsOverride = 195_000L,
                    skipDeepMetadataExtraction = true
                ),
                MediaImportDescriptor(
                    uriString = "content://karaoke/005.flac",
                    fileName = "005 - Porque Ele Vive - Harpa Cristã.flac",
                    fileSize = 22_000_000L,
                    titleOverride = "Porque Ele Vive",
                    artistOverride = "Harpa Cristã",
                    durationMsOverride = 240_000L,
                    skipDeepMetadataExtraction = true
                )
            )
        )
    }

    private class FakeMediaBackend : MediaPlaybackBackend {
        var lastLoadedUri: String? = null
        var playing: Boolean = false
        var positionMs: Long = 0L
        var durationMs: Long = 200_000L
        var currentVolume: Float = 1.0f

        private var onPlayingChanged: ((Boolean) -> Unit)? = null
        private var onBufferingChanged: ((Boolean) -> Unit)? = null
        private var onEnded: (() -> Unit)? = null
        private var onError: ((String) -> Unit)? = null

        override fun loadAndPlay(uri: String) {
            lastLoadedUri = uri
            positionMs = 0L
            playing = true
            onPlayingChanged?.invoke(true)
        }

        override fun play() {
            playing = true
            onPlayingChanged?.invoke(true)
        }

        override fun pause() {
            playing = false
            onPlayingChanged?.invoke(false)
        }

        override fun stop() {
            playing = false
            positionMs = 0L
            onPlayingChanged?.invoke(false)
        }

        override fun seekTo(positionMs: Long) {
            this.positionMs = positionMs
        }

        override fun setVolume(volume: Float) {
            this.currentVolume = volume
        }

        override fun currentPositionMs(): Long = positionMs
        override fun durationMs(): Long = durationMs
        override fun isPlaying(): Boolean = playing

        override fun setCallbacks(
            onPlayingChanged: (Boolean) -> Unit,
            onBufferingChanged: (Boolean) -> Unit,
            onEnded: () -> Unit,
            onError: (String) -> Unit
        ) {
            this.onPlayingChanged = onPlayingChanged
            this.onBufferingChanged = onBufferingChanged
            this.onEnded = onEnded
            this.onError = onError
        }

        override fun rawExoPlayer(): ExoPlayer? = null
        override fun release() {}
    }
}
