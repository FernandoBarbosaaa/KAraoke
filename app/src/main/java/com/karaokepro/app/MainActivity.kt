package com.karaokepro.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karaokepro.app.domain.export.CatalogFormat
import com.karaokepro.app.ui.components.FullscreenPlayerOverlay
import com.karaokepro.app.ui.components.MiniPlayerBar
import com.karaokepro.app.ui.screens.CatalogScreen
import com.karaokepro.app.ui.screens.CategoriesScreen
import com.karaokepro.app.ui.screens.HomeScreen
import com.karaokepro.app.ui.screens.LibraryScreen
import com.karaokepro.app.ui.screens.QueueScreen
import com.karaokepro.app.ui.screens.SettingsScreen
import com.karaokepro.app.ui.theme.KaraokeColors
import com.karaokepro.app.ui.theme.KaraokeProTheme
import com.karaokepro.app.ui.viewmodel.AppTab
import com.karaokepro.app.ui.viewmodel.KaraokeViewModel
import java.io.File

class MainActivity : ComponentActivity() {

    private val viewModel: KaraokeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Keep stage screen awake during events & karaoke sessions
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            KaraokeProTheme {
                KaraokeAppRoot(viewModel = viewModel)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        (application as KaraokeApplication).container.externalDisplayManager.attachActivity(this)
    }

    override fun onStop() {
        (application as KaraokeApplication).container.externalDisplayManager.detachActivity()
        super.onStop()
    }
}

