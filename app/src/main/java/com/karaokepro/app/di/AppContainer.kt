package com.karaokepro.app.di

import android.content.Context
import com.karaokepro.app.data.local.KaraokeDatabase
import com.karaokepro.app.data.repository.LibraryRepository
import com.karaokepro.app.domain.backup.BackupManager
import com.karaokepro.app.domain.export.CatalogExporter
import com.karaokepro.app.domain.importer.LibraryImporter
import com.karaokepro.app.domain.player.ExoPlayerBackend
import com.karaokepro.app.domain.player.ExternalDisplayManager
import com.karaokepro.app.domain.player.KaraokePlaybackEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var database: KaraokeDatabase = KaraokeDatabase.create(appContext)
        private set

    var repository: LibraryRepository = LibraryRepository(database)
        private set

    var importer: LibraryImporter = LibraryImporter(appContext, database)
        private set

    var catalogExporter: CatalogExporter = CatalogExporter(appContext, database)
        private set

    var backupManager: BackupManager = BackupManager(appContext, database)
        private set

    val playbackBackend: ExoPlayerBackend by lazy { ExoPlayerBackend(appContext) }

    private var _playbackEngine: KaraokePlaybackEngine? = null
    val playbackEngine: KaraokePlaybackEngine
        get() = _playbackEngine ?: KaraokePlaybackEngine(
            context = appContext,
            database = database,
            backend = playbackBackend
        ).also { _playbackEngine = it }

    private var _externalDisplayManager: ExternalDisplayManager? = null
    val externalDisplayManager: ExternalDisplayManager
        get() = _externalDisplayManager ?: ExternalDisplayManager(
            context = appContext,
            playbackEngine = playbackEngine
        ).also { _externalDisplayManager = it }

    init {
        appScope.launch {
            database.ensureSeeded()
        }
    }

    /**
     * Reopens the SQLite Room database cleanly after a raw `.db` restore.
     */
    fun reopenDatabaseAfterRestore() {
        database = KaraokeDatabase.create(appContext)
        repository = LibraryRepository(database)
        importer = LibraryImporter(appContext, database)
        catalogExporter = CatalogExporter(appContext, database)
        backupManager = BackupManager(appContext, database)
        _playbackEngine = KaraokePlaybackEngine(
            context = appContext,
            database = database,
            backend = playbackBackend
        )
        _externalDisplayManager = ExternalDisplayManager(
            context = appContext,
            playbackEngine = playbackEngine
        )
        appScope.launch {
            database.ensureSeeded()
        }
    }
}
