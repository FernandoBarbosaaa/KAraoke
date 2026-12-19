package com.karaokepro.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karaokepro.app.data.local.entity.CategoryEntity
import com.karaokepro.app.data.local.model.SongWithCategories
import com.karaokepro.app.domain.importer.ImportProgress
import com.karaokepro.app.domain.util.TextNormalizer
import com.karaokepro.app.ui.theme.KaraokeColors
import com.karaokepro.app.ui.theme.parseHexColor

@Composable
fun SongNumberBadge(
    numberText: String,
    modifier: Modifier = Modifier,
    large: Boolean = false
) {
    Surface(
        modifier = modifier,
        color = KaraokeColors.GoldContainer,
        shape = RoundedCornerShape(if (large) 12.dp else 8.dp),
        border = BorderStroke(1.dp, KaraokeColors.Gold.copy(alpha = 0.6f))
    ) {
        Text(
            text = numberText,
            color = KaraokeColors.GoldLight,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (large) 22.sp else 14.sp,
            modifier = Modifier.padding(
                horizontal = if (large) 14.dp else 9.dp,
                vertical = if (large) 6.dp else 4.dp
            )
        )
    }
}

@Composable
fun SongRowCard(
    song: SongWithCategories,
    onEnqueue: () -> Unit,
    onPlayNow: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = KaraokeColors.Surface),
        border = BorderStroke(1.dp, KaraokeColors.Border.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SongNumberBadge(numberText = song.formattedNumber)

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.song.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = KaraokeColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = song.song.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = KaraokeColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (song.song.durationMs > 0L) {
                        Text(
                            text = TextNormalizer.formatDuration(song.song.durationMs),
                            style = MaterialTheme.typography.bodyMedium,
                            color = KaraokeColors.TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = if (song.song.isVideo) KaraokeColors.CyanContainer else KaraokeColors.SurfaceHighlight,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (song.song.isVideo) Icons.Default.Videocam else Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = if (song.song.isVideo) KaraokeColors.CyanLight else KaraokeColors.TextSecondary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = song.song.fileExtension.uppercase().ifBlank { if (song.song.isVideo) "VÍDEO" else "ÁUDIO" },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (song.song.isVideo) KaraokeColors.CyanLight else KaraokeColors.TextSecondary
                            )
                        }
                    }

                    song.categories.take(2).forEach { cat ->
                        val catColor = parseHexColor(cat.colorHex)
                        Surface(
                            color = catColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = cat.name,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = catColor,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(
                    onClick = onEnqueue,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KaraokeColors.Gold,
                        contentColor = Color(0xFF1A1200)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = "Adicionar à fila", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Fila", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                IconButton(onClick = onPlayNow) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Tocar agora",
                        tint = KaraokeColors.CyanLight
                    )
                }

                if (onEdit != null) {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar música",
                            tint = KaraokeColors.TextSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Excluir música",
                            tint = KaraokeColors.Rose.copy(alpha = 0.85f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ImportProgressBanner(
    progress: ImportProgress,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!progress.isRunning) return
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = KaraokeColors.CyanContainer),
        border = BorderStroke(1.dp, KaraokeColors.Cyan),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = progress.phase.ifBlank { "Importando biblioteca..." },
                    style = MaterialTheme.typography.titleMedium,
                    color = KaraokeColors.TextPrimary
                )
                TextButton(onClick = onCancel) {
                    Icon(Icons.Default.Close, contentDescription = null, tint = KaraokeColors.Rose, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Cancelar", color = KaraokeColors.Rose)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (progress.totalDiscovered > 0) {
                LinearProgressIndicator(
                    progress = { progress.fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = KaraokeColors.Gold,
                    trackColor = KaraokeColors.Surface
                )
            } else {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = KaraokeColors.Gold,
                    trackColor = KaraokeColors.Surface
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Importadas: ${progress.importedCount}  •  Duplicadas: ${progress.duplicateCount}  •  Processadas: ${progress.processed}/${progress.totalDiscovered}",
                style = MaterialTheme.typography.bodyMedium,
                color = KaraokeColors.CyanLight
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditSongDialog(
    song: SongWithCategories,
    allCategories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (title: String, artist: String, album: String, year: Int?, categoryIds: List<Long>) -> Unit,
    onDelete: () -> Unit,
    onCreateCategory: (name: String, colorHex: String) -> Unit
) {
    var title by remember(song.song.id) { mutableStateOf(song.song.title) }
    var artist by remember(song.song.id) { mutableStateOf(song.song.artist) }
    var album by remember(song.song.id) { mutableStateOf(song.song.album) }
    var yearText by remember(song.song.id) { mutableStateOf(song.song.year?.toString().orEmpty()) }
    var selectedIds by remember(song.song.id) {
        mutableStateOf(song.categories.map { it.id }.toSet())
    }
    var showNewCatInline by remember { mutableStateOf(false) }
    var newCatName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KaraokeColors.Surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SongNumberBadge(numberText = song.formattedNumber)
                Text("Editar Música", color = KaraokeColors.TextPrimary)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "O número permanente #${song.formattedNumber} não será alterado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KaraokeColors.GoldLight
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nome da música") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text("Artista / Cantor") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = album,
                        onValueChange = { album = it },
                        label = { Text("Álbum") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = yearText,
                        onValueChange = { yearText = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("Ano") },
                        singleLine = true,
                        modifier = Modifier.width(96.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Ritmos / Categorias (múltipla escolha):",
                        style = MaterialTheme.typography.labelLarge,
                        color = KaraokeColors.TextPrimary
                    )
                    TextButton(onClick = { showNewCatInline = !showNewCatInline }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Nova")
                    }
                }

                if (showNewCatInline) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newCatName,
                            onValueChange = { newCatName = it },
                            placeholder = { Text("Ex.: Brega, Reggae...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (newCatName.isNotBlank()) {
                                    onCreateCategory(newCatName.trim(), "#06B6D4")
                                    newCatName = ""
                                    showNewCatInline = false
                                }
                            }
                        ) {
                            Text("Criar")
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    allCategories.forEach { cat ->
                        val isSelected = cat.id in selectedIds
                        val color = parseHexColor(cat.colorHex)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedIds = if (isSelected) {
                                    selectedIds - cat.id
                                } else {
                                    // If choosing a real category, automatically uncheck "Não identificado"
                                    val base = if (!cat.isUnidentified) {
                                        selectedIds.filterNot { id ->
                                            allCategories.firstOrNull { it.id == id }?.isUnidentified == true
                                        }.toSet()
                                    } else {
                                        emptySet()
                                    }
                                    base + cat.id
                                }
                            },
                            label = { Text(cat.name, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = color.copy(alpha = 0.25f),
                                selectedLabelColor = KaraokeColors.TextPrimary
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title,
                        artist,
                        album,
                        yearText.toIntOrNull(),
                        selectedIds.toList()
                    )
                }
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = KaraokeColors.Rose)
                ) {
                    Text("Excluir")
                }
                OutlinedButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
            }
        }
    )
}

@Composable
fun CreateCategoryDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, colorHex: String) -> Unit
) {
    val palette = listOf(
        "#F59E0B", "#F97316", "#10B981", "#06B6D4",
        "#38BDF8", "#8B5CF6", "#EC4899", "#EF4444", "#22C55E", "#EAB308"
    )
    var name by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(palette.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KaraokeColors.Surface,
        title = { Text("Nova Categoria / Ritmo", color = KaraokeColors.TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome da categoria") },
                    placeholder = { Text("Ex.: Brega, Reggae, Jovem Guarda...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Cor de destaque:", style = MaterialTheme.typography.labelLarge, color = KaraokeColors.TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    palette.forEach { hex ->
                        val c = parseHexColor(hex)
                        val selected = hex == selectedColor
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) Color.White else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onCreate(name.trim(), selectedColor)
                        onDismiss()
                    }
                }
            ) {
                Text("Criar Categoria")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
