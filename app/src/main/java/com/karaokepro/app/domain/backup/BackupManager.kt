package com.karaokepro.app.domain.backup

import android.content.Context
import androidx.room.withTransaction
import com.karaokepro.app.data.local.KaraokeDatabase
import com.karaokepro.app.data.local.entity.AppSequenceEntity
import com.karaokepro.app.data.local.entity.AppSettingEntity
import com.karaokepro.app.data.local.entity.CategoryEntity
import com.karaokepro.app.data.local.entity.QueueItemEntity
import com.karaokepro.app.data.local.entity.SongCategoryCrossRef
import com.karaokepro.app.data.local.entity.SongEntity
import com.karaokepro.app.domain.util.TextNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.io.OutputStreamWriter

data class BackupStats(
    val songCount: Int,
    val categoryCount: Int,
    val queueCount: Int,
    val settingsCount: Int,
    val nextSongNumber: Int
)

/**
 * Complete offline Backup & Restore engine.
 *
 * Supports:
 * 1. Full JSON Library Backup/Restore preserving exact song numbers, nextSongNumber sequence,
 *    custom categories, song-category assignments, app settings, and optionally the waiting queue.
 * 2. Settings-only Export/Import (JSON).
 * 3. Raw SQLite database file Export/Import (.db) with WAL checkpoint & header verification.
 */
