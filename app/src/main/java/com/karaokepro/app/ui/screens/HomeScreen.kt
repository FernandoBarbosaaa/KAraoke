package com.karaokepro.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.exoplayer.ExoPlayer
import com.karaokepro.app.data.local.model.CategoryWithCount
import com.karaokepro.app.data.local.model.QueueEntryWithSong
import com.karaokepro.app.data.local.model.SongWithCategories
import com.karaokepro.app.domain.player.ExternalDisplayState
import com.karaokepro.app.domain.player.PlayerUiState
import com.karaokepro.app.domain.util.TextNormalizer
import com.karaokepro.app.ui.components.SongNumberBadge
import com.karaokepro.app.ui.components.SongRowCard
import com.karaokepro.app.ui.components.StageVideoOrAudioCanvas
import com.karaokepro.app.ui.theme.KaraokeColors
import com.karaokepro.app.ui.theme.parseHexColor

@Composable
fun HomeScreen(
    totalSongCount: Int,
    numberInput: String,
    singerNameInput: String,
    numberMatchedSong: SongWithCategories?,
    homeSearchQuery: String,
    homeSearchResults: List<SongWithCategories>,
    categories: List<CategoryWithCount>,
    playerState: PlayerUiState,
    queue: List<QueueEntryWithSong>,
    exoPlayer: ExoPlayer?,
    externalDisplayState: ExternalDisplayState,
    renderVideoSurface: Boolean = true,
    onNumberChange: (String) -> Unit,
    onAppendDigit: (String) -> Unit,
    onBackspaceDigit: () -> Unit,
    onClearNumber: () -> Unit,
    onSingerNameChange: (String) -> Unit,
    onEnqueueFromNumber: (playImmediately: Boolean) -> Unit,
    onHomeSearchChange: (String) -> Unit,
    onEnqueueSong: (SongWithCategories) -> Unit,
    onPlaySongNow: (SongWithCategories) -> Unit,
    onOpenCategory: (Long) -> Unit,
    onOpenQueueTab: () -> Unit,
    onOpenLibraryTab: () -> Unit,
    onImportFolderClick: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onOpenFullscreen: () -> Unit
) {
    val isWide = LocalConfiguration.current.screenWidthDp >= 780

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "KARAOKÊ PRO",
                    style = MaterialTheme.typography.headlineMedium,
                    color = KaraokeColors.Gold,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "Central Profissional de Karaokê",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KaraokeColors.TextSecondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (externalDisplayState.isDisplayConnected) {
                    Surface(
                        color = KaraokeColors.CyanContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, KaraokeColors.Cyan)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Default.Tv, contentDescription = null, tint = KaraokeColors.CyanLight, modifier = Modifier.size(16.dp))
                            Text("HDMI OK", color = KaraokeColors.CyanLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                Surface(
                    color = KaraokeColors.SurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, KaraokeColors.Border),
                    modifier = Modifier.clickable { onOpenLibraryTab() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.LibraryMusic, contentDescription = null, tint = KaraokeColors.Gold, modifier = Modifier.size(18.dp))
                        Text(
                            text = "$totalSongCount músicas",
                            color = KaraokeColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isWide) {
            // Landscape / Tablet Split Console
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // LEFT PANEL: Giant Number Selection + Real-Time Search + Rhythm Shortcuts
                Column(
                    modifier = Modifier
                        .weight(1.15f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NumberSelectorCard(
                        numberInput = numberInput,
                        singerNameInput = singerNameInput,
                        matchedSong = numberMatchedSong,
                        onNumberChange = onNumberChange,
                        onAppendDigit = onAppendDigit,
                        onBackspaceDigit = onBackspaceDigit,
                        onClearNumber = onClearNumber,
                        onSingerNameChange = onSingerNameChange,
                        onEnqueueFromNumber = onEnqueueFromNumber
                    )

                    QuickSearchSection(
                        query = homeSearchQuery,
                        results = homeSearchResults,
                        totalSongCount = totalSongCount,
                        onQueryChange = onHomeSearchChange,
                        onEnqueue = onEnqueueSong,
                        onPlayNow = onPlaySongNow,
                        onImportFolderClick = onImportFolderClick
                    )

                    RhythmShortcutsRow(
                        categories = categories,
                        onOpenCategory = onOpenCategory
                    )
                }

                // RIGHT PANEL: Now Playing Stage + Live Queue Preview
                Column(
                    modifier = Modifier
                        .weight(0.85f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NowPlayingCompactCard(
                        playerState = playerState,
                        queue = queue,
                        exoPlayer = exoPlayer,
                        externalDisplayState = externalDisplayState,
                        renderVideoSurface = renderVideoSurface,
                        onTogglePlayPause = onTogglePlayPause,
                        onSkipNext = onSkipNext,
                        onOpenFullscreen = onOpenFullscreen
                    )

                    UpcomingQueueCard(
                        queue = queue,
                        onOpenQueueTab = onOpenQueueTab,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            // Portrait Phone / Vertical Layout
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NumberSelectorCard(
                    numberInput = numberInput,
                    singerNameInput = singerNameInput,
                    matchedSong = numberMatchedSong,
                    onNumberChange = onNumberChange,
                    onAppendDigit = onAppendDigit,
                    onBackspaceDigit = onBackspaceDigit,
                    onClearNumber = onClearNumber,
                    onSingerNameChange = onSingerNameChange,
                    onEnqueueFromNumber = onEnqueueFromNumber
                )

                QuickSearchSection(
                    query = homeSearchQuery,
                    results = homeSearchResults,
                    totalSongCount = totalSongCount,
                    onQueryChange = onHomeSearchChange,
                    onEnqueue = onEnqueueSong,
                    onPlayNow = onPlaySongNow,
                    onImportFolderClick = onImportFolderClick
                )

                NowPlayingCompactCard(
                    playerState = playerState,
                    queue = queue,
                    exoPlayer = exoPlayer,
                    externalDisplayState = externalDisplayState,
                    renderVideoSurface = renderVideoSurface,
                    onTogglePlayPause = onTogglePlayPause,
                    onSkipNext = onSkipNext,
                    onOpenFullscreen = onOpenFullscreen
                )

                UpcomingQueueCard(
                    queue = queue,
                    onOpenQueueTab = onOpenQueueTab,
                    modifier = Modifier.height(210.dp)
                )

                RhythmShortcutsRow(
                    categories = categories,
                    onOpenCategory = onOpenCategory
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun NumberSelectorCard(
    numberInput: String,
    singerNameInput: String,
    matchedSong: SongWithCategories?,
    onNumberChange: (String) -> Unit,
    onAppendDigit: (String) -> Unit,
    onBackspaceDigit: () -> Unit,
    onClearNumber: () -> Unit,
    onSingerNameChange: (String) -> Unit,
    onEnqueueFromNumber: (playImmediately: Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = KaraokeColors.Surface),
        border = BorderStroke(1.dp, KaraokeColors.Gold.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "ESCOLHER POR NÚMERO",
                color = KaraokeColors.GoldLight,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                letterSpacing = 1.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = numberInput,
                    onValueChange = onNumberChange,
                    placeholder = {
                        Text("001", fontFamily = FontFamily.Monospace, fontSize = 24.sp, color = KaraokeColors.TextMuted)
                    },
                    textStyle = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = KaraokeColors.GoldLight,
                        letterSpacing = 2.sp
                    ),
                    singleLine = true,
                    trailingIcon = {
                        if (numberInput.isNotEmpty()) {
                            IconButton(onClick = onClearNumber) {
                                Icon(Icons.Default.Clear, contentDescription = "Limpar")
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = singerNameInput,
                    onValueChange = onSingerNameChange,
                    label = { Text("Cantor (opcional)", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            // Live song match preview
            Surface(
                color = KaraokeColors.SurfaceElevated,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    1.dp,
                    if (matchedSong != null) KaraokeColors.Emerald.copy(alpha = 0.7f) else KaraokeColors.Border
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    if (matchedSong != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SongNumberBadge(numberText = matchedSong.formattedNumber)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = matchedSong.song.title,
                                    color = KaraokeColors.TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${matchedSong.song.artist}  •  ${matchedSong.categoriesDisplay}",
                                    color = KaraokeColors.CyanLight,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else if (numberInput.isNotBlank()) {
                        val padded = numberInput.toIntOrNull()?.let { TextNormalizer.formatSongNumber(it) } ?: numberInput
                        Text(
                            text = "Nenhuma música cadastrada com o número #$padded",
                            color = KaraokeColors.Rose,
                            fontSize = 13.sp
                        )
                    } else {
                        Text(
                            text = "Digite o número da música (ex.: 001, 002, 003) — funciona mesmo enquanto outra toca!",
                            color = KaraokeColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Commercial Numeric Keypad (compact 2-row or 4x3)
            val rows = listOf(
                listOf("1", "2", "3", "4", "5"),
                listOf("6", "7", "8", "9", "0")
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                rows.forEach { rowDigits ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowDigits.forEach { d ->
                            Surface(
                                color = KaraokeColors.SurfaceElevated,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, KaraokeColors.Border),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clickable { onAppendDigit(d) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = d,
                                        color = KaraokeColors.TextPrimary,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onBackspaceDigit,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Apagar", modifier = Modifier.size(18.dp))
                }

                Button(
                    onClick = { onEnqueueFromNumber(false) },
                    enabled = matchedSong != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KaraokeColors.Gold,
                        contentColor = Color(0xFF1A1200)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.4f).height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ADICIONAR À FILA", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }

                OutlinedButton(
                    onClick = { onEnqueueFromNumber(true) },
                    enabled = matchedSong != null,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, KaraokeColors.Cyan),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = KaraokeColors.CyanLight, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("TOCAR", color = KaraokeColors.CyanLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun QuickSearchSection(
    query: String,
    results: List<SongWithCategories>,
    totalSongCount: Int,
    onQueryChange: (String) -> Unit,
    onEnqueue: (SongWithCategories) -> Unit,
    onPlayNow: (SongWithCategories) -> Unit,
    onImportFolderClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = KaraokeColors.Surface),
        border = BorderStroke(1.dp, KaraokeColors.Border),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "PESQUISA RÁPIDA (NOME, ARTISTA, RITMO OU NÚMERO)",
                color = KaraokeColors.CyanLight,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                letterSpacing = 0.8.sp
            )

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Ex.: Evidências, Chitãozinho, Pagode, 001...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = KaraokeColors.CyanLight) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpar busca")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (totalSongCount == 0) {
                Surface(
                    color = KaraokeColors.CyanContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, KaraokeColors.Cyan.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Biblioteca vazia", color = KaraokeColors.TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Importe suas pastas de karaokê (interno ou SD) para começar.", color = KaraokeColors.TextSecondary, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onImportFolderClick,
                            colors = ButtonDefaults.buttonColors(containerColor = KaraokeColors.Cyan, contentColor = Color(0xFF001F26))
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Importar", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else if (query.isNotBlank()) {
                if (results.isEmpty()) {
                    Text(
                        text = "Nenhuma música encontrada para \"$query\".",
                        color = KaraokeColors.TextMuted,
                        fontSize = 13.sp
                    )
                } else {
                    Text(
                        text = "${results.size} resultado(s) em tempo real:",
                        color = KaraokeColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        results.take(8).forEach { song ->
                            SongRowCard(
                                song = song,
                                onEnqueue = { onEnqueue(song) },
                                onPlayNow = { onPlayNow(song) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NowPlayingCompactCard(
    playerState: PlayerUiState,
    queue: List<QueueEntryWithSong>,
    exoPlayer: ExoPlayer?,
    externalDisplayState: ExternalDisplayState,
    renderVideoSurface: Boolean,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onOpenFullscreen: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = KaraokeColors.Surface),
        border = BorderStroke(1.dp, KaraokeColors.Border),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "REPRODUZINDO AGORA",
                    color = KaraokeColors.GoldLight,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    letterSpacing = 0.8.sp
                )
                IconButton(onClick = onOpenFullscreen, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Fullscreen, contentDescription = "Tela cheia", tint = KaraokeColors.CyanLight)
                }
            }

            StageVideoOrAudioCanvas(
                playerState = playerState,
                exoPlayer = exoPlayer,
                externalDisplayState = externalDisplayState,
                nextInQueue = queue.firstOrNull(),
                compact = true,
                renderVideoSurface = renderVideoSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clickable { onOpenFullscreen() }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val song = playerState.currentSong
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song?.let { "#${it.formattedNumber} - ${it.song.title}" } ?: "Nenhuma música tocando",
                        color = KaraokeColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song?.song?.artist ?: "Selecione uma música à esquerda",
                        color = KaraokeColors.TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onTogglePlayPause) {
                        Icon(
                            imageVector = if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = KaraokeColors.Gold,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    IconButton(onClick = onSkipNext) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Próxima", tint = KaraokeColors.TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun UpcomingQueueCard(
    queue: List<QueueEntryWithSong>,
    onOpenQueueTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = KaraokeColors.Surface),
        border = BorderStroke(1.dp, KaraokeColors.Border),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "PRÓXIMAS NA FILA (${queue.size})",
                    color = KaraokeColors.CyanLight,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
                Text(
                    text = "Gerenciar →",
                    color = KaraokeColors.GoldLight,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { onOpenQueueTab() }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            if (queue.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Fila vazia — adicione músicas pelo número ou pesquisa.",
                        color = KaraokeColors.TextMuted,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(queue, key = { _, item -> item.queueItem.id }) { index, entry ->
                        val s = entry.songWithCategories
                        Surface(
                            color = if (index == 0) KaraokeColors.GoldContainer.copy(alpha = 0.55f) else KaraokeColors.SurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = if (index == 0) BorderStroke(1.dp, KaraokeColors.Gold.copy(alpha = 0.7f)) else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (index == 0) "PRÓX" else "${index + 1}º",
                                    color = if (index == 0) KaraokeColors.GoldLight else KaraokeColors.TextMuted,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                )
                                SongNumberBadge(numberText = s.formattedNumber)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = s.song.title,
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
                                                append(" • Cantor: ${entry.queueItem.singerName}")
                                            }
                                        },
                                        color = KaraokeColors.TextSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RhythmShortcutsRow(
    categories: List<CategoryWithCount>,
    onOpenCategory: (Long) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "ATALHOS PARA RITMOS",
            color = KaraokeColors.TextSecondary,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories, key = { it.category.id }) { item ->
                val accent = parseHexColor(item.category.colorHex)
                Surface(
                    color = KaraokeColors.Surface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier.clickable { onOpenCategory(item.category.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(accent, RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = item.category.name,
                            color = KaraokeColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "(${item.songCount})",
                            color = KaraokeColors.TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