@Composable
private fun KaraokeAppRoot(viewModel: KaraokeViewModel) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val totalSongCount by viewModel.totalSongCount.collectAsStateWithLifecycle()
    val categories by viewModel.categoriesWithCount.collectAsStateWithLifecycle()
    val numberInput by viewModel.numberInput.collectAsStateWithLifecycle()
    val singerNameInput by viewModel.singerNameInput.collectAsStateWithLifecycle()
    val numberMatchedSong by viewModel.numberMatchedSong.collectAsStateWithLifecycle()
    val homeSearchQuery by viewModel.homeSearchQuery.collectAsStateWithLifecycle()
    val homeSearchResults by viewModel.homeSearchResults.collectAsStateWithLifecycle()
    val libraryFilter by viewModel.libraryFilter.collectAsStateWithLifecycle()
    val librarySongs by viewModel.librarySongs.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val queue by viewModel.queue.collectAsStateWithLifecycle()
    val importProgress by viewModel.importProgress.collectAsStateWithLifecycle()
    val catalogState by viewModel.catalogState.collectAsStateWithLifecycle()
    val isBusyTask by viewModel.isBusyTask.collectAsStateWithLifecycle()
    val includeQueueInBackup by viewModel.includeQueueInBackup.collectAsStateWithLifecycle()
    val externalDisplayState by viewModel.externalDisplayState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Exit fullscreen cleanly on Android Back gesture/button
    BackHandler(enabled = playerState.isFullscreen) {
        viewModel.setFullscreen(false)
    }

    // Immersive system bars hide/restore when entering/leaving fullscreen stage
    DisposableEffect(playerState.isFullscreen) {
        val window = (context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (playerState.isFullscreen) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {
            if (playerState.isFullscreen && window != null) {
                WindowCompat.getInsetsController(window, window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // Modern Android Media Storage Permissions launcher
    val mediaPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) {
            viewModel.importDeviceMediaStore()
        } else {
            viewModel.emitMessage("Permissão de mídia negada. Use 'Importar Pasta / SD' para escolher pastas manualmente.")
        }
    }

    fun requestMediaScanWithPermissions() {
        val required = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.READ_MEDIA_VIDEO)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        val allGranted = required.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (allGranted) {
            viewModel.importDeviceMediaStore()
        } else {
            mediaPermissionLauncher.launch(required)
        }
    }

    // SAF Launchers (files, folders/SD cards, catalog save, backups, SQLite DB)
    val importFilesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) viewModel.importFiles(uris)
    }

    val importFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) viewModel.importFolder(uri)
    }

    val saveCatalogPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri -> if (uri != null) viewModel.exportCatalogToUri(uri) }

    val saveCatalogXlsxLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri -> if (uri != null) viewModel.exportCatalogToUri(uri) }

    val saveCatalogCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> if (uri != null) viewModel.exportCatalogToUri(uri) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) viewModel.exportBackupJson(uri) }

    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) viewModel.restoreBackupJson(uri) }

    val exportSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) viewModel.exportSettingsJson(uri) }

    val importSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) viewModel.importSettingsJson(uri) }

    val exportDbLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri -> if (uri != null) viewModel.exportSqliteDb(uri) }

    val importDbLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) viewModel.importSqliteDb(uri) }

    fun openCatalogFile(file: File) {
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val mime = when (file.extension.lowercase()) {
                "pdf" -> "application/pdf"
                "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                else -> "text/csv"
            }
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Abrir catálogo"))
        } catch (_: Throwable) {
            viewModel.emitMessage("Nenhum aplicativo encontrado para abrir .${file.extension}")
        }
    }

    fun shareCatalogFile(file: File) {
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val mime = when (file.extension.lowercase()) {
                "pdf" -> "application/pdf"
                "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                else -> "text/csv"
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Compartilhar catálogo"))
        } catch (_: Throwable) {
            viewModel.emitMessage("Erro ao compartilhar arquivo.")
        }
    }

    val isWideScreen = LocalConfiguration.current.screenWidthDp >= 700
    val navItems = listOf(
        Triple(AppTab.HOME, "Início", Icons.Default.Home),
        Triple(AppTab.LIBRARY, "Biblioteca", Icons.Default.LibraryMusic),
        Triple(AppTab.CATEGORIES, "Categorias", Icons.Default.Category),
        Triple(AppTab.QUEUE, "Fila", Icons.AutoMirrored.Filled.QueueMusic),
        Triple(AppTab.CATALOG, "Catálogo", Icons.AutoMirrored.Filled.MenuBook),
        Triple(AppTab.SETTINGS, "Config.", Icons.Default.Settings)
    )

    Box(modifier = Modifier.fillMaxSize().background(KaraokeColors.Background)) {
        Scaffold(
            containerColor = KaraokeColors.Background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!isWideScreen) {
                    Column {
                        if (playerState.currentSong != null) {
                            MiniPlayerBar(
                                playerState = playerState,
                                queueCount = queue.size,
                                externalDisplayState = externalDisplayState,
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onSkipNext = viewModel::skipNext,
                                onOpenFullscreen = { viewModel.setFullscreen(true) },
                                onOpenQueue = { viewModel.selectTab(AppTab.QUEUE) }
                            )
                        }
                        NavigationBar(containerColor = KaraokeColors.Surface) {
                            navItems.forEach { (tab, label, icon) ->
                                NavigationBarItem(
                                    selected = selectedTab == tab,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = { NavTabIcon(tab, icon, queue.size) },
                                    label = { Text(label, maxLines = 1) }
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = KaraokeColors.Surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navItems.forEach { (tab, label, icon) ->
                            NavigationRailItem(
                                selected = selectedTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { NavTabIcon(tab, icon, queue.size) },
                                label = { Text(label) },
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Box(modifier = Modifier.weight(1f)) {
                        when (selectedTab) {
                            AppTab.HOME -> HomeScreen(
                                totalSongCount = totalSongCount,
                                numberInput = numberInput,
                                singerNameInput = singerNameInput,
                                numberMatchedSong = numberMatchedSong,
                                homeSearchQuery = homeSearchQuery,
                                homeSearchResults = homeSearchResults,
                                categories = categories,
                                playerState = playerState,
                                queue = queue,
                                exoPlayer = viewModel.container.playbackEngine.exoPlayerOrNull(),
                                externalDisplayState = externalDisplayState,
                                renderVideoSurface = !playerState.isFullscreen,
                                onNumberChange = viewModel::setNumberInput,
                                onAppendDigit = viewModel::appendDigit,
                                onBackspaceDigit = viewModel::backspaceDigit,
                                onClearNumber = viewModel::clearNumberInput,
                                onSingerNameChange = viewModel::setSingerNameInput,
                                onEnqueueFromNumber = viewModel::enqueueFromNumberInput,
                                onHomeSearchChange = viewModel::setHomeSearchQuery,
                                onEnqueueSong = { viewModel.enqueueSong(it) },
                                onPlaySongNow = { viewModel.playSongNow(it) },
                                onOpenCategory = viewModel::openCategoryInLibrary,
                                onOpenQueueTab = { viewModel.selectTab(AppTab.QUEUE) },
                                onOpenLibraryTab = { viewModel.selectTab(AppTab.LIBRARY) },
                                onImportFolderClick = { importFolderLauncher.launch(null) },
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onSkipNext = viewModel::skipNext,
                                onOpenFullscreen = { viewModel.setFullscreen(true) }
                            )

                            AppTab.LIBRARY -> LibraryScreen(
                                songs = librarySongs,
                                totalSongCount = totalSongCount,
                                categories = categories,
                                filter = libraryFilter,
                                importProgress = importProgress,
                                onQueryChange = viewModel::updateLibraryQuery,
                                onSelectCategory = viewModel::selectLibraryCategory,
                                onSelectMediaType = viewModel::selectLibraryMediaType,
                                onSelectSort = viewModel::selectLibrarySort,
                                onLoadMore = viewModel::loadMoreLibrarySongs,
                                onImportFilesClick = {
                                    // Use */* so OEM file pickers never grey out .mkv, .avi, or .flac files;
                                    // LibraryImporter strictly filters to supported audio/video formats.
                                    importFilesLauncher.launch(arrayOf("*/*"))
                                },
                                onImportFolderClick = { importFolderLauncher.launch(null) },
                                onScanDeviceClick = { requestMediaScanWithPermissions() },
                                onCancelImport = viewModel::cancelImport,
                                onEnqueue = { viewModel.enqueueSong(it) },
                                onPlayNow = { viewModel.playSongNow(it) },
                                onUpdateSong = viewModel::updateSong,
                                onDeleteSong = viewModel::deleteSong,
                                onCreateCategory = viewModel::createCategory
                            )

                            AppTab.CATEGORIES -> CategoriesScreen(
                                categories = categories,
                                isBusy = isBusyTask,
                                onOpenCategory = viewModel::openCategoryInLibrary,
                                onCreateCategory = viewModel::createCategory,
                                onDeleteCategory = viewModel::deleteCategory,
                                onReclassifyUnidentified = { viewModel.reclassifyLibrary(onlyUnidentified = true) },
                                onReclassifyAll = { viewModel.reclassifyLibrary(onlyUnidentified = false) }
                            )

                            AppTab.QUEUE -> QueueScreen(
                                playerState = playerState,
                                queue = queue,
                                onQuickEnqueueNumber = { number, singer ->
                                    viewModel.enqueueByNumber(number, singer)
                                },
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onSkipNext = viewModel::skipNext,
                                onSkipPrevious = viewModel::skipPrevious,
                                onCycleRepeat = viewModel::cycleRepeatMode,
                                onOpenFullscreen = { viewModel.setFullscreen(true) },
                                onPlayQueueItemNow = viewModel::playQueueItemNow,
                                onRemoveQueueItem = viewModel::removeFromQueue,
                                onMoveQueueItem = viewModel::moveQueueItem,
                                onClearQueue = viewModel::clearQueue
                            )

                            AppTab.CATALOG -> CatalogScreen(
                                state = catalogState,
                                totalSongCount = totalSongCount,
                                categories = categories,
                                onUpdateConfig = viewModel::updateCatalogConfig,
                                onGenerateInternal = viewModel::generateCatalogInternal,
                                onSaveToExternalFile = { fmt ->
                                    when (fmt) {
                                        CatalogFormat.PDF -> saveCatalogPdfLauncher.launch("catalogo_karaoke.pdf")
                                        CatalogFormat.EXCEL_XLSX -> saveCatalogXlsxLauncher.launch("catalogo_karaoke.xlsx")
                                        CatalogFormat.CSV -> saveCatalogCsvLauncher.launch("catalogo_karaoke.csv")
                                    }
                                },
                                onOpenFile = ::openCatalogFile,
                                onShareFile = ::shareCatalogFile,
                                onDeleteFile = viewModel::deleteCatalogFile
                            )

                            AppTab.SETTINGS -> SettingsScreen(
                                totalSongCount = totalSongCount,
                                includeQueueInBackup = includeQueueInBackup,
                                isBusy = isBusyTask,
                                externalDisplayState = externalDisplayState,
                                onToggleIncludeQueue = viewModel::setIncludeQueueInBackup,
                                onExportBackupJson = { exportBackupLauncher.launch("karaoke_pro_backup.json") },
                                onRestoreBackupJson = { restoreBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                                onExportSqliteDb = { exportDbLauncher.launch("karaoke_pro.db") },
                                onImportSqliteDb = { importDbLauncher.launch(arrayOf("application/octet-stream", "*/*")) },
                                onExportSettings = { exportSettingsLauncher.launch("karaoke_pro_config.json") },
                                onImportSettings = { importSettingsLauncher.launch(arrayOf("application/json", "*/*")) },
                                onToggleHdmi = viewModel::setHdmiEnabled,
                                onRefreshHdmi = viewModel::refreshHdmiDisplays,
                                onRebuildSearchIndex = viewModel::rebuildSearchIndex,
                                onReclassifyUnidentified = { viewModel.reclassifyLibrary(onlyUnidentified = true) }
                            )
                        }
                    }

                    // Persistent mini-player in wide/landscape mode when not on HOME (HOME already shows stage)
                    if (isWideScreen && playerState.currentSong != null && selectedTab != AppTab.HOME) {
                        MiniPlayerBar(
                            playerState = playerState,
                            queueCount = queue.size,
                            externalDisplayState = externalDisplayState,
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onSkipNext = viewModel::skipNext,
                            onOpenFullscreen = { viewModel.setFullscreen(true) },
                            onOpenQueue = { viewModel.selectTab(AppTab.QUEUE) }
                        )
                    }
                }
            }
        }

        // Fullscreen Karaoke Stage Player Overlay (preserves all navigation & queue state underneath)
        if (playerState.isFullscreen) {
            FullscreenPlayerOverlay(
                playerState = playerState,
                queue = queue,
                exoPlayer = viewModel.container.playbackEngine.exoPlayerOrNull(),
                externalDisplayState = externalDisplayState,
                onCloseFullscreen = { viewModel.setFullscreen(false) },
                onTogglePlayPause = viewModel::togglePlayPause,
                onSkipNext = viewModel::skipNext,
                onSkipPrevious = viewModel::skipPrevious,
                onSeekTo = viewModel::seekTo,
                onVolumeChange = viewModel::setVolume,
                onCycleRepeat = viewModel::cycleRepeatMode,
                onToggleHdmi = { viewModel.setHdmiEnabled(!externalDisplayState.isEnabledByUser) },
                onQuickEnqueueNumber = { number ->
                    viewModel.enqueueByNumber(number)
                },
                onPlayQueueItemNow = viewModel::playQueueItemNow,
                onRemoveQueueItem = viewModel::removeFromQueue
            )
        }
    }
}

@Composable
private fun NavTabIcon(tab: AppTab, icon: ImageVector, queueCount: Int) {
    if (tab == AppTab.QUEUE && queueCount > 0) {
        BadgedBox(badge = { Badge { Text(queueCount.toString()) } }) {
            Icon(icon, contentDescription = tab.label)
        }
    } else {
        Icon(icon, contentDescription = tab.label)
    }
}
