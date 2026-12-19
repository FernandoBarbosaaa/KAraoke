package com.karaokepro.app.domain.importer

import android.content.ContentUris
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.documentfile.provider.DocumentFile
import androidx.room.withTransaction
import com.karaokepro.app.data.local.KaraokeDatabase
import com.karaokepro.app.data.local.entity.CategoryEntity
import com.karaokepro.app.data.local.entity.SongCategoryCrossRef
import com.karaokepro.app.data.local.entity.SongEntity
import com.karaokepro.app.domain.classifier.AudioCharacteristics
import com.karaokepro.app.domain.classifier.RhythmClassifier
import com.karaokepro.app.domain.util.TextNormalizer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

data class MediaImportDescriptor(
    val uriString: String,
    val fileName: String,
    val filePath: String = "",
    val fileSize: Long = 0L,
    val mimeType: String? = null,
    val titleOverride: String? = null,
    val artistOverride: String? = null,
    val albumOverride: String = "",
    val rawGenreOverride: String = "",
    val durationMsOverride: Long = 0L,
    val yearOverride: Int? = null,
    val videoWidth: Int = 0,
    val videoHeight: Int = 0,
    val lyricsUri: String? = null,
    val skipDeepMetadataExtraction: Boolean = false
)

data class ImportProgress(
    val isRunning: Boolean = false,
    val phase: String = "",
    val totalDiscovered: Int = 0,
    val processed: Int = 0,
    val importedCount: Int = 0,
    val duplicateCount: Int = 0,
    val skippedUnsupportedCount: Int = 0,
    val errorCount: Int = 0,
    val lastCompletedMessage: String? = null
) {
    val fraction: Float
        get() = if (totalDiscovered > 0) (processed.toFloat() / totalDiscovered.toFloat()).coerceIn(0f, 1f) else 0f
}

data class ImportSummary(
    val discovered: Int,
    val imported: Int,
    val duplicates: Int,
    val skippedUnsupported: Int,
    val errors: Int,
    val durationMs: Long
)

/**
 * High-performance background music importer designed for 10,000+ songs.
 *
 * - Supports individual files, recursive SAF folders (internal + SD card), MediaStore device scan,
 *   and direct batch descriptor imports.
 * - Deduplicates by URI and normalized content fingerprint.
 * - Assigns permanent, collision-free sequential song numbers via [SequenceDao].
 * - Automatically classifies rhythms with [RhythmClassifier] (falling back to "Não identificado").
 * - Commits in 500-song transactional chunks for fast, non-blocking operation.
 */
