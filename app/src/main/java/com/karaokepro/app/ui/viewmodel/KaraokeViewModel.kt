package com.karaokepro.app.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.karaokepro.app.KaraokeApplication
import com.karaokepro.app.data.local.dao.SongDao
import com.karaokepro.app.data.local.model.CategoryWithCount
import com.karaokepro.app.data.local.model.QueueEntryWithSong
import com.karaokepro.app.data.local.model.SongWithCategories
import com.karaokepro.app.domain.export.CatalogExportConfig
import com.karaokepro.app.domain.export.CatalogExportResult
import com.karaokepro.app.domain.export.CatalogFormat
import com.karaokepro.app.domain.export.CatalogSortMode
import com.karaokepro.app.domain.importer.ImportProgress
import com.karaokepro.app.domain.player.ExternalDisplayState
import com.karaokepro.app.domain.player.PlayerUiState
import com.karaokepro.app.domain.util.TextNormalizer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

enum class AppTab(val label: String) {
    HOME("Início"),
    LIBRARY("Biblioteca"),
    CATEGORIES("Categorias"),
    QUEUE("Fila"),
    CATALOG("Catálogo"),
    SETTINGS("Config.")
}

data class LibraryFilterState(
    val query: String = "",
    val categoryId: Long? = null,
    val mediaType: String? = null,
    val sortOrder: SongDao.Companion.SortOrder = SongDao.Companion.SortOrder.NUMBER_ASC,
    val limit: Int = 300
)