class BackupManager(
    private val context: Context,
    private val database: KaraokeDatabase
) {
    companion object {
        private const val SCHEMA_VERSION = 1
        private val SQLITE_MAGIC = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)
    }

    suspend fun exportLibraryBackup(
        outputStream: OutputStream,
        includeQueue: Boolean = true
    ): BackupStats = withContext(Dispatchers.IO) {
        database.ensureSeeded()
        val songs = database.songDao().getAllSongEntities()
        val categories = database.categoryDao().getAllCategories()
        val crossRefs = database.categoryDao().getAllCrossRefs()
        val settings = database.settingsDao().getAllSettings()
        val queueItems = if (includeQueue) database.queueDao().getRawQueueItems() else emptyList()
        val nextSeq = database.sequenceDao().getSequence()?.nextValue
            ?: ((songs.maxOfOrNull { it.songNumber } ?: 0) + 1)

        val categoryNameById = categories.associate { it.id to it.name }
        val songNumberById = songs.associate { it.id to it.songNumber }

        val root = JSONObject().apply {
            put("app", "KaraokePro")
            put("schemaVersion", SCHEMA_VERSION)
            put("exportedAt", System.currentTimeMillis())
            put("nextSongNumber", nextSeq)
            put("includesQueue", includeQueue)

            put("categories", JSONArray().apply {
                for (c in categories) {
                    put(JSONObject().apply {
                        put("name", c.name)
                        put("colorHex", c.colorHex)
                        put("isSystem", c.isSystem)
                        put("isUnidentified", c.isUnidentified)
                        put("sortOrder", c.sortOrder)
                    })
                }
            })

            put("songs", JSONArray().apply {
                for (s in songs) {
                    put(JSONObject().apply {
                        put("songNumber", s.songNumber)
                        put("title", s.title)
                        put("artist", s.artist)
                        put("album", s.album)
                        put("durationMs", s.durationMs)
                        put("fileUri", s.fileUri)
                        put("filePath", s.filePath)
                        put("fileName", s.fileName)
                        put("fileSize", s.fileSize)
                        put("fileExtension", s.fileExtension)
                        put("mediaType", s.mediaType)
                        put("mimeType", s.mimeType)
                        put("videoWidth", s.videoWidth)
                        put("videoHeight", s.videoHeight)
                        if (s.year != null) put("year", s.year)
                        put("rawGenre", s.rawGenre)
                        if (s.lyricsUri != null) put("lyricsUri", s.lyricsUri)
                        put("contentFingerprint", s.contentFingerprint)
                        put("addedAt", s.addedAt)
                        put("playCount", s.playCount)
                        if (s.lastPlayedAt != null) put("lastPlayedAt", s.lastPlayedAt)
                    })
                }
            })

            put("songCategories", JSONArray().apply {
                for (ref in crossRefs) {
                    val sNum = songNumberById[ref.songId] ?: continue
                    val cName = categoryNameById[ref.categoryId] ?: continue
                    put(JSONObject().apply {
                        put("songNumber", sNum)
                        put("categoryName", cName)
                        put("isManual", ref.isManual)
                        put("confidence", ref.confidence.toDouble())
                    })
                }
            })

            put("settings", JSONArray().apply {
                for (st in settings) {
                    put(JSONObject().apply {
                        put("key", st.settingKey)
                        put("value", st.settingValue)
                    })
                }
            })

            if (includeQueue) {
                put("queue", JSONArray().apply {
                    for (q in queueItems) {
                        val sNum = songNumberById[q.songId] ?: continue
                        put(JSONObject().apply {
                            put("songNumber", sNum)
                            put("position", q.position)
                            put("singerName", q.singerName)
                            put("addedAt", q.addedAt)
                        })
                    }
                })
            }
        }

        OutputStreamWriter(outputStream, Charsets.UTF_8).use { writer ->
            writer.write(root.toString(2))
            writer.flush()
        }

        BackupStats(
            songCount = songs.size,
            categoryCount = categories.size,
            queueCount = queueItems.size,
            settingsCount = settings.size,
            nextSongNumber = nextSeq
        )
    }

    suspend fun restoreLibraryBackup(
        inputStream: InputStream,
        restoreQueue: Boolean = true
    ): BackupStats = withContext(Dispatchers.IO) {
        val raw = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(raw)
        require(root.optString("app") == "KaraokePro") {
            "Arquivo de backup inválido ou incompatível com o Karaokê Pro."
        }

        val nextSongNumber = root.optInt("nextSongNumber", 1)
        val categoriesArr = root.optJSONArray("categories") ?: JSONArray()
        val songsArr = root.optJSONArray("songs") ?: JSONArray()
        val linksArr = root.optJSONArray("songCategories") ?: JSONArray()
        val settingsArr = root.optJSONArray("settings") ?: JSONArray()
        val queueArr = if (restoreQueue) (root.optJSONArray("queue") ?: JSONArray()) else JSONArray()

        var restoredSongs = 0
        var restoredCategories = 0
        var restoredQueue = 0
        var restoredSettings = 0

        database.withTransaction {
            database.queueDao().clearQueue()
            database.songDao().deleteAllSongs()
            database.categoryDao().deleteAllCategories()
            database.settingsDao().clearAll()

            // 1. Restore categories (always ensure defaults exist too)
            val catEntities = ArrayList<CategoryEntity>(categoriesArr.length())
            for (i in 0 until categoriesArr.length()) {
                val obj = categoriesArr.getJSONObject(i)
                val name = obj.getString("name")
                catEntities.add(
                    CategoryEntity(
                        name = name,
                        normalizedName = TextNormalizer.normalize(name),
                        colorHex = obj.optString("colorHex", "#06B6D4"),
                        isSystem = obj.optBoolean("isSystem", false),
                        isUnidentified = obj.optBoolean("isUnidentified", name == CategoryEntity.UNIDENTIFIED_NAME),
                        sortOrder = obj.optInt("sortOrder", 100)
                    )
                )
            }
            database.categoryDao().insertCategories(catEntities)
            database.ensureSeeded()
            val allCats = database.categoryDao().getAllCategories()
            restoredCategories = allCats.size
            val catIdByNorm = allCats.associate { it.normalizedName to it.id }

            // 2. Restore songs preserving EXACT songNumber
            val songIdByNumber = HashMap<Int, Long>(songsArr.length())
            val batch = ArrayList<SongEntity>(500)
            var maxRestoredNum = 0

            suspend fun flushSongs() {
                if (batch.isEmpty()) return
                val ids = database.songDao().insertSongs(batch)
                ids.forEachIndexed { idx, rowId ->
                    if (rowId > 0L) {
                        songIdByNumber[batch[idx].songNumber] = rowId
                        restoredSongs++
                    }
                }
                batch.clear()
            }

            for (i in 0 until songsArr.length()) {
                val obj = songsArr.getJSONObject(i)
                val sNum = obj.getInt("songNumber")
                if (sNum > maxRestoredNum) maxRestoredNum = sNum
                val title = obj.getString("title")
                val artist = obj.getString("artist")
                val album = obj.optString("album", "")
                val rawGenre = obj.optString("rawGenre", "")
                val fileName = obj.optString("fileName", "$title.mp3")
                val durationMs = obj.optLong("durationMs", 0L)
                val fileSize = obj.optLong("fileSize", 0L)

                batch.add(
                    SongEntity(
                        songNumber = sNum,
                        title = title,
                        artist = artist,
                        album = album,
                        durationMs = durationMs,
                        fileUri = obj.getString("fileUri"),
                        filePath = obj.optString("filePath", ""),
                        fileName = fileName,
                        fileSize = fileSize,
                        fileExtension = obj.optString("fileExtension", ""),
                        mediaType = obj.optString("mediaType", SongEntity.MEDIA_TYPE_AUDIO),
                        mimeType = obj.optString("mimeType", ""),
                        videoWidth = obj.optInt("videoWidth", 0),
                        videoHeight = obj.optInt("videoHeight", 0),
                        year = if (obj.has("year") && !obj.isNull("year")) obj.getInt("year") else null,
                        rawGenre = rawGenre,
                        lyricsUri = if (obj.has("lyricsUri") && !obj.isNull("lyricsUri")) obj.getString("lyricsUri") else null,
                        contentFingerprint = obj.optString(
                            "contentFingerprint",
                            TextNormalizer.buildContentFingerprint(title, artist, fileSize, durationMs)
                        ),
                        normalizedTitle = TextNormalizer.normalize(title),
                        normalizedArtist = TextNormalizer.normalize(artist),
                        normalizedSearch = TextNormalizer.buildSearchBlob(sNum, title, artist, album, rawGenre, fileName),
                        addedAt = obj.optLong("addedAt", System.currentTimeMillis()),
                        playCount = obj.optInt("playCount", 0),
                        lastPlayedAt = if (obj.has("lastPlayedAt") && !obj.isNull("lastPlayedAt")) obj.getLong("lastPlayedAt") else null
                    )
                )
                if (batch.size >= 500) flushSongs()
            }
            flushSongs()

            // 3. Restore monotonic song number sequence
            val finalNextNum = maxOf(nextSongNumber, maxRestoredNum + 1)
            database.sequenceDao().upsertSequence(
                AppSequenceEntity(AppSequenceEntity.KEY_SONG_NUMBER, finalNextNum)
            )

            // 4. Restore song-category links
            val crossRefs = ArrayList<SongCategoryCrossRef>(linksArr.length())
            for (i in 0 until linksArr.length()) {
                val obj = linksArr.getJSONObject(i)
                val songId = songIdByNumber[obj.getInt("songNumber")] ?: continue
                val catId = catIdByNorm[TextNormalizer.normalize(obj.getString("categoryName"))] ?: continue
                crossRefs.add(
                    SongCategoryCrossRef(
                        songId = songId,
                        categoryId = catId,
                        isManual = obj.optBoolean("isManual", false),
                        confidence = obj.optDouble("confidence", 1.0).toFloat()
                    )
                )
            }
            for (chunk in crossRefs.chunked(500)) {
                database.categoryDao().insertCrossRefs(chunk)
            }

            // 5. Restore settings
            val settingEntities = ArrayList<AppSettingEntity>(settingsArr.length())
            for (i in 0 until settingsArr.length()) {
                val obj = settingsArr.getJSONObject(i)
                settingEntities.add(
                    AppSettingEntity(
                        settingKey = obj.getString("key"),
                        settingValue = obj.getString("value")
                    )
                )
            }
            if (settingEntities.isNotEmpty()) {
                database.settingsDao().putSettings(settingEntities)
                restoredSettings = settingEntities.size
            }

            // 6. Restore queue if requested
            val queueEntities = ArrayList<QueueItemEntity>(queueArr.length())
            for (i in 0 until queueArr.length()) {
                val obj = queueArr.getJSONObject(i)
                val songId = songIdByNumber[obj.getInt("songNumber")] ?: continue
                queueEntities.add(
                    QueueItemEntity(
                        songId = songId,
                        position = obj.optInt("position", i),
                        singerName = obj.optString("singerName", ""),
                        addedAt = obj.optLong("addedAt", System.currentTimeMillis())
                    )
                )
            }
            if (queueEntities.isNotEmpty()) {
                database.queueDao().insertQueueItems(queueEntities)
                restoredQueue = queueEntities.size
            }
        }

        val seqNow = database.sequenceDao().getSequence()?.nextValue ?: 1
        BackupStats(
            songCount = restoredSongs,
            categoryCount = restoredCategories,
            queueCount = restoredQueue,
            settingsCount = restoredSettings,
            nextSongNumber = seqNow
        )
    }

    suspend fun exportSettingsOnly(outputStream: OutputStream): Int = withContext(Dispatchers.IO) {
        val settings = database.settingsDao().getAllSettings()
        val root = JSONObject().apply {
            put("app", "KaraokeProSettings")
            put("exportedAt", System.currentTimeMillis())
            put("settings", JSONArray().apply {
                for (st in settings) {
                    put(JSONObject().apply {
                        put("key", st.settingKey)
                        put("value", st.settingValue)
                    })
                }
            })
        }
        OutputStreamWriter(outputStream, Charsets.UTF_8).use { w ->
            w.write(root.toString(2))
            w.flush()
        }
        settings.size
    }

    suspend fun importSettingsOnly(inputStream: InputStream): Int = withContext(Dispatchers.IO) {
        val raw = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(raw)
        require(root.optString("app") in setOf("KaraokeProSettings", "KaraokePro")) {
            "Arquivo de configurações inválido."
        }
        val arr = root.optJSONArray("settings") ?: JSONArray()
        val list = ArrayList<AppSettingEntity>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(AppSettingEntity(obj.getString("key"), obj.getString("value")))
        }
        database.settingsDao().putSettings(list)
        list.size
    }

    /**
     * Flushes WAL journal into the main SQLite file and copies it to [outputStream].
     */
    suspend fun exportSqliteDatabase(outputStream: OutputStream): Long = withContext(Dispatchers.IO) {
        database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").use { it.moveToFirst() }
        val dbFile = context.getDatabasePath(KaraokeDatabase.DATABASE_NAME)
        require(dbFile.exists()) { "Banco de dados local não encontrado." }
        FileInputStream(dbFile).use { fis ->
            fis.copyTo(outputStream)
        }
    }

    /**
     * Validates SQLite header, replaces the local DB file, and tells the caller to reopen DB.
     */
    suspend fun importSqliteDatabase(inputStream: InputStream): Long = withContext(Dispatchers.IO) {
        val tempFile = File(context.cacheDir, "restore_temp.db")
        val bytes = FileOutputStream(tempFile).use { fos ->
            inputStream.copyTo(fos)
        }
        require(bytes > SQLITE_MAGIC.size) { "Arquivo SQLite vazio ou corrompido." }

        val header = ByteArray(SQLITE_MAGIC.size)
        FileInputStream(tempFile).use { it.read(header) }
        require(header.contentEquals(SQLITE_MAGIC)) {
            "O arquivo selecionado não é um banco de dados SQLite válido."
        }

        val dbFile = context.getDatabasePath(KaraokeDatabase.DATABASE_NAME)
        val walFile = File(dbFile.path + "-wal")
        val shmFile = File(dbFile.path + "-shm")

        database.close()
        walFile.delete()
        shmFile.delete()
        tempFile.copyTo(dbFile, overwrite = true)
        tempFile.delete()
        bytes
    }
}