class LibraryImporter(
    private val context: Context,
    private val database: KaraokeDatabase
) {
    private val _progress = MutableStateFlow(ImportProgress())
    val progress: StateFlow<ImportProgress> = _progress.asStateFlow()

    companion object {
        private const val CHUNK_SIZE = 500
    }

    suspend fun importFiles(uris: List<Uri>): ImportSummary = withContext(Dispatchers.IO) {
        _progress.value = ImportProgress(isRunning = true, phase = "Lendo arquivos selecionados...", totalDiscovered = uris.size)
        val descriptors = uris.mapNotNull { uri ->
            val info = queryOpenableInfo(uri)
            val name = info.first
            val size = info.second
            val mime = context.contentResolver.getType(uri)
            if (MediaFileParser.isSupportedMediaFile(name, mime)) {
                MediaImportDescriptor(
                    uriString = uri.toString(),
                    fileName = name,
                    filePath = uri.path.orEmpty(),
                    fileSize = size,
                    mimeType = mime
                )
            } else {
                null
            }
        }
        importDescriptors(descriptors, skippedInitial = uris.size - descriptors.size)
    }

    /**
     * Recursively scans a SAF folder tree (works on both Internal Storage and SD Cards).
     * Automatically pairs sidecar `.lrc` lyrics files in the same folder!
     */
    suspend fun importFolderTree(treeUri: Uri): ImportSummary = withContext(Dispatchers.IO) {
        _progress.value = ImportProgress(isRunning = true, phase = "Escaneando pasta e subpastas...")
        val root = DocumentFile.fromTreeUri(context, treeUri)
            ?: return@withContext ImportSummary(0, 0, 0, 0, 1, 0L).also {
                _progress.value = ImportProgress(isRunning = false, errorCount = 1, lastCompletedMessage = "Não foi possível abrir a pasta selecionada.")
            }

        val discovered = ArrayList<MediaImportDescriptor>(1024)
        var unsupported = 0
        val stack = ArrayDeque<Pair<DocumentFile, String>>()
        stack.add(root to (root.name ?: ""))

        while (stack.isNotEmpty()) {
            currentCoroutineContext().ensureActive()
            val (dir, relPath) = stack.removeLast()
            val children = try {
                dir.listFiles()
            } catch (_: Throwable) {
                emptyArray()
            }

            // Index sidecar .lrc lyrics files in this folder by lowercase base name
            val lyricsByBase = HashMap<String, String>()
            for (child in children) {
                val cName = child.name ?: continue
                if (!child.isDirectory && cName.endsWith(".lrc", ignoreCase = true)) {
                    val base = cName.substringBeforeLast('.').lowercase()
                    lyricsByBase[base] = child.uri.toString()
                }
            }

            for (child in children) {
                currentCoroutineContext().ensureActive()
                val cName = child.name ?: continue
                val childPath = if (relPath.isBlank()) cName else "$relPath/$cName"
                if (child.isDirectory) {
                    stack.add(child to childPath)
                } else if (MediaFileParser.isSupportedMediaFile(cName, child.type)) {
                    val base = cName.substringBeforeLast('.').lowercase()
                    discovered.add(
                        MediaImportDescriptor(
                            uriString = child.uri.toString(),
                            fileName = cName,
                            filePath = childPath,
                            fileSize = child.length(),
                            mimeType = child.type,
                            lyricsUri = lyricsByBase[base]
                        )
                    )
                    if (discovered.size % 100 == 0) {
                        _progress.value = _progress.value.copy(
                            phase = "Encontradas ${discovered.size} músicas...",
                            totalDiscovered = discovered.size
                        )
                    }
                } else {
                    if (!cName.endsWith(".lrc", ignoreCase = true)) {
                        unsupported++
                    }
                }
            }
        }

        // For very large folder imports (>250 files, e.g. 5,000-10,000 songs on SD card),
        // use turbo filename/path metadata parsing so the import finishes in seconds without SAF I/O stalls.
        val useTurboMode = discovered.size > 250
        val finalDescriptors = if (useTurboMode) {
            discovered.map { it.copy(skipDeepMetadataExtraction = true) }
        } else {
            discovered
        }

        importDescriptors(finalDescriptors, skippedInitial = unsupported)
    }

    /**
     * Scans all Audio and Video files indexed by Android MediaStore across Internal Storage
     * and mounted SD Cards.
     */
    suspend fun importFromDeviceMediaStore(
        includeAudio: Boolean = true,
        includeVideo: Boolean = true
    ): ImportSummary = withContext(Dispatchers.IO) {
        _progress.value = ImportProgress(isRunning = true, phase = "Escaneando armazenamento interno e cartão SD...")
        val discovered = ArrayList<MediaImportDescriptor>(2048)

        if (includeVideo) {
            queryMediaStoreCollection(
                collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                isVideo = true,
                output = discovered
            )
        }
        if (includeAudio) {
            queryMediaStoreCollection(
                collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                isVideo = false,
                output = discovered
            )
        }

        importDescriptors(discovered)
    }

    private suspend fun queryMediaStoreCollection(
        collection: Uri,
        isVideo: Boolean,
        output: MutableList<MediaImportDescriptor>
    ) {
        val projection = mutableListOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.MIME_TYPE,
            MediaStore.MediaColumns.DURATION,
            MediaStore.MediaColumns.TITLE,
            MediaStore.MediaColumns.ARTIST,
            MediaStore.MediaColumns.ALBUM
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            projection.add(MediaStore.MediaColumns.RELATIVE_PATH)
        } else {
            @Suppress("DEPRECATION")
            projection.add(MediaStore.MediaColumns.DATA)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            projection.add(MediaStore.MediaColumns.GENRE)
            projection.add(MediaStore.MediaColumns.YEAR)
        }
        if (isVideo) {
            projection.add(MediaStore.Video.VideoColumns.WIDTH)
            projection.add(MediaStore.Video.VideoColumns.HEIGHT)
        }

        val cursor: Cursor? = try {
            context.contentResolver.query(collection, projection.toTypedArray(), null, null, null)
        } catch (_: Throwable) {
            null
        }

        cursor?.use { c ->
            val idIdx = c.getColumnIndex(MediaStore.MediaColumns._ID)
            val nameIdx = c.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
            val sizeIdx = c.getColumnIndex(MediaStore.MediaColumns.SIZE)
            val mimeIdx = c.getColumnIndex(MediaStore.MediaColumns.MIME_TYPE)
            val durIdx = c.getColumnIndex(MediaStore.MediaColumns.DURATION)
            val titleIdx = c.getColumnIndex(MediaStore.MediaColumns.TITLE)
            val artistIdx = c.getColumnIndex(MediaStore.MediaColumns.ARTIST)
            val albumIdx = c.getColumnIndex(MediaStore.MediaColumns.ALBUM)
            val pathIdx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                c.getColumnIndex(MediaStore.MediaColumns.RELATIVE_PATH)
            } else {
                @Suppress("DEPRECATION")
                c.getColumnIndex(MediaStore.MediaColumns.DATA)
            }
            val genreIdx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) c.getColumnIndex(MediaStore.MediaColumns.GENRE) else -1
            val yearIdx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) c.getColumnIndex(MediaStore.MediaColumns.YEAR) else -1
            val widthIdx = if (isVideo) c.getColumnIndex(MediaStore.Video.VideoColumns.WIDTH) else -1
            val heightIdx = if (isVideo) c.getColumnIndex(MediaStore.Video.VideoColumns.HEIGHT) else -1

            while (c.moveToNext()) {
                currentCoroutineContext().ensureActive()
                val id = if (idIdx >= 0) c.getLong(idIdx) else continue
                val name = (if (nameIdx >= 0) c.getString(nameIdx) else null) ?: continue
                val mime = if (mimeIdx >= 0) c.getString(mimeIdx) else null
                if (!MediaFileParser.isSupportedMediaFile(name, mime)) continue

                val contentUri = ContentUris.withAppendedId(collection, id)
                val size = if (sizeIdx >= 0) c.getLong(sizeIdx) else 0L
                val duration = if (durIdx >= 0) c.getLong(durIdx) else 0L
                val rawTitle = if (titleIdx >= 0) c.getString(titleIdx)?.trim() else null
                val rawArtist = if (artistIdx >= 0) c.getString(artistIdx)?.trim() else null
                val album = if (albumIdx >= 0) c.getString(albumIdx)?.trim().orEmpty() else ""
                val relPath = if (pathIdx >= 0) c.getString(pathIdx).orEmpty() else ""
                val genre = if (genreIdx >= 0) c.getString(genreIdx)?.trim().orEmpty() else ""
                val year = if (yearIdx >= 0) c.getInt(yearIdx).takeIf { it in 1950..2035 } else null
                val width = if (widthIdx >= 0) c.getInt(widthIdx) else 0
                val height = if (heightIdx >= 0) c.getInt(heightIdx) else 0

                val cleanArtist = rawArtist?.takeUnless {
                    it.equals("<unknown>", ignoreCase = true) || it.isBlank()
                }
                val cleanTitle = rawTitle?.takeUnless { it.isBlank() }

                output.add(
                    MediaImportDescriptor(
                        uriString = contentUri.toString(),
                        fileName = name,
                        filePath = if (relPath.endsWith("/")) "$relPath$name" else "$relPath/$name",
                        fileSize = size,
                        mimeType = mime,
                        titleOverride = cleanTitle,
                        artistOverride = cleanArtist,
                        albumOverride = album,
                        rawGenreOverride = genre,
                        durationMsOverride = duration,
                        yearOverride = year,
                        videoWidth = width,
                        videoHeight = height,
                        // MediaStore already gave us title/artist/duration/genre cleanly; skip slow retriever!
                        skipDeepMetadataExtraction = true
                    )
                )
            }
        }
    }

    /**
     * Core high-throughput batch import routine.
     * Handles 10,000+ songs cleanly in chunks of [CHUNK_SIZE], detecting duplicates,
     * allocating permanent monotonic numbers, and auto-classifying rhythms.
     */
    suspend fun importDescriptors(
        descriptors: List<MediaImportDescriptor>,
        skippedInitial: Int = 0
    ): ImportSummary = withContext(Dispatchers.IO) {
        val startMs = System.currentTimeMillis()
        database.ensureSeeded()

        val songDao = database.songDao()
        val categoryDao = database.categoryDao()
        val sequenceDao = database.sequenceDao()

        val existingUris = HashSet<String>(songDao.getAllFileUris())
        val existingFingerprints = HashSet<String>(songDao.getAllContentFingerprints())
        val categoriesByNorm = categoryDao.getAllCategories()
            .associateBy { it.normalizedName }
            .toMutableMap()
        val unidentifiedCategory = categoryDao.getUnidentifiedCategory()
            ?: categoriesByNorm[TextNormalizer.normalize(CategoryEntity.UNIDENTIFIED_NAME)]!!

        var processed = 0
        var imported = 0
        var duplicates = 0
        var unsupported = skippedInitial
        var errors = 0
        val total = descriptors.size

        _progress.value = ImportProgress(
            isRunning = true,
            phase = "Importando $total músicas...",
            totalDiscovered = total
        )

        try {
            val chunks = descriptors.chunked(CHUNK_SIZE)
            for (chunk in chunks) {
                currentCoroutineContext().ensureActive()

                data class PreparedSong(
                    val entityWithoutNumber: SongEntity,
                    val categoryIds: List<Pair<Long, Float>>
                )

                val preparedBatch = ArrayList<PreparedSong>(chunk.size)

                for (desc in chunk) {
                    currentCoroutineContext().ensureActive()
                    processed++

                    if (!MediaFileParser.isSupportedMediaFile(desc.fileName, desc.mimeType)) {
                        unsupported++
                        continue
                    }

                    // Fast duplicate check by URI
                    if (existingUris.contains(desc.uriString)) {
                        duplicates++
                        continue
                    }

                    try {
                        val parsed = if (desc.skipDeepMetadataExtraction) {
                            val (fnTitle, fnArtist) = MediaFileParser.parseFromFilename(desc.fileName)
                            val ext = MediaFileParser.extractExtension(desc.fileName)
                            val mediaType = MediaFileParser.detectMediaType(desc.fileName, desc.mimeType)
                            ParsedMediaMetadata(
                                title = desc.titleOverride?.takeIf { it.isNotBlank() } ?: fnTitle,
                                artist = desc.artistOverride?.takeIf { it.isNotBlank() } ?: fnArtist,
                                album = desc.albumOverride,
                                rawGenre = desc.rawGenreOverride,
                                durationMs = desc.durationMsOverride,
                                year = desc.yearOverride,
                                videoWidth = desc.videoWidth,
                                videoHeight = desc.videoHeight,
                                mediaType = mediaType,
                                mimeType = desc.mimeType?.takeIf { it.isNotBlank() }
                                    ?: MediaFileParser.inferMimeType(ext, mediaType),
                                extension = ext
                            )
                        } else {
                            val extracted = MediaFileParser.extractMetadata(
                                context = context,
                                uri = Uri.parse(desc.uriString),
                                fileName = desc.fileName,
                                mimeTypeHint = desc.mimeType
                            )
                            extracted.copy(
                                title = desc.titleOverride?.takeIf { it.isNotBlank() } ?: extracted.title,
                                artist = desc.artistOverride?.takeIf { it.isNotBlank() } ?: extracted.artist,
                                album = desc.albumOverride.ifBlank { extracted.album },
                                rawGenre = desc.rawGenreOverride.ifBlank { extracted.rawGenre },
                                durationMs = if (desc.durationMsOverride > 0L) desc.durationMsOverride else extracted.durationMs,
                                year = desc.yearOverride ?: extracted.year
                            )
                        }

                        val fingerprint = TextNormalizer.buildContentFingerprint(
                            title = parsed.title,
                            artist = parsed.artist,
                            fileSize = desc.fileSize,
                            durationMs = parsed.durationMs
                        )

                        if (existingFingerprints.contains(fingerprint)) {
                            duplicates++
                            continue
                        }

                        val classification = RhythmClassifier.classify(
                            title = parsed.title,
                            artist = parsed.artist,
                            rawGenre = parsed.rawGenre,
                            filePath = desc.filePath,
                            year = parsed.year,
                            audio = AudioCharacteristics(
                                durationMs = parsed.durationMs,
                                bitrateBps = parsed.bitrateBps
                            )
                        )

                        val resolvedCatIds = classification.matches.mapNotNull { match ->
                            val cat = categoriesByNorm[TextNormalizer.normalize(match.categoryName)]
                            cat?.let { it.id to match.confidence }
                        }.ifEmpty {
                            listOf(unidentifiedCategory.id to 0f)
                        }

                        val normTitle = TextNormalizer.normalize(parsed.title)
                        val normArtist = TextNormalizer.normalize(parsed.artist)

                        val placeholderEntity = SongEntity(
                            songNumber = 0, // allocated atomically inside transaction
                            title = parsed.title,
                            artist = parsed.artist,
                            album = parsed.album,
                            durationMs = parsed.durationMs,
                            fileUri = desc.uriString,
                            filePath = desc.filePath,
                            fileName = desc.fileName,
                            fileSize = desc.fileSize,
                            fileExtension = parsed.extension,
                            mediaType = parsed.mediaType,
                            mimeType = parsed.mimeType,
                            videoWidth = parsed.videoWidth,
                            videoHeight = parsed.videoHeight,
                            year = parsed.year,
                            rawGenre = parsed.rawGenre,
                            lyricsUri = desc.lyricsUri,
                            contentFingerprint = fingerprint,
                            normalizedTitle = normTitle,
                            normalizedArtist = normArtist,
                            normalizedSearch = "",
                            addedAt = System.currentTimeMillis()
                        )

                        existingUris.add(desc.uriString)
                        existingFingerprints.add(fingerprint)
                        preparedBatch.add(PreparedSong(placeholderEntity, resolvedCatIds))
                    } catch (ce: CancellationException) {
                        throw ce
                    } catch (_: Throwable) {
                        errors++
                    }
                }

                // Commit the entire chunk atomically in one SQLite transaction
                if (preparedBatch.isNotEmpty()) {
                    database.withTransaction {
                        val currentMax = songDao.getMaxSongNumber() ?: 0
                        val numberRange = sequenceDao.allocateSongNumbers(preparedBatch.size, currentMax)
                        var nextNum = numberRange.first

                        val entitiesToInsert = preparedBatch.map { prep ->
                            val assignedNum = nextNum++
                            val e = prep.entityWithoutNumber
                            e.copy(
                                songNumber = assignedNum,
                                normalizedSearch = TextNormalizer.buildSearchBlob(
                                    songNumber = assignedNum,
                                    title = e.title,
                                    artist = e.artist,
                                    album = e.album,
                                    rawGenre = e.rawGenre,
                                    fileName = e.fileName
                                )
                            )
                        }

                        val insertedIds = songDao.insertSongs(entitiesToInsert)
                        val crossRefs = ArrayList<SongCategoryCrossRef>(preparedBatch.size * 2)

                        insertedIds.forEachIndexed { idx, rowId ->
                            if (rowId > 0L) {
                                imported++
                                for ((catId, confidence) in preparedBatch[idx].categoryIds) {
                                    crossRefs.add(
                                        SongCategoryCrossRef(
                                            songId = rowId,
                                            categoryId = catId,
                                            isManual = false,
                                            confidence = confidence
                                        )
                                    )
                                }
                            } else {
                                duplicates++
                            }
                        }

                        if (crossRefs.isNotEmpty()) {
                            categoryDao.insertCrossRefs(crossRefs)
                        }
                    }
                }

                _progress.value = ImportProgress(
                    isRunning = true,
                    phase = "Importando músicas ($processed / $total)...",
                    totalDiscovered = total,
                    processed = processed,
                    importedCount = imported,
                    duplicateCount = duplicates,
                    skippedUnsupportedCount = unsupported,
                    errorCount = errors
                )
            }

            val elapsed = System.currentTimeMillis() - startMs
            val msg = buildString {
                append("Importação concluída: $imported nova(s)")
                if (duplicates > 0) append(", $duplicates duplicada(s) ignorada(s)")
                if (unsupported > 0) append(", $unsupported não suportado(s)")
                if (errors > 0) append(", $errors erro(s)")
            }

            _progress.value = ImportProgress(
                isRunning = false,
                phase = "Concluído",
                totalDiscovered = total,
                processed = processed,
                importedCount = imported,
                duplicateCount = duplicates,
                skippedUnsupportedCount = unsupported,
                errorCount = errors,
                lastCompletedMessage = msg
            )

            ImportSummary(
                discovered = total,
                imported = imported,
                duplicates = duplicates,
                skippedUnsupported = unsupported,
                errors = errors,
                durationMs = elapsed
            )
        } catch (ce: CancellationException) {
            _progress.value = _progress.value.copy(
                isRunning = false,
                phase = "Cancelado",
                lastCompletedMessage = "Importação cancelada ($imported músicas salvas)."
            )
            throw ce
        }
    }

    /**
     * Re-runs the intelligent classifier across unidentified songs (or all songs without manual override).
     */
    suspend fun reclassifyLibrary(onlyUnidentified: Boolean = true): Int = withContext(Dispatchers.IO) {
        database.ensureSeeded()
        val songDao = database.songDao()
        val categoryDao = database.categoryDao()

        val categoriesByNorm = categoryDao.getAllCategories().associateBy { it.normalizedName }
        val unidentified = categoryDao.getUnidentifiedCategory() ?: return@withContext 0

        val manualSongIds = categoryDao.getAllCrossRefs()
            .filter { it.isManual }
            .map { it.songId }
            .toHashSet()

        val targets = if (onlyUnidentified) {
            songDao.getUnidentifiedSongs()
        } else {
            songDao.getAllSongsWithCategories()
        }

        var updatedCount = 0
        for (chunk in targets.chunked(CHUNK_SIZE)) {
            database.withTransaction {
                for (item in chunk) {
                    val song = item.song
                    if (!onlyUnidentified && song.id in manualSongIds) continue

                    val result = RhythmClassifier.classify(
                        title = song.title,
                        artist = song.artist,
                        rawGenre = song.rawGenre,
                        filePath = song.filePath,
                        year = song.year
                    )

                    val catIds = result.matches.mapNotNull { m ->
                        categoriesByNorm[TextNormalizer.normalize(m.categoryName)]?.id
                    }.ifEmpty { listOf(unidentified.id) }

                    val currentIds = item.categories.map { it.id }.toSet()
                    if (catIds.toSet() != currentIds) {
                        categoryDao.replaceSongCategories(
                            songId = song.id,
                            categoryIds = catIds,
                            isManual = false,
                            confidence = result.matches.firstOrNull()?.confidence ?: 0f
                        )
                        updatedCount++
                    }
                }
            }
        }
        updatedCount
    }

    fun clearCompletedMessage() {
        _progress.value = _progress.value.copy(lastCompletedMessage = null)
    }

    private fun queryOpenableInfo(uri: Uri): Pair<String, Long> {
        var name = uri.lastPathSegment?.substringAfterLast('/') ?: "musica"
        var size = 0L
        try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val nIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sIdx = c.getColumnIndex(OpenableColumns.SIZE)
                    if (nIdx >= 0) {
                        c.getString(nIdx)?.takeIf { it.isNotBlank() }?.let { name = it }
                    }
                    if (sIdx >= 0 && !c.isNull(sIdx)) {
                        size = c.getLong(sIdx)
                    }
                }
            }
        } catch (_: Throwable) {
        }
        return name to size
    }
}
