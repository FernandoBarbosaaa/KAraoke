package com.karaokepro.app.domain.player

import android.app.Presentation
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.view.Display
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.media3.ui.PlayerView
import com.karaokepro.app.data.local.model.QueueEntryWithSong
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class ExternalDisplayState(
    val isDisplayConnected: Boolean = false,
    val displayName: String = "",
    val isPresentationActive: Boolean = false,
    val isEnabledByUser: Boolean = true
)

/**
 * Manages HDMI / external TV displays via Android's [DisplayManager] and [Presentation] API.
 *
 * When a TV or projector is connected via HDMI / USB-C DisplayPort / Wireless Cast,
 * the karaoke video and synced lyrics play full-screen on the TV while the operator's
 * Android tablet/phone remains completely free to browse, type song numbers, and manage the queue.
 */
class ExternalDisplayManager(
    private val context: Context,
    private val playbackEngine: KaraokePlaybackEngine
) {
    private val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    private val _state = MutableStateFlow(ExternalDisplayState())
    val state: StateFlow<ExternalDisplayState> = _state.asStateFlow()

    private var activityContext: Context? = null
    private var presentation: KaraokePresentation? = null

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = refreshExternalDisplay()
        override fun onDisplayRemoved(displayId: Int) = refreshExternalDisplay()
        override fun onDisplayChanged(displayId: Int) = refreshExternalDisplay()
    }

    fun attachActivity(activity: Context) {
        activityContext = activity
        displayManager.registerDisplayListener(displayListener, null)
        refreshExternalDisplay()
    }

    fun detachActivity() {
        try {
            displayManager.unregisterDisplayListener(displayListener)
        } catch (_: Throwable) {
        }
        dismissPresentation()
        activityContext = null
    }

    fun setEnabled(enabled: Boolean) {
        _state.value = _state.value.copy(isEnabledByUser = enabled)
        refreshExternalDisplay()
    }

    fun refreshExternalDisplay() {
        val displays = displayManager.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION)
        val external = displays.firstOrNull { it.displayId != Display.DEFAULT_DISPLAY }

        if (external == null) {
            dismissPresentation()
            _state.value = _state.value.copy(
                isDisplayConnected = false,
                displayName = "",
                isPresentationActive = false
            )
            return
        }

        _state.value = _state.value.copy(
            isDisplayConnected = true,
            displayName = external.name ?: "TV / HDMI"
        )

        if (!_state.value.isEnabledByUser) {
            dismissPresentation()
            _state.value = _state.value.copy(isPresentationActive = false)
            return
        }

        val hostCtx = activityContext ?: return
        if (presentation?.display?.displayId == external.displayId && presentation?.isShowing == true) {
            return
        }

        dismissPresentation()
        try {
            // Mark presentation active first so phone PlayerView detaches cleanly before TV claims surface
            _state.value = _state.value.copy(isPresentationActive = true)
            val pres = KaraokePresentation(hostCtx, external, playbackEngine)
            pres.show()
            presentation = pres
        } catch (_: Throwable) {
            _state.value = _state.value.copy(isPresentationActive = false)
        }
    }

    private fun dismissPresentation() {
        try {
            presentation?.dismiss()
        } catch (_: Throwable) {
        }
        presentation = null
    }
}

/**
 * Dedicated full-screen TV/HDMI stage window rendered on the secondary display.
 */
class KaraokePresentation(
    outerContext: Context,
    display: Display,
    private val playbackEngine: KaraokePlaybackEngine
) : Presentation(outerContext, display) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var collectorJob: Job? = null

    private lateinit var playerView: PlayerView
    private lateinit var audioStageContainer: LinearLayout
    private lateinit var numberBadgeView: TextView
    private lateinit var titleView: TextView
    private lateinit var artistView: TextView
    private lateinit var lyricView: TextView
    private lateinit var nextUpBanner: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = FrameLayout(context).apply {
            setBackgroundColor(Color.parseColor("#080B12"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        playerView = PlayerView(context).apply {
            useController = false
            setBackgroundColor(Color.BLACK)
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            post {
                player = playbackEngine.exoPlayerOrNull()
            }
        }
        root.addView(playerView)

        audioStageContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0B1120"))
            setPadding(64, 48, 64, 48)
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        numberBadgeView = TextView(context).apply {
            textSize = 44f
            setTextColor(Color.parseColor("#F59E0B"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        titleView = TextView(context).apply {
            textSize = 36f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 8)
        }
        artistView = TextView(context).apply {
            textSize = 24f
            setTextColor(Color.parseColor("#38BDF8"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }
        lyricView = TextView(context).apply {
            textSize = 30f
            setTextColor(Color.parseColor("#FEF08A"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        audioStageContainer.addView(numberBadgeView)
        audioStageContainer.addView(titleView)
        audioStageContainer.addView(artistView)
        audioStageContainer.addView(lyricView)
        root.addView(audioStageContainer)

        nextUpBanner = TextView(context).apply {
            textSize = 20f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#CC0F172A"))
            setPadding(32, 14, 32, 14)
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
            )
        }
        root.addView(nextUpBanner)

        setContentView(root)
        observeState()
    }

    private fun observeState() {
        collectorJob?.cancel()
        collectorJob = scope.launch {
            combine(playbackEngine.playerState, playbackEngine.queue) { state, queue ->
                state to queue
            }.collect { (state, queue: List<QueueEntryWithSong>) ->
                val song = state.currentSong
                if (song == null) {
                    playerView.visibility = View.GONE
                    audioStageContainer.visibility = View.VISIBLE
                    numberBadgeView.text = "KARAOKÊ PRO"
                    titleView.text = "Pronto para cantar!"
                    artistView.text = "Escolha sua música pelo número no console"
                    lyricView.text = ""
                } else if (song.song.isVideo) {
                    playerView.visibility = View.VISIBLE
                    audioStageContainer.visibility = View.GONE
                } else {
                    playerView.visibility = View.GONE
                    audioStageContainer.visibility = View.VISIBLE
                    numberBadgeView.text = "#${song.formattedNumber}"
                    titleView.text = song.song.title
                    artistView.text = buildString {
                        append(song.song.artist)
                        if (state.currentSingerName.isNotBlank()) {
                            append("  •  Cantor: ${state.currentSingerName}")
                        }
                    }
                    val activeIdx = state.activeLyricIndex
                    lyricView.text = if (activeIdx in state.lyrics.indices) {
                        val currentLine = state.lyrics[activeIdx].text
                        val nextLine = state.lyrics.getOrNull(activeIdx + 1)?.text.orEmpty()
                        if (nextLine.isNotBlank()) "$currentLine\n\n$nextLine" else currentLine
                    } else {
                        "♪  ${song.categoriesDisplay}  ♪"
                    }
                }

                val next = queue.firstOrNull()
                nextUpBanner.text = buildString {
                    if (song != null) {
                        append("TOCANDO #${song.formattedNumber} - ${song.song.title}")
                        append("    |    ")
                    }
                    if (next != null) {
                        append("A SEGUIR: #${next.songWithCategories.formattedNumber} - ${next.songWithCategories.song.title}")
                        if (next.queueItem.singerName.isNotBlank()) {
                            append(" (${next.queueItem.singerName})")
                        }
                        if (queue.size > 1) {
                            append("  (+${queue.size - 1} na fila)")
                        }
                    } else {
                        append("FILA VAZIA — Digite o número da próxima música")
                    }
                }
            }
        }
    }

    override fun onStop() {
        collectorJob?.cancel()
        if (::playerView.isInitialized) {
            playerView.player = null
        }
        super.onStop()
    }
}