data class CatalogUiState(
    val config: CatalogExportConfig = CatalogExportConfig(),
    val isExporting: Boolean = false,
    val lastExport: CatalogExportResult? = null,
    val generatedFiles: List<File> = emptyList()
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class KaraokeViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as KaraokeApplication
    val container get() = app.container

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    // Home quick number entry + quick search
    private val _numberInput = MutableStateFlow("")
    val numberInput: StateFlow<String> = _numberInput.asStateFlow()

    private val _singerNameInput = MutableStateFlow("")
    val singerNameInput: StateFlow<String> = _singerNameInput.asStateFlow()

    private val _homeSearchQuery = MutableStateFlow("")
    val homeSearchQuery: StateFlow<String> = _homeSearchQuery.asStateFlow()

    // Library search & filters
    private val _libraryFilter = MutableStateFlow(LibraryFilterState())
    val libraryFilter: StateFlow<LibraryFilterState> = _libraryFilter.asStateFlow()

    // Catalog UI state
    private val _catalogState = MutableStateFlow(CatalogUiState())
    val catalogState: StateFlow<CatalogUiState> = _catalogState.asStateFlow()

    // Backup & maintenance busy flag
    private val _isBusyTask = MutableStateFlow(false)
    val isBusyTask: StateFlow<Boolean> = _isBusyTask.asStateFlow()

    private val _includeQueueInBackup = MutableStateFlow(true)
    val includeQueueInBackup: StateFlow<Boolean> = _includeQueueInBackup.asStateFlow()

    // One-shot snackbar notifications
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    // Reactive database generation counter so raw SQLite .db restores rebind all Flows live
    private val dbGeneration = MutableStateFlow(0)

    // Reactive streams from database & engines
    val totalSongCount: StateFlow<Int> = dbGeneration
        .flatMapLatest { container.repository.observeTotalSongCount() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val categoriesWithCount: StateFlow<List<CategoryWithCount>> = dbGeneration
        .flatMapLatest { container.repository.observeCategoriesWithCount() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val numberMatchedSong: StateFlow<SongWithCategories?> = combine(dbGeneration, _numberInput) { _, raw -> raw }
        .flatMapLatest { raw ->
            val num = raw.trim().toIntOrNull()
            if (num != null && num > 0) {
                container.repository.observeSongByNumber(num)
            } else {
                flowOf(null)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val homeSearchResults: StateFlow<List<SongWithCategories>> = combine(dbGeneration, _homeSearchQuery) { _, q -> q }
        .debounce(100)
        .flatMapLatest { q ->
            if (q.isBlank()) {
                flowOf(emptyList())
            } else {
                container.repository.observeSearch(
                    query = q,
                    limit = 80
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val librarySongs: StateFlow<List<SongWithCategories>> = combine(dbGeneration, _libraryFilter) { _, filter -> filter }
        .debounce(80)
        .flatMapLatest { filter ->
            container.repository.observeSearch(
                query = filter.query,
                categoryId = filter.categoryId,
                mediaType = filter.mediaType,
                sortOrder = filter.sortOrder,
                limit = filter.limit
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playerState: StateFlow<PlayerUiState> = dbGeneration
        .flatMapLatest { container.playbackEngine.playerState }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerUiState())

    val queue: StateFlow<List<QueueEntryWithSong>> = dbGeneration
        .flatMapLatest { container.playbackEngine.queue }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val importProgress: StateFlow<ImportProgress> = dbGeneration
        .flatMapLatest { container.importer.progress }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ImportProgress())

    val externalDisplayState: StateFlow<ExternalDisplayState> = dbGeneration
        .flatMapLatest { container.externalDisplayManager.state }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExternalDisplayState())

    private var importJob: Job? = null

    init {
        refreshGeneratedCatalogs()
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    // -------------------------------------------------------------------------
    // Home Number Keypad & Quick Search
    // -------------------------------------------------------------------------
    fun appendDigit(digit: String) {
        if (_numberInput.value.length < 7) {
            _numberInput.value += digit
        }
    }

    fun backspaceDigit() {
        val cur = _numberInput.value
        if (cur.isNotEmpty()) {
            _numberInput.value = cur.dropLast(1)
        }
    }

    fun setNumberInput(value: String) {
        _numberInput.value = value.filter { it.isDigit() }.take(7)
    }

    fun clearNumberInput() {
        _numberInput.value = ""
    }

    fun setSingerNameInput(name: String) {
        _singerNameInput.value = name.take(40)
    }

    fun setHomeSearchQuery(q: String) {
        _homeSearchQuery.value = q
    }

    fun enqueueFromNumberInput(playImmediately: Boolean = false) {
        val num = _numberInput.value.trim().toIntOrNull()
        if (num == null || num <= 0) {
            emitMessage("Digite o número de uma música válida.")
            return
        }
        val singer = _singerNameInput.value.trim()
        viewModelScope.launch {
            val song = container.repository.getSongByNumber(num)
            if (song == null) {
                emitMessage("Música nº ${TextNormalizer.formatSongNumber(num)} não encontrada.")
                return@launch
            }
            if (playImmediately) {
                container.playbackEngine.playNow(song, singer)
                emitMessage("Tocando agora: #${song.formattedNumber} - ${song.song.title}")
            } else {
                val hadCurrent = playerState.value.currentSong != null
                container.playbackEngine.enqueueSong(song, singer, autoStartIfIdle = true)
                if (hadCurrent) {
                    emitMessage("Adicionada à fila: #${song.formattedNumber} - ${song.song.title}")
                } else {
                    emitMessage("Iniciando: #${song.formattedNumber} - ${song.song.title}")
                }
            }
            _numberInput.value = ""
            _singerNameInput.value = ""
        }
    }

    /**
     * Direct enqueue by song number from QueueScreen or Fullscreen overlay without altering Home inputs.
     */
    fun enqueueByNumber(songNumber: Int, singerName: String = "") {
        if (songNumber <= 0) {
            emitMessage("Digite um número de música válido.")
            return
        }
        viewModelScope.launch {
            val song = container.repository.getSongByNumber(songNumber)
            if (song == null) {
                emitMessage("Música nº ${TextNormalizer.formatSongNumber(songNumber)} não encontrada.")
                return@launch
            }
            val hadCurrent = playerState.value.currentSong != null
            container.playbackEngine.enqueueSong(song, singerName.trim(), autoStartIfIdle = true)
            if (hadCurrent) {
                emitMessage("Adicionada à fila: #${song.formattedNumber} - ${song.song.title}")
            } else {
                emitMessage("Iniciando: #${song.formattedNumber} - ${song.song.title}")
            }
        }
    }

    // -------------------------------------------------------------------------
    // Playback & Queue Controls
    // -------------------------------------------------------------------------
    fun enqueueSong(song: SongWithCategories, singerName: String = _singerNameInput.value.trim()) {
        viewModelScope.launch {
            val hadCurrent = playerState.value.currentSong != null
            container.playbackEngine.enqueueSong(song, singerName, autoStartIfIdle = true)
            if (hadCurrent) {
                emitMessage("Na fila: #${song.formattedNumber} - ${song.song.title}")
            } else {
                emitMessage("Tocando: #${song.formattedNumber} - ${song.song.title}")
            }
        }
    }

    fun playSongNow(song: SongWithCategories, singerName: String = _singerNameInput.value.trim()) {
        viewModelScope.launch {
            container.playbackEngine.playNow(song, singerName)
            emitMessage("Tocando agora: #${song.formattedNumber} - ${song.song.title}")
        }
    }

    fun playQueueItemNow(queueItemId: Long) {
        viewModelScope.launch {
            container.playbackEngine.playQueueItemNow(queueItemId)
        }
    }

    fun removeFromQueue(queueItemId: Long) {
        viewModelScope.launch {
            container.playbackEngine.removeFromQueue(queueItemId)
        }
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            container.playbackEngine.moveQueueItem(fromIndex, toIndex)
        }
    }

    fun clearQueue() {
        viewModelScope.launch {
            container.playbackEngine.clearQueue()
            emitMessage("Fila de espera limpa.")
        }
    }

    fun togglePlayPause() = container.playbackEngine.togglePlayPause()

    fun skipNext() {
        viewModelScope.launch {
            val advanced = container.playbackEngine.skipNext()
            if (!advanced) {
                emitMessage("Fim da fila de espera.")
            }
        }
    }

    fun skipPrevious() {
        viewModelScope.launch {
            container.playbackEngine.skipPrevious()
        }
    }

    fun seekTo(ms: Long) = container.playbackEngine.seekTo(ms)
    fun setVolume(volume: Float) = container.playbackEngine.setVolume(volume)
    fun cycleRepeatMode() {
        val mode = container.playbackEngine.cycleRepeatMode()
        val label = when (mode) {
            com.karaokepro.app.domain.player.QueueRepeatMode.OFF -> "Repetição desativada"
            com.karaokepro.app.domain.player.QueueRepeatMode.REPEAT_ONE -> "Repetir música atual"
            com.karaokepro.app.domain.player.QueueRepeatMode.REPEAT_QUEUE -> "Repetir fila completa"
        }
        emitMessage(label)
    }

    fun setFullscreen(fullscreen: Boolean) = container.playbackEngine.setFullscreen(fullscreen)
    fun dismissPlayerError() = container.playbackEngine.dismissError()

    fun setHdmiEnabled(enabled: Boolean) {
        container.externalDisplayManager.setEnabled(enabled)
    }

    fun refreshHdmiDisplays() {
        container.externalDisplayManager.refreshExternalDisplay()
        val st = externalDisplayState.value
        if (st.isDisplayConnected) {
            emitMessage("Tela externa detectada: ${st.displayName}")
        } else {
            emitMessage("Nenhuma TV/HDMI conectada no momento.")
        }
    }

    // -------------------------------------------------------------------------
    // Library Filtering, Editing & Categories
    // -------------------------------------------------------------------------
    fun updateLibraryQuery(query: String) {
        _libraryFilter.update { it.copy(query = query, limit = 300) }
    }

    fun selectLibraryCategory(categoryId: Long?) {
        _libraryFilter.update { it.copy(categoryId = categoryId, limit = 300) }
    }

    fun selectLibraryMediaType(mediaType: String?) {
        _libraryFilter.update { it.copy(mediaType = mediaType, limit = 300) }
    }

    fun selectLibrarySort(sortOrder: SongDao.Companion.SortOrder) {
        _libraryFilter.update { it.copy(sortOrder = sortOrder) }
    }

    fun loadMoreLibrarySongs() {
        _libraryFilter.update { it.copy(limit = it.limit + 300) }
    }

    fun openCategoryInLibrary(categoryId: Long) {
        _libraryFilter.update {
            it.copy(categoryId = categoryId, query = "", limit = 300)
        }
        _selectedTab.value = AppTab.LIBRARY
    }

    fun updateSong(
        songId: Long,
        title: String,
        artist: String,
        album: String,
        year: Int?,
        categoryIds: List<Long>
    ) {
        viewModelScope.launch {
            val ok = container.repository.updateSongDetails(songId, title, artist, album, year, categoryIds)
            if (ok) emitMessage("Música atualizada (número preservado).")
        }
    }

    fun deleteSong(songId: Long) {
        viewModelScope.launch {
            container.repository.deleteSong(songId)
            emitMessage("Música removida da biblioteca.")
        }
    }

    fun createCategory(name: String, colorHex: String) {
        viewModelScope.launch {
            val res = container.repository.createCategory(name, colorHex)
            res.onSuccess {
                emitMessage("Categoria \"${it.name}\" criada com sucesso.")
            }.onFailure {
                emitMessage(it.message ?: "Erro ao criar categoria.")
            }
        }
    }

    fun deleteCategory(categoryId: Long) {
        viewModelScope.launch {
            container.repository.deleteCustomCategory(categoryId)
            emitMessage("Categoria removida.")
        }
    }

    fun reclassifyLibrary(onlyUnidentified: Boolean) {
        if (_isBusyTask.value) return
        viewModelScope.launch {
            _isBusyTask.value = true
            try {
                val updated = container.importer.reclassifyLibrary(onlyUnidentified)
                emitMessage("Classificação concluída: $updated música(s) atualizada(s).")
            } finally {
                _isBusyTask.value = false
            }
        }
    }

    fun rebuildSearchIndex() {
        if (_isBusyTask.value) return
        viewModelScope.launch {
            _isBusyTask.value = true
            try {
                val count = container.repository.rebuildSearchIndex()
                emitMessage("Índice de busca reconstruído para $count música(s).")
            } finally {
                _isBusyTask.value = false
            }
        }
    }

    // -------------------------------------------------------------------------
    // Music Import (Files, Folder/SD Card, Device MediaStore)
    // -------------------------------------------------------------------------
    fun importFiles(uris: List<Uri>) {
        if (uris.isEmpty()) return
        uris.forEach { uri ->
            try {
                app.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Throwable) {
            }
        }
        importJob?.cancel()
        importJob = viewModelScope.launch {
            val summary = container.importer.importFiles(uris)
            emitMessage("Importadas ${summary.imported} música(s) (${summary.duplicates} duplicadas).")
        }
    }

    fun importFolder(treeUri: Uri) {
        try {
            app.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Throwable) {
        }
        importJob?.cancel()
        importJob = viewModelScope.launch {
            val summary = container.importer.importFolderTree(treeUri)
            emitMessage("Pasta importada: ${summary.imported} nova(s), ${summary.duplicates} duplicada(s).")
        }
    }

    fun importDeviceMediaStore() {
        importJob?.cancel()
        importJob = viewModelScope.launch {
            val summary = container.importer.importFromDeviceMediaStore(includeAudio = true, includeVideo = true)
            emitMessage("Dispositivo escaneado: ${summary.imported} nova(s), ${summary.duplicates} duplicada(s).")
        }
    }

    fun cancelImport() {
        importJob?.cancel()
    }

    // -------------------------------------------------------------------------
    // Catalog Generation (PDF, Excel, CSV)
    // -------------------------------------------------------------------------
    fun updateCatalogConfig(transform: (CatalogExportConfig) -> CatalogExportConfig) {
        _catalogState.update { it.copy(config = transform(it.config)) }
    }

    fun generateCatalogInternal() {
        if (_catalogState.value.isExporting) return
        viewModelScope.launch {
            _catalogState.update { it.copy(isExporting = true) }
            try {
                val res = container.catalogExporter.exportToFile(_catalogState.value.config)
                _catalogState.update {
                    it.copy(
                        isExporting = false,
                        lastExport = res,
                        generatedFiles = container.catalogExporter.listGeneratedCatalogs()
                    )
                }
                emitMessage("Catálogo ${res.format.extension.uppercase()} gerado com ${res.songCount} músicas (${res.pageCount} pág.).")
            } catch (e: Throwable) {
                _catalogState.update { it.copy(isExporting = false) }
                emitMessage("Erro ao gerar catálogo: ${e.message}")
            }
        }
    }

    fun exportCatalogToUri(uri: Uri) {
        viewModelScope.launch {
            _catalogState.update { it.copy(isExporting = true) }
            try {
                val config = _catalogState.value.config
                val (count, pages) = app.contentResolver.openOutputStream(uri)?.use { os ->
                    container.catalogExporter.exportToStream(config, os)
                } ?: (0 to 0)
                _catalogState.update { it.copy(isExporting = false) }
                emitMessage("Catálogo salvo com sucesso ($count músicas, $pages pág.).")
            } catch (e: Throwable) {
                _catalogState.update { it.copy(isExporting = false) }
                emitMessage("Erro ao salvar catálogo: ${e.message}")
            }
        }
    }

    fun deleteCatalogFile(file: File) {
        file.delete()
        refreshGeneratedCatalogs()
    }

    fun refreshGeneratedCatalogs() {
        _catalogState.update {
            it.copy(generatedFiles = container.catalogExporter.listGeneratedCatalogs())
        }
    }

    // -------------------------------------------------------------------------
    // Backup & Restore (JSON Library, Settings, Raw SQLite .db)
    // -------------------------------------------------------------------------
    fun setIncludeQueueInBackup(include: Boolean) {
        _includeQueueInBackup.value = include
    }

    fun exportBackupJson(uri: Uri) {
        viewModelScope.launch {
            _isBusyTask.value = true
            try {
                val stats = app.contentResolver.openOutputStream(uri)?.use { os ->
                    container.backupManager.exportLibraryBackup(os, includeQueue = _includeQueueInBackup.value)
                }
                if (stats != null) {
                    emitMessage("Backup salvo: ${stats.songCount} músicas, ${stats.categoryCount} categorias, ${stats.queueCount} na fila.")
                }
            } catch (e: Throwable) {
                emitMessage("Erro no backup: ${e.message}")
            } finally {
                _isBusyTask.value = false
            }
        }
    }

    fun restoreBackupJson(uri: Uri) {
        viewModelScope.launch {
            _isBusyTask.value = true
            try {
                val stats = app.contentResolver.openInputStream(uri)?.use { ins ->
                    container.backupManager.restoreLibraryBackup(ins, restoreQueue = _includeQueueInBackup.value)
                }
                if (stats != null) {
                    emitMessage("Biblioteca restaurada: ${stats.songCount} músicas (próximo nº: ${stats.nextSongNumber}).")
                }
            } catch (e: Throwable) {
                emitMessage("Erro ao restaurar backup: ${e.message}")
            } finally {
                _isBusyTask.value = false
            }
        }
    }

    fun exportSettingsJson(uri: Uri) {
        viewModelScope.launch {
            _isBusyTask.value = true
            try {
                val count = app.contentResolver.openOutputStream(uri)?.use { os ->
                    container.backupManager.exportSettingsOnly(os)
                } ?: 0
                emitMessage("Configurações exportadas ($count itens).")
            } catch (e: Throwable) {
                emitMessage("Erro ao exportar configurações: ${e.message}")
            } finally {
                _isBusyTask.value = false
            }
        }
    }

    fun importSettingsJson(uri: Uri) {
        viewModelScope.launch {
            _isBusyTask.value = true
            try {
                val count = app.contentResolver.openInputStream(uri)?.use { ins ->
                    container.backupManager.importSettingsOnly(ins)
                } ?: 0
                emitMessage("Configurações importadas ($count itens).")
            } catch (e: Throwable) {
                emitMessage("Erro ao importar configurações: ${e.message}")
            } finally {
                _isBusyTask.value = false
            }
        }
    }

    fun exportSqliteDb(uri: Uri) {
        viewModelScope.launch {
            _isBusyTask.value = true
            try {
                val bytes = app.contentResolver.openOutputStream(uri)?.use { os ->
                    container.backupManager.exportSqliteDatabase(os)
                } ?: 0L
                emitMessage("Banco SQLite exportado (${bytes / 1024} KB).")
            } catch (e: Throwable) {
                emitMessage("Erro ao exportar banco: ${e.message}")
            } finally {
                _isBusyTask.value = false
            }
        }
    }

    fun importSqliteDb(uri: Uri) {
        viewModelScope.launch {
            _isBusyTask.value = true
            try {
                val bytes = app.contentResolver.openInputStream(uri)?.use { ins ->
                    container.backupManager.importSqliteDatabase(ins)
                } ?: 0L
                container.reopenDatabaseAfterRestore()
                dbGeneration.value++
                emitMessage("Banco SQLite restaurado (${bytes / 1024} KB) e recarregado com sucesso!")
            } catch (e: Throwable) {
                emitMessage("Erro ao importar banco SQLite: ${e.message}")
            } finally {
                _isBusyTask.value = false
            }
        }
    }

    fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }
}
