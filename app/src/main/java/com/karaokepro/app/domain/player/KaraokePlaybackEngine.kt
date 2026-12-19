package com.karaokepro.app.domain.player

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.karaokepro.app.data.local.KaraokeDatabase
import com.karaokepro.app.data.local.model.QueueEntryWithSong
import com.karaokepro.app.data.local.model.SongWithCategories
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class QueueRepeatMode {
    OFF,
    REPEAT_ONE,
    REPEAT_QUEUE
}

data class PlayerUiState(
    val currentSong: SongWithCategories? = null,
    val currentSingerName: String = "",
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val volume: Float = 1.0f,
    val repeatMode: QueueRepeatMode = QueueRepeatMode.OFF,
    val isFullscreen: Boolean = false,
    val lyrics: List<LyricLine> = emptyList(),
    val errorMessage: String? = null,
    val canGoPrevious: Boolean = false
) {
    val activeLyricIndex: Int
        get() = LrcParser.findActiveLineIndex(lyrics, positionMs)
}

/**
 * Abstraction over the underlying media player (Media3 ExoPlayer in production,
 * controllable fake in JVM/Robolectric unit tests).
 */
interface MediaPlaybackBackend {
    fun loadAndPlay(uri: String)
    fun play()
    fun pause()
    fun stop()
    fun seekTo(positionMs: Long)
    fun setVolume(volume: Float)
    fun currentPositionMs(): Long
    fun durationMs(): Long
    fun isPlaying(): Boolean
    fun setCallbacks(
        onPlayingChanged: (Boolean) -> Unit,
        onBufferingChanged: (Boolean) -> Unit,
        onEnded: () -> Unit,
        onError: (String) -> Unit
    )
    fun rawExoPlayer(): ExoPlayer?
    fun release()
}

class ExoPlayerBackend(private val context: Context) : MediaPlaybackBackend {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var onPlayingChanged: ((Boolean) -> Unit)? = null
    private var onBufferingChanged: ((Boolean) -> Unit)? = null
    private var onEnded: (() -> Unit)? = null
    private var onError: ((String) -> Unit)? = null

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(C.USAGE_MEDIA)
        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
        .build()

    private val exoPlayer: ExoPlayer = ExoPlayer.Builder(context.applicationContext)
        .setAudioAttributes(audioAttributes, true)
        .setHandleAudioBecomingNoisy(true)
        .build()
        .apply {
            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    onPlayingChanged?.invoke(isPlaying)
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    onBufferingChanged?.invoke(playbackState == Player.STATE_BUFFERING)
                    if (playbackState == Player.STATE_ENDED) {
                        onEnded?.invoke()
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    onError?.invoke(
                        error.localizedMessage ?: "Erro ao reproduzir mídia (${error.errorCodeName})"
                    )
                }
            })
        }

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    override fun loadAndPlay(uri: String) = runOnMain {
        val mediaItem = MediaItem.fromUri(Uri.parse(uri))
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    override fun play() = runOnMain {
        exoPlayer.play()
    }

    override fun pause() = runOnMain {
        exoPlayer.pause()
    }

    override fun stop() = runOnMain {
        exoPlayer.stop()
        exoPlayer.clearMediaItems()
    }

    override fun seekTo(positionMs: Long) = runOnMain {
        exoPlayer.seekTo(positionMs.coerceAtLeast(0L))
    }

    override fun setVolume(volume: Float) = runOnMain {
        // Control ExoPlayer gain directly (0..1) so hardware buttons remain independent master volume
        // and Do-Not-Disturb devices never throw SecurityException when muting.
        exoPlayer.volume = volume.coerceIn(0f, 1f)
    }

    override fun currentPositionMs(): Long {
        return try {
            exoPlayer.currentPosition.coerceAtLeast(0L)
        } catch (_: Throwable) {
            0L
        }
    }

    override fun durationMs(): Long {
        return try {
            val d = exoPlayer.duration
            if (d == C.TIME_UNSET || d < 0L) 0L else d
        } catch (_: Throwable) {
            0L
        }
    }

    override fun isPlaying(): Boolean {
        return try {
            exoPlayer.isPlaying
        } catch (_: Throwable) {
            false
        }
    }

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

    override fun rawExoPlayer(): ExoPlayer = exoPlayer

    override fun release() = runOnMain {
        exoPlayer.release()
    }
}

/**
 * Independent playback & waiting-queue engine.
 *
 * Lives at Application scope (in AppContainer), completely decoupled from UI navigation.
 * Searching, editing categories, or exporting catalogs NEVER interrupts playback or queue flow.
 */
