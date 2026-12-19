package com.karaokepro.app.ui.components

import android.view.ViewGroup
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Tv
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.karaokepro.app.data.local.model.QueueEntryWithSong
import com.karaokepro.app.domain.player.ExternalDisplayState
import com.karaokepro.app.domain.player.PlayerUiState
import com.karaokepro.app.domain.player.QueueRepeatMode
import com.karaokepro.app.domain.util.TextNormalizer
import com.karaokepro.app.ui.theme.KaraokeColors

@Composable
fun StageVideoOrAudioCanvas(
    playerState: PlayerUiState,
    exoPlayer: ExoPlayer?,
    externalDisplayState: ExternalDisplayState,
    nextInQueue: QueueEntryWithSong?,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    renderVideoSurface: Boolean = true
) {
    val song = playerState.currentSong
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 12.dp else 0.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A0E17), Color(0xFF111C33), Color(0xFF080B12))
                )
            )
    ) {
        if (song == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = null,
                    tint = KaraokeColors.Gold.copy(alpha = 0.7f),
                    modifier = Modifier.size(if (compact) 40.dp else 64.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Palco Pronto",
                    style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineMedium,
                    color = KaraokeColors.TextPrimary
                )
                Text(
                    text = "Digite o número de uma música para começar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KaraokeColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        } else if (externalDisplayState.isPresentationActive) {
            // TV HDMI currently owns the video surface — show operator monitor!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = KaraokeColors.CyanContainer,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, KaraokeColors.Cyan)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Tv, contentDescription = null, tint = KaraokeColors.CyanLight, modifier = Modifier.size(18.dp))
                        Text(
                            text = "EXIBINDO NA TV (${externalDisplayState.displayName})",
                            color = KaraokeColors.CyanLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                SongNumberBadge(numberText = "#${song.formattedNumber}", large = true)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = song.song.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = KaraokeColors.TextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
                Text(
                    text = song.song.artist,
                    style = MaterialTheme.typography.bodyLarge,
                    color = KaraokeColors.CyanLight
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Console livre: escolha novas músicas sem interromper a TV",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KaraokeColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        } else if (song.song.isVideo && exoPlayer != null && renderVideoSurface) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        player = exoPlayer
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                },
                onRelease = { view ->
                    view.player = null
                },
                modifier = Modifier.fillMaxSize()
            )
            // Prominent overlay song number badge on top-left
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SongNumberBadge(numberText = "#${song.formattedNumber}", large = !compact)
                if (!compact) {
                    Surface(
                        color = Color(0xBB0B0F17),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                            Text(song.song.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(song.song.artist, color = KaraokeColors.CyanLight, fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            // Audio Stage Mode with prominent Song Number & synced LRC lyrics
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SongNumberBadge(numberText = "#${song.formattedNumber}", large = true)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = song.song.title,
                    style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.displaySmall,
                    color = KaraokeColors.TextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(song.song.artist)
                        if (playerState.currentSingerName.isNotBlank()) {
                            append("  •  Cantor: ${playerState.currentSingerName}")
                        }
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = KaraokeColors.CyanLight,
                    textAlign = TextAlign.Center
                )
                if (playerState.lyrics.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    val activeIdx = playerState.activeLyricIndex
                    val currentLine = if (activeIdx in playerState.lyrics.indices) {
                        playerState.lyrics[activeIdx].text
                    } else {
                        playerState.lyrics.first().text
                    }
                    val nextLine = playerState.lyrics.getOrNull(activeIdx + 1)?.text.orEmpty()
                    Text(
                        text = currentLine,
                        color = KaraokeColors.GoldLight,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (compact) 16.sp else 26.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = if (compact) 22.sp else 34.sp
                    )
                    if (nextLine.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = nextLine,
                            color = KaraokeColors.TextSecondary,
                            fontSize = if (compact) 13.sp else 18.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = song.categoriesDisplay,
                        color = KaraokeColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Next-up strip at bottom of fullscreen stage
        if (!compact && nextInQueue != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                color = Color(0xCC0F172A),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, KaraokeColors.Border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("A SEGUIR:", color = KaraokeColors.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                    Text(
                        text = "#${nextInQueue.songWithCategories.formattedNumber} - ${nextInQueue.songWithCategories.song.title}",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun MiniPlayerBar(
    playerState: PlayerUiState,
    queueCount: Int,
    externalDisplayState: ExternalDisplayState,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onOpenFullscreen: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val song = playerState.currentSong ?: return
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpenFullscreen() },
        color = KaraokeColors.SurfaceElevated,
        border = BorderStroke(1.dp, KaraokeColors.Gold.copy(alpha = 0.45f))
    ) {
        Column {
            val progress = if (playerState.durationMs > 0L) {
                (playerState.positionMs.toFloat() / playerState.durationMs.toFloat()).coerceIn(0f, 1f)
            } else 0f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(KaraokeColors.Surface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .background(KaraokeColors.Gold)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SongNumberBadge(numberText = song.formattedNumber)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.song.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = KaraokeColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append(song.song.artist)
                            if (externalDisplayState.isPresentationActive) append("  •  TV HDMI")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = KaraokeColors.CyanLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onOpenQueue) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = "Fila", tint = KaraokeColors.GoldLight)
                        if (queueCount > 0) {
                            Text(
                                text = "$queueCount",
                                color = KaraokeColors.GoldLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                IconButton(onClick = onTogglePlayPause) {
                    Icon(
                        imageVector = if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (playerState.isPlaying) "Pausar" else "Reproduzir",
                        tint = KaraokeColors.Gold,
                        modifier = Modifier.size(30.dp)
                    )
                }

                IconButton(onClick = onSkipNext) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Próxima",
                        tint = KaraokeColors.TextPrimary
                    )
                }

                IconButton(onClick = onOpenFullscreen) {
                    Icon(
                        imageVector = Icons.Default.Fullscreen,
                        contentDescription = "Tela cheia",
                        tint = KaraokeColors.CyanLight
                    )
                }
            }
        }
    }
}

@Composable
fun FullscreenPlayerOverlay(
    playerState: PlayerUiState,
    queue: List<QueueEntryWithSong>,
    exoPlayer: ExoPlayer?,
    externalDisplayState: ExternalDisplayState,
    onCloseFullscreen: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleHdmi: () -> Unit,
    onQuickEnqueueNumber: (Int) -> Unit,
    onPlayQueueItemNow: (Long) -> Unit,
    onRemoveQueueItem: (Long) -> Unit
) {
    val isWide = LocalConfiguration.current.screenWidthDp >= 700
    var showQueuePanel by remember(isWide) { mutableStateOf(isWide) }
    var quickNumber by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF06090F)
    ) {
        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                FullscreenMainStageColumn(
                    playerState = playerState,
                    queue = queue,
                    exoPlayer = exoPlayer,
                    externalDisplayState = externalDisplayState,
                    showQueuePanel = showQueuePanel,
                    onToggleQueuePanel = { showQueuePanel = !showQueuePanel },
                    onCloseFullscreen = onCloseFullscreen,
                    onTogglePlayPause = onTogglePlayPause,
                    onSkipNext = onSkipNext,
                    onSkipPrevious = onSkipPrevious,
                    onSeekTo = onSeekTo,
                    onVolumeChange = onVolumeChange,
                    onCycleRepeat = onCycleRepeat,
                    onToggleHdmi = onToggleHdmi,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                if (showQueuePanel) {
                    FullscreenQueuePanel(
                        queue = queue,
                        quickNumber = quickNumber,
                        onQuickNumberChange = { quickNumber = it },
                        onQuickEnqueueNumber = onQuickEnqueueNumber,
                        onPlayQueueItemNow = onPlayQueueItemNow,
                        onRemoveQueueItem = onRemoveQueueItem,
                        onClose = { showQueuePanel = false },
                        modifier = Modifier
                            .width(300.dp)
                            .fillMaxHeight()
                    )
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                FullscreenMainStageColumn(
                    playerState = playerState,
                    queue = queue,
                    exoPlayer = exoPlayer,
                    externalDisplayState = externalDisplayState,
                    showQueuePanel = showQueuePanel,
                    onToggleQueuePanel = { showQueuePanel = !showQueuePanel },
                    onCloseFullscreen = onCloseFullscreen,
                    onTogglePlayPause = onTogglePlayPause,
                    onSkipNext = onSkipNext,
                    onSkipPrevious = onSkipPrevious,
                    onSeekTo = onSeekTo,
                    onVolumeChange = onVolumeChange,
                    onCycleRepeat = onCycleRepeat,
                    onToggleHdmi = onToggleHdmi,
                    modifier = Modifier.weight(if (showQueuePanel) 0.56f else 1f).fillMaxWidth()
                )
                if (showQueuePanel) {
                    FullscreenQueuePanel(
                        queue = queue,
                        quickNumber = quickNumber,
                        onQuickNumberChange = { quickNumber = it },
                        onQuickEnqueueNumber = onQuickEnqueueNumber,
                        onPlayQueueItemNow = onPlayQueueItemNow,
                        onRemoveQueueItem = onRemoveQueueItem,
                        onClose = { showQueuePanel = false },
                        modifier = Modifier
                            .weight(0.44f)
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun FullscreenMainStageColumn(
    playerState: PlayerUiState,
    queue: List<QueueEntryWithSong>,
    exoPlayer: ExoPlayer?,
    externalDisplayState: ExternalDisplayState,
    showQueuePanel: Boolean,
    onToggleQueuePanel: () -> Unit,
    onCloseFullscreen: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleHdmi: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
                // Top bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0D1320))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(onClick = onCloseFullscreen) {
                            Icon(Icons.Default.FullscreenExit, contentDescription = "Sair da tela cheia", tint = Color.White)
                        }
                        playerState.currentSong?.let { s ->
                            SongNumberBadge(numberText = "#${s.formattedNumber}")
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.song.title, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(s.song.artist, color = KaraokeColors.CyanLight, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        } ?: Text("Player Karaokê Pro", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (externalDisplayState.isDisplayConnected) {
                            Surface(
                                color = if (externalDisplayState.isPresentationActive) KaraokeColors.CyanContainer else KaraokeColors.SurfaceElevated,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable { onToggleHdmi() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Tv, contentDescription = null, tint = KaraokeColors.CyanLight, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = if (externalDisplayState.isPresentationActive) "HDMI ATIVO" else "HDMI OFF",
                                        color = KaraokeColors.CyanLight,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Surface(
                            color = if (showQueuePanel) KaraokeColors.GoldContainer else KaraokeColors.SurfaceElevated,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.clickable { onToggleQueuePanel() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = "Fila", tint = KaraokeColors.GoldLight, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Fila (${queue.size})",
                                    color = KaraokeColors.GoldLight,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Video / Stage surface
                StageVideoOrAudioCanvas(
                    playerState = playerState,
                    exoPlayer = exoPlayer,
                    externalDisplayState = externalDisplayState,
                    nextInQueue = queue.firstOrNull(),
                    renderVideoSurface = true,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )

                // Error banner if media failed to open
                playerState.errorMessage?.let { err ->
                    Surface(color = KaraokeColors.Rose.copy(alpha = 0.2f), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Aviso do player: $err",
                            color = Color(0xFFFCA5A5),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }

                // Bottom Transport & Volume Console
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0D1320))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    val dur = playerState.durationMs.coerceAtLeast(1L)
                    val pos = playerState.positionMs.coerceIn(0L, dur)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = TextNormalizer.formatDuration(pos),
                            color = KaraokeColors.TextSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                        Slider(
                            value = pos.toFloat() / dur.toFloat(),
                            onValueChange = { frac -> onSeekTo((frac * dur).toLong()) },
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = KaraokeColors.Gold,
                                activeTrackColor = KaraokeColors.Gold,
                                inactiveTrackColor = KaraokeColors.SurfaceHighlight
                            )
                        )
                        Text(
                            text = TextNormalizer.formatDuration(playerState.durationMs),
                            color = KaraokeColors.TextSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = onCycleRepeat) {
                            val icon = if (playerState.repeatMode == QueueRepeatMode.REPEAT_ONE) {
                                Icons.Default.RepeatOne
                            } else {
                                Icons.Default.Repeat
                            }
                            val tint = if (playerState.repeatMode == QueueRepeatMode.OFF) {
                                KaraokeColors.TextMuted
                            } else {
                                KaraokeColors.Gold
                            }
                            Icon(icon, contentDescription = "Repetição", tint = tint)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconButton(onClick = onSkipPrevious) {
                                Icon(Icons.Default.SkipPrevious, contentDescription = "Anterior", tint = Color.White, modifier = Modifier.size(32.dp))
                            }
                            Surface(
                                shape = CircleShape,
                                color = KaraokeColors.Gold,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clickable { onTogglePlayPause() }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Play/Pause",
                                        tint = Color(0xFF1A1200),
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                            IconButton(onClick = onSkipNext) {
                                Icon(Icons.Default.SkipNext, contentDescription = "Próxima", tint = Color.White, modifier = Modifier.size(32.dp))
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.width(125.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Volume",
                                tint = KaraokeColors.CyanLight,
                                modifier = Modifier.size(20.dp)
                            )
                            Slider(
                                value = playerState.volume,
                                onValueChange = onVolumeChange,
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = KaraokeColors.Cyan,
                                    activeTrackColor = KaraokeColors.Cyan
                                )
                            )
                        }
                    }
                }
    }
}

@Composable
private fun FullscreenQueuePanel(
    queue: List<QueueEntryWithSong>,
    quickNumber: String,
    onQuickNumberChange: (String) -> Unit,
    onQuickEnqueueNumber: (Int) -> Unit,
    onPlayQueueItemNow: (Long) -> Unit,
    onRemoveQueueItem: (Long) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(KaraokeColors.Surface)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "FILA DE ESPERA (${queue.size})",
                color = KaraokeColors.GoldLight,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp
            )
            IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Fechar fila", tint = KaraokeColors.TextSecondary, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = quickNumber,
                onValueChange = { onQuickNumberChange(it.filter { c -> c.isDigit() }.take(6)) },
                placeholder = { Text("Nº (ex: 002)", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    quickNumber.toIntOrNull()?.let { num ->
                        onQuickEnqueueNumber(num)
                        onQuickNumberChange("")
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = KaraokeColors.Gold, contentColor = Color(0xFF1A1200))
            ) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar", modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (queue.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Nenhuma música aguardando.\nDigite o número acima para entrar na fila!",
                    color = KaraokeColors.TextMuted,
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(queue, key = { _, item -> item.queueItem.id }) { idx, entry ->
                    val s = entry.songWithCategories
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (idx == 0) KaraokeColors.GoldContainer.copy(alpha = 0.55f) else KaraokeColors.SurfaceElevated
                        ),
                        border = if (idx == 0) BorderStroke(1.dp, KaraokeColors.Gold) else null,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${idx + 1}º",
                                color = if (idx == 0) KaraokeColors.GoldLight else KaraokeColors.TextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.width(24.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "#${s.formattedNumber} ${s.song.title}",
                                    color = KaraokeColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        append(s.song.artist)
                                        if (entry.queueItem.singerName.isNotBlank()) {
                                            append(" • ${entry.queueItem.singerName}")
                                        }
                                    },
                                    color = KaraokeColors.TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onPlayQueueItemNow(entry.queueItem.id) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Tocar agora", tint = KaraokeColors.CyanLight, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onRemoveQueueItem(entry.queueItem.id) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Remover", tint = KaraokeColors.Rose, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
