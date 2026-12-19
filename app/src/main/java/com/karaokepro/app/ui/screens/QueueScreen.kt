package com.karaokepro.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karaokepro.app.data.local.model.QueueEntryWithSong
import com.karaokepro.app.domain.player.PlayerUiState
import com.karaokepro.app.domain.player.QueueRepeatMode
import com.karaokepro.app.ui.components.SongNumberBadge
import com.karaokepro.app.ui.theme.KaraokeColors

@Composable
fun QueueScreen(
    playerState: PlayerUiState,
    queue: List<QueueEntryWithSong>,
    onQuickEnqueueNumber: (Int, String) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenFullscreen: () -> Unit,
    onPlayQueueItemNow: (Long) -> Unit,
    onRemoveQueueItem: (Long) -> Unit,
    onMoveQueueItem: (Int, Int) -> Unit,
    onClearQueue: () -> Unit
) {
    var quickNumber by remember { mutableStateOf("") }
    var quickSinger by remember { mutableStateOf("") }
    var confirmClear by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Header + Repeat + Clear Queue
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Fila de Espera",
                    style = MaterialTheme.typography.headlineMedium,
                    color = KaraokeColors.TextPrimary
                )
                Text(
                    text = "${queue.size} música(s) aguardando  •  Segure e arraste ou use as setas para reordenar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KaraokeColors.TextSecondary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onCycleRepeat,
                    border = BorderStroke(
                        1.dp,
                        if (playerState.repeatMode == QueueRepeatMode.OFF) KaraokeColors.Border else KaraokeColors.Gold
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    val icon = if (playerState.repeatMode == QueueRepeatMode.REPEAT_ONE) {
                        Icons.Default.RepeatOne
                    } else {
                        Icons.Default.Repeat
                    }
                    val label = when (playerState.repeatMode) {
                        QueueRepeatMode.OFF -> "Repetir: Off"
                        QueueRepeatMode.REPEAT_ONE -> "Repetir Música"
                        QueueRepeatMode.REPEAT_QUEUE -> "Repetir Fila"
                    }
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = if (playerState.repeatMode == QueueRepeatMode.OFF) KaraokeColors.TextSecondary else KaraokeColors.GoldLight,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        label,
                        color = if (playerState.repeatMode == QueueRepeatMode.OFF) KaraokeColors.TextSecondary else KaraokeColors.GoldLight,
                        fontSize = 12.sp
                    )
                }

                if (queue.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { confirmClear = true },
                        border = BorderStroke(1.dp, KaraokeColors.Rose.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = KaraokeColors.Rose, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Limpar", color = KaraokeColors.Rose, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Currently Playing Card
        Card(
            colors = CardDefaults.cardColors(containerColor = KaraokeColors.SurfaceElevated),
            border = BorderStroke(1.dp, KaraokeColors.Gold.copy(alpha = 0.55f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val cur = playerState.currentSong
                if (cur != null) {
                    SongNumberBadge(numberText = cur.formattedNumber, large = true)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("TOCANDO AGORA", color = KaraokeColors.GoldLight, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        Text(cur.song.title, color = KaraokeColors.TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = buildString {
                                append(cur.song.artist)
                                if (playerState.currentSingerName.isNotBlank()) {
                                    append("  •  Cantor: ${playerState.currentSingerName}")
                                }
                            },
                            color = KaraokeColors.CyanLight,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                } else {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("NENHUMA MÚSICA TOCANDO", color = KaraokeColors.TextMuted, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Adicione pelo número abaixo ou toque em Play", color = KaraokeColors.TextSecondary, fontSize = 13.sp)
                    }
                }

                IconButton(onClick = onSkipPrevious) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Anterior", tint = KaraokeColors.TextPrimary)
                }
                IconButton(onClick = onTogglePlayPause) {
                    Icon(
                        imageVector = if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = KaraokeColors.Gold,
                        modifier = Modifier.size(32.dp)
                    )
                }
                IconButton(onClick = onSkipNext) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Próxima", tint = KaraokeColors.TextPrimary)
                }
                IconButton(onClick = onOpenFullscreen) {
                    Icon(Icons.Default.Fullscreen, contentDescription = "Tela cheia", tint = KaraokeColors.CyanLight)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Add by Number Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = quickNumber,
                onValueChange = { quickNumber = it.filter { c -> c.isDigit() }.take(7) },
                label = { Text("Nº da música") },
                placeholder = { Text("Ex: 002") },
                singleLine = true,
                modifier = Modifier.width(135.dp)
            )
            OutlinedTextField(
                value = quickSinger,
                onValueChange = { quickSinger = it.take(36) },
                label = { Text("Nome do cantor (opcional)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    quickNumber.toIntOrNull()?.let { n ->
                        onQuickEnqueueNumber(n, quickSinger.trim())
                        quickNumber = ""
                        quickSinger = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = KaraokeColors.Gold, contentColor = Color(0xFF1A1200)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(52.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Na Fila", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (queue.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "A fila de espera está vazia.\nEnquanto uma música toca, digite novos números para montar a fila!",
                    color = KaraokeColors.TextMuted
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(queue, key = { _, item -> item.queueItem.id }) { index, entry ->
                    var dragOffsetY by remember(entry.queueItem.id) { mutableFloatStateOf(0f) }
                    val song = entry.songWithCategories
                    val isNext = index == 0

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { translationY = dragOffsetY }
                            .pointerInput(entry.queueItem.id, index, queue.size) {
                                detectDragGesturesAfterLongPress(
                                    onDragEnd = {
                                        val steps = (dragOffsetY / 110f).toInt()
                                        if (steps != 0) {
                                            val target = (index + steps).coerceIn(0, queue.lastIndex)
                                            if (target != index) {
                                                onMoveQueueItem(index, target)
                                            }
                                        }
                                        dragOffsetY = 0f
                                    },
                                    onDragCancel = { dragOffsetY = 0f },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragOffsetY += dragAmount.y
                                    }
                                )
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isNext) KaraokeColors.GoldContainer.copy(alpha = 0.45f) else KaraokeColors.Surface
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isNext) KaraokeColors.Gold else KaraokeColors.Border
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.DragIndicator,
                                contentDescription = "Arrastar para reordenar",
                                tint = KaraokeColors.TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))

                            Surface(
                                color = if (isNext) KaraokeColors.Gold else KaraokeColors.SurfaceHighlight,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (isNext) "A SEGUIR" else "${index + 1}º",
                                    color = if (isNext) Color(0xFF1A1200) else KaraokeColors.TextSecondary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))
                            SongNumberBadge(numberText = song.formattedNumber)
                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song.song.title,
                                    color = KaraokeColors.TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        append(song.song.artist)
                                        if (entry.queueItem.singerName.isNotBlank()) {
                                            append("  •  Cantor: ${entry.queueItem.singerName}")
                                        }
                                    },
                                    color = KaraokeColors.TextSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            IconButton(
                                onClick = { onMoveQueueItem(index, index - 1) },
                                enabled = index > 0
                            ) {
                                Icon(
                                    Icons.Default.ArrowUpward,
                                    contentDescription = "Subir na fila",
                                    tint = if (index > 0) KaraokeColors.TextPrimary else KaraokeColors.TextMuted.copy(alpha = 0.35f)
                                )
                            }
                            IconButton(
                                onClick = { onMoveQueueItem(index, index + 1) },
                                enabled = index < queue.lastIndex
                            ) {
                                Icon(
                                    Icons.Default.ArrowDownward,
                                    contentDescription = "Descer na fila",
                                    tint = if (index < queue.lastIndex) KaraokeColors.TextPrimary else KaraokeColors.TextMuted.copy(alpha = 0.35f)
                                )
                            }
                            IconButton(onClick = { onPlayQueueItemNow(entry.queueItem.id) }) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Tocar agora", tint = KaraokeColors.CyanLight)
                            }
                            IconButton(onClick = { onRemoveQueueItem(entry.queueItem.id) }) {
                                Icon(Icons.Default.Close, contentDescription = "Remover", tint = KaraokeColors.Rose)
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            containerColor = KaraokeColors.Surface,
            title = { Text("Limpar fila de espera?", color = KaraokeColors.TextPrimary) },
            text = { Text("Todas as ${queue.size} músicas aguardando serão removidas. A música atual continuará tocando.", color = KaraokeColors.TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        onClearQueue()
                        confirmClear = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KaraokeColors.Rose)
                ) {
                    Text("Limpar Fila")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