class KaraokePlaybackEngine(
    private val context: Context?,
    private val database: KaraokeDatabase,
    private val backend: MediaPlaybackBackend,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
) {
    private val songDao = database.songDao()
    private val queueDao = database.queueDao()

    private val _playerState = MutableStateFlow(PlayerUiState())
    val playerState: StateFlow<PlayerUiState> = _playerState.asStateFlow()

    val queue: StateFlow<List<QueueEntryWithSong>> = queueDao.observeQueue()
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    private val playHistory = ArrayDeque<Pair<SongWithCategories, String>>()
    private var progressTickerJob: Job? = null

    init {
        backend.setCallbacks(
            onPlayingChanged = { playing ->
                _playerState.update { it.copy(isPlaying = playing) }
                if (playing) startProgressTicker() else stopProgressTicker()
            },
            onBufferingChanged = { buffering ->
                _playerState.update { it.copy(isBuffering = buffering) }
            },
            onEnded = {
                scope.launch { handleTrackEnded() }
            },
            onError = { msg ->
                _playerState.update { it.copy(isPlaying = false, errorMessage = msg) }
            }
        )
    }

    fun exoPlayerOrNull(): ExoPlayer? = backend.rawExoPlayer()

    /**
     * Adds a song to the waiting queue by its unique permanent number.
     * - If a song is currently playing, the new song enters the queue WITHOUT interrupting playback.
     * - If idle and [autoStartIfIdle] is true, starts playback immediately.
     */
    suspend fun enqueueBySongNumber(
        songNumber: Int,
        singerName: String = "",
        autoStartIfIdle: Boolean = true
    ): SongWithCategories? {
        val song = songDao.getSongByNumber(songNumber) ?: return null
        enqueueSong(song, singerName, autoStartIfIdle)
        return song
    }

    suspend fun enqueueSong(
        song: SongWithCategories,
        singerName: String = "",
        autoStartIfIdle: Boolean = true
    ) {
        val current = _playerState.value.currentSong
        if (current == null && autoStartIfIdle) {
            startPlayingSong(song, singerName, pushCurrentToHistory = false)
        } else {
            queueDao.enqueueSong(song.song.id, singerName)
        }
    }

    suspend fun enqueueNext(song: SongWithCategories, singerName: String = "") {
        val current = _playerState.value.currentSong
        if (current == null) {
            startPlayingSong(song, singerName, pushCurrentToHistory = false)
        } else {
            queueDao.enqueueNext(song.song.id, singerName)
        }
    }

    /**
     * Immediately plays [song] without clearing the rest of the waiting queue.
     */
    suspend fun playNow(song: SongWithCategories, singerName: String = "") {
        startPlayingSong(song, singerName, pushCurrentToHistory = true)
    }

    suspend fun playQueueItemNow(queueItemId: Long) {
        val entries = queueDao.getQueueEntries()
        val match = entries.firstOrNull { it.queueItem.id == queueItemId } ?: return
        queueDao.removeAndNormalize(queueItemId)
        startPlayingSong(match.songWithCategories, match.queueItem.singerName, pushCurrentToHistory = true)
    }

    suspend fun removeFromQueue(queueItemId: Long) {
        queueDao.removeAndNormalize(queueItemId)
    }

    suspend fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        queueDao.moveItem(fromIndex, toIndex)
    }

    suspend fun clearQueue() {
        queueDao.clearQueue()
    }

    suspend fun skipNext(): Boolean {
        val state = _playerState.value
        val current = state.currentSong
        if (state.repeatMode == QueueRepeatMode.REPEAT_QUEUE && current != null) {
            queueDao.enqueueSong(current.song.id, state.currentSingerName)
        }
        val next = queueDao.popFirst()
        return if (next != null) {
            startPlayingSong(next.songWithCategories, next.queueItem.singerName, pushCurrentToHistory = true)
            true
        } else {
            backend.stop()
            stopProgressTicker()
            _playerState.update {
                it.copy(
                    currentSong = null,
                    currentSingerName = "",
                    isPlaying = false,
                    positionMs = 0L,
                    durationMs = 0L,
                    lyrics = emptyList()
                )
            }
            false
        }
    }

    suspend fun skipPrevious() {
        val state = _playerState.value
        if (state.positionMs > 3500L && state.currentSong != null) {
            seekTo(0L)
            return
        }
        val prev = playHistory.removeLastOrNull() ?: run {
            if (state.currentSong != null) seekTo(0L)
            return
        }
        // Put current song back at front of queue so operator doesn't lose it
        state.currentSong?.let { cur ->
            queueDao.enqueueNext(cur.song.id, state.currentSingerName)
        }
        startPlayingSong(prev.first, prev.second, pushCurrentToHistory = false)
    }

    fun togglePlayPause() {
        val state = _playerState.value
        if (state.currentSong == null) {
            scope.launch {
                val next = queueDao.popFirst()
                if (next != null) {
                    startPlayingSong(next.songWithCategories, next.queueItem.singerName, pushCurrentToHistory = false)
                }
            }
            return
        }
        if (state.isPlaying) {
            backend.pause()
        } else {
            backend.play()
        }
    }

    fun seekTo(positionMs: Long) {
        backend.seekTo(positionMs)
        _playerState.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        backend.setVolume(clamped)
        _playerState.update { it.copy(volume = clamped) }
    }

    fun cycleRepeatMode(): QueueRepeatMode {
        val next = when (_playerState.value.repeatMode) {
            QueueRepeatMode.OFF -> QueueRepeatMode.REPEAT_ONE
            QueueRepeatMode.REPEAT_ONE -> QueueRepeatMode.REPEAT_QUEUE
            QueueRepeatMode.REPEAT_QUEUE -> QueueRepeatMode.OFF
        }
        _playerState.update { it.copy(repeatMode = next) }
        return next
    }

    fun setRepeatMode(mode: QueueRepeatMode) {
        _playerState.update { it.copy(repeatMode = mode) }
    }

    fun setFullscreen(fullscreen: Boolean) {
        _playerState.update { it.copy(isFullscreen = fullscreen) }
    }

    fun dismissError() {
        _playerState.update { it.copy(errorMessage = null) }
    }

    /**
     * Triggered automatically when ExoPlayer reaches STATE_ENDED (also callable in tests).
     */
    suspend fun handleTrackEnded() {
        val state = _playerState.value
        val current = state.currentSong ?: return

        when (state.repeatMode) {
            QueueRepeatMode.REPEAT_ONE -> {
                backend.seekTo(0L)
                backend.play()
                _playerState.update { it.copy(positionMs = 0L, isPlaying = true) }
            }
            QueueRepeatMode.REPEAT_QUEUE -> {
                queueDao.enqueueSong(current.song.id, state.currentSingerName)
                val next = queueDao.popFirst()
                if (next != null) {
                    startPlayingSong(next.songWithCategories, next.queueItem.singerName, pushCurrentToHistory = true)
                }
            }
            QueueRepeatMode.OFF -> {
                val next = queueDao.popFirst()
                if (next != null) {
                    startPlayingSong(next.songWithCategories, next.queueItem.singerName, pushCurrentToHistory = true)
                } else {
                    stopProgressTicker()
                    _playerState.update {
                        it.copy(
                            isPlaying = false,
                            positionMs = it.durationMs
                        )
                    }
                }
            }
        }
    }

    private suspend fun startPlayingSong(
        song: SongWithCategories,
        singerName: String,
        pushCurrentToHistory: Boolean
    ) {
        val prevSong = _playerState.value.currentSong
        if (pushCurrentToHistory && prevSong != null) {
            playHistory.addLast(prevSong to _playerState.value.currentSingerName)
            while (playHistory.size > 50) playHistory.removeFirst()
        }

        val lyrics = if (context != null && !song.song.lyricsUri.isNullOrBlank()) {
            withContext(Dispatchers.IO) {
                LrcParser.loadFromUri(context, song.song.lyricsUri)
            }
        } else {
            emptyList()
        }

        _playerState.update {
            it.copy(
                currentSong = song,
                currentSingerName = singerName,
                positionMs = 0L,
                durationMs = song.song.durationMs,
                lyrics = lyrics,
                errorMessage = null,
                canGoPrevious = playHistory.isNotEmpty()
            )
        }

        backend.loadAndPlay(song.song.fileUri)
        try {
            songDao.incrementPlayCount(song.song.id)
        } catch (_: Throwable) {
        }
    }

    private fun startProgressTicker() {
        if (progressTickerJob?.isActive == true) return
        progressTickerJob = scope.launch {
            while (isActive) {
                val pos = backend.currentPositionMs()
                val dur = backend.durationMs()
                _playerState.update { state ->
                    state.copy(
                        positionMs = pos,
                        durationMs = if (dur > 0L) dur else state.durationMs
                    )
                }
                delay(250L)
            }
        }
    }

    private fun stopProgressTicker() {
        progressTickerJob?.cancel()
        progressTickerJob = null
    }

    fun release() {
        stopProgressTicker()
        backend.release()
    }
}
